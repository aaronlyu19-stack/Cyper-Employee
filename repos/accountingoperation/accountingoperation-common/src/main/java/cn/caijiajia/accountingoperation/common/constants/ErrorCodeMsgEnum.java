package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/8/21
 * time 下午3:52
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum ErrorCodeMsgEnum {
    REMITTANCE_SINGLE_QUERY_ORDER_VALIDATION(60001, "单笔查询入参不允许都为空，请核对"),
    REMITTANCE_SINGLE_QUERY_ORDER_BYORDER(60002, "根据订单号查不到对应订单信息，请核对"),
    REMITTANCE_SINGLE_QUERY_ORDER_CUSTOMER_BYUID(60003, "获取不到用户信息，请核对"),
    REMITTANCE_SINGLE_QUERY_ORDER_FILE_UPLOAD(60004, "文件上传失败，请核对"),
    REMITTANCE_EXCEL_ANALYSIS_CONTRACT_NO_REPEAT(60005, "合同号重复出现，请核对"),
    REMITTANCE_EXCEL_ANALYSIS_DOCKING_ORDER_NO_REPEAT(60006, "资方订单号重复出现，请核对"),
    REMITTANCE_EXCEL_ANALYSIS_STAGE_ORDER_NO_REPEAT(60007, "核心订单号重复出现，请核对"),
    REMITTANCE_EXCEL_ANALYSIS_ID_NO_REPEAT(60008, "身份证号重复出现，请核对"),
    REMITTANCE_DIFFERENT_CONTRACT_NO_WITH_ORDER_NO(60009, "通过订单号查询的信息与输入的合同号不一致，请核对"),
    REMITTANCE_DIFFERENT_DOCKING_ORDER_NO_WITH_ORDER_NO(60010, "通过订单号查询的信息与输入的资方订单号不一致，请核对"),
    REMITTANCE_DIFFERENT_ID_CARD_ORDER_NO(60011, "身份证信息校验失败，请核对"),
    REMITTANCE_DIFFERENT_PRINCIAL(60012, "Excel中金额与核心订单本金不一致，请核对"),
    REMITTANCE_SINGLE_QUERY_LOAN_DOCKING_ORDER_INPUT(60013, "同时出现多种组合"),
    REMITTANCE_PLAN_STATUS_SOLD_OR_PRE_SOLD(60014, "订单中存在分期待出让/已出让"),
    REMITTANCE_SINGLE_QUERY_DOCKING_ORDER_INPUT(60015, "资方借据号输入时，请选择资金包"),
    REMITTANCE_PLAN_STATUS_PAY_OFF(60015, "订单中存在分期已还款，请核对"),
    REMITTANCE_SINGLE_QUERY_ORDER_FINAL(66666, "终结信息，请无视"),
    REFUND_ACCOUNT_MULIT_ERROR(40001, "不支持对公,非对公账户一起归纳错误分类"),
    REFUND_FLOW_CONTAINS_FREZZE_ERROR(40002, "添加的挂账流水中包含管控流水: %s"),
    REFUND_SUBMIT_FLOW_OTHER_PAY_ERROR(40003, "该笔流水为他人转账挂账退款，附件需提供客户转账凭证、转账银行卡、身份证"),
    REFUND_SUBMIT_FLOW_MULIT_CHANNEL_ERROR(40004, "只支持相同渠道流水退款"),
    SYSTEM_ERROR(40003, "系统忙不过来了，请稍后重试")
    ;


    private int code;
    private String desc;
}
