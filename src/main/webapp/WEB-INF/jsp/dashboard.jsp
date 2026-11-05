<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <base href="${pageContext.request.contextPath}/">
    <title>Dashboard | SHIPPORT - Ship &amp; Port Management System</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body data-page="dashboard">
    <div class="app-shell">
        <aside class="sidebar" id="sidebar"></aside>
        <main class="main-content">
            <header class="topbar">
                <button class="menu-button" id="menuButton" aria-label="Open navigation">â˜°</button>
                <div>
                    <p class="eyebrow" id="dashboardEyebrow">OPERATIONS OVERVIEW</p>
                    <h1 id="dashboardGreeting">Operations Overview</h1>
                </div>
                <div class="user-profile">
                    <span class="avatar" id="dashboardUserInitials">${dashboardInitials}</span>
                    <span>
                        <strong id="dashboardUserName">${dashboardDisplayName}</strong>
                        <small id="dashboardUserRole">${dashboardRoleLabel}</small>
                    </span>
                </div>
            </header>

            <div id="roleBadgeContainer" class="role-banner"></div>
            <div id="userVesselContainer"></div>
            <section class="stats-grid" id="dashboardStats"></section>

            <section class="content-grid" id="mainContentGrid">
                <article class="panel panel-wide">
                    <div class="panel-heading">
                        <div>
                            <p class="eyebrow">LIVE ACTIVITY</p>
                            <h2>Upcoming vessel arrivals</h2>
                        </div>
                        <a href="schedules.html">View schedule â†’</a>
                    </div>
                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr><th>Vessel</th><th>Port</th><th>Arrival</th><th>Status</th></tr>
                            </thead>
                            <tbody id="dashboardSchedule"></tbody>
                        </table>
                    </div>
                </article>

                <article class="panel">
                    <div class="panel-heading">
                        <div>
                            <p class="eyebrow">BERTH CAPACITY</p>
                            <h2>Upcoming departures</h2>
                        </div>
                    </div>
                    <div class="capacity">
                        <p class="muted">Loading upcoming departures…</p>
                    </div>
                </article>
            </section>

            <div id="adminControlsSection"></div>
        </main>
    </div>
    <script src="js/app.js?v=batch4-reports"></script>
</body>
</html>
