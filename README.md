# OptiServe Hospitality – Sprint 1 Frontend Prototype

**Right People + Right Resources + Right Time**

A complete, clickable, frontend-only prototype (HTML5 + CSS3 + vanilla JavaScript – no frameworks, no backend).

## Run it
Just open `index.html` in a browser (Chrome / Edge / Firefox). No build step, no server needed.
(Optional: `python3 -m http.server 8000` and visit http://localhost:8000.)

## Demo logins (password for all: `123`)
| Role | Username |
|---|---|
| Super Admin | `superadmin` |
| Staff Manager | `staffmanager` |
| Receptionist | `receptionist` |
| Floor Supervisor | `floorsupervisor` |
| Inventory Manager | `inventorymanager` |
| Control Room Supervisor | `controlroom` |

The login page has one-click buttons that fill these in. Header menu → **Reset Demo Data** restores the seed data.

## Structure
```
index.html
css/        global.css  dashboard.css  forms.css  tables.css  modal.css
js/         store.js  auth.js  navigation.js  validation.js  ui.js  main.js
components/ header.js  sidebar.js  footer.js  modal.js  toast.js
pages/      admin.js  receptionist.js  staffmanager.js  supervisor.js  inventory.js  controlroom.js  analytics.js
```
* **store.js** – the single global "frontend database" (users, roles, employees, competencies, shifts, rooms, occupancy, tasks, assignments, inventory, replenishments, fulfillmentTasks, serviceRequests, maintenanceRequests, energyReadings, taskTemplates + inspections, escalations, reports, allocations, config). Seeded with 20 employees / users / tasks / inventory items, 10 service requests / maintenance requests / energy records and 50 rooms. Persisted in `localStorage`.
* **auth.js** – hard-coded credentials; session + role kept in `sessionStorage`.
* **navigation.js** – hash router (`#/route?param=x`), role-based menus, **ACCESS DENIED** screen for unauthorised routes (try pasting another role's URL).
* **ui.js** – reusable KPI cards, badges, data tables (search / filters / sorting / pagination), validated form builder, charts.
* **validation.js** – Name, Email, 10-digit contact number, Quantity > 0, Date, Description (min 10), etc. Messages appear under each field.

## Screens (US001–US050)
| Role | Screens |
|---|---|
| Common | US001 Login |
| Super Admin | US002 User Management (+create/edit), US003 Roles & Permissions, US004 Account Status, US005 Task Templates, US006 Task Configuration / Create Template, US019 Assignment Engine Config, US020 Assignment Mode, US050 Unified Operations Dashboard, Workforce & Inventory Analytics |
| Receptionist | Dashboard, US007 Check-In, US008 Check-Out, US009 Service Requests, US010 Generated Tasks, Room Status, Guest History |
| Staff Manager | US011 Employees, US012/013 Competencies (Primary/Secondary tabs), US014 Shifts, US015 Attendance, US016 Competency Verification, US017 Availability Validation, US018 Workload Evaluation, US049 Workforce Analytics, Engine Settings |
| Floor Supervisor | US021 Shift Availability, US022 Shift-End Guardrail, US023 Task Assignment, US024 Staff Recommendation, US025 Task Creation, US026 Monitoring, US027 Details, US028 Status Update (modal), US029 Completion, US030 Deadlines, US031 Escalation, US032 Priority Escalation, US033 Exclusions, US034 Reassignment, US035 Room Inspection, US036 Damage Report, US037 Resource Shortage, US038 Maintenance Issue, Inventory Requests |
| Inventory Manager | Dashboard, US039 Floor Inventory, US040 Sync View, US041 Hotel Inventory, Low Stock, US042 Allocation, Allocation History, Requests, US043 Replenishment, US044 Fulfillment, US045 Assignment Integration |
| Control Room | Dashboard, US046 Energy Entry, US047 Monitoring, US048 Maintenance Request, Maintenance Tracking |

## Connected workflows (try them end to end)
1. **Housekeeping** – Receptionist *Check-Out* → task generated → Supervisor *Task Assignment* → *Staff Recommendation* → assign → *Task Monitoring* → *Status Update* → *Completion* → *Room Inspection*.
2. **Resource** – Room Inspection (tick "Missing Towels") → *Resource Shortage* → replenishment request → Inventory Manager *Requests* → accept / *Resource Allocation* → *Fulfillment* task.
3. **Maintenance** – Room Inspection (tick "Maintenance Issue") → *Maintenance Issue* → request appears on the Control Room dashboard / tracking.
4. **Energy** – Control Room *Energy Entry* with a high reading → threshold alert → *Maintenance Request* (pre-filled) → tracking.
5. **Escalation** – Task Monitoring → *Escalate* → *Priority Escalation* (raise priority) → *Reassignment*.

## Sprint 1 scope notes
* The Assignment Engine is **visual only** – the ranking/scores in Staff Recommendation are static demo data. No forecasting, no real analytics, no real authentication.
* A few trivial UI-state updates exist so data visibly flows between screens (e.g. stock decreases on allocation, energy status label from a threshold comparison). These are demonstration behaviours, not business rules.

## Ready for Sprint 2
All pages read/write only through `store.<collection>`. To integrate a backend, replace the arrays and `store.save()` in `js/store.js` with REST calls (e.g. `fetch('/api/tasks')`) – page code stays unchanged apart from awaiting the data.
