package org.tourette.common.network;

import org.tourette.common.model.enums.Role;

/**
 * What the server answers to a successful LOGIN: {@code OK;userId;role;name;surname}.
 * The client uses the role to decide which main screen to show
 */
public record LoginResult(int userId, Role role, String name, String surname) {
}