package com.animalrescue.service;

import java.sql.SQLException;

/**
 * A business rule of the shelter was broken, e.g. adopting an animal that is
 * already adopted. Extends SQLException so the screens show it like any other
 * save error; the message is already in Arabic.
 */
public class WorkflowException extends SQLException {

    /** Own SQLSTATE class so it is never confused with a PostgreSQL error. */
    public static final String SQL_STATE = "AR001";

    public WorkflowException(String arabicMessage) {
        super(arabicMessage, SQL_STATE);
    }
}
