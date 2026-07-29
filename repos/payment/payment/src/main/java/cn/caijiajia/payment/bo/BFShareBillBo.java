package cn.caijiajia.payment.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huchaofeng on 2017/8/2.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BFShareBillBo {

    //商户号|终端号|交易类型|交易子类型|宝付订单号|商户支付订单号|清算日期|订单状态|交易金额|手续费|宝付交易号|支付订单创建时间|商户退款订单号|退款订单创建时间|
    //持卡人姓名-支付|持卡人身份证号-支付|银行卡号-支付|预留手机号-支付|持卡人姓名-退款|银行卡号-退款|分账商户号|分账金额|分账子商户手续费|分账创建时间|分账更新时间
    //120838|23462|15311|00|802975599|20170330204751237|2017-03-31|1|0.04|0.00|201703300110000802975599|2017-03-30 20:47:54|
    // ||||||||400215|0.03|0.00|2017-03-30 20:47:54|2017-03-31 08:04:50
    /**
     * 商户号
     * */
    private String memberId;
    /**
     * 终端号
     * */
    private String terminalId;
    /**
     * 交易类型
     * */
    private String tradeType;
    /**
     * 交易子类型
     * */
    private String tradeSubType;
    /**
     * 宝付订单号
     * */
    private String baofooTradeOrderNo;
    /**
     * 商户支付订单号
     * */
    private String transId;
    /**
     *清算日期
     * */
    private String liquidationDate;
    /**
     * 订单状态
     * */
    private String status;
    /**
     * 交易金额
     * */
    private Integer amount;
    /**
     * 手续费
     * */
    private Integer fee;
    /**
     * 宝付交易号
     * */
    private String baofooTradeNo;
    /**
     * 支付订单创建时间
     * */
    private String tradeCreateAt;
    /**
     * 商户退款订单号
     * */
    private String refundOrderNo;
    /**
     * 退款订单创建时间
     * */
    private String refundCreateAt;
    /**
     * 持卡人姓名-支付
     * */
    private String userName;
    /**
     * 持卡人身份证号-支付
     * */
    private String idCardNo;
    /**
     * 银行卡号-支付
     * */
    private String bankCardNo;
    /**
     * 预留手机号-支付
     * */
    private String mobile;
    /**
     * 持卡人姓名-退款
     * */
    private String refundUserName;
    /**
     * 银行卡号-退款
     * */
    private String refundBankCardNo;
    /**
     * 分账商户号
     * */
    private String subMemberId;
    /**
     * 分账金额
     * */
    private Integer subAmount;
    /**
     * 分账子商户手续费
     * */
    private Integer subFee;
    /**
     * 分账创建时间
     * */
    private String subTradeCreatedAt;
    /**
     * 分账更新时间
     * */
    private String subTradeUpdatedAt;

}
