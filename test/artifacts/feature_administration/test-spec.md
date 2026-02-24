# Test Specification: Administration Feature

## Understanding

The Administration feature provides System Administrators with endpoints to:
- View and toggle data sources (GET/PATCH /admin/data-sources)
- View and modify scoring configuration (GET/PUT /admin/scoring)
- View system health/ingestion status (GET /admin/status)
- View audit logs with filtering/pagination (GET /admin/audit-logs)
- Trigger data reload (POST /admin/reload)

All endpoints require System Administrator role; non-admin users get 403, unauthenticated get 401.

---

## AC to Test ID Mapping

### Story: View Data Sources (VDS)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | VDS_1_1 | Admin retrieves list with name, path, enabled |
| AC-2 | VDS_2_1 | Empty config returns empty list, 200 |
| AC-3 | VDS_3_1 | Non-admin role gets 403 |
| AC-4 | VDS_4_1 | No auth gets 403 (401 behavior) |
| AC-5 | VDS_5_1 | View action logged |

### Story: Toggle Data Source (TDS)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | TDS_1_1 | Enable disabled source returns 200 |
| AC-2 | TDS_2_1 | Disable enabled source returns 200 |
| AC-3 | TDS_3_1 | Invalid path on enable returns 400 |
| AC-4 | TDS_4_1 | Non-existent source returns 404 |
| AC-5 | TDS_5_1 | Toggle action audit logged |
| AC-6 | TDS_6_1 | Non-admin gets 403 |

### Story: View Scoring Configuration (VSC)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | VSC_1_1 | Returns weights (postcode, numbers, text) |
| AC-2 | VSC_2_1 | Returns caps (postcode_mismatch, number_mismatch) |
| AC-3 | VSC_3_1 | Non-admin gets 403 |
| AC-4 | VSC_4_1 | No auth gets 403 |
| AC-5 | VSC_5_1 | View action logged |

### Story: Modify Scoring Configuration (MSC)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | MSC_1_1 | Valid weights (sum=100) accepted, 200 |
| AC-2 | MSC_2_1 | Weights not summing to 100 rejected, 400 |
| AC-3 | MSC_3_1 | Valid cap values accepted, 200 |
| AC-4 | MSC_4_1 | Cap outside 0-100 rejected, 400 |
| AC-5 | MSC_5_1 | Missing fields rejected, 400 |
| AC-6 | MSC_6_1 | Modification audit logged |
| AC-7 | MSC_7_1 | Non-admin gets 403 |

### Story: View System Status (VSS)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | VSS_1_1 | Returns ingestion state |
| AC-2 | VSS_2_1 | Returns source statistics |
| AC-3 | VSS_3_1 | Returns index statistics |
| AC-4 | VSS_4_1 | Returns performance metrics |
| AC-5 | VSS_5_1 | Non-admin gets 403 |
| AC-6 | VSS_6_1 | View action logged |

### Story: View Audit Logs (VAL)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | VAL_1_1 | Returns paginated logs, descending |
| AC-2 | VAL_2_1 | Filter by date range works |
| AC-3 | VAL_3_1 | Filter by action type works |
| AC-4 | VAL_4_1 | Filter by user works |
| AC-5 | VAL_5_1 | No match returns empty, 200 |
| AC-6 | VAL_6_1 | Pagination metadata included |
| AC-7 | VAL_7_1 | Non-admin gets 403 |

### Story: Trigger Reload (TR)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | TR_1_1 | Trigger returns 202 Accepted |
| AC-2 | TR_2_1 | Reload completes, state=READY |
| AC-3 | TR_3_1 | Source error sets state=ERROR |
| AC-4 | TR_4_1 | Concurrent reload returns 409 |
| AC-5 | TR_5_1 | Trigger action audit logged |
| AC-6 | TR_6_1 | Completion audit logged |
| AC-7 | TR_7_1 | Non-admin gets 403 |

---

## Key Assumptions

- Token "valid-system-admin" grants System Administrator role
- Token "valid-compliance-officer" is a non-admin role for 403 tests
- No Authorization header results in 403 (matching existing app behavior)
- Audit logging verified by checking response or subsequent audit log query
- Reload async behavior tested via status polling pattern
- All admin endpoints under /admin/* prefix
