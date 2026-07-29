package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 合作资方信息
 * Description: 合作资方信息
 * Copyright: 数禾科技 Copyright(c) 2025-05-14
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "guarantee_bank_info")
public class GuaranteeBankInfoPo extends BasePo{

    /**
     * 资金方
     */
    private String bank;
    /**
     * 资金名称
     */
    private String bankName;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 统一社会信用代码
     */
    private String guaranteeCreditCode;
    /**
     * 担保比例
     */
    private BigDecimal guaranteeRate;
    /**
     * 担保金百分比
     */
    private BigDecimal guaranteeAmountRate;
    /**
     * 是否上报
     */
    private String isBankReport;
    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    private String guaranteeModel;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 担保主体
     */
    private String guaranteeCompany;
    /**
     * 是否反担保
     */
    private String reverseGuarantee;
    /**
     * 反担保主体
     */
    private String reverseGuaranteeCompany;
    /**
     * 再担保主体
     */
    private String collaborativeEntity;
    /**
     * 是否再担保
     */
    private Indicator againGuarantee;
    /**
     * 再担保主体
     */
    private String againGuaranteeCompany;
    /**
     * 是否再反担保
     */
    private String againReverseGuarantee;
    /**
     * 再反担保公司
     */
    private String againReverseGuaranteeCompany;
    /**
     * 担保类型编码
     */
    private String guaranteeCode;
}
