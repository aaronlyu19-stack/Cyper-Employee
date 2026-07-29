package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WechatBaseResult {

    //返回状态码，通信状态
    @XStreamAlias("return_code")
    private String returnCode;

    //返回信息
    @XStreamAlias("return_msg")
    private String returnMsg;

    //业务结果
    @XStreamAlias("result_code")
    private String resultCode;

    //商户订单号
    @XStreamAlias("partner_trade_no")
    private String partnerTradeNo;
}
