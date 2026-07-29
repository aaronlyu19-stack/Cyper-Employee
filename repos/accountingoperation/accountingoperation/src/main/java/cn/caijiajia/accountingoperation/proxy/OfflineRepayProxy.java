package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayWorkOrderBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.offlinerepay.PipelineInfoService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * date 2019/9/12
 * time 下午5:30
 *
 * @author lilongsheng
 */
@Slf4j
@Repository
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class OfflineRepayProxy {
    private static final Set<String> SOURCE_STATUS2 = Sets.newHashSet(WorkOrderStatusEnum.PENDING.name());
    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private PipelineInfoService pipelineInfoService;


    /**
     * 发单初始化
     * 工单号为AO生成的
     *
     * @param workOrderNo
     * @param stagePlanNos
     * @param offlineRepayWorkOrderWithBLOBs
     * @param offlineRepayOrderInfoBos
     */
    public void initOfflineRepay(String workOrderNo, List<String> stagePlanNos, OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs, List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos) {
        offlineRepayPlanDeductStatusService.insertDeductPlanStatuses(workOrderNo, stagePlanNos);
        offlineRepayWorkOrderService.insertSelective(offlineRepayWorkOrderWithBLOBs);
        offlineRepayOrderInfoService.insertBatch(offlineRepayOrderInfoBos);
    }

    /**
     * 更新成工单系统返回的工单号
     */
    public void updateWorkOrderNo(String taskNo, String workOrderNo) {
//        offlineRepayPlanDeductStatusService.updateWorkOrderNo(taskNo, workOrderNo);
        offlineRepayWorkOrderService.updateTaskNoByWorkOrderNo(taskNo, WorkOrderStatusEnum.APPROVING, workOrderNo);
    }

    public void resetExceptionRecord(String rejectReason, String operator, WorkOrderStatusEnum workOrderStatusEnum, String workOrderNo, List<ChargeUpInfoBo> transferList) {
        updateWorkOrderStatus(workOrderNo, operator, workOrderStatusEnum, rejectReason);
        updateOfflineRepayDeductStatus(workOrderNo, workOrderStatusEnum);
        // 恢复溢缴款置灰状态
        resetOverFlowPaymentStatus(transferList, workOrderNo);
        pipelineInfoService.updateOverdueTask(workOrderNo);
    }

    public void updateWorkOrderStatus(String workOrderNo, String auditor, WorkOrderStatusEnum status, String rejectReason) {
        OfflineRepayWorkOrderBo offlineRepayWorkOrderBo = new OfflineRepayWorkOrderBo();
        offlineRepayWorkOrderBo.setStatus(status);
        if (StringUtils.isNotBlank(auditor)) {
            offlineRepayWorkOrderBo.setAuditor(auditor);
        }
        offlineRepayWorkOrderBo.setWorkOrderNo(workOrderNo);
        offlineRepayWorkOrderBo.setAuditDate(new Date());
        if (StringUtils.isNotBlank(rejectReason)) {
            offlineRepayWorkOrderBo.setRejectReason(rejectReason);
        }
        offlineRepayWorkOrderService.updateWorkOrderByWorkOrderNo(offlineRepayWorkOrderBo);
    }

    private void updateOfflineRepayDeductStatus(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum) {
        offlineRepayPlanDeductStatusService.updateStatus(workOrderNo, SOURCE_STATUS2, workOrderStatusEnum.toString());
    }

    public void resetOverFlowPaymentStatus(List<ChargeUpInfoBo> transferList, String workorderNo) {
        if (CollectionUtils.isNotEmpty(transferList)) {
            transferList.forEach(chargeUpInfoBo -> overFlowPaymentService.updateStatus(chargeUpInfoBo.getBankSerial(),
                    ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name()));
        } else if (StringUtils.isNotBlank(workorderNo)) {
            List<OfflineRepayWorkOrderWithBLOBs> workOrderWithBLOBsByWorkOrderNo = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workorderNo);
            if (CollectionUtils.isEmpty(workOrderWithBLOBsByWorkOrderNo)) {
                log.warn("根据工单号找不到对应工单信息：workorderNo:{}", workorderNo);
                return;
            }
            JSONArray jsonArray = JSONObject.parseArray(workOrderWithBLOBsByWorkOrderNo.get(0).getTransferInformation());
            for (Object aJsonObject : jsonArray) {
                JSONObject jsonObject = (JSONObject) aJsonObject;
                overFlowPaymentService.updateStatus(jsonObject.getString("bankSerial"), ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name());
            }
        }
    }

    /**
     * 更新线下还款工单状态
     * @param workOrderNo
     * @param workOrderStatusEnum
     * @param exceptionStr 异常信息
     */
    public void updateOfflineRepayWorkOrder(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum, String exceptionStr){
        offlineRepayWorkOrderService.updateStatus(workOrderNo, workOrderStatusEnum);
        offlineRepayPlanDeductStatusService.updateStatusExceptionMsg(workOrderNo, workOrderStatusEnum, exceptionStr);
    }

}
