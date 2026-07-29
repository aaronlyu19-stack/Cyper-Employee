//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.caijiajia.channelcore.entity.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
/**
 * 权益订单支付信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityOrderPayVO {
    /**
     * 订单编号
     */
    private String equityOrderNo;

    /**
     * 支付业务流水号
     */
    private String transLogId;

    /**
     * 支付时间
     */
    private Date payAt;

    /**
     * 支付方式
     */
    private String payType;

    /**
     * 金额
     */
    private Long amount;

    /**
     * 状态
     */
    private String status;

    /**
     * 信息
     */
    private String message;
}
