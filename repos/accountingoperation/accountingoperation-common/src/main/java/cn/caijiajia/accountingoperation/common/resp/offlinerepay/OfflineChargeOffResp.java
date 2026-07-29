package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import lombok.Data;

/**
 * Created by wuyichao on 2017/6/8.
 */
@Data
public class OfflineChargeOffResp {

    /*
     * 转账日期
     * */
    private String transDate;

    /*
     * 转账时间
     * */
    private String transTime;

    /*
     * 转账金额
     * */
    private Integer transAmount;

    /*
     * 摘要
     * */
    private String abstr;

    /*
     * 银行流水号
     * */
    private String bankSerial;
    /*
     * 付方名称
     * */
    private String paymentName;

    /*
     * 付方账号
     * */
    private String paymentAccount;

    /*
     * 还款渠道
     * */
    private String channel;

    /*
     * 溢缴款金额
     * */
    private Integer overFlowAmount;

    /*
     * 对公账户(channel转过来的)
     * */
    private String collectionAmount;

    /*
     * 是否部分还款String
     * */
    private String repaymentStyle;
    /*
     * 缴款类型
     * */
    private String paymentType;

    private String remark;
}
