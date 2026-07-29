package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/10/15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaoFooUserPayShareResultInnerResp {

    /**
     * 应答码
     */
    @JSONField(name = "resp_code")
    private String respCode;

    /**
     * 应答信息
     */
    @JSONField(name = "resp_msg")
    private String respMsg;

    /**
     * 订单结果状态码
     * <p>
     * 状态码取值(大写字母)：
     * S：交易成功
     * F：交易失败
     * I：处理中
     * FF:：交易失败
     * IMPORTANT：当状态码结果为FF时，非支付订单交易结果，如：必传参数缺失时，报文解析失败时，参数格式校验
     */
    @JSONField(name = "order_state")
    private String orderStatus;

    /**
     * 分账结果状态码
     * <p>
     * 状态码取值(大写字母或数字)：
     * 1：分账成功
     * 0：未分账
     * IMPORTANT：当order_state不为FF时必须填写
     */
    @JSONField(name = "share_state")
    private String shareState;
}
