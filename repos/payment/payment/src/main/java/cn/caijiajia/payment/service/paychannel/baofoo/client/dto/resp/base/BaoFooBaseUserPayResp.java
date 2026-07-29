package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.base;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoFooBaseUserPayResp {

    /**
     * 扣款状态
     */
    private PayStatus status;

    /**
     * 是否是请求错误，可能包含如下情况：
     * <p>
     * 必传参数缺失时，报文解析失败时，参数格式校验失败，订单暂不存在等。
     */
    private Boolean reqError;

    private String respCode;

    private String respMsg;

    private String backendTradeNo;
}
