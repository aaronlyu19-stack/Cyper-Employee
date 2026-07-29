package cn.caijiajia.accountingoperation.common.msg;

import lombok.*;

import java.util.Date;

/**
 * 批量挂账消息
 *
 * @author: wuqingwu
 * @create: 2025/09/22 10:52
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BatchChargeUpMsg {

    /**
     * 流水号
     */
    private String bankSerial;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 还款用户id
     */
    private String repayUid;
    /**
     * 还款订单号
     */
    private String repayOrderNo;
    /**
     * 挂账金额
     */
    private Integer transAmount;
    /**
     * 挂账日期
     */
    private Date chargeUpDate;
}
