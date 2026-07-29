package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单表扩展字段extend的bo对象
 *
 * @author 黄士民
 * @date 2025/5/15 10:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderExtendBo {

    /**
     * 担保担保公司编码
     */
    private String guaranteeCompanyCode;

    /**
     * 担保公司统一社会信用代码
     */
    private String guaranteeCreditCode;

    /**
     * 主担保主担保公司
     */
    private String masterGuaranteeCompany;

    /**
     * 主担保主担保比例
     */
    private BigDecimal masterGuaranteeRatio;

    /**
     * 联合担保主担保公司
     */
    private String unionGuaranteeCompany;

    /**
     * 联合担保主担保比例
     */
    private BigDecimal unionGuaranteeRatio;

    /**
     * 放款来源
     */
    private String lendSource;

    /**
     * 合作主体
     */
    private String collaborativeEntity;

    /**
     * 是否反担保
     */
    private Boolean reverseGuarantee;

    /**
     * 反担保主体
     */
    private String reverseGuaranteeEntity;

    /**
     * 是否反担保（联合担保主担保）
     */
    private Boolean unionMasterReverseGuarantee;

    /**
     * 联合反担保主体
     */
    private String unionMasterReverseGuaranteeEntity;

    /**
     * 是否反担保（联合担保联合担保）
     */
    private Boolean unionUnionReverseGuarantee;

    /**
     * 联合担保联合反担保主体
     */
    private String unionUnionReverseGuaranteeEntity;

    /**
     * 借款用途
     */
    private String comUseType;

    /**
     * 审核时间
     */
    private Date auditTime;



    // ====联合贷属性===

    /**
     * 是否联合贷
     */
    private Boolean jointLoan;

    /**
     * 联合贷牵头行bank
     */
    private String leadBank;

    /**
     * 联合贷牵头行出资比例
     */
    private BigDecimal leadBankContributionRatio;

    /**
     * 联合贷牵头行资金成本
     */
    private BigDecimal leadBankInterestRate;

    /**
     * 联合贷牵头行出资金额
     */
    private Integer leadBankAmount;

    /**
     * 联合贷牵头行资金包
     */
    private String leadAssetId;

    /**
     * 联合贷联合行bank
     */
    private String jointBank;

    /**
     * 联合贷联合行出资比例
     */
    private BigDecimal jointBankContributionRatio;

    /**
     * 联合贷联合行资金成本
     */
    private BigDecimal jointBankInterestRate;

    /**
     * 联合贷联合行出资金额
     */
    private Integer jointBankAmount;

    /**
     * 联合贷联合行资金包
     */
    private String jointAssetId;

    /**
     * 是否使用权益
     */
    private boolean hasUsedEquity;

    /**
     * 轻资产，是否AMC模式订单
     */
    private boolean hasUsedAmc;

    /**
     * 用户是否使用AMC
     */
    private boolean whetherAMC;

    /**
     * AMC公司编码
     */
    private String amcCompanyCode;

    /**
     * AMC分润比例（1）单位(%)
     */
    private BigDecimal profitSharingRatio1;

    /**
     * AMC分润比例（2）单位(%)
     */
    private BigDecimal profitSharingRatio2;

    /**
     * 权益id
     */
    private String benefitId;

    /**
     * 资方联合贷标记 true:资方联合放款 false:非资方联合放款
     */
    private Boolean fundUnionFlag;

    /**
     * 联合贷资方出资比例
     */
    private BigDecimal fundRatio;

    /**
     * 联合贷参与资金方名称
     */
    private String fundName;

    /**
     * 联合贷参与资方code
     */
    private String fundCode;
}
