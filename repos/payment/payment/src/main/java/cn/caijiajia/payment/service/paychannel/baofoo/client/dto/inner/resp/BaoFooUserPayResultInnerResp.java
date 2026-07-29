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
public class BaoFooUserPayResultInnerResp  implements IBaoFooUserPayResp {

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
     * 宝付交易号
     * <p>
     * 由宝付返回，用于在后续类交易中一笔交易的唯一标识
     */
    @JSONField(name = "trans_no")
    private String transNo;

    /**
     * 成功金额
     * <p>
     * 交易成功后返回的金额
     * 单位：分
     */
    @JSONField(name = "succ_amt")
    private String successAmount;

    /**
     * 交易结果状态码
     * <p>
     * 状态码取值(大写字母)：
     * S：交易成功
     * F：交易失败
     * I：处理中
     * FF:：交易失败
     * IMPORTANT：当状态码结果为FF时，非支付订单交易结果，如：必传参数缺失时，报文解析失败时，参数格式校验失败等。
     */
    @JSONField(name = "order_stat")
    private String orderStatus;
}
