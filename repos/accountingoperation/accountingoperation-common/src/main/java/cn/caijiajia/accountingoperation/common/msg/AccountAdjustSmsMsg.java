package cn.caijiajia.accountingoperation.common.msg;

import lombok.Data;

import java.util.List;

/**
 * @description: 调账消息
 * case:调账工单审批成功通知,调账完成通知
 * @author: xiajiyun
 * @createDate: 2021-07-16 11:15 上午
 */
@Data
public class AccountAdjustSmsMsg {

    /**
     * uid
     */
    private String uid;

    /**
     * 调账工单号
     */
    private String workOrderNo;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 工单状态
     */
    private String status;

    /**
     * 调账成功订单号
     */
    private List<String> succOrderNos;

    /**
     * 调账失败订单号
     */
    private List<String> failOrderNos;

}
