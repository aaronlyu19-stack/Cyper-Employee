package cn.caijiajia.fundcore.bo.reconciliation;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by zhanghao on 2019/8/1.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class XwyhRepayFileBo {
    // 对账日期 yyyyMMdd
    @ArrayMappingBean
    private String preBizDay;

    // 交易发起时间 yyyyMMdd HH:MM:SS
    @ArrayMappingBean
    private String tradeStartDate;

    // 产品编码
    @ArrayMappingBean
    private String productId;

    // 合作伙伴订单编号
    @ArrayMappingBean
    private String parOrderNo;

    // 新网借据编号
    @ArrayMappingBean
    private String loanNo;

    // 商户编号
    @ArrayMappingBean
    private String merchantId;

    // 放款时间 yyyy-MM-dd HH:mm:ss
    @ArrayMappingBean
    private String loanDate;

    // 合同到期时间 yyyy-MM-dd
    @ArrayMappingBean
    private String loanEndDate;

    // 用户姓名
    @ArrayMappingBean
    private String userName;

    // 用户身份证号
    @ArrayMappingBean
    private String userIdNo;

    // 客群标识
    @ArrayMappingBean
    private String userGroup;

    // 执行利率
    @ArrayMappingBean
    private String exeInterestRate;

    // 分期期数
    @ArrayMappingBean
    private String loanTerm;

    // 还款对应期数（提前结清时为最后一期）
    @ArrayMappingBean
    private String currentTerm;

    // 还款后剩余本金
    @ArrayMappingBean
    private String repayLoanPrinRemian;

    // 还款总额 （本次还款的总额，包括本金，利息，罚息，费用，滞纳金，手续费等）
    @ArrayMappingBean
    private String repaySum;

    // 还款本金
    @ArrayMappingBean
    private String repayPrincipal;

    // 还款利息
    @ArrayMappingBean
    private String repayInterest;

    // 还款费用（本次还款的费用部分）
    @ArrayMappingBean
    private String repayServiceFee;

    // 逾期天数
    @ArrayMappingBean
    private String delinquencyDays;

    // 逾期罚息
    @ArrayMappingBean
    private String repayPenaltyIterest;

    // 逾期滞纳金
    @ArrayMappingBean
    private String repayPenaltyFee;

    // 还款平台费用
    @ArrayMappingBean
    private String repayPartnerFee;

    // 还款平台罚费
    @ArrayMappingBean
    private String repayParPenaltyFee;

    // 还款提前还款手续费
    @ArrayMappingBean
    private String repayEarlypayFee;

    // 还款提前结清手续费
    @ArrayMappingBean
    private String repayEarlyclrFee;

    // 应分总额（分润给平台的金额之和）
    @ArrayMappingBean
    private String totalPar;

    // 应分利息
    @ArrayMappingBean
    private String interestPar;

    // 应分罚息
    @ArrayMappingBean
    private String penaltyIntPar;

    // 应分滞纳金
    @ArrayMappingBean
    private String penaltyFeePar;

    // 应分费用
    @ArrayMappingBean
    private String serviceFeePar;

    // 应分提前还款手续费
    @ArrayMappingBean
    private String earlypayFeePar;

    // 应分提前结清手续费
    @ArrayMappingBean
    private String earlyclrFeePar;

    // 还款类型（到期还款、提前结清、提前还当期、单期代偿、逾期还款、回购等）
    @ArrayMappingBean
    private String repayMode;

    // 子交易类型（代扣、代还、担保）
    @ArrayMappingBean
    private String childTradeType;

    // 还款交易流水号
    @ArrayMappingBean
    private String repaySerialNo;

    // 借据状态（使用中，已结清，已逾期）
    @ArrayMappingBean
    private String loanStatus;

    // 备注
    @ArrayMappingBean
    private String comment;
}
