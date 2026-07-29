package cn.caijiajia.loancore.component.bo.lend;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanConfig;
import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 借款配置
 * 包括账务车间和产品配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/22
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendConfig {


    // == 还款日周期间隔配置 ==
    /**
     * 还款方式参数
     */
    private String repayMethodParameterNo;
    /**
     * 还款方式
     */
    private RepayMethod repayMethod;
    /**
     * 周期类型
     */
    private CycleType cycleType;
    /**
     * 间隔值
     */
    private Integer cycleIntervalValue;

    // == 还款日账单制配置 ==
    /**
     * 账单日参数
     */
    private String stmtRepayDateParameterNo;
    /**
     * 是否账单制
     */
    private Indicator stmt = Indicator.N;
    /**
     * 是否账单日规则
     */
    private Indicator supportStmtRepayDate = Indicator.N;
    /**
     * 账单日.
     */
    private Integer stmtDay;
    /**
     * 固定还款日.
     */
    private Integer pmtDay;

    // == 还款日月末调整 ==
    /**
     * 还款日月末参数
     */
    private String mappingRepayDateParameterNo;
    /**
     * 是否月末调整还款日
     */
    private Indicator supportMappingRepayDay = Indicator.N;
    /**
     * 还款日
     */
    private Integer repayDay;
    /**
     * 放款日
     */
    private List<Integer> loanDays;

    // == 还款日计息方式 ==
    /**
     * 默认还款日配置
     */
    private CalcInterestType defaultCalcInterestType;

    // == 本息回灌 ==
    /**
     * 是否本息回灌
     */
    private Indicator principalAndInterestRecharge = Indicator.N;

    // == 担保费 ==
    /**
     * 保费参数
     */
    private String guaranteeParameterNo;
    /**
     * 是否担保回灌
     */
    private Indicator guaranteeRecharge = Indicator.N;
    /**
     * 是否担保
     */
    private Indicator guarantee = Indicator.N;
    /**
     * 担保方式
     */
    private GuaranteeType guaranteeType;
    /**
     * 保费切线利率
     */
    private BigDecimal guaranteeFeeTangent;
    /**
     * 担保费收取方式
     */
    private GuaranteeFeeCalcMethod guaranteeFeeCalcMethod;

    // == 双担保费 ==
    /**
     * 双保费参数
     */
    private String doubleGuaranteeParameterNo;
    /**
     * 是否双担保
     */
    private Indicator doubleGuarantee = Indicator.N;
    /**
     * 双保费:保费1切线
     */
    private BigDecimal doubleGuaranteeFeeTangent;
    /**
     * 双保费:担保费收取方式
     */
    private GuaranteeFeeCalcMethod doubleGuaranteeFeeCalcMethod;

    // == 产品配置 ==
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 宽限期
     */
    private Integer penGraceDays;

    // == 罚息 ==
    /**
     * 罚息参数
     */
    private String penParameterNo;
    /**
     * 罚息费率
     */
    private BigDecimal penRate;
    /**
     * 罚息计息基础
     */
    private PenCalcAmtType penCalcAmtType;
    /**
     * 罚息利率种类
     */
    private RateCycleType penRateCycleType;
    /**
     * 罚息参数
     */
    private PenParameter penParameter;

    // == 利率参数 ==
    /**
     * 利率参数
     */
    private String rateParameterNo;

    // == 灵活还款参数 ==
    /**
     * 灵活还款参数
     */
    private String freeRepayParameterNo;

    // == 调整还款日 ==
    /**
     * 调整还款日参数
     */
    private String adjustRepayDateParameterNo;
    /**
     * 是否支持调账还款日
     */
    private Indicator supportAdjustRepayDate = Indicator.N;
    /**
     * 联合贷参数
     */
    private JointLoanConfig jointLoanConfig;

}
