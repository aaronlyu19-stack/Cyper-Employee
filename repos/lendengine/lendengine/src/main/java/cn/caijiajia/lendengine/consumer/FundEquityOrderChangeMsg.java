package cn.caijiajia.lendengine.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资金权益订单更新通知
 *
 * @author 付晓飞
 * @date 2025/7/3 11:31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FundEquityOrderChangeMsg {

    /**
     * 资方
     */
    private String bankCode;

    /**
     * 资方名称
     */
    private String bankName;

    /**
     * 权益订单号
     */
    private String equityOrderNo;

    /**
     * 资方权益订单号
     */
    private String bankEquityOrderNo;

    /**
     * 权益状态
     */
    private String equityStatus;

    /**
     * 权益名称
     */
    private String equityName;

    /**
     * 权益金额
     */
    private Integer equityAmount;

    /**
     * 行权 url
     */
    private String useEquityUrl;

}
