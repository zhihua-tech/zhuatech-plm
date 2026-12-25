/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.model;
import jakarta.persistence.*; import java.time.LocalDate;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
@Entity @Table(name="plm_change_request") public class ChangeRequest extends BaseEntity {
    @Column(nullable=false,unique=true,length=32) private String changeNo;
    @Column(nullable=false,length=140) private String title;
    @Column(nullable=false,length=32) private String productCode;
    @Column(nullable=false,length=20) private String changeType;
    @Column(nullable=false,length=300) private String reason;
    @Column(nullable=false,length=40) private String owner;
    @Column(nullable=false) private LocalDate dueDate;
    @Column(nullable=false,length=16) private String riskLevel;
    @Column(nullable=false,length=24) private String status;
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    protected ChangeRequest(){}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public ChangeRequest(String no,String title,String productCode,String type,String reason,String owner,LocalDate dueDate,String risk,String status){this.changeNo=no;this.title=title;this.productCode=productCode;this.changeType=type;this.reason=reason;this.owner=owner;this.dueDate=dueDate;this.riskLevel=risk;this.status=status;}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public void identify(String login) {
        if (createdBy!=null || getId()!=null) throw new IllegalStateException("申请号已创建");
        createdBy=login;
    }

    @Version private long revision;
    @Column(length=40) private String createdBy;
    @Column(length=40) private String submittedBy;
    @Column(length=40) private String approvedBy;
    @Column(length=40) private String implementedBy;
    @Column(length=80) private String versionAtReview;

    public long getRevision() { return revision; }
    public String getCreatedBy() { return createdBy; }
    public String getSubmittedBy() { return submittedBy; }
    public String getApprovedBy() { return approvedBy; }
    public String getImplementedBy() { return implementedBy; }
    public String getVersionAtReview() { return versionAtReview; }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public void correct(String headline, String kind, String why, String person, String risk, LocalDate day) {
        if(!"草稿".equals(status)) throw new IllegalStateException("仅草稿可编辑");
        title=headline;
        changeType=kind;
        reason=why;
        owner=person;
        riskLevel=risk;
        dueDate=day;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public void recordStep(String next,String login,String productVersion,String event) {
        if ("已关闭".equals(status))throw new IllegalStateException("变更已关闭");
        switch (event) {
            case "SUBMIT" -> {
                submittedBy=login;
                versionAtReview=productVersion;
            }
            case "APPROVE" -> approvedBy=login;
            case "IMPLEMENT" -> implementedBy=login;
            case "RETURN","REWORK","WITHDRAW" -> {
                submittedBy=null;
                approvedBy=null;
                implementedBy=null;
                versionAtReview=null;
            }
            case "REJECT" -> implementedBy=null;
            case "VERIFY" -> { }
            default -> throw new IllegalArgumentException("不支持的变更处理");
        }
        status=next;
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public String getChangeNo(){return changeNo;} /**
                                                   * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                   */
public String getTitle(){return title;} /**
                                                                                           * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                           */
public String getProductCode(){return productCode;} /**
                                                                                                                                               * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                               */
public String getChangeType(){return changeType;} /**
                                                                                                                                                                                                 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                                                                                 */
public String getReason(){return reason;} /**
                                                                                                                                                                                                                                           * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                                                                                                                           */
public String getOwner(){return owner;} /**
                                                                                                                                                                                                                                                                                   * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                                                                                                                                                                   */
public LocalDate getDueDate(){return dueDate;} /**
                                                                                                                                                                                                                                                                                                                                  * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                                                                                                                                                                                                                  */
public String getRiskLevel(){return riskLevel;} /**
                                                                                                                                                                                                                                                                                                                                                                                  * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                                                                                                                                                                                                                                                                  */
public String getStatus(){return status;}
}
