package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author wangjingyuan
 * @Date 2019-09-25 15:09
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum ESignResourceEnum {

    LOAN_NO(ESignSourceEnum.STAGE, "loanReceiptNo", false, "借据号"),
    USER_NAME(ESignSourceEnum.USER_APPLY, "name", false, "借款人姓名"),
    USER_ID_NO(ESignSourceEnum.USER_APPLY, "identificationNo", false, "身份证号"),
    USER_MOBILE(ESignSourceEnum.USER_APPLY, "mobile", false, "借款人手机号"),
    CONTRACT_NO_NEW(ESignSourceEnum.STAGE, "stageOrderNo", false, "对应借款合同的编号"),
    PRINCIPLE(ESignSourceEnum.STAGE, "amount", true, "借款金额"),
    STAGE(ESignSourceEnum.STAGE, "totalStage", false, "借款期数"),
    SHUHEFUWUFEIALL(ESignSourceEnum.WARRANTY, "", false, "担保费总额"),
    REPAY_CARD_NAME(ESignSourceEnum.REPAY_CARD, "bankName", false, "还款绑定卡开户行"),
    REPAY_CARD_NO(ESignSourceEnum.REPAY_CARD, "cardNo", false, "还款绑定卡卡号"),
    LEND_CARD_NAME(ESignSourceEnum.LEND_CARD, "bankName", false, "放款绑定卡开户行"),
    LEND_CARD_NO(ESignSourceEnum.LEND_CARD, "cardNo", false, "放款绑定卡卡号"),
    CARD_NO(ESignSourceEnum.STAGE, "lendCardNo", false, "借款卡卡号"),
    IDENT_ADDR(ESignSourceEnum.USER_APPLY, "identAddress", false, "身份证地址"),
    USER_EMAIL(ESignSourceEnum.USER_APPLY, "email", false, "电子邮箱号"),
    LOAN_START_DATE(ESignSourceEnum.STAGE_PLAN, "", false, "放款开始日期"),
    LOAN_END_DATE(ESignSourceEnum.STAGE_PLAN, "", false, "贷款到期日期"),
    BANK_PLAN_REPAY_DATE_1(ESignSourceEnum.STAGE_PLAN, "", false, "还款计划第一期还款日"),
    SIGN_DATE(ESignSourceEnum.CUSTOM, "", false, "签约日期"),
    BANK_CREDIT_NO(ESignSourceEnum.CREDIT, "rsv1", false, "授信申请号");

    private ESignSourceEnum type;
    private String path;
    private Boolean isFen;
    private String desc;

}
