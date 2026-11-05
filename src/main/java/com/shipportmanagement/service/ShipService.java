package com.shipportmanagement.service;

import com.shipportmanagement.dto.OperationalDtos.ShipRequest;
import com.shipportmanagement.dto.OperationalDtos.ShipResponse;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.Ship;
import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.repository.UserRepository;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;
import com.shipportmanagement.repository.ScheduleRepository;
import com.shipportmanagement.repository.ShipRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ShipService {
    private final ShipRepository ships;
    private final ScheduleRepository schedules;
    private final UserRepository users;
    private final BcryptSha256PasswordEncoder passwordEncoder;

    public ShipService(ShipRepository ships, ScheduleRepository schedules, UserRepository users,
                       BcryptSha256PasswordEncoder passwordEncoder) {
        this.ships = ships;
        this.schedules = schedules;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public ShipResponse create(ShipRequest request) {
        validate(request);
        String registration = clean(request.registrationNumber());
        if (registration == null) registration = clean(request.shipId());
        requireUnique(request.shipId(), registration, null);
        Ship ship = new Ship();
        apply(ship, request, registration);
        ship = ships.saveAndFlush(ship);
        if (clean(request.username()) == null || clean(request.password()) == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Ship account username and password are required.");
        }
        String username = clean(request.username());
        if (username.length() > 50 || users.findByUsernameIgnoreCase(username).isPresent()) {
            throw new OperationalApiException(HttpStatus.CONFLICT, "Ship account username is invalid or already in use.");
        }
        if (request.password().length() < 8) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Ship account password must be at least 8 characters.");
        User account = new User(ship.getShipName(), username, passwordEncoder.encode(request.password()), UserRole.USER);
        account.setShip(ship);
        users.save(account);
        return toResponse(ship);
    }

    @Transactional(readOnly = true)
    public List<ShipResponse> list(String query) {
        return ships.findAll().stream()
                .filter(ship -> matches(query, ship.getShipId(), ship.getShipName(), ship.getRegistrationNumber(), ship.getShipType(), ship.getCountry(), ship.getStatus()))
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ShipResponse get(Long id) { return toResponse(find(id)); }

    public ShipResponse update(Long id, ShipRequest request) {
        validate(request);
        Ship ship = find(id);
        String registration = clean(request.registrationNumber());
        if (registration == null) registration = clean(request.shipId());
        requireUnique(request.shipId(), registration, id);
        apply(ship, request, registration);
        return toResponse(ships.save(ship));
    }

    public void delete(Long id) {
        Ship ship = find(id);
        if (users.existsByShip_Id(id)) throw new OperationalApiException(HttpStatus.CONFLICT, "This ship has a login account and cannot be deleted.");
        if (schedules.existsByShip_Id(id)) throw new OperationalApiException(HttpStatus.CONFLICT, "This ship is referenced by schedules and cannot be deleted.");
        ships.delete(ship);
    }

    private Ship find(Long id) { return ships.findById(id).orElseThrow(() -> new OperationalApiException(HttpStatus.NOT_FOUND, "Ship not found.")); }

    private void validate(ShipRequest request) {
        if (request == null || clean(request.shipId()) == null || clean(request.shipName()) == null) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Ship ID and ship name are required.");
        }
        if (request.capacity() != null && request.capacity() < 0) throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Ship capacity cannot be negative.");
    }

    private void requireUnique(String shipId, String registration, Long currentId) {
        boolean duplicateId = currentId == null ? ships.existsByShipIdIgnoreCase(shipId) : ships.existsByShipIdIgnoreCaseAndIdNot(shipId, currentId);
        boolean duplicateRegistration = currentId == null ? ships.existsByRegistrationNumberIgnoreCase(registration) : ships.existsByRegistrationNumberIgnoreCaseAndIdNot(registration, currentId);
        if (duplicateId || duplicateRegistration) throw new OperationalApiException(HttpStatus.CONFLICT, "Ship ID or registration number is already in use.");
    }

    private void apply(Ship ship, ShipRequest request, String registration) {
        ship.setShipId(clean(request.shipId()));
        ship.setShipName(clean(request.shipName()));
        ship.setRegistrationNumber(registration);
        ship.setShipType(clean(request.shipType()));
        ship.setCountry(clean(request.country()));
        ship.setCapacity(request.capacity() == null ? 0 : request.capacity());
        ship.setStatus(clean(request.status()) == null ? "Scheduled" : clean(request.status()));
    }

    private ShipResponse toResponse(Ship ship) {
        return new ShipResponse(ship.getId(), ship.getShipId(), ship.getShipName(), ship.getRegistrationNumber(), ship.getShipType(), ship.getCountry(), ship.getCapacity(), ship.getStatus());
    }

    private boolean matches(String query, String... values) {
        if (clean(query) == null) return true;
        String term = query.trim().toLowerCase(Locale.ROOT);
        for (String value : values) if (value != null && value.toLowerCase(Locale.ROOT).contains(term)) return true;
        return false;
    }

    private String clean(String value) { return value == null ? null : value.trim(); }
}
