package cn.caijiajia.channelcore.components.domain.fix;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 借款记录渠道订单号修复对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class LendOrderNoFixBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 渠道订单号
     */
    private String channelOrderNo;

}