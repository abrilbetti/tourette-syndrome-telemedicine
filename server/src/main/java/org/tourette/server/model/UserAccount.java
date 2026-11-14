package org.tourette.server.model;

import org.tourette.common.model.AccountStatus;
import org.tourette.common.model.Role;

/**
 * A user account as the server sees it, with NO  password data
 * <p>
 * It is a Java <b>record</b>: an immutable class whose
 * constructor, getters ({@code id()}, {@code username()}...), equals, hashCode and toString
 * are generated automatically.
 *
 * @param status APPROVED for patients; doctors start as PENDING_APPROVAL
 */
public record UserAccount(int id, String username, Role role, AccountStatus status, String name, String surname) {
}
