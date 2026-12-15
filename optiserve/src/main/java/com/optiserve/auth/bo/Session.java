package com.optiserve.auth.bo;

import com.optiserve.auth.entity.Role;

import java.util.List;

/** Who is logged in. floors is filled for a Floor Supervisor (the floors that person looks after). */
public record Session(Long userId, String username, String fullName, Role role, List<Short> floors) {

    /** For example FLOOR_SUPERVISOR becomes "Floor Supervisor". */
    public String roleLabel() {
        StringBuilder label = new StringBuilder();
        for (String word : role.name().split("_")) {
            if (label.length() > 0) {
                label.append(' ');
            }
            label.append(word.charAt(0)).append(word.substring(1).toLowerCase());
        }
        return label.toString();
    }
}
