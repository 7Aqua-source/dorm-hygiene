package edu.nxu.dorm.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 申诉。对应表 15 appeal。
 * 关联：@ManyToOne 检查记录（记录 1：N 申诉，业务上限制一条记录一次有效申诉）。
 * handle_result：1 通过，2 部分通过，3 驳回；复核通过后把 cancel_score 从记录的扣分合计里减掉并重算等级。
 */
@Entity
@Table(name = "appeal")
public class Appeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appeal_id")
    private Long appealId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "record_id", nullable = false)
    private InspectionRecord record;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "evidence_url", length = 300)
    private String evidenceUrl;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "apply_time", nullable = false)
    private LocalDateTime applyTime;

    @Column(name = "handler_id")
    private Long handlerId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "handle_time")
    private LocalDateTime handleTime;

    @Column(name = "handle_result")
    private Byte handleResult;

    @Column(name = "cancel_score", precision = 4, scale = 1)
    private BigDecimal cancelScore;

    @Column(name = "reply", length = 300)
    private String reply;

    @Column(name = "status", nullable = false)
    private Byte status;

    public Long getAppealId() {
        return appealId;
    }

    public void setAppealId(Long appealId) {
        this.appealId = appealId;
    }

    public InspectionRecord getRecord() {
        return record;
    }

    public void setRecord(InspectionRecord record) {
        this.record = record;
    }

    public Long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Long applicantId) {
        this.applicantId = applicantId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getEvidenceUrl() {
        return evidenceUrl;
    }

    public void setEvidenceUrl(String evidenceUrl) {
        this.evidenceUrl = evidenceUrl;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public Long getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Long handlerId) {
        this.handlerId = handlerId;
    }

    public LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }

    public Byte getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(Byte handleResult) {
        this.handleResult = handleResult;
    }

    public BigDecimal getCancelScore() {
        return cancelScore;
    }

    public void setCancelScore(BigDecimal cancelScore) {
        this.cancelScore = cancelScore;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }
}
