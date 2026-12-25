/* Copyright 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd. · https://www.zhuatech.cn/ */
package cn.zhuatech.plm.repository;

import cn.zhuatech.plm.model.EngineeringRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
public interface EngineeringRecordRepository extends JpaRepository<EngineeringRecord,Long> {
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    List<EngineeringRecord> findTop100ByChangeIdOrderByRevisionDesc(Long changeId);
}
