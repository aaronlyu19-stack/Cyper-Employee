package cn.caijiajia.accountingoperation.proxy;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.bo.FeeAccountBo;
import cn.caijiajia.accountingoperation.common.constants.AccountAdjustFeeTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.AccountAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.ReductionSignResultMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.constant.adjust.AutoAdjustStatusEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustAutoPlanMapper;
import cn.caijiajia.accountingoperation.repository.adjust.AccountAdjustHandleInfoRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustFeeAccountRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * date 2019/6/17
 * time 下午6:33
 *
 * @author lilongsheng
 */
@Slf4j
@Repository
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class AccountAdjustProxy {

    @Autowired
    private AccountAdjustFeeAccountRepository accountAdjustFeeAccountRepository;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AccountAdjustAutoPlanMapper accountAdjustAutoPlanMapper;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private AccountAdjustHandleInfoRepository accountAdjustHandleInfoRepository;

    private static final String WORK_ORDER_NO_LOCK_KEY = "ACCOUNTINGOPERATION:ACCOUNTADJUST:";

    private static final Set<String> NOT_FINISHED_WORK_STATUS = Sets.newHashSet(WorkOrderStatusEnum.APPROVING.name(), WorkOrderStatusEnum.PENDING.name(), WorkOrderStatusEnum.SUCCESS.name());
    private static final String DOING_TRANS_LOG_STATUS = WorkOrderLockEnum.DOING.name();

    public void saveAccountAdjustRecord(AccountAdjustBo accountAdjustBo) {
        saveAccountAdjustRecord(accountAdjustBo, null);
    }

    public void saveAccountAdjustRecord(AccountAdjustBo accountAdjustBo, AccountAdjustHandleInfo accountAdjustHandleInfo) {
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        accountAdjustWorkOrderRepository.insertRecord(accountAdjustWorkOrderInfo);

        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustBo.getAccountAdjustTransLogInfos();
        accountAdjustTransLogRepository.insertBatch(accountAdjustTransLogInfos);

        // 经办信息保存
        if(Objects.nonNull(accountAdjustHandleInfo)){
            accountAdjustHandleInfoRepository.save(accountAdjustHandleInfo);
        }

        List<AccountAdjustBo.AccountAdjustFeeAccountInfo> accountAdjustFeeAccountInfos = accountAdjustBo.getAccountAdjustFeeAccountInfos();
        if(CollectionUtils.isNotEmpty(accountAdjustFeeAccountInfos)){
            List<String> stagePlanNos = accountAdjustFeeAccountInfos.stream().map(AccountAdjustBo.AccountAdjustFeeAccountInfo::getStagePlanNo).collect(Collectors.toList());
            List<AccountAdjustFeeAccount> accountAdjustFeeAccounts = accountAdjustFeeAccountRepository.queryRecordByStagePlanNos(stagePlanNos);
            if (CollectionUtils.isEmpty(accountAdjustFeeAccounts)) {
                accountAdjustFeeAccountRepository.batchInsert(accountAdjustFeeAccountInfos);
            } else {
                List<String> existStagePlanNos = accountAdjustFeeAccounts.stream().map(AccountAdjustFeeAccount::getStagePlanNo).collect(Collectors.toList());
                stagePlanNos.removeAll(existStagePlanNos);
                List<AccountAdjustBo.AccountAdjustFeeAccountInfo> updateRecords = accountAdjustFeeAccountInfos.stream().filter(v -> existStagePlanNos.contains(v.getStagePlanNo())).collect(Collectors.toList());
                List<AccountAdjustBo.AccountAdjustFeeAccountInfo> insertRecords = accountAdjustFeeAccountInfos.stream().filter(v -> stagePlanNos.contains(v.getStagePlanNo())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(updateRecords)) {
                    accountAdjustFeeAccountRepository.updateRecordByStagePlanNos(updateRecords);
                }
                if (CollectionUtils.isNotEmpty(insertRecords)) {
                    accountAdjustFeeAccountRepository.batchInsert(insertRecords);
                }
            }
        }

        // 判断是否需要插入自动调增计划表
        int expireDayAutoAdjust = IntegerUtil.nullToZeroInt(accountAdjustWorkOrderInfo.getExpireDayAutoAdjust());
        // 调账方向
        String adjustDirection = accountAdjustWorkOrderInfo.getAdjustDirection();
        // 是调减
        boolean isDown = AccountAdjustTypeEnum.DOWN.name().equals(adjustDirection);
        log.info("adjustDirection = {}, isDown = {}", adjustDirection, isDown);
        if(expireDayAutoAdjust > 0 && isDown){
            log.info("expireDayAutoAdjust = {}", expireDayAutoAdjust);
            Date currentDateZero = DateUtil.getCurrentDateZero(expireDayAutoAdjust);
            AccountAdjustAutoPlan accountAdjustAutoPlan = new AccountAdjustAutoPlan();
            accountAdjustAutoPlan.setWorkOrderNo(accountAdjustWorkOrderInfo.getWorkOrderNo());
            accountAdjustAutoPlan.setAutoWorkOrderNo("");
            accountAdjustAutoPlan.setAutoAdjustStatus(AutoAdjustStatusEnum.INIT.getValue());
            accountAdjustAutoPlan.setAutoDate(currentDateZero);
            accountAdjustAutoPlanMapper.insertSelective(accountAdjustAutoPlan);
            log.info("插入自动调账计划表成功");
        }
    }

    public AccountAdjustBo.AccountAdjustWorkOrderInfo queryWorkOrderRecoredByTaskNo(String taskNo) {
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByTaskNo(taskNo);
        if (Objects.isNull(order)) {
            return null;
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = new AccountAdjustBo.AccountAdjustWorkOrderInfo();
        BeanUtils.copyProperties(order, accountAdjustWorkOrderInfo);
        accountAdjustWorkOrderInfo.setStageOrderNo(order.getOrderNo());
        accountAdjustWorkOrderInfo.setExtend(order.getExtend());
        accountAdjustWorkOrderInfo.setWorkOrderStatusEnum(EnumUtils.getEnum(WorkOrderStatusEnum.class, order.getStatus()));
//        return AccountAdjustBo.AccountAdjustWorkOrderInfo.builder()
//                .workOrderNo(order.getWorkOrderNo())
//                .build();
        return accountAdjustWorkOrderInfo;
    }

    public AccountAdjustBo.AccountAdjustWorkOrderInfo queryWorkOrderRecoredByWorkOrderNo(String workOrderNo) {
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
        if (Objects.isNull(order)) {
            return null;
        }
        return AccountAdjustBo.AccountAdjustWorkOrderInfo.builder()
                .workOrderNo(order.getWorkOrderNo())
                .bizSerial(order.getBizSerial())
                .uid(order.getUid())
                .systemSource(order.getSystemSource())
                .workOrderStatusEnum(EnumUtils.getEnum(WorkOrderStatusEnum.class, order.getStatus()))
                .busiType(order.getBusiType())
                .busiExtend(order.getBusiExtend())
                .build();
    }

    public AccountAdjustBo.AccountAdjustWorkOrderInfo queryWorkOrderRecoredByWorkOrderNoNew(String workOrderNo) {
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
        if (Objects.isNull(order)) {
            return null;
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = new AccountAdjustBo.AccountAdjustWorkOrderInfo();
        BeanUtils.copyProperties(order, accountAdjustWorkOrderInfo);
        accountAdjustWorkOrderInfo.setStageOrderNo(order.getOrderNo());
        accountAdjustWorkOrderInfo.setExtend(order.getExtend());
        accountAdjustWorkOrderInfo.setWorkOrderStatusEnum(EnumUtils.getEnum(WorkOrderStatusEnum.class, order.getStatus()));
        return accountAdjustWorkOrderInfo;
    }



    public List<AccountAdjustBo.AccountAdjustTransLogInfo> queryTransLogRecoredByWorkOrderNo(String workOrderNo) {
        List<AccountAdjustTransLog> accountAdjustTransLogs = accountAdjustTransLogRepository.queryTransLogRecoredByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isEmpty(accountAdjustTransLogs)) {
            return null;
        }
        List<AccountAdjustBo.AccountAdjustTransLogInfo> infos = Lists.newArrayList();
        accountAdjustTransLogs.forEach(v -> {
            AccountAdjustBo.AccountAdjustTransLogInfo info = new AccountAdjustBo.AccountAdjustTransLogInfo();
            BeanUtils.copyProperties(v, info);
            info.setWorkOrderLockEnum(EnumUtils.getEnum(WorkOrderLockEnum.class, v.getStatus()));
            infos.add(info);
        });
        return infos;
    }

    public void rejectWorkOrder(String workOrderNo, String auditor, String rejectReason) {
        notFinishedWorkOrder(workOrderNo);
        accountAdjustWorkOrderRepository.updateRecord(workOrderNo, auditor, rejectReason, WorkOrderStatusEnum.REJECTED, null);
        accountAdjustHandleInfoRepository.updateRecord(workOrderNo, WorkOrderStatusEnum.REJECTED);
    }

    public void endWorkOrder(String workOrderNo, String oldStatus,WorkOrderStatusEnum updateWorkOrderStatusEnum,
                             String errorMsg) {
        notFinishedWorkOrder(workOrderNo);
        accountAdjustWorkOrderRepository.updateAdjustStatus(workOrderNo,
                oldStatus, updateWorkOrderStatusEnum, errorMsg);
        accountAdjustHandleInfoRepository.updateRecord(workOrderNo, updateWorkOrderStatusEnum);

    }


    public void notFinishedWorkOrder(String workOrderNo) {
        notFinishedWorkOrder(workOrderNo, null);
    }

    public void notFinishedWorkOrder(String workOrderNo, String orderNo) {
        String workOrderNoKey = WORK_ORDER_NO_LOCK_KEY + workOrderNo;
        try {
            distributedLock.lock(workOrderNoKey);
            AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
            if (Objects.isNull(accountAdjustWorkOrderInfo)) {
                throw new CjjClientException(12001, "根据工单号找不到对应工单信息，请核对工单号");
            }
            if (!NOT_FINISHED_WORK_STATUS.contains(accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name())) {
                log.info("工单已经是终态，无须重复操作，工单号:{}", workOrderNo);
                return;
            }
            List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = queryTransLogRecoredByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(accountAdjustTransLogInfos)) {
                log.warn("调账流水为空，请核对，工单号:{}", workOrderNo);
                return;
            }
            List<AccountAdjustBo.AccountAdjustTransLogInfo> finishedStatus = accountAdjustTransLogInfos.stream().filter(v -> !StringUtils.equals(v.getWorkOrderLockEnum().name(), DOING_TRANS_LOG_STATUS)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(finishedStatus)) {
                log.info("工单流水已经是终态，无须重复操作，工单号:{}", workOrderNo);
                return;
            }

//            Map<String, List<FeeAccountBo>> planFeeAdjustDetailMap = getPlanFeeAdjustDetailMap(accountAdjustTransLogInfos);
            accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.FAIL, orderNo);
//            accountAdjustFeeAccountRepository.updateAdjustFailRecord(planFeeAdjustDetailMap);
        } finally {
            distributedLock.unlock(workOrderNoKey);
        }
    }

    public void expireWorkOrder(String workOrderNo, String auditor, String message) {
        notFinishedWorkOrder(workOrderNo);
        accountAdjustWorkOrderRepository.updateRecord(workOrderNo, auditor, null, WorkOrderStatusEnum.EXPIRED, message);
        accountAdjustHandleInfoRepository.updateRecord(workOrderNo, WorkOrderStatusEnum.EXPIRED);
    }

    private Map<String, List<FeeAccountBo>> getPlanFeeAdjustDetailMap(List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos) {
        Map<String, List<FeeAccountBo>> feeAccountBoMap = Maps.newHashMap();
        for (AccountAdjustBo.AccountAdjustTransLogInfo log : accountAdjustTransLogInfos) {
            List<FeeAccountBo> feeAccountBos = Lists.newArrayList();
            FeeAccountBo feeAccountBoFee = FeeAccountBo.builder()
                    .accountAdjustFeeTypeEnum(AccountAdjustFeeTypeEnum.FEE)
                    .direction(log.getFeeDirection())
                    .amount(log.getFee())
                    .build();

            FeeAccountBo feeAccountBoInterest = FeeAccountBo.builder()
                    .accountAdjustFeeTypeEnum(AccountAdjustFeeTypeEnum.INTEREST)
                    .direction(log.getInterestDirection())
                    .amount(log.getInterest())
                    .build();

            FeeAccountBo feeAccountBoLateFee = FeeAccountBo.builder()
                    .accountAdjustFeeTypeEnum(AccountAdjustFeeTypeEnum.LATE_FEE)
                    .direction(log.getLateFeeDirection())
                    .amount(log.getLateFee())
                    .build();

            FeeAccountBo feeAccountBoWarrantyFee = FeeAccountBo.builder()
                    .accountAdjustFeeTypeEnum(AccountAdjustFeeTypeEnum.WARRANTY_FEE)
                    .direction(log.getWarrantyFeeDirection())
                    .amount(log.getWarrantyFee())
                    .build();

            FeeAccountBo feeAccountBoEarlySettle = FeeAccountBo.builder()
                    .accountAdjustFeeTypeEnum(AccountAdjustFeeTypeEnum.EARLY_SETTLE_FEE)
                    .direction(log.getFeeDirection())
                    .amount(log.getEarlySettle())
                    .build();

            feeAccountBos.add(feeAccountBoFee);
            feeAccountBos.add(feeAccountBoLateFee);
            feeAccountBos.add(feeAccountBoWarrantyFee);
            feeAccountBos.add(feeAccountBoInterest);
            feeAccountBos.add(feeAccountBoEarlySettle);
            feeAccountBoMap.put(log.getStagePlanNo(), feeAccountBos);
        }
        return feeAccountBoMap;
    }

    public void updateRecord(String taskNo, AccountAdjustBo accountAdjustBo, WorkOrderStatusEnum workOrderStatusEnum) {
        String workOrderNo = accountAdjustBo.getAccountAdjustWorkOrderInfo().getWorkOrderNo();
        updateAccountAdjustWorkOrder(taskNo, workOrderNo, workOrderStatusEnum);
        if (StringUtils.isBlank(taskNo)) {
            // 表明发单异常：解锁AO的分期锁，算费表金额恢复，工单状态改为异常
            Map<String, List<FeeAccountBo>> planFeeAdjustDetailMap = getPlanFeeAdjustDetailMap(accountAdjustBo.getAccountAdjustTransLogInfos());
            accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.FAIL);
            accountAdjustFeeAccountRepository.updateAdjustFailRecord(planFeeAdjustDetailMap);
        }
    }

    /**
     * 客户维度
     * @param taskNo
     * @param accountAdjustBo
     * @param workOrderStatusEnum
     */
    public void updateRecordByCustomer(String taskNo, AccountAdjustBo accountAdjustBo, WorkOrderStatusEnum workOrderStatusEnum) {
        String workOrderNo = accountAdjustBo.getAccountAdjustWorkOrderInfo().getWorkOrderNo();
        updateAccountAdjustWorkOrder(taskNo, workOrderNo, workOrderStatusEnum);
        updateAccountAdjustWorkOrderByCustomer(taskNo, workOrderNo, workOrderStatusEnum);
        if (StringUtils.isBlank(taskNo)) {
            // 表明发单异常：解锁AO的分期锁，算费表金额恢复，工单状态改为异常
//            Map<String, List<FeeAccountBo>> planFeeAdjustDetailMap = getPlanFeeAdjustDetailMap(accountAdjustBo.getAccountAdjustTransLogInfos());
            accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.FAIL);
//            accountAdjustFeeAccountRepository.updateAdjustFailRecord(planFeeAdjustDetailMap);
        }
    }


    private void updateAccountAdjustWorkOrder(String taskNo, String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum) {
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = AccountAdjustBo.AccountAdjustWorkOrderInfo.builder()
                .taskNo(taskNo)
                .workOrderNo(workOrderNo)
                .workOrderStatusEnum(workOrderStatusEnum)
                .build();
        accountAdjustWorkOrderRepository.updateRecord(workOrderInfo);
    }

    private void updateAccountAdjustWorkOrderByCustomer(String taskNo, String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum) {
        AccountAdjustHandleInfo accountAdjustHandleInfo = accountAdjustHandleInfoRepository.buildAccountAdjustHandleInfo(taskNo, workOrderStatusEnum);
        accountAdjustHandleInfoRepository.update(accountAdjustHandleInfo, workOrderNo);
    }


    /**
     * 更新记录
     * @param workOrderNo 工单号
     * @param workOrderStatusEnum 工单状态
     * @param taskNo BPM工单号
     */
    public void updateRecordByWorkOrderNo(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum,String taskNo) {
        //更新工单表
        AccountAdjustWorkOrder accountAdjustWorkOrder = new AccountAdjustWorkOrder();
        if(workOrderStatusEnum != null){
            accountAdjustWorkOrder.setStatus(workOrderStatusEnum.name());
        }
        accountAdjustWorkOrder.setTaskNo(taskNo);
        accountAdjustWorkOrderRepository.updateRecordWithWorkerOrderNo(workOrderNo,accountAdjustWorkOrder);
        //更新经办表
        AccountAdjustHandleInfo accountAdjustHandleInfo = new  AccountAdjustHandleInfo();
        if(workOrderStatusEnum != null){
            accountAdjustHandleInfo.setStatus(workOrderStatusEnum.name());
        }
        accountAdjustHandleInfo.setTaskNo(taskNo);
        accountAdjustHandleInfoRepository.update(accountAdjustHandleInfo, workOrderNo);
    }

    public List<AccountAdjustBo.AccountAdjustFeeAccountInfo> queryFeeRecordByStagePlanNos(List<String> stagePlanNos) {
        List<AccountAdjustFeeAccount> accountAdjustFeeAccounts = accountAdjustFeeAccountRepository.queryRecordByStagePlanNos(stagePlanNos);
        if (CollectionUtils.isEmpty(accountAdjustFeeAccounts)) {
            return new ArrayList<>();
        }
        return accountAdjustFeeAccounts.stream().map(v -> {
            AccountAdjustBo.AccountAdjustFeeAccountInfo accountAdjustFeeAccountInfo = new AccountAdjustBo.AccountAdjustFeeAccountInfo();
            BeanUtils.copyProperties(v, accountAdjustFeeAccountInfo);
            return accountAdjustFeeAccountInfo;
        }).collect(Collectors.toList());
    }

    public AccountAdjustOrderReq transToAccountAdjustOrderReq(CallbackFlowplusReq callbackFlowplusReq, List<AccountAdjustTransLog> accountAdjustTransLogs) {
        AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
        accountAdjustOrderReq.setAdjustSerial(callbackFlowplusReq.getWorkOrderNo());
        accountAdjustOrderReq.setOrderNo(accountAdjustTransLogs.get(0).getStageOrderNo());
        List<AccountAdjustOrderReq.AdjustPlan> adjustPlans = Lists.newArrayList();
        for (AccountAdjustTransLog v : accountAdjustTransLogs) {
            AccountAdjustOrderReq.AdjustPlan adjustPlan = new AccountAdjustOrderReq.AdjustPlan();
            adjustPlan.setStagePlanNo(v.getStagePlanNo());
            List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = Lists.newArrayList();
            AccountAdjustOrderDirectionEnum directionEnum = EnumUtils.getEnum(AccountAdjustOrderDirectionEnum.class, v.getFeeDirection());
            buildAdjustDetails(ComponentsEnum.FEE, v.getFee(), directionEnum, adjustDetails);
            buildAdjustDetails(ComponentsEnum.LATE_FEE, v.getLateFee(), directionEnum, adjustDetails);
            buildAdjustDetails(ComponentsEnum.INTEREST, v.getInterest(), directionEnum, adjustDetails);
            buildAdjustDetails(ComponentsEnum.WARRANTY_FEE, v.getWarrantyFee(), directionEnum, adjustDetails);
            buildAdjustDetails(ComponentsEnum.EARLY_SETTLE_FEE, v.getEarlySettle(), directionEnum, adjustDetails);
            adjustPlan.setAdjustDetails(adjustDetails);
            adjustPlans.add(adjustPlan);
        }
        adjustPlans.removeIf(v -> CollectionUtils.isEmpty(v.getAdjustDetails()));
        accountAdjustOrderReq.setPlanList(adjustPlans);
        return accountAdjustOrderReq;
    }

    private void buildAdjustDetails(ComponentsEnum componentsEnum, Integer amount, AccountAdjustOrderDirectionEnum
            accountAdjustOrderDirectionEnum, List<AccountAdjustOrderReq.AdjustDetail> adjustDetails) {
        if (amount == null || amount == 0) {
            return;
        }
        AccountAdjustOrderReq.AdjustDetail adjustDetail = new AccountAdjustOrderReq.AdjustDetail();
        adjustDetail.setComponents(componentsEnum);
        adjustDetail.setAmount(amount);
        adjustDetail.setDirection(accountAdjustOrderDirectionEnum);
        adjustDetails.add(adjustDetail);
    }

    public void accountAdjustFailUpdate(String workOrderNo) {
        notFinishedWorkOrder(workOrderNo);
    }

    public void updateAccountAdjustFinished(String workOrderNo,
                                            String oldStatus,WorkOrderStatusEnum updateWorkOrderStatusEnum,
                                            int adjustSuccessAmt,
                                            String errorMsg) {
        // 更新工单状态
        accountAdjustWorkOrderRepository.updateAdjustStatus(workOrderNo,
                oldStatus, updateWorkOrderStatusEnum, errorMsg);
        accountAdjustHandleInfoRepository.updateAdjustAmountStatus(workOrderNo,
                oldStatus, updateWorkOrderStatusEnum,
                adjustSuccessAmt);
    }


    public void updateAccountAdjustWorkOrderWithSuccess(String workOrderNo, String auditor,WorkOrderStatusEnum workOrderStatusEnum) {
        accountAdjustWorkOrderRepository.updateRecord(workOrderNo, auditor, null, workOrderStatusEnum, null);
        accountAdjustHandleInfoRepository.updateRecord(workOrderNo, workOrderStatusEnum);
    }

    public void updateAccountAdjustWorkOrderWithCallbackFlowplusReq(String workOrderNo, CallbackFlowplusReq callbackFlowplusReq) {
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();
        record.setBusiExtend(JSON.toJSONString(callbackFlowplusReq));
        accountAdjustWorkOrderRepository.updateRecordWithWorkerOrderNo(workOrderNo, record);
    }


    public void updateAccountAdjustWorkOrderWithReductionSignResult(String workOrderNo, ReductionSignResultMsg message) {
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();
        record.setBusiExtend(JSON.toJSONString(message));
        accountAdjustWorkOrderRepository.updateRecordWithWorkerOrderNo(workOrderNo, record);
    }
}
