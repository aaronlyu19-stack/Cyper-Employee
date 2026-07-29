package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 担保合作银行因袭
 *
 * @author zfl
 * @date 2025/5/14 11:30
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeBankInfoDO extends BaseDO {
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
    private GuaranteeModelEnum guaranteeModel;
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
    private Indicator reverseGuarantee;
    /**
     * 反担保主体
     */
    private String reverseGuaranteeCompany;
    /**
     * 助贷主体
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
    private Indicator againReverseGuarantee;
    /**
     * 再反担保公司
     */
    private String againReverseGuaranteeCompany;
    /**
     * 担保类型编码
     */
    private String guaranteeCode;
}
