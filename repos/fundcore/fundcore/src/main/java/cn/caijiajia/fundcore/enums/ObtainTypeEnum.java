package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 取数类型
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 13:53
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum ObtainTypeEnum {

    TRY_BIND_CARD("TRY_BIND_CARD", "绑卡申请"),
    CONFIRM_BIND_CARD("CONFIRM_BIND_CARD", "绑卡提交"),
    CHANGE_BIND_CARD("CHANGE_BIND_CARD", "换卡提交"),
    USER_REGISTER("USER_REGISTER", "用户注册"),
    USER_REGISTER_QUERY("USER_REGISTER_QUERY", "用户注册查询"),
    CREDIT_ACCESS("CREDIT_ACCESS","授信准入查询"),
    CREDIT("CREDIT", "授信申请"),
    QUOTA("QUOTA", "额度支用"),
    LEND_QUERY("LEND_QUERY", "借款查询"),
    WIPE_OUT("WIPE_OUT", "抹账申请"),
    WIPE_OUT_QUERY("WIPE_OUT_QUERY", "抹账查询"),
    WITHDRAW_QUERY("WITHDRAW_QUERY", "提现查询"),
    OBTAIN_OCR("OBTAIN_OCR", "获取影像文件"),
    UPDATE("UPDATE", "下载数据"),
    PREACCT("PREACCOUNT", "预先开户"),
    OPENACCONT("OPENACCt", "开户"),
    DEFAULT("DEFAULT", "默认获取影像"),
    REPAY("REPAY", "还款申请"),
    CREDIT_QUERY("CREDIT_QUERY", "授信查询"),
    REPAY_TRAIL("REPAY_TRAIL", "还款试算"),
    LOAN_TRIAL("LOAN_TRIAL", "获取核心试算"),
    FILE_DOWNLOAD_GW("FILE_DOWNLOAD_GW", "网关下载文件"),
    CUSTOMER_INFO_MAINTAIN("客户信息维护", "customerInfoMaintain"),
    LIMIT_QUERY("LIMIT_QUERY", "额度查询"),
    REPAY_PLAN("REPAY_PLAN", "还款计划查询"),
    REPAY_QUERY("REPAY", "还款查询"),
    COLLECTION_FILE_UPLOAD("COPPECTION_FILE_UPLOAD", "集合文件上传"),
    FILE_NOTICE("FILE_NOTICE", "文件通知"),
    UNITE_RISK_CONTROL("UNITE_RISK_CONTROL", "联合风控"),
    RECHARGE_ESIGN("RECHARGE_ESIGN", "协议回灌"),
    FUND_LEND_ORDER_CREATE("FUND_LEND_ORDER_CREATE", "资方放款订单创建"),
    CREDIT_LIMIT_QUERY("CREDIT_LIMIT_QUERY", "授信额度查询"),
    CREDIT_LIMIT_CAL("CREDIT_LIMIT_CAL", "授信额度值计算"),
    COMPENSATORY_NOTIFY("COMPENSATORY_NOTIFY","贷后数据通知"),
    PRE_LEND_CHECK("PRE_LEND_CHECK", "借款前检查"),
    VOUCHER_APPLICATION_CHECK("VOUCHER_APPLICATION_CHECK", "凭证申请"),
    CREDIT_LIMIT_ADJUST("CREDIT_LIMIT_ADJUST", "额度变更");
    /**
     * 码值
     */
    private String code;

    /**
     * 描述
     */
    private String name;

}
