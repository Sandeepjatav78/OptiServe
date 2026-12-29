package com.optiserve.engine.bo;

import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.ModeWeight;
import com.optiserve.staff.entity.Employee;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the engine found for one task: every employee who can do it, best first,
 * and every employee who cannot, with the reason.
 */
public record EngineResult(EngineMode mode, ModeWeight weights, List<Candidate> ranked, List<Excluded> excluded) {

    /** One employee who passed all the checks, with the five scores (0-100) and the weighted total. */
    public record Candidate(Employee employee, String skillMatch, int skillScore, int floorProximityScore,
                            int pendingWorkloadScore, int shiftBufferScore, int roomPriorityScore,
                            int total, int openTasks, int bufferMinutes) {
    }

    /** One employee who cannot get the task, and why. skillMatch tells if the skill was right. */
    public record Excluded(Employee employee, String reason, boolean skillMatch) {
    }

    public boolean hasCandidate() {
        return !ranked.isEmpty();
    }

    public Candidate best() {
        return ranked.isEmpty() ? null : ranked.get(0);
    }

    /** For example "No eligible employee: 2 not present today, 1 off shift". */
    public String whyNone() {
        Map<String, Integer> reasons = new LinkedHashMap<>();
        for (Excluded e : excluded) {
            if (e.skillMatch()) {
                String reason = e.reason().replaceAll(" \\(.*\\)$", "");
                reasons.merge(reason, 1, Integer::sum);
            }
        }
        if (reasons.isEmpty()) {
            return "No employee has the skill this task needs";
        }
        StringBuilder text = new StringBuilder("No eligible employee: ");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : reasons.entrySet()) {
            if (!first) {
                text.append(", ");
            }
            text.append(entry.getValue()).append(' ').append(entry.getKey().toLowerCase());
            first = false;
        }
        return text.toString();
    }
}
