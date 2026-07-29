package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;

/**
 * 网关请求参数基础类
 *
 * @date 2021-09-18 09:44
 */
@Data
public class BasePayGwRequest {

    /**
     * 渠道编号
     */
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 交易类型
     */
    protected BizTypeEnumV2 bizTypeEnumV2;

    /**
     * 请求的appId
     */
    protected String appId;

    /**
     * 请求的接口
     */
    protected String interfaceId;

}
