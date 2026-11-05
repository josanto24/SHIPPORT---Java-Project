package com.shipportmanagement.exception;

import com.shipportmanagement.dto.OperationalDtos.AllocationConflict;
import org.springframework.http.HttpStatus;

import java.util.List;

public class AllocationConflictException extends OperationalApiException {
    private final List<AllocationConflict> conflicts;

    public AllocationConflictException(List<AllocationConflict> conflicts) {
        super(HttpStatus.CONFLICT, "The selected berth is not available for the entire requested period.");
        this.conflicts = List.copyOf(conflicts);
    }

    public List<AllocationConflict> getConflicts() { return conflicts; }
}
