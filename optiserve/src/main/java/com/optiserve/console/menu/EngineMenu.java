package com.optiserve.console.menu;

import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.engine.dao.AssignmentDao;
import com.optiserve.engine.dao.AssignmentScoreDao;
import com.optiserve.engine.dao.EngineSettingDao;
import com.optiserve.engine.dao.ModeWeightDao;
import com.optiserve.engine.entity.Assignment;
import com.optiserve.engine.entity.AssignmentScore;
import com.optiserve.engine.entity.AssignmentType;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;
import com.optiserve.engine.entity.ModeWeight;

import java.util.List;

/** Console menu for the Engine tables. */
public class EngineMenu {

    private final ModeWeightDao modeWeightDao;
    private final EngineSettingDao engineSettingDao;
    private final AssignmentDao assignmentDao;
    private final AssignmentScoreDao assignmentScoreDao;

    public EngineMenu(ModeWeightDao modeWeightDao, EngineSettingDao engineSettingDao, AssignmentDao assignmentDao, AssignmentScoreDao assignmentScoreDao) {
        this.modeWeightDao = modeWeightDao;
        this.engineSettingDao = engineSettingDao;
        this.assignmentDao = assignmentDao;
        this.assignmentScoreDao = assignmentScoreDao;
    }

    public void show() {
        new Menu("Engine")
                .add("Mode Weights", this::modeWeightMenu)
                .add("Engine Settings", this::engineSettingMenu)
                .add("Assignments", this::assignmentMenu)
                .add("Assignment Scores", this::assignmentScoreMenu)
                .show();
    }

    private void modeWeightMenu() {
        CrudMenu.create("Mode Weights", modeWeightDao, this::printModeWeights,
                        () -> ConsoleInput.readEnum("mode", true, null, EngineMode.class),
                        ModeWeight::new, this::readModeWeight)
                .show();
    }

    private ModeWeight readModeWeight(ModeWeight row) {
        if (row.getMode() == null) {
            row.setMode(ConsoleInput.readEnum("mode", true, row.getMode(), EngineMode.class));
        }
        row.setSkillPct(ConsoleInput.readShort("skill pct", true, row.getSkillPct()));
        row.setFloorProximityPct(ConsoleInput.readShort("floor proximity pct", true, row.getFloorProximityPct()));
        row.setPendingWorkloadPct(ConsoleInput.readShort("pending workload pct", true, row.getPendingWorkloadPct()));
        row.setShiftBufferPct(ConsoleInput.readShort("shift buffer pct", true, row.getShiftBufferPct()));
        row.setRoomPriorityPct(ConsoleInput.readShort("room priority pct", true, row.getRoomPriorityPct()));
        return row;
    }

    private void printModeWeights(List<ModeWeight> rows) {
        TablePrinter.print(
                new String[] {"mode", "skill_pct", "floor_proximity_pct", "pending_workload_pct", "shift_buffer_pct", "room_priority_pct"},
                rows,
                r -> new Object[] {r.getMode(), r.getSkillPct(), r.getFloorProximityPct(), r.getPendingWorkloadPct(), r.getShiftBufferPct(), r.getRoomPriorityPct()});
    }

    private void engineSettingMenu() {
        CrudMenu.create("Engine Settings", engineSettingDao, this::printEngineSettings,
                        () -> ConsoleInput.readShort("settings id", true, null),
                        EngineSetting::new, this::readEngineSetting)
                .add("Show active settings", () -> MenuSupport.showOne(engineSettingDao.getSettings(), this::printEngineSettings))
                .add("Change active mode", () -> MenuSupport.showChanged(engineSettingDao.changeMode(ConsoleInput.readEnum("mode", true, null, EngineMode.class), ConsoleInput.readLong("updated by", false, null))))
                .show();
    }

    private EngineSetting readEngineSetting(EngineSetting row) {
        if (row.getSettingsId() == null) {
            row.setSettingsId(ConsoleInput.readShort("settings id", true, row.getSettingsId()));
        }
        row.setActiveMode(ConsoleInput.readEnum("active mode", true, row.getActiveMode(), EngineMode.class));
        row.setUpdatedBy(ConsoleInput.readLong("updated by", false, row.getUpdatedBy()));
        return row;
    }

    private void printEngineSettings(List<EngineSetting> rows) {
        TablePrinter.print(
                new String[] {"settings_id", "active_mode", "updated_by", "updated_at"},
                rows,
                r -> new Object[] {r.getSettingsId(), r.getActiveMode(), r.getUpdatedBy(), r.getUpdatedAt()});
    }

    private void assignmentMenu() {
        CrudMenu.create("Assignments", assignmentDao, this::printAssignments,
                        () -> ConsoleInput.readLong("assignment id", true, null),
                        Assignment::new, this::readAssignment)
                .add("Find by task", () -> printAssignments(assignmentDao.findByTask(ConsoleInput.readLong("task id", true, null))))
                .add("Find by employee", () -> printAssignments(assignmentDao.findByEmployee(ConsoleInput.readLong("employee id", true, null))))
                .show();
    }

    private Assignment readAssignment(Assignment row) {
        row.setTaskId(ConsoleInput.readLong("task id", true, row.getTaskId()));
        row.setEmployeeId(ConsoleInput.readLong("employee id", true, row.getEmployeeId()));
        row.setMode(ConsoleInput.readEnum("mode", true, row.getMode(), EngineMode.class));
        row.setType(ConsoleInput.readEnum("type", true, row.getType(), AssignmentType.class));
        row.setOverrideReason(ConsoleInput.readString("override reason", false, row.getOverrideReason()));
        row.setAssignedBy(ConsoleInput.readLong("assigned by", false, row.getAssignedBy()));
        return row;
    }

    private void printAssignments(List<Assignment> rows) {
        TablePrinter.print(
                new String[] {"assignment_id", "task_id", "employee_id", "mode", "type", "override_reason", "assigned_by", "assigned_at"},
                rows,
                r -> new Object[] {r.getAssignmentId(), r.getTaskId(), r.getEmployeeId(), r.getMode(), r.getType(), r.getOverrideReason(), r.getAssignedBy(), r.getAssignedAt()});
    }

    private void assignmentScoreMenu() {
        CrudMenu.create("Assignment Scores", assignmentScoreDao, this::printAssignmentScores,
                        () -> ConsoleInput.readLong("assignment id", true, null),
                        AssignmentScore::new, this::readAssignmentScore)
                .show();
    }

    private AssignmentScore readAssignmentScore(AssignmentScore row) {
        if (row.getAssignmentId() == null) {
            row.setAssignmentId(ConsoleInput.readLong("assignment id", true, row.getAssignmentId()));
        }
        row.setSkillScore(ConsoleInput.readShort("skill score", true, row.getSkillScore()));
        row.setFloorProximityScore(ConsoleInput.readShort("floor proximity score", true, row.getFloorProximityScore()));
        row.setPendingWorkloadScore(ConsoleInput.readShort("pending workload score", true, row.getPendingWorkloadScore()));
        row.setShiftBufferScore(ConsoleInput.readShort("shift buffer score", true, row.getShiftBufferScore()));
        row.setRoomPriorityScore(ConsoleInput.readShort("room priority score", true, row.getRoomPriorityScore()));
        return row;
    }

    private void printAssignmentScores(List<AssignmentScore> rows) {
        TablePrinter.print(
                new String[] {"assignment_id", "skill_score", "floor_proximity_score", "pending_workload_score", "shift_buffer_score", "room_priority_score"},
                rows,
                r -> new Object[] {r.getAssignmentId(), r.getSkillScore(), r.getFloorProximityScore(), r.getPendingWorkloadScore(), r.getShiftBufferScore(), r.getRoomPriorityScore()});
    }
}
