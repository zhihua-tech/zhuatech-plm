/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Entity
@Table(name="plm_change_event",uniqueConstraints=@UniqueConstraint(
    name="uk_plm_action_revision",columnNames={"change_id","revision"}))
public class EngineeringRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="change_id",nullable=false) private Long changeId;
    @Column(nullable=false) private long revision;
    @Column(nullable=false,length=20) private String action;
    @Column(nullable=false,length=24) private String previousStatus;
    @Column(nullable=false,length=24) private String newStatus;
    @Column(nullable=false,length=40) private String actor;
    @Column(nullable=false,length=50) private String displayName;
    @Column(nullable=false,length=24) private String roleName;
    @Column(nullable=false,length=300) private String opinion;
    @Column(name="evidence_ref",length=140) private String reference;
    @Column(length=80) private String productVersion;
    @Column(nullable=false) private LocalDateTime actedAt;
    @Column(nullable=false,length=140) private String title;
    @Column(nullable=false,length=300) private String reason;
    @Column(nullable=false,length=40) private String owner;
    @Column(nullable=false,length=16) private String riskLevel;
    @Column(nullable=false) private java.time.LocalDate dueDate;
    @Column(nullable=false,length=20) private String changeType;
    protected EngineeringRecord() {}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public EngineeringRecord(ChangeRequest row,String action,String previousStatus,UserAccount by,
            String opinion,String reference,String version) {
        this.changeId=row.getId();
        this.revision=row.getRevision();
        this.action=action;
        this.previousStatus=previousStatus;
        this.newStatus=row.getStatus();
        this.actor=by.getUsername();
        this.displayName=by.getDisplayName();
        this.roleName=by.getRole().name();
        this.opinion=opinion;
        this.reference=reference;
        productVersion=version;
        actedAt=LocalDateTime.now();
        title=row.getTitle();
        reason=row.getReason();
        owner=row.getOwner();
        riskLevel=row.getRiskLevel();
        dueDate=row.getDueDate();
        changeType=row.getChangeType();
    }
    public Long getId(){return id;}
    public long getRevision(){return revision;}
    public String getAction(){return action;}
    public String getPreviousStatus(){return previousStatus;}
    public String getNewStatus(){return newStatus;}
    public String getActor(){return actor;}
    public String getDisplayName(){return displayName;}
    public String getRoleName(){return roleName;}
    public String getOpinion(){return opinion;}
    public String getReference(){return reference;}
    public String getProductVersion(){return productVersion;}
    public LocalDateTime getActedAt(){return actedAt;}
    public String getOwner(){return owner;}
    public String getTitle(){return title;}
    public String getReason(){return reason;}
    public String getRiskLevel(){return riskLevel;}
    public String getChangeType(){return changeType;}
    public java.time.LocalDate getDueDate(){return dueDate;}
}
