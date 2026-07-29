package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.Data;

/**
 * 外部渠道回调配置信息
 *
 * @author GengZhuozhuo
 * @date 2021-04-20
 */
@Data
public class ChannelCallBackInfoConfig {

    /**
     * 外部渠道code
     * {@link cn.caijiajia.payment.common.enums.ThirdPartyChannel}
     */
    private String thirdPartyChannel;

    /**
     * 交易类型
     * {@link TransType}
     */
    private String transType;

    /**
     * payment接收回调url
     */
    private String callBackNotifyUrl;
}
