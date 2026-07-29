package cn.caijiajia.payment.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务类型类型
 **/
@Getter
@AllArgsConstructor
public enum BizTypeEnumV2 {

    PRE_VALIDATION_CARD("预绑卡", "PRE_VALIDATION_CARD"),
    RESUME_VALIDATION_CARD("确认绑卡", "RESUME_VALIDATION_CARD"),
    SILENT_VALIDATION_CARD("静默签约绑卡", "SILENT_VALIDATION_CARD"),
    ONE_CLICK_BIND_SUPPORT_BANK_LIST("一键绑卡获取支持银行列表", "ONE_CLICK_BIND_SUPPORT_BANK_LIST"),
    ONE_CLICK_BIND_SIGN_PARAMS("一键绑卡获取跳转银行参数", "ONE_CLICK_BIND_SIGN_PARAMS"),
    ONE_CLICK_BIND_SIGN_RESULT("一键绑卡获取签约结果", "ONE_CLICK_BIND_SIGN_RESULT"),
    UPLOAD_SIGN_FILE("上传文件批量签约并绑卡", "UPLOAD_SIGN_FILE"),
    DOWNLOAD_SIGN_RESULT("签约导卡结果文件下载", "DOWNLOAD_SIGN_RESULT"),
    CONTRACT_PAY("协议支付提交", "CONTRACT_PAY"),
    CONTRACT_PAY_QUERY("协议支付查询", "CONTRACT_PAY_QUERY"),
    PRE_WITHHOLD("代扣预申请", "PRE_WITHHOLD"),
    WITHHOLD("代扣", "WITHHOLD"),
    WITHHOLD_QUERY("代扣查询", "WITHHOLD_QUERY"),
    CLOSE_WITHHOLD_TRADE("代扣关单", "CLOSE_WITHHOLD_TRADE"),
    CONTRACT_WITHHOLD("协议支付", "CONTRACT_WITHHOLD"),
    CONTRACT_WITHHOLD_QUERY("协议支付查询", "CONTRACT_WITHHOLD_QUERY"),
    MERCH_PAY("代付申请", "MERCH_PAY"),
    MERCH_PAY_QUERY("代付结果查询", "MERCH_PAY_QUERY"),
    // 3.6.直接支付
    CMBC_PAY_DIRECT_PAY("直接支付", "CMBC_PAY_DIRECT_PAY"),
    // 3.11.支付结果列表查询-按业务参考号
    CMBC_PAY_DIRECT_PAY_QUERY("直接支付结果查询", "CMBC_PAY_DIRECT_QUERY"),
    // 3.1.支付
    CMBC_PAY_PAYMENT("支付", "CMBC_PAY_PAYMENT"),
    // 4.2.直接代发代扣
    CMBC_PAY_AGENT_REQUEST("直接代发代扣", "CMBC_PAY_AGENT_REQUEST"),
    // 4.10.代发结果列表查询-按业务参考号
    CMBC_PAY_AGENT_REQUEST_QUERY("直接代发代扣结果查询", "CMBC_PAY_AGENT_REQUEST_QUERY"),
    // 2.3.查询账户交易信息
    CMBC_PAY_GET_TRANS_INFO("查询账户交易信息", "CMBC_PAY_GET_TRANS_INFO"),

    QUERY_CARD_BIN("卡bin查询", "QUERY_CARD_BIN"),

    CBS_SYNC("CBS联行号同步", "CBS_SYNC"),

    ;

    /**
     * 业务名称
     */
    private String bizName;

    /**
     * 体系化取数模版
     */
    private String obtainDataTemp;

}
