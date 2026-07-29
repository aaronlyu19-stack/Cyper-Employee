package cn.caijiajia.payment.client.wrapper.filegw;

import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * 文件网关请求参数基础类
 *
 * @date 2021-09-18 09:44
 */
@Setter
@Getter
public class BaseFileGwRequest {

    /**
     * 渠道编号
     */
    @NotNull(message = "thirdPartyChannel不能为空")
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 交易类型
     */
    @NotNull(message = "bizTypeEnumV2不能为空")
    protected BizTypeEnumV2 bizTypeEnumV2;

    /**
     * 源文件地址
     */
    protected String srcFilePathId;

    /**
     * 请求的接口 sendMsgV2接口此字段必传
     */
    protected String interfaceId;

    /**
     * 请求参数 sendMsgV2接口此字段必传
     */
    protected String reqJsonStr;

}
