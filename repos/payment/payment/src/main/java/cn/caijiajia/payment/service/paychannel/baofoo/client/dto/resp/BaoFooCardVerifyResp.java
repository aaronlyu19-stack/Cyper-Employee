package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooCardVerifyInnerResp;
import com.alibaba.fastjson.annotation.JSONField;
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
public class BaoFooCardVerifyResp {

    /**
     * 仅有 SUCCESS, FAILED
     */
    private PayStatus status;

    /**
     * 请求结果代码
     */
    @JSONField(name = "resp_code")
    private String retCode;

    /**
     * 请求结果描述
     */
    @JSONField(name = "resp_msg")
    private String retMsg;

    /**
     * 原始返回
     */
    private BaoFooCardVerifyInnerResp rawResp;
}
