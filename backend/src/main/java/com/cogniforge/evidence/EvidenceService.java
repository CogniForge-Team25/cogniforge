package com.cogniforge.evidence;
import java.time.OffsetDateTime;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class EvidenceService { 
    
    public record EvidenceView(long id, long controlId, String title, String evidenceType, LocalDate collectedOn, LocalDate validUntil, String reviewStatus) {} 
    private final JdbcTemplate jdbc;

    public EvidenceService(JdbcTemplate jdbc) { 
        this.jdbc = jdbc; 
    } 

    // Checks the dates are in order and the control exists, then saves the evidence.
    @Transactional
     public long submit(long controlId, String title, String type, LocalDate collectedOn, LocalDate validUntil, long submittedBy) { 
        if (validUntil.isBefore(collectedOn)) {
             throw new ResponseStatusException(BAD_REQUEST, "Valid-until date is before the collection date");
             } 
             Integer control = jdbc.queryForObject( 
                "select count(*) from controls where id = ? and deleted_at is null", Integer.class, controlId);
                 if (control == null || control == 0) { 
                    throw new ResponseStatusException(NOT_FOUND, "Control not found"); 
                } 
                return jdbc.queryForObject( 
                    "insert into evidence (control_id, title, evidence_type, collected_on, valid_until, submitted_by) " +
                     "values (?, ?, ?, ?, ?, ?) returning id", 
                     Long.class, controlId, title, type, collectedOn, validUntil,
                     submittedBy); 
                    }

                    // A reviewer approves or rejects. Approving your own evidence is refused.
                     @Transactional 
                     public void review(long evidenceId, String decision, String comment, long reviewerId) { 
                        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) { 
                            throw new ResponseStatusException(BAD_REQUEST, "Decision must be APPROVED or REJECTED");
                         } 
                         Long submitter = jdbc.queryForObject(
                             "select submitted_by from evidence where id = ?", Long.class, evidenceId); 
                             if (submitter == null) { 
                                throw new ResponseStatusException(NOT_FOUND, "Evidence not found");
                             }

                             if (submitter == reviewerId) { 
                                throw new ResponseStatusException(BAD_REQUEST, "You cannot review your own evidence");
                             } 
                             jdbc.update(
                               "update evidence set review_status = ?, reviewed_by = ?, " +
                                "review_comment = ? where id = ?",
                                   decision, reviewerId, comment, evidenceId); 
                                } 
                                public List<EvidenceView> forControl(long controlId) { 
                                    return jdbc.query(
                                         "select id, control_id, title, evidence_type, collected_on, valid_until, review_status " +
                                          "from evidence where control_id = ? order by collected_on desc",
                                           (rs, n) -> new EvidenceView( 
                                            rs.getLong("id"), rs.getLong("control_id"),
                                             rs.getString("title"),
                                              rs.getString("evidence_type"),
                                               rs.getObject("collected_on", LocalDate.class),
                                                rs.getObject("valid_until", LocalDate.class),
                                                 rs.getString("review_status")),
                                                  controlId);
                                                 }
                                                  // Controls with at least one approved, unexpired evidence record 
                                                  public int supportedControlCount() { 
                                                    Integer n = jdbc.queryForObject(
                                                                                     "select count(distinct c.id) from controls c " +
                                                                                       "join evidence e on e.control_id = c.id " +
                                                                                       "where c.deleted_at is null and e.review_status = 'APPROVED' " +
                                                                                       "and e.valid_until >= current_date",
                                                                                          Integer.class);
                                                             return n == null ? 0 : n;
                                                             }

                                                             
    // status is the display status: SUBMITTED, APPROVED, EXPIRING, EXPIRED or REJECTED.
    // Policy and file fields stay empty until those tables exist.
    public record EvidenceSummary(long id, String title, String evidenceType,
                                  long controlId, String controlCode,
                                  Long policyId, String policyTitle, String submittedBy, String fileName,
                                  Long fileSize, LocalDate collectedOn, LocalDate validUntil, String status) {}

    // mine: the signed-in user submitted it, so they cannot review it.
    public record EvidenceDetail(long id, String title, String evidenceType,
                                 long controlId, String controlCode,
                                 String controlName, Long policyId, String policyTitle, String notes,
                                 String submittedBy, boolean mine, OffsetDateTime submittedAt,
                                 String fileName, Long fileSize, OffsetDateTime fileUploadedAt,
                                 LocalDate collectedOn, LocalDate validUntil, String reviewStatus, String status,
                                 String reviewer, String reviewComment, OffsetDateTime reviewedAt) {}

    static final int EXPIRING_DAYS = 30;

        // Approved evidence is flagged as expiring or expired so people know when it needs to be renewed.
    public static String displayStatus(String reviewStatus, LocalDate validUntil, LocalDate today) {
        if ("APPROVED".equals(reviewStatus)) {
            if (validUntil.isBefore(today)) {
                return "EXPIRED";
            }
            if (!validUntil.isAfter(today.plusDays(EXPIRING_DAYS))) {
                return "EXPIRING";
            }
        }
        return reviewStatus;
    }

    private static final String SELECT =
            "select e.id, e.title, e.evidence_type, e.control_id, c.code as " +
            "control_code, c.name as control_name, " +
            "e.submitted_by, s.full_name as submitter, e.collected_on, e.valid_until, e.review_status, " +
            "e.review_comment, e.created_at, r.full_name as reviewer " +
            "from evidence e join controls c on c.id = e.control_id " +
            "join users s on s.id = e.submitted_by " +
            "left join users r on r.id = e.reviewed_by ";

    // All evidence, newest first. limit and offset are checked by the controller.
    public List<EvidenceSummary> list(int limit, int offset) {
        LocalDate today = LocalDate.now();
        return jdbc.query(SELECT + "order by e.created_at desc, e.id desc limit ? offset ?",
                (rs, n) -> {
                    LocalDate validUntil = rs.getObject("valid_until", LocalDate.class);
                    return new EvidenceSummary(rs.getLong("id"), rs.getString("title"),
                            rs.getString("evidence_type"), rs.getLong("control_id"), rs.getString("control_code"),
                            null, null, rs.getString("submitter"), null, null,
                            rs.getObject("collected_on", LocalDate.class), validUntil,
                            displayStatus(rs.getString("review_status"), validUntil, today));
                }, limit, offset);
    }

    public EvidenceDetail detail(long evidenceId, long userId) {
        LocalDate today = LocalDate.now();
        List<EvidenceDetail> rows = jdbc.query(SELECT + "where e.id = ?",
                (rs, n) -> {
                    LocalDate validUntil = rs.getObject("valid_until", LocalDate.class);
                    String reviewStatus = rs.getString("review_status");
                    return new EvidenceDetail(rs.getLong("id"), rs.getString("title"),
                            rs.getString("evidence_type"), rs.getLong("control_id"), rs.getString("control_code"),
                            rs.getString("control_name"), null, null, null, rs.getString("submitter"),
                            rs.getLong("submitted_by") == userId,
                            rs.getObject("created_at", OffsetDateTime.class),
                            null, null, null,
                            rs.getObject("collected_on", LocalDate.class), validUntil, reviewStatus,
                            displayStatus(reviewStatus, validUntil, today),
                            rs.getString("reviewer"), rs.getString("review_comment"), null);
                },
                evidenceId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(NOT_FOUND, "Evidence not found");
        }
        return rows.get(0);
    }

                                                            }
