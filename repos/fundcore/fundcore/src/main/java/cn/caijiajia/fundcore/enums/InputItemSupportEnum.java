package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huanghe on 2019/5/17.
 */
@Getter
@AllArgsConstructor
public enum InputItemSupportEnum {

    SIGNED_CARD("yntrustSignedCardInfo"),
    DAY_TOTAL_AMOUNT("LendSuccessAmount"),
    CREDIT_AVAIL_AMOUNT("creditAvailAmount"),
    CREDIT_START_TIME("creditStartTime"),
    LOAN_INTEREST_RATE("loanInterestRate"),
    LOAN_CHECK_ENABLE("loanCheckEnable"),
    CREDIT_START("creditStatus"),
    SIGNED_CARD_INFO("signedCardInfo"),
    CREDIT_ACCOUNT_STATUS("creditAccountStatus"),
    REAL_ACCOUNT_STATUS("realAccountStatus"),
    REPAY_METHOD("repayMethod"),
    CAN_CREDIT_AGAIN("canCreditAgain"),
    SUPPORTLEND("supportLend"),
    CREDIT_AMOUNT("creditAmount"),
    CREDIT_ROUTING("creditRouting"),
    /** 资信路由策略枚举*/
    CREDIT_SPARKLING_RESULT("creditSparklingResult"),

    /**
     * 获取用户所有待还订单
     */
    ALL_STAGE_ORDER("allStageOrder"),

    /**
     * 判断授信是否走过断直连
     */
    CUT_LINT_CREDIT("cutLineCredit"),

    /**
     * 联合风控准入通过标识
     */
    CREDIT_PORTRAIT_PASS("creditPortraitPass"),

    /**
     * 授信所有信息
     */
    ALL_CREDIT_INFO("allCreditInfo"),

    /**
     * 授信有效期
     */
    CREDIT_END_DATE("creditEndDate")
    ;

    private String inputName;

    public static InputItemSupportEnum findInputItem(String inputName) {
        for (InputItemSupportEnum inputItemSupportEnum : InputItemSupportEnum.values()) {
            if (inputItemSupportEnum.getInputName().equals(inputName)) {
                return inputItemSupportEnum;
            }
        }
        return DAY_TOTAL_AMOUNT;
    }
}
