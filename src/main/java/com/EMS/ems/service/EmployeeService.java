
package com.EMS.ems.service;

/** Compatibility facade for consumers that need the complete employee API. */
public interface EmployeeService extends EmployeeQueryService, EmployeeCommandService {}
