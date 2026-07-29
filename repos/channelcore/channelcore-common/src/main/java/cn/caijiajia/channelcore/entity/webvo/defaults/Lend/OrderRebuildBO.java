package cn.caijiajia.channelcore.entity.webvo.defaults.Lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 订单重建参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/17
 */
@Getter
@Setter
@ToString
public class OrderRebuildBO {

    /**
     * 原始订单号
     */
    private String originOrderNo;
    /**
     * 重建订单号
     */
    private String rebuildOrderNo;
    /**
     * 渠道借款流水号
     */
    private String channelLoanSerial;
}
