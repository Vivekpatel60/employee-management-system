package com.EMS.ems.entity;

/** Roles used by authorization checks and employee accounts. */
public enum Role {

    /** System-wide account allowed to perform superuser operations. */
    SUPERUSER,
    /** Administrator allowed to manage regular employees. */
    ADMIN,
    /** Standard employee account. */
    EMPLOYEE

}
