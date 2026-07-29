package cn.caijiajia.hbloandeal.borrow.bo;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.lend.configs
 * @date:2020/7/10
 **/
@Setter
@Getter
abstract public class PreLoanConfig {
    //借款第一步默认借款金额
    private Integer defaultAmount;
    //借款第一步最高可借金额
    private Integer maxLimit;
    //借款第一步最低借款金额
    private Integer minLimit;
    //借款第一步额度提示（本次最高可借）
    private String limitHint;
    //借款第一步全部借出描述
    private String fullExpenditure;
    //借款第一步全部借出弹框提示话术
    private String fullExpenditureTip;
    //借款金额失去焦点时的提示话术
    private String loseFocusTip = null;
    //是否勾选协议
    private Boolean needSelectContract;
    //借款第一步费率提示
    private String feeRateDsp;
    //借款第一步标题
    private String prePayInfoPageTitle;
    //借款第一步还款计划描述
    private String planDesc;
    //借款第一步全部借出分期还款描述
    private String fullExpenditurePlanDesc;
    //借款第一步优惠券不可用话术
    private String couponDisableMsg;
    //借款第一步提示话术
    private String preLoanMessage;
    //验动码-金额全部勾选话术
    private String preLoanAllLoanMessage;
    //是否配置授信额度不足失败
    private Boolean creditLimitFail;

    // 还款明细全部借出文案消息
    private String preLoanRepayDetailExpenditure;

    /**
     * 预借款公告
     */
    private String lendNotice;

    /**
     * 计息方式
     */
    private String interestMethod;

    /**
     * 借款第四步确认借款配置
     */
    private ConfirmLendConf confirmLendConf;
    /**
     * 分期费率
     */
    private Map<String, FeeRateData> feeRateConfigs;

}
