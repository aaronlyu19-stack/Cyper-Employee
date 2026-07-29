package cn.caijiajia.hbloandeal.configuration.bizConfig;

import cn.caijiajia.business.starter.annotations.BizMetadata;
import cn.caijiajia.business.starter.annotations.Unique;
import lombok.Getter;
import lombok.Setter;

/**
 * Title: 业务类型映射页面标题
 * Description: 业务类型映射页面标题
 * Copyright: 数禾科技 Copyright(c) 2022-02-25
 * Encoding: UNIX UTF-8
 *
 * @author configservice
 */
@BizMetadata("BizTypeMappingTitleConfig")
@Getter
@Setter
public class MBizTypeMappingTitleConfig {
    /**
     * 借现金
     */
    private String cash;
    /**
     * 借信用卡
     */
    private String balance_transfer;
    /**
     * 小微贷
     */
    private String business_loan;
    /**
     * 大额贷
     */
    private String huge_loan;
    /**
     * 备用金
     */
    private String hb_imprest;
    /**
     * 唯一编码
     */
    @Unique
    private String id;
    /**
     * 默认类型
     */
    private String defaultKey;
}
