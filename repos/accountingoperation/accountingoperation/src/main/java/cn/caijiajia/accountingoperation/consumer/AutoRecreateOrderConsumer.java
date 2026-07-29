package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateConfigBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateRecordStatus;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.SdRefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.domain.RecreateUploadRecord;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.accountingoperation.service.recreate.RecreateService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateUploadService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateValidateService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.reconbase.service.LockService;
import cn.caijiajia.reconciliation.common.bo.AuditOrExeStatus;
import cn.caijiajia.reconciliation.common.bo.BaseParameter;
import cn.caijiajia.reconciliation.common.bo.IdempotentParam;
import cn.caijiajia.reconciliation.common.bo.RepairStepMessage;
import cn.caijiajia.reconciliation.common.constants.GlobalConstants;
import cn.caijiajia.reconciliation.common.req.repair.SubProcessResultReq;
import cn.caijiajia.reconciliation.common.req.repair.SubWorkOrderNoReq;
import cn.caijiajia.reconciliation.feignclient.ReconciliationFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Slf4j
public class AutoRecreateOrderConsumer {

    @Autowired
    private RecreateValidateService recreateValidateService;

    @Autowired
    private RecreateUploadService recreateUploadService;

    @Autowired
    private RecreateMapperProxy recreateMapperProxy;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private ReconciliationFeignClient reconciliationFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private LockService lockService;

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private RecreateService recreateService;

    @Autowired
    private RefundService refundService;

    private static String LOCK_PRE = "ACCOUNTINGOPERATION:RECONCILIATION_RECREATE:LOCK:";
    private static String CACH_PRE = "ACCOUNTINGOPERATION:RECONCILIATION_RECREATE:CASH:";

    private static String LOCK_REFUND_PRE = "ACCOUNTINGOPERATION:RECONCILIATION_REFUND:LOCK:";

    private static final String ERR_MSG_BPM_FLAG_NOT_ENQ = "noneBpmFlagSet标识不唯一";
    private static final String DEFAULT_SUCCESS_MSG_NOT_BPM = "神灯补建流程，无审批自动成功";

    public void receiveReconciliationRecreateOrderMessage(@Payload RepairStepMessage message) {
        log.info("接收神灯重建订单消息:{}", JsonUtil.toJSONString(message));
        String lockKey = LOCK_PRE + message.getWorkOrderNo();
        String cacheKey = CACH_PRE + message.getWorkOrderNo();
        IdempotentParam idempotentParam = new IdempotentParam(lockKey, cacheKey, message.getWorkOrderNo());
        if (lockService.hasLocked(idempotentParam)) {
            log.info("神灯重建订单消息重复消费:{}", message.getWorkOrderNo());
            return;
        }
        if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
            ParameterThreadLocal.setUid(message.getStartUid());
        }
        List<BaseParameter> parameters = message.getParameters();
        List<RecreateUploadBo> recreateUploadBos = parameters.stream().map(p -> JSONObject.parseObject(JSONObject
                .toJSONString(p.getReq()), RecreateUploadBo.class)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(recreateUploadBos)) {
            log.warn("神灯重建订单的订单为空:{}", message.getWorkOrderNo());
            return;
        }
        Set<String> assetIdList = recreateUploadBos.stream().map(RecreateUploadBo::getDockingAssetId).filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        String batchNo = checkAndSaveOrderInfo(recreateUploadBos, assetIdList);
        Set<Boolean> noneBpmFlagSet = recreateUploadBos.stream().map(RecreateUploadBo::getNoneBPMflag).collect(Collectors.toSet());
        if (noneBpmFlagSet.size() > 1) {
            log.info("noneBpmFlagSet标识不唯一！{}", message.getWorkOrderNo());
            //回调通知神灯失败
            noticeReconciliationFailed(message, batchNo, ERR_MSG_BPM_FLAG_NOT_ENQ);
            return;
        }
        boolean noneBpmFlag = BooleanUtils.isTrue(noneBpmFlagSet.iterator().next());
        List<RecreateUploadRecord> recordList = recreateMapperProxy.queryRecordsByStatus(batchNo, RecreateRecordStatus.ERROR.name());
        if (CollectionUtils.isNotEmpty(recordList)) {
            String errMsg = recordList.stream().map(RecreateUploadRecord::getMessage).collect(Collectors.joining());
            log.info("神灯重建订单校验不通过！{}", message.getWorkOrderNo());
            //回调通知神灯失败
            noticeReconciliationFailed(message, batchNo, errMsg);
            return;
        }
        RecreateSubmitReq submitReq = buildRecreateSubmitReq(message, assetIdList);
        RecreateTicket ticket = saveRecreateTicket(message, assetIdList, batchNo, submitReq);
        if (noneBpmFlag) {// 不走bpm
            recreateNoBpm(message, ticket);
            return;
        }

        ProcessInstanceResp resp;
        try {
            List<RecreateOrderSnapshot> snapshot = recreateMapperProxy.getRecreateOrderSnapshot(ticket.getRecreateNo());
            resp = flowplusRpcService.startRecreateWorkOrder(submitReq, ticket, snapshot);
            Checker.checkAndThrowException(resp == null || StringUtils.isBlank(resp.getOrderNo()), "BPM发单失败");
        } catch (Exception ex) {
            recreateMapperProxy.updateFailRecord(ticket, GlobalConstants.RECONCILIATION, "BPM发单失败", WorkOrderStatusEnum.EXCEPTION);
            log.warn("神灯重建订单发起BPM失败:{},{}", ticket.getRecreateNo(), message.getWorkOrderNo());
            log.error("神灯重建订单发起BPM失败!", ex);
            //回调通知神灯失败
            noticeReconciliationFailed(message, batchNo,ex.getMessage());
            return;
        }
        recreateMapperProxy.updateAudit(ticket, resp.getOrderNo());
        log.info("神灯重建订单发单成功:{},{}", ticket.getRecreateNo(), message.getWorkOrderNo());
        //发起审批流成功，通知神灯发起工单成功
        SubWorkOrderNoReq orderNoReq = SubWorkOrderNoReq.builder().workOrderNo(message.getWorkOrderNo())
                .stepSeq(message.getStepSeq()).stepBizSerial(ticket.getRecreateNo()).bizWorkOrderNo(resp.getOrderNo()).build();
        reconciliationFeignClient.callBackReconSubWorkOrderNo(orderNoReq);
    }

    /**
     * 超放补建，无BPM
     * @param message
     * @param ticket
     */
    private void recreateNoBpm(RepairStepMessage message, RecreateTicket ticket) {
        // 不真实发起工单后无auditNo字段，直接复用recreateNo
        recreateMapperProxy.updateAudit(ticket, ticket.getRecreateNo());
        log.info("神灯重建订单发单成功:{},{}", ticket.getRecreateNo(), message.getWorkOrderNo());
        //不发bpm，直接通知神灯发起工单成功
        SubWorkOrderNoReq orderNoReq = SubWorkOrderNoReq.builder().workOrderNo(message.getWorkOrderNo())
                .stepSeq(message.getStepSeq()).stepBizSerial(ticket.getRecreateNo()).bizWorkOrderNo(ticket.getRecreateNo()).build();
        reconciliationFeignClient.callBackReconSubWorkOrderNo(orderNoReq);

        // 模拟审批成功，开始处理
        recreateService.successDeal(ParameterThreadLocal.getRequester(), DEFAULT_SUCCESS_MSG_NOT_BPM, ticket, WorkOrderStatusEnum.SUCCESS);
    }

    private static RecreateSubmitReq buildRecreateSubmitReq(RepairStepMessage message, Set<String> assetIdList) {
        RecreateSubmitReq submitReq = new RecreateSubmitReq();
        submitReq.setSubmitBy(GlobalConstants.RECONCILIATION);
        submitReq.setAssetId((String) assetIdList.toArray()[0]);
        submitReq.setSubmitComment(message.getRemark());
        return submitReq;
    }

    public void receiveReconciliationRefundOrderMessage(@Payload RepairStepMessage message){
        log.info("接收神灯退款订单消息:{}", JsonUtil.toJSONString(message));
        String lockKey = LOCK_REFUND_PRE + message.getWorkOrderNo();
        try{
            distributedLock.lock(lockKey);
            log.info("神灯退款加锁");
            if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
                ParameterThreadLocal.setUid(message.getStartUid());
            }
            List<BaseParameter> parameters = message.getParameters();
            List<SdRefundChargeUpSubmitReq> sdSubmitReqs = parameters.stream().map(p -> JSON.parseObject(JSON
                    .toJSONString(p.getReq()), SdRefundChargeUpSubmitReq.class)).collect(Collectors.toList());
            log.info("sdSubmitReqs = {}",JSON.toJSONString(sdSubmitReqs));
            Checker.checkArgument(CollectionUtils.isNotEmpty(sdSubmitReqs),"神灯退款订单的订单为空");

            refundService.singleSubmitRefund(sdSubmitReqs, message.getWorkOrderNo(), message.getStepSeq());
        }catch (Exception ex){
            noticeReconciliationFailed(message,null, ex.getMessage());
        }finally {
            distributedLock.unlock(lockKey);
            log.info("神灯退款解锁");
        }
    }

    private RecreateTicket saveRecreateTicket(RepairStepMessage message, Set<String> assetIdList, String batchNo, RecreateSubmitReq submitReq) {
        List<RecreateUploadRecord> records = recreateMapperProxy.queryRecords(batchNo);
        return recreateMapperProxy.saveTicket(records, submitReq);
    }

    private void noticeReconciliationFailed(RepairStepMessage message, String batchNo, String errMsg) {
        SubProcessResultReq resultReq = SubProcessResultReq.builder().workOrderNo(message.getWorkOrderNo()).executed(Boolean.FALSE).executedResult(errMsg)
                .status(AuditOrExeStatus.FAILURE).stepSeq(message.getStepSeq()).bizWorkOrderNo(batchNo).build();
        reconciliationFeignClient.callBackReconSubProcessResult(resultReq);
    }

    private String checkAndSaveOrderInfo(List<RecreateUploadBo> recreateUploadBos, Set<String> assetIdList) {
        String batchNo  = UUID.randomUUID().toString();
        RecreateConfigBo configBo = configs.getRecreateConfigBo();
        Set<String> existed = Sets.newHashSet();
        for (RecreateUploadBo recreateUploadBo : recreateUploadBos) {
            recreateUploadBo.setBatchNo(batchNo);
            if (assetIdList.size() > 1) {
                recreateUploadBo.setErrorMsg("所有订单的资金包必须要相同;");
            } else if (StringUtils.isBlank(recreateUploadBo.getDockingBank())) {
                recreateValidateService.setMessage(recreateUploadBo, "资方不能为空;");
            } else if (StringUtils.isBlank(recreateUploadBo.getDockingAssetId())) {
                recreateValidateService.setMessage(recreateUploadBo, "资金包不能为空;");
            } else if (StringUtils.isBlank(recreateUploadBo.getDockingOrderNo())) {
                recreateUploadBo.setErrorMsg("资方订单号不能为空;");
            }
            if (existed.contains(recreateUploadBo.getDockingOrderNo())) {
                recreateValidateService.setMessage(recreateUploadBo, recreateValidateService.DUPLICATE_ORDER);
            } else {
                existed.add(recreateUploadBo.getDockingOrderNo());
            }
        }
        List<List<RecreateUploadBo>> partition = Lists.partition(recreateUploadBos, configBo.getUploadAsyncCount());
        partition.forEach(it -> recreateUploadService.submitTask(it));
        return batchNo;
    }
}