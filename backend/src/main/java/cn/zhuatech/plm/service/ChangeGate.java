/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.service;

import cn.zhuatech.plm.common.BusinessException;
import cn.zhuatech.plm.common.ReviewConflict;
import cn.zhuatech.plm.dto.PlmDto.*;
import cn.zhuatech.plm.model.*;
import cn.zhuatech.plm.repository.*;
import java.util.*;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Service
@Transactional(readOnly=true)
public class ChangeGate {
    private final ProductRepository products;
    private final CurrentUserService current;
    private final ChangeRequestRepository changes;
    private final EngineeringRecordRepository records;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ChangeGate(ProductRepository products,CurrentUserService current,
                      ChangeRequestRepository changes,EngineeringRecordRepository records){
        this.products=products;
        this.current=current;
        this.changes=changes;
        this.records=records;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record ReviewAction(
        @jakarta.validation.constraints.NotBlank String action,
        @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.PositiveOrZero Long expectedRevision,
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=300) String opinion,
        @jakarta.validation.constraints.Size(max=140) String reference) {}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private UserAccount actor(){
        UserAccount u=current.get();
        if(!u.isEnabled())throw new AccessDeniedException("账号已停用");
        return u;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String nonblank(String value,int limit,String name) {
        if(value==null||value.isBlank()||value.length()>limit ||
            value.codePoints().anyMatch(Character::isISOControl))throw new BusinessException(name+"为空、过长或包含控制字符");
        return value.strip();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private Product product(String productCode) {
        Product p=products.findByProductCode(productCode.strip()).orElseThrow(()->new BusinessException("产品编号不存在"));
        if(!p.getProductCode().equalsIgnoreCase(productCode.strip()))throw new BusinessException("请核对产品编码");
        return p;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional
    public ChangeView create(CreateChangeRequest request){
        var person=actor();
        if (person.getRole()==UserAccount.Role.REVIEWER)throw new AccessDeniedException("评审人不能发起变更");
        String no="ECR-"+UUID.randomUUID().toString().replace("-","").substring(0,23).toUpperCase(Locale.ROOT);
        var product=product(nonblank(request.productCode(),32,"产品编号"));
        String risk = nonblank(request.riskLevel(),16,"风险等级");
        var item=new ChangeRequest(no,nonblank(request.title(),140,"变更标题"),product.getProductCode(),
            nonblank(request.changeType(),20,"类型"),nonblank(request.reason(),300,"变更原因"),
            nonblank(request.owner(),40,"责任人"),request.dueDate(),risk,"草稿");
        item.identify(person.getUsername());
        changes.saveAndFlush(item);
        records.save(new EngineeringRecord(item,"新建","",person,"登记申请",null,product.getVersion()));
        return ChangeView.from(item);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public List<EngineeringRecord> events(Long id){
        actor();
        if(!changes.existsById(id))throw new BusinessException("变更不存在");
        return records.findTop100ByChangeIdOrderByRevisionDesc(id);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private boolean designer(UserAccount actor,ChangeRequest change){
        return actor.getRole()==UserAccount.Role.ADMIN ||
            (actor.getRole()==UserAccount.Role.PRODUCT_ENGINEER &&
                (change.getCreatedBy()!=null?change.getCreatedBy().equals(actor.getUsername())
                 :change.getOwner().equals(actor.getDisplayName())));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private boolean independent(UserAccount person,ChangeRequest request){
        return (person.getRole()==UserAccount.Role.REVIEWER || person.getRole()==UserAccount.Role.ADMIN)
            && !person.getUsername().equals(request.getCreatedBy())
            && !person.getUsername().equals(request.getSubmittedBy())
            && !person.getUsername().equals(request.getImplementedBy())
            && !person.getDisplayName().equals(request.getOwner());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public List<String> allowed(ChangeRequest change,UserAccount user){
        boolean own=designer(user,change);
        boolean second=independent(user,change);
        return switch (change.getStatus()) {
            case "草稿" -> own ? List.of("SUBMIT","EDIT") : List.of();
            case "评审中" -> {
                var options=new ArrayList<String>();
                if (second && change.getSubmittedBy()!=null) options.add("APPROVE");
                if (second) options.add("RETURN");
                if (own) options.add("WITHDRAW");
                yield options;
            }
            case "待实施" -> own ? (change.getApprovedBy()!=null && !user.getUsername().equals(change.getApprovedBy())
                ? List.of("IMPLEMENT","REWORK") : List.of("REWORK")) : List.of();
            case "验证中" -> second ? (change.getImplementedBy()!=null ? List.of("VERIFY","REJECT") : List.of("REJECT")) : List.of();
            default -> List.of();
        };
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Form(ChangeView row, List<String> actions, String version,
            String currentVersion, List<EngineeringRecord> events) {}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Form form(Long id){
        var who=actor();
        var row=changes.findById(id).orElseThrow(()->new BusinessException("变更不存在"));
        String latest=products.findByProductCode(row.getProductCode()).map(Product::getVersion).orElse(null);
        return new Form(ChangeView.from(row),allowed(row,who),row.getVersionAtReview(),latest,events(id));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional
    public ChangeView editDraft(Long id, long expectedRevision, CreateChangeRequest request){
        var who=actor();
        var row=changes.findById(id).orElseThrow(()->new BusinessException("变更不存在"));
        if(row.getRevision()!=expectedRevision)throw new ReviewConflict();
        if(!allowed(row,who).contains("EDIT"))throw new AccessDeniedException("仅本人草稿可修改");
        if(!row.getProductCode().equals(request.productCode()))throw new BusinessException("不可变更关联产品，请另建新单");
        var fields=new ArrayList<String>();
        String title=nonblank(request.title(),140,"变更标题"),why=nonblank(request.reason(),300,"原因");
        String type=nonblank(request.changeType(),20,"变更类型"),owner=nonblank(request.owner(),40,"责任人");
        String risk=nonblank(request.riskLevel(),16,"风险等级");
        if(!title.equals(row.getTitle()))fields.add("标题");
        if(!type.equals(row.getChangeType()))fields.add("类型");
        if(!why.equals(row.getReason()))fields.add("变更原因");
        if(!owner.equals(row.getOwner()))fields.add("负责人");
        if(!risk.equals(row.getRiskLevel()))fields.add("风险");
        if(!request.dueDate().equals(row.getDueDate()))fields.add("到期日");
        if(fields.isEmpty())throw new BusinessException("变更内容未修改");
        row.correct(title,type,why,owner,risk,request.dueDate());
        changes.flush();
        records.save(new EngineeringRecord(row,"修改草稿","草稿",who,"调整："+String.join("、",fields),null,null));
        return ChangeView.from(row);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional
    public ChangeView transition(Long id,ReviewAction command){
        if(command==null)throw new BusinessException("请提供操作、版本和处理意见");
        var who=actor();
        var row=changes.findById(id).orElseThrow(()->new BusinessException("工程变更不存在"));
        if(!Objects.equals(command.expectedRevision(),row.getRevision()))throw new ReviewConflict();
        String verb=command.action();
        if(!Set.of("SUBMIT","WITHDRAW","APPROVE","RETURN","IMPLEMENT","REWORK","VERIFY","REJECT").contains(verb))
            throw new BusinessException("不支持的变更动作");
        if(!allowed(row,who).contains(verb))throw new AccessDeniedException("当前人员或单据状态不满足操作要求");
        String reason=nonblank(command.opinion(),300,"处理意见");
        String proof=command.reference()==null?"":command.reference().strip();
        if ("IMPLEMENT".equals(verb) || "VERIFY".equals(verb) || ("APPROVE".equals(verb)&&"高".equals(row.getRiskLevel())))
            proof=nonblank(proof,140,"实施或验证依据编号");
        String prior=row.getStatus();
        String version=row.getVersionAtReview();
        if (Set.of("SUBMIT","APPROVE","IMPLEMENT","VERIFY").contains(verb)) {
            String latest=product(row.getProductCode()).getVersion();
            if("SUBMIT".equals(verb)){
                if(row.getDueDate().isBefore(LocalDate.now()))throw new BusinessException("完成日期已过，请先修订草稿");
                version=latest;
            }else if(!Objects.equals(version,latest))throw new BusinessException("产品版本已经改变，请退回草稿后重新评审");
        }
        String next=switch (verb) {
            case "SUBMIT" -> "评审中";
            case "APPROVE" -> "待实施";
            case "IMPLEMENT" -> "验证中";
            case "VERIFY" -> "已关闭";
            case "WITHDRAW","RETURN","REWORK" -> "草稿";
            case "REJECT" -> "待实施";
            default -> throw new BusinessException("动作不可用");
        };
        row.recordStep(next,who.getUsername(),version,verb);
        changes.flush();
        records.saveAndFlush(new EngineeringRecord(row,verb,prior,who,reason,proof,version));
        return ChangeView.from(row);
    }
}
