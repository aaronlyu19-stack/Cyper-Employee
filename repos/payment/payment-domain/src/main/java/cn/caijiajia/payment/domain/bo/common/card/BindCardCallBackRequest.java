package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * 绑卡交易回调请求
 * @version 1.0.0
 * @date 2021/11/2
 */
@Setter
@Getter
public class BindCardCallBackRequest {

    /**
     * 交易渠道，不能为空
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 渠道方返回流水号，不能为空
     */
    private String thirdPartyMerchSerial;

    /**
     * 交易结果，不能为空
     */
    private TransResultStatus thirdPartyResult;

    /**
     * 渠道方自己生成的交易流水号
     */
    private String thirdPartySerial;

    /**
     * 渠道方返回 code
     */
    private String thirdPartyCode;

    /**
     * 扩展字段
     */
    private JSONObject extend;

}
