package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代扣结果响应
 *
 * @date 2021-09-17 20:20
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PreUserPayPayGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 预创建订单号
     */
    private String preOrderNo;

    private String appId;

    private String merchId;

    /**
     * 苏商微信直接付款会返回 h5url
     */
    private String h5Url;

}
