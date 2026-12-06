# OptiServe Hospitality – Frontend Prototype

**Right People + Right Resources + Right Time**

A clickable, frontend-only hotel operations prototype (HTML5 + CSS3 + vanilla JavaScript – no frameworks, no backend).
Its core is the **Auto-Assignment Engine**: every task is assigned automatically to the best staff member. There are no staff lists or "Assign" buttons anywhere.

## Run it

Open `index.html` in a browser – no build step. (Optional: `python3 -m http.server 8000`.) Hosted on Vercel from `main`.

## Demo logins (password for all: `OptiServe!26`)

| Role                    | Username           | Scope                       |
| ----------------------- | ------------------ | --------------------------- |
| Super Admin             | `superadmin`       | whole hotel                 |
| Staff Manager           | `staffmanager`     | workforce                   |
| Receptionist            | `receptionist`     | front desk                  |
| Floor Supervisor        | `floorsupervisor`  | Floors 1 & 2 (Rahul Sharma) |
| Floor Supervisor        | `floorsupervisor2` | Floors 3 & 4 (Meera Iyer)   |
| Floor Supervisor        | `floorsupervisor3` | Floor 5 (Arjun Reddy)       |
| Inventory Manager       | `inventorymanager` | central store + vendors     |
| Control Room Supervisor | `controlroom`      | energy + maintenance        |

Header menu → **Reset Demo Data** restores the seed data (demo tasks are re-assigned by the engine against the current clock).

## The Auto-Assignment Engine (`js/engine.js`)

- **Eligibility:** Active · Present · shift running · has a required skill (primary or secondary) · fewer than 3 open tasks · enough shift time left (task duration + 15 min) · not excluded by an escalation. No match → the task **waits**.
- **Five scores (0–100):** Skill (primary 100 / secondary 60), Floor Proximity, Pending Workload, Remaining Shift Buffer, Room Priority (task priority + room type; orders the waiting queue and favours faster staff for urgent rooms).
- **Two modes (weights read-only):** Skill Priority 40/15/15/15/15 · Turnaround Time Priority 15/25/25/20/15 (skill / proximity / workload / buffer / room priority). Super Admin and Staff Manager can switch.
- **Waiting queue** re-runs on new task, task completed, staff marked Present, shift start and escalation. Unassigned longer than 15 min (configurable) → alert to the Staff Manager.
- **Escalation** (Floor Supervisor, also for overdue tasks) re-runs the engine excluding previous staff. **Emergency override**: Staff Manager only, reason logged.
- Floor Supervisors mark **Start / Complete** on behalf of staff. Every task shows its score breakdown.

## Portals

| Role              | Pages                                                                                                                                                                                                     |
| ----------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Super Admin       | Dashboard (unified operations) · User Management (one role per user, 1–2 floors for supervisors) · Tasks (templates, check-out generation, SLA) · Assignments · Workforce Analytics · Inventory Analytics |
| Staff Manager     | Dashboard · Employee Management (skills + home floor) · Shift Schedule · Attendance & Live Status · Assignments (+ alerts, override) · Workforce Analytics                                                |
| Receptionist      | Dashboard · Check-In · Check-Out · Service Requests · Generated Tasks · Room Status · Guest History                                                                                                       |
| Floor Supervisor  | Dashboard · Tasks (monitor, deadlines, new task) · Escalations · Staff (live, read-only) · Room Inspection (auto follow-ups) · Inventory (floor stock + requests) – all scoped to own floors              |
| Inventory Manager | Dashboard · Inventory Overview (location filter) · Low Stock Alerts (Create Replenishment: Default / Customize) · Request (Replenishment Tracking · Fulfillment Tracking · Orders) · Analytics            |
| Control Room      | Dashboard · Energy Monitoring · Maintenance (auto-assigned by skill)                                                                                                                                      |

## Structure

```
index.html
css/        global.css  dashboard.css  forms.css  tables.css  modal.css
js/         icons.js  store.js  engine.js  validation.js  auth.js  ui.js  navigation.js  main.js
components/ header.js  sidebar.js  footer.js  modal.js  toast.js
pages/      shared.js  admin.js  receptionist.js  staffmanager.js  supervisor.js  inventory.js  controlroom.js  analytics.js
```

- **store.js** – the global "frontend database" (localStorage `optiserve_store_v2`). Sprint 2: swap the arrays for REST calls.
- **engine.js** – assignment engine, task lifecycle (create / start / complete / escalate / override) and waiting queue.
- **shared.js** – task cells, task details page, escalation / completion / override dialogs and the Assignments page.

## Workflows to try

1. **Check-out** → Room Cleaning task auto-assigned (message names the staff) → Supervisor Start / Complete → Room Inspection.
2. **Inspection** with "Missing Towels" + "Maintenance Issue" → inventory request + maintenance task created automatically.
3. **Inventory** → accept a floor request (central stock deducted) → delivery task auto-assigned → completion adds floor stock.
4. **Low stock** → Create Replenishment → vendor order → Processing → Receive (short delivery = Not Completed).
5. **Staff Manager** marks an absent staff Present → waiting tasks get assigned instantly.
