package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceDealWithBo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceWorkOrder;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderInfoAbs;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.remittance.RemittanceStartReq;
import cn.caijiajia.accountingoperation.constant.RemittanceOrderStatusEnum;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoRepository;
import cn.caijiajia.accountingoperation.repository.RemittanceWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * date 2019/8/21
 * time 下午8:06
 *
 * @author lilongsheng
 */
@Slf4j
@Repository
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class RemittanceWorkOrderProxy {

    @Autowired
    private RemittanceOrderInfoRepository remittanceOrderInfoRepository;

    @Autowired
    private RemittanceWorkOrderRepository remittanceWorkOrderRepository;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    public void initRemittanceWorkOrder(RemittanceStartReq remittanceStartReq, String taskNo, String workOrderNo) {
        RemittanceWorkOrder remittanceWorkOrder = transToRemittanceWorkOrder(remittanceStartReq, taskNo, workOrderNo);
        List<RemittanceOrderInfo> remittanceOrderInfos = transToRemittanceOrderInfo(remittanceStartReq, taskNo);
        remittanceWorkOrderRepository.insertRecord(remittanceWorkOrder);
        remittanceOrderInfoRepository.insertRecord(remittanceOrderInfos);
    }

    private List<RemittanceOrderInfo> transToRemittanceOrderInfo(RemittanceStartReq remittanceStartReq, String taskNo) {
        List<RemittanceOrderBo> remittanceOrderBos = remittanceStartReq.getRemittanceOrderBos();
        List<RemittanceOrderInfo> remittanceOrderInfos = Lists.newArrayList();
        remittanceOrderBos.forEach(v -> {
            RemittanceOrderInfo remittanceOrderInfo = new RemittanceOrderInfo();
            remittanceOrderInfo.setTaskNo(taskNo);
            BeanUtils.copyProperties(v, remittanceOrderInfo);
            if (CollectionUtils.isNotEmpty(v.getTcInfos())) {
                remittanceOrderInfo.setExtend(v.getTcInfos().toString());
            }
            remittanceOrderInfo.setStatus(RemittanceOrderStatusEnum.INIT.getBizName());
            remittanceOrderInfo.setDockingOrderStatus(v.getDockingOrderStatus());
            remittanceOrderInfo.setCompensateStatus(v.getCompensateStatus());
            remittanceOrderInfo.setOrderStatus(v.getStatus());
            remittanceOrderInfos.add(remittanceOrderInfo);
        });
        return remittanceOrderInfos;
    }

    private RemittanceWorkOrder transToRemittanceWorkOrder(RemittanceStartReq remittanceStartReq, String taskNo, String workOrderNo) {
        String name = workOrderCommonService.getCorrectName(ParameterThreadLocal.getName());
        RemittanceStartReq.RemittanceAttachmentBo remittanceAttachmentBo = remittanceStartReq.getRemittanceAttachmentBo();
        List<RemittanceOrderBo> remittanceOrderBos = remittanceStartReq.getRemittanceOrderBos();
        int loanTimeSum = remittanceOrderBos.size();
        long loanAmountSum = remittanceOrderBos.stream().mapToLong(RemittanceOrderInfoAbs::getPrincipal).sum();
        List<RemittanceStartReq.RemittanceAttachmentBo.Certificate> certificates = remittanceAttachmentBo.getCertificates();
        RemittanceOrderBo remittanceOrderBo = remittanceOrderBos.get(0);
        return RemittanceWorkOrder.builder()
                .workOrderNo(workOrderNo)
                .assetId(remittanceOrderBo.getAssetId())
                .taskNo(taskNo)
                .dealType(remittanceAttachmentBo.getDealWithType())
                .dealExplain(remittanceAttachmentBo.getDealWithExplain())
                .dealReason(remittanceAttachmentBo.getDealWithReason())
                .certificate(JSON.toJSONString(certificates))
                .operator(name)
                .operatorDate(new Date())
                .taskStatus(WorkOrderStatusEnum.APPROVING.name())
                .bank(remittanceOrderBo.getBank())
                .loanTimeSum(loanTimeSum)
                .loanAmountSum(Math.toIntExact(loanAmountSum))
                .operatorDate(new Date())
                .build();
    }

    public void approveRecordByTaskNo(RemittanceDealWithBo remittanceDealWithBo) {
        remittanceWorkOrderRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo);

    }

    public void expireWorkOrder(RemittanceDealWithBo remittanceDealWithBo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        remittanceWorkOrderRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo);

        remittanceOrderInfoRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo, remittanceOrderStatusEnum);
    }

    public void rejectWorkOrder(RemittanceDealWithBo remittanceDealWithBo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        remittanceWorkOrderRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo);

        remittanceOrderInfoRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo, remittanceOrderStatusEnum);

    }

    public void successWorkOrder(RemittanceDealWithBo remittanceDealWithBo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        remittanceWorkOrderRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo);
        remittanceOrderInfoRepository.updateRecordByRemittanceDealWithBo(remittanceDealWithBo, remittanceOrderStatusEnum);
    }

    public void failWorkOrder(OrderReexChangeBo orderReexChangeBoResp, WorkOrderStatusEnum workOrderStatusEnum, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        RemittanceDealWithBo bo = RemittanceDealWithBo.builder()
                .taskNo(orderReexChangeBoResp.getBatchNo())
                .message(orderReexChangeBoResp.getMsg())
                .targetStatus(workOrderStatusEnum)
                .build();
        remittanceWorkOrderRepository.updateRecordByRemittanceDealWithBo(bo);

        remittanceOrderInfoRepository.updateRecordByRemittanceDealWithBo(RemittanceDealWithBo.builder().taskNo(orderReexChangeBoResp.getBatchNo()).build(), remittanceOrderStatusEnum);
    }

    public void failRemittanceOrderInfo(Map<String, String> failOrderMap, String taskNo, RemittanceOrderStatusEnum remittanceOrderStatusEnum) {
        for (Map.Entry<String, String> entry : failOrderMap.entrySet()) {
            remittanceOrderInfoRepository.fialRecord(entry.getKey(), entry.getValue(), taskNo, remittanceOrderStatusEnum);
        }
    }
}
