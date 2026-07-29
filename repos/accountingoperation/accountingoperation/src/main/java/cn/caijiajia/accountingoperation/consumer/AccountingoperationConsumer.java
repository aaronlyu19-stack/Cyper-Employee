package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.msg.flowengine.StatusSyncMsg;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.accountingoperation.service.TagWorkOrderService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.point.PointService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateService;
import cn.caijiajia.accountingoperation.service.remittance.RemittanceService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustConfigService;
import cn.caijiajia.accountingoperation.service.workorder.AccountingAdjustService;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Slf4j
public class AccountingoperationConsumer {

    @Autowired
    private AccountingAdjustService accountingAdjustService;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private AccountAdjustService accountAdjustService;

    @Autowired
    private AccountAdjustConfigService adjustConfigService;

    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private RemittanceService remittanceService;
    @Autowired
    private RefundService refundService;

    @Autowired
    private TagWorkOrderService tagWorkOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private RecreateService recreateService;

    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private ChargeOffService chargeOffService;
    @Autowired
    private PointService pointService;

    private static final Integer OFFLINE_CONSUMER_QUEUE_SWITCH = 0;

    public void receiveAccountingAdjustDone(@Payload AccountingAdjustMsg<?> msg) {
        try {
            accountingAdjustService.receiveRebuildAdjust(msg);
        } catch (Exception e) {
            commonLogError(msg, e, "receiveRebuildAdjust");
        }
    }

    private static void commonLogError(Object msg, Exception e, String receiveMethodName) {
        log.error("{} error:{}", receiveMethodName, JSONObject.toJSONString(msg), e);
        throw new CjjServerException(e);
    }

    /**
     * 线下还款，调账工单，还款冲销接此消息
     * flowplus.exchange.workOrder
     *
     * @param message
     */
    public void receiveFlowplusMessage(@Payload String message) {
        log.info("接收到的数据：{}", message);
        JSONObject jsonObject = JSONObject.parseObject(message);
        FlowplusWorkOrderMsg flowplusWorkOrderMsg = JSONObject.parseObject(jsonObject.toJSONString(), FlowplusWorkOrderMsg.class);

        //兼容新老消息参数
        setParamIfEmpty(flowplusWorkOrderMsg, jsonObject);

        WorkOrderTypeEnum workOrderTypeEnum = EnumUtils.getEnum(WorkOrderTypeEnum.class, flowplusWorkOrderMsg.getOrderType());
        switch (workOrderTypeEnum) {
            case REFUND:
                refundService.onReceiveFlowplusMessage(flowplusWorkOrderMsg, ChargeSubTypeEnum.OVERPAY_REFUND_WORK);
                break;
            case OFFLINE_REPAY:
                offlineRepayService.onReceiveFlowplusMessage(flowplusWorkOrderMsg);
                break;
            case CUSTOMER_ACCOUNT_ADJUST:
            case ACCOUNT_ADJUST:
                accountAdjustService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case ACCOUNT_ADJUST_CONFIG:
                adjustConfigService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case REPAY_REVERSE:
                repayReverseService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg, ChargeSubTypeEnum.REPAY_REVERSE_WORK);
                break;
            case REMITTANCE:
                remittanceService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case ORDER_TAG:
            case ORDER_TAG_NEW:
                tagWorkOrderService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case RECREATE_ORDER:
                recreateService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case CHARGE_UP:
                chargeUpService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg, ChargeSubTypeEnum.BATCH_CHARGE_UP_WORK);
                break;
            case CHARGE_OFF:
                chargeOffService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg, ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK);
                break;
                // 积分工单
            case POINT_ADJUST:
                pointService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
                break;
            case CHARGE_UP_INFO_UPDATE:
                chargeUpService.onReceiveFlowPlusMessageChargeUpInfoUpdate(flowplusWorkOrderMsg);
                break;
            default:
                break;
        }
    }

    /**
     * 兼容新老消息类型
     * @param flowplusWorkOrderMsg
     * @param jsonObject
     */
    private void setParamIfEmpty(FlowplusWorkOrderMsg flowplusWorkOrderMsg, JSONObject jsonObject) {
        JSONObject dataMap = jsonObject.getJSONObject("dataMap");
        if (dataMap == null) {
            return;
        }

        String workOrderNo = dataMap.getString("WORKORDERNO");
        if (StringUtils.isBlank(flowplusWorkOrderMsg.getWorkOrderNo()) && StringUtils.isNotBlank(workOrderNo)) {
            flowplusWorkOrderMsg.setWorkOrderNo(workOrderNo);
        }

        String orderType = dataMap.getString("orderType");
        if (StringUtils.isBlank(flowplusWorkOrderMsg.getOrderType()) && StringUtils.isNotBlank(orderType)) {
            flowplusWorkOrderMsg.setOrderType(orderType);
        }
    }

    /**
     * 接受工单系统的消息，获知工单状态
     *
     * @param message
     */
    public void receiveFlowEngineSyncEventStatus(@Payload StatusSyncMsg message) {

        // 接受工单系统的消息开关
        if (OFFLINE_CONSUMER_QUEUE_SWITCH.equals(configs.getOfflineConsumerQueueSwitch())) {
            return;
        }
        if (Objects.isNull(message)) {
            log.error(ErrorResponseConstants.RECEIVE_NULL_MSG + "method :receiveFlowEngineSyncEventStatus");
            return;
        }

        if (StringUtils.equals("EXPIRED", message.getStatus()) && StringUtils.equals("OFFLINE_REPAY", message.getOrderType())) {
            // 接受线下还款的过期消息做特殊处理，后续优化
            offlineRepayService.onReceiveExpiredMessage(message.getOrderNo());
            return;
        }

        if (ObjectUtils.notEqual("APPROVED", message.getStatus()) || Objects.isNull(message.getOrderType())) {
            /* 忽略所有的不是 APPROVED 状态的消息 */
            return;
        }

        switch (message.getOrderType()) {
            case "OFFLINE_REPAY":
                offlineRepayService.onReceiveWorkOrderApprovedMsg(message.getOrderNo());
                log.info("Offline Repaid, {}", message.getOrderNo());
                break;
            default:
                // ignore
                break;
        }
    }

    /**
     * docking 的退汇处理消息
     *
     * @param orderReexChangeBo
     */
    public void receiveBankgatewatOrderReexChangeResult(@Payload OrderReexChangeBo orderReexChangeBo) {

        remittanceService.onDockingRemittanceMessage(orderReexChangeBo);
    }

}
