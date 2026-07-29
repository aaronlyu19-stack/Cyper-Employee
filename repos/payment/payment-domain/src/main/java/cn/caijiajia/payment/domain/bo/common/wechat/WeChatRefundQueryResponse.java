package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("xml")
public class WeChatRefundQueryResponse {

    @XStreamAlias("appid")
    private String appId;

    @XStreamAlias("cash_fee")
    private Integer cashFee;

    @XStreamAlias("cash_fee_type")
    private String cashFeeType;

    @XStreamAlias("err_code")
    private String errCode;

    @XStreamAlias("err_code_des")
    private String errCodeDes;

    @XStreamAlias("fee_type")
    private String feeType;

    @XStreamAlias("mch_id")
    private String mchId;

    @XStreamAlias("nonce_str")
    private String nonceStr;

    @XStreamAlias("out_refund_no_0")
    private String outRefundNo;

    @XStreamAlias("out_trade_no")
    private String outTradeNo;

    @XStreamAlias("refund_account_0")
    private String refundAccount0;

    @XStreamAlias("refund_channel_0")
    private String refundChannel0;

    @XStreamAlias("refund_count")
    private Integer refundCount;

    @XStreamAlias("refund_fee")
    private Integer refundFee;

    @XStreamAlias("refund_fee_0")
    private Integer refundFee0;

    @XStreamAlias("refund_id_0")
    private String refundId;

    @XStreamAlias("refund_recv_accout_0")
    private String refundRecvAccount;

    @XStreamAlias("refund_status_0")
    private String refundStatus;

    @XStreamAlias("refund_success_time_0")
    private String refundSuccessTime0;

    @XStreamAlias("result_code")
    private String resultCode;

    @XStreamAlias("return_code")
    private String returnCode;

    @XStreamAlias("return_msg")
    private String returnMsg;

    @XStreamAlias("settlement_total_fee")
    private String settlementTotalFee;

    @XStreamAlias("sign")
    private String sign;

    @XStreamAlias("total_fee")
    private Integer totalFee;

    @XStreamAlias("total_refund_count")
    private Integer totalRefundCount;

    @XStreamAlias("transaction_id")
    private String wechatOrderNo;

}