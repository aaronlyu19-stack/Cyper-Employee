package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 网关请求参数基础类
 *
 * @date 2021-09-18 09:44
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
public class BaseGateWayRequest {

    /**
     * 渠道编号
     */
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 交易类型
     * 此方法待废弃后续使用直接制定 接口信息方式
     */
    @Deprecated
    protected BizTypeEnumV2 bizTypeEnumV2;

    /**
     * 请求的appId sendMsgV2接口此字段必传
     */
    protected String appId;

    /**
     * 请求的接口 sendMsgV2接口此字段必传
     */
    protected String interfaceId;

    /**
     * 请求参数 sendMsgV2接口此字段必传
     */
    protected String reqJsonStr;

}
