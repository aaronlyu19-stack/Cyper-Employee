package cn.caijiajia.accountingoperation.common.msg;

import cn.caijiajia.accountingoperation.common.resp.OrderCheckResult;
import lombok.*;

import java.util.List;

/**
 * 校验结果通知 MQ 消息体（accountingoperation → 客服开票系统）
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceCheckNotifyMsg {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 校验结果列表
     */
    private List<OrderCheckResult> checkResults;
}
