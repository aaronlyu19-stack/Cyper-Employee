package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@XStreamAlias("xml")
public class WechatTransferQueryResult extends WechatBaseResult{

    //错误代码
    @XStreamAlias("err_code")
    private String errCode;

    //错误代码描述
    @XStreamAlias("err_code_des")
    private String errCodeDes;

    //商户号
    @XStreamAlias("mch_id")
    private String mchId;

    //付款单号
    @XStreamAlias("detail_id")
    private String detailId;

    //转账状态
    @XStreamAlias("status")
    private String status;

    //失败原因
    @XStreamAlias("reason")
    private String reason;

    //收款用户openid
    @XStreamAlias("openid")
    private String openid;

    //收款用户姓名
    @XStreamAlias("transfer_name")
    private String transferName;

    //付款金额
    @XStreamAlias("payment_amount")
    private Integer paymentAmount;

    //转账时间
    @XStreamAlias("transfer_time")
    private String transferTime;

    //付款描述
    @XStreamAlias("desc")
    private String desc;

    @XStreamAlias("appid")
    private String appid;

    //微信支付成功时间
    @XStreamAlias("payment_time")
    private String paymentTime;

}
