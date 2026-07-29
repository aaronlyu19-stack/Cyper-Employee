package cn.caijiajia.accountingoperation.service.adjust;

import cn.caijiajia.accountingoperation.bo.adjust.AccountAdjustOrderResultBo;
import cn.caijiajia.accountingoperation.bo.adjust.AutoAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.AccountAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.StagePlanStatusEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AutoAdjustStatusEnum;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlan;
import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlanExample;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustAutoPlanMapper;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 自动调账计划-service
 * @author: xiajiyun
 * @createDate: 2022-03-15 5:32 下午
 */
@Slf4j
@Service
public class AccountAdjustAutoPlanService {

    @Autowired
    private AccountAdjustAutoPlanMapper accountAdjustAutoPlanMapper;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;
    @Autowired
    private AccountAdjustService accountAdjustService;
    @Autowired
    private TnqBillClientProxy billClientProxy;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;


    /**
     * 查询需要处理的数据 - job
     *
     * @param limit
     * @return
     */
    public List<AccountAdjustAutoPlan> selectHandleStatus(int limit) {
        // 当月开始日期
        Date startDate = DateUtil.getStartDateTimeOfMonth(new Date()).toDate();
        // 获取非终态
        List<String> notFinalStatus = AutoAdjustStatusEnum.getNotFinalStatus();
        AccountAdjustAutoPlanExample example = new AccountAdjustAutoPlanExample();
        AccountAdjustAutoPlanExample.Criteria criteria = example.createCriteria();
        criteria.andAutoDateLessThanOrEqualTo(DateUtil.getCurrentByFormat());
        criteria.andAutoAdjustStatusIn(notFinalStatus);
        AccountAdjustAutoPlanExample.Criteria criteria1 = example.createCriteria();
        criteria1.andCreatedAtLessThan(startDate);
        criteria1.andAutoAdjustStatusIn(notFinalStatus);
        example.or(criteria1);
        example.setOrderByClause("updated_at desc");
        PageHelper.startPage(1, limit, false);
        return accountAdjustAutoPlanMapper.selectByExample(example);
    }

    /**
     * 处理需要调整的订单分期
     */
    public void processSelectHandleStatus(AccountAdjustAutoPlan bo) {
        String workOrderNo = bo.getWorkOrderNo();
        log.info("源调账工单号 = {}", workOrderNo);
        // 查询老的调减工单号并检查状态
        AccountAdjustWorkOrder oldAdjustWorkOrder = queryAndCheckStatus(workOrderNo);
        // AO已经调减的分期信息对象
        List<AccountAdjustTransLog> accountAdjustTransLogslist = getDownAdjustTransLog(workOrderNo);

        //调账结果列表
        List<AutoAdjustBo> resultNew = Lists.newArrayList();
        // 获取已调减订单号,分期号列表
        List<String> orderNoCollect = accountAdjustTransLogslist.stream().map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
        List<String> reducePlanNos = accountAdjustTransLogslist.stream().map(AccountAdjustTransLog::getStagePlanNo).distinct().collect(Collectors.toList());
        // 查询loancore订单信息
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(accountAdjustTransLogslist.get(0).getUid(), orderNoCollect, RangeType.T);
        // 获取已结清的分期
        List<String> payOffList = getPayOff(byUidBillsV2);
        List<String> repaySuccPlanNos = getRepaySuccessPlanNos(reducePlanNos, payOffList);
        // 调账订单分期筛选收集哪些分期已经结清，如果工单的分期已经全部结清，结束流程
        boolean isSettle = handleTermSettleByStatus(payOffList, reducePlanNos, repaySuccPlanNos);
        if (isSettle) {
            AccountAdjustAutoPlan record = new AccountAdjustAutoPlan();
            record.setId(bo.getId());
            record.setAutoAdjustStatus(AutoAdjustStatusEnum.REPAY_SUCCESS.getValue());
            accountAdjustAutoPlanMapper.updateByPrimaryKeySelective(record);
            return;
        }
        // 组装参数与校验
        Map<String, LoanInfoNewItemFeignV2> orderMap = byUidBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        // 重新过滤掉已经结清的分期
        accountAdjustTransLogslist.removeIf(accountAdjustTransLog -> CollectionUtils.isNotEmpty(payOffList) && payOffList.contains(accountAdjustTransLog.getStagePlanNo()));
        // 过滤已经打预出让和出让的分期
        this.filterTagStatus(accountAdjustTransLogslist, orderMap);
        List<AutoAdjustBo> errorResult = Lists.newArrayList();
        List<AccountAdjustTransLog> adjustUpTransLogInfoList = Lists.newArrayList();
        // 自动调增工单号
        String autoWorkOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST);
        bo.setAutoWorkOrderNo(autoWorkOrderNo);
        Map<String, List<AccountAdjustTransLog>> accountAdjustTransLogMap = accountAdjustTransLogslist.stream().collect(Collectors.groupingBy(AccountAdjustTransLog::getStageOrderNo));
        for (Map.Entry<String, List<AccountAdjustTransLog>> entry : accountAdjustTransLogMap.entrySet()) {
            String orderNo = entry.getKey();
            List<AccountAdjustTransLog> accountAdjustTransLogs = entry.getValue();
            try {
                // 检查分期和订单是否在调账中
                AutoAdjustBo autoAdjustBo = validateAdjustDoing(orderNo, accountAdjustTransLogs);
                if(autoAdjustBo != null) {
                    errorResult.add(autoAdjustBo);
                    continue;
                }
                // 组装入库的调增明细log
                List<AccountAdjustTransLog> accountAdjustTransLogInfos = accountAdjustTransLogRepository.buildAccountAdjustTransLog(accountAdjustTransLogs, orderMap.get(orderNo), autoWorkOrderNo);
                adjustUpTransLogInfoList.addAll(accountAdjustTransLogInfos);
            } catch (Exception e) {
                log.warn("组装参数与校验异常，orderNo = {}, ", orderNo, e);
                errorResult.add(runException(accountAdjustTransLogs, orderNo, e.getMessage()));
            }
        }
        doAdjustErrorResult(errorResult, adjustUpTransLogInfoList);
        // 调增工单记录和调增分期明细落表
        saveAdjustData(adjustUpTransLogInfoList, oldAdjustWorkOrder, autoWorkOrderNo);

        //按订单维度发起调账
        String adjustSerial = UUID.randomUUID().toString();
        Map<String, List<AccountAdjustTransLog>> autoUpAdjustList = adjustUpTransLogInfoList.stream().collect(Collectors.groupingBy(AccountAdjustTransLog::getStageOrderNo));
        for (Map.Entry<String, List<AccountAdjustTransLog>> entry : autoUpAdjustList.entrySet()) {
            AutoAdjustBo autoAdjustBo = handleUp(bo, entry.getValue(), autoWorkOrderNo, adjustSerial);
            resultNew.add(autoAdjustBo);
        }
        // 更新自动调增结果
        updateAutoAdjustResult(bo, reducePlanNos, repaySuccPlanNos, resultNew, autoWorkOrderNo);
    }

    /**
     *  调账明细排除已经打了预出让和出让的分期
     * @param accountAdjustTransLogslist
     * @param orderMap
     */
    private void filterTagStatus(List<AccountAdjustTransLog> accountAdjustTransLogslist, Map<String, LoanInfoNewItemFeignV2> orderMap) {
        if (CollectionUtils.isNotEmpty(accountAdjustTransLogslist)) {
            accountAdjustTransLogslist.removeIf(accountAdjustTransLog -> {
                    LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderMap.get(accountAdjustTransLog.getStageOrderNo());
                    return ((StringUtils.isNotEmpty(loanInfoNewItemFeignV2.getHandleTagType()) && StringUtils.equals(loanInfoNewItemFeignV2.getHandleTagType(), TagTypeEnum.SOLD.name()))
                            || (StringUtils.isNotEmpty(loanInfoNewItemFeignV2.getProcessTagType()) && StringUtils.equals(loanInfoNewItemFeignV2.getProcessTagType(), TagTypeEnum.PRE_SOLD.name())));
                });
        }
    }

    private List<String> getRepaySuccessPlanNos(List<String> reducePlanNos, List<String> payOffList) {
        // 约定期内还款成功的分期
        List<String> repaySuccessList = Lists.newArrayList();
        for (String plan : reducePlanNos) {
            if (payOffList.contains(plan)) {
                repaySuccessList.add(plan);
            }
        }
        return repaySuccessList;
    }

    /**
     * 异常信息构建
     * @param accountAdjustTransLogs
     * @param orderNo
     * @param errMsg
     * @return
     */
    private AutoAdjustBo runException(List<AccountAdjustTransLog> accountAdjustTransLogs, String orderNo, String errMsg) {
        AutoAdjustBo autoAdjustBo = new AutoAdjustBo();
        List<String> collect = accountAdjustTransLogs.stream().map(AccountAdjustTransLog::getStagePlanNo).distinct().collect(Collectors.toList());
        autoAdjustBo.setFailList(collect);
        autoAdjustBo.setErrorMsg(String.format("组装参数与校验异常，orderNo = %s, %s", orderNo, errMsg));
        return autoAdjustBo;
    }

    /**
     * 校验订单是否调账中
     * @param orderNo
     * @param accountAdjustTransLogs
     * @return
     */
    private AutoAdjustBo validateAdjustDoing(String orderNo, List<AccountAdjustTransLog> accountAdjustTransLogs) {
        AutoAdjustBo autoAdjustBo = null;
        // 检查分期和订单是否在调账中
        int count = accountAdjustTransLogRepository.selectAccountAdjustTransLogByStatus(orderNo, WorkOrderLockEnum.DOING.getBizName());
        if (count > 0) {
            log.warn("{},该订单正在调账中，不能再进行系统调增！", orderNo);
            autoAdjustBo = new AutoAdjustBo();
            List<String> collect = accountAdjustTransLogs.stream().map(AccountAdjustTransLog::getStagePlanNo).distinct().collect(Collectors.toList());
            autoAdjustBo.setFailList(collect);
            autoAdjustBo.setErrorMsg(orderNo + "调增失败，该订单正在调账中，不能再进行调账");
        }
        return autoAdjustBo;
    }

    /**
     * 调账错误结果处理
     * @param errorResult
     * @param adjustTransLogInfoList
     */
    private void doAdjustErrorResult(List<AutoAdjustBo> errorResult, List<AccountAdjustTransLog> adjustTransLogInfoList) {
        String errorMsg = "";
        if (CollectionUtils.isNotEmpty(errorResult)) {
            List<String> collect = errorResult.stream().map(AutoAdjustBo::getErrorMsg)
                    .collect(Collectors.toList());
            errorMsg = JSON.toJSONString(collect);
        }
        if (CollectionUtils.isEmpty(adjustTransLogInfoList)) {
            if (StringUtils.isNotBlank(errorMsg)) {
                throw new CjjClientException(9999, errorMsg);
            }
            throw new CjjClientException(9999, "无调增对象");
        }
    }

    /**
     * 获取调减成功分期明细记录
     * @param workOrderNo
     */
    private List<AccountAdjustTransLog> getDownAdjustTransLog(String workOrderNo) {
        List<AccountAdjustTransLog> accountAdjustTransLogslist = accountAdjustTransLogRepository.selectInfoList(workOrderNo, WorkOrderLockEnum.SUCCESS);
        if (CollectionUtils.isEmpty(accountAdjustTransLogslist)) {
            log.warn("源调账工单号 = {}, 调账分期明细不存在或状态错误", workOrderNo);
            throw new CjjClientException(9999, "调账分期明细不存在或状态错误");
        }
        // 过滤调减为0的分期
        accountAdjustTransLogslist.removeIf(accountAdjustTransLog -> getDownAmount(accountAdjustTransLog) < 1);
        if (CollectionUtils.isEmpty(accountAdjustTransLogslist)) {
            log.warn("源调账工单号 = {}, 调账分期明细不存在", workOrderNo);
            throw new CjjClientException(9999, "调账分期明细不存在");
        }
        return accountAdjustTransLogslist;
    }

    /**
     * 更新自动调增结果
     */
    private void updateAutoAdjustResult(AccountAdjustAutoPlan bo,
                                        List<String> downPlanList,
                                        List<String> repaySuccessList,
                                        List<AutoAdjustBo> result,
                                        String autoWorkOrder) {
        log.info("原工单号 = {}, result = {}, ", bo.getAutoWorkOrderNo(), JSON.toJSONString(result));
        // 工单里已经调减的分期
        int downPlanListSize = getCollectionSize(downPlanList);
        // 约定期内还款成功的分期
        int repaySuccessListSize = getCollectionSize(repaySuccessList);
        // 系统自动调增成功的分期
        List<String> adjustSuccessList = result.stream().map(AutoAdjustBo::getAdjustSuccessList)
                .filter(CollectionUtils::isNotEmpty).flatMap(Collection::stream).collect(Collectors.toList());
        int adjustSuccessListSize = getCollectionSize(adjustSuccessList);
        // 系统自动调增失败的分期
        List<String> failList = result.stream().map(AutoAdjustBo::getFailList)
                .filter(CollectionUtils::isNotEmpty).flatMap(Collection::stream).collect(Collectors.toList());
        int failListSize = getCollectionSize(failList);
        // 调增失败原因
        String errorMsg = result.stream().map(AutoAdjustBo::getErrorMsg)
                .filter(StringUtils::isNotBlank).collect(Collectors.joining(","));
        log.info("原工单号 = {}, downPlanListSize = {}, repaySuccessListSize = {}, adjustSuccessListSize = {}, failListSize ={}",
                bo.getAutoWorkOrderNo(), downPlanListSize, repaySuccessListSize, adjustSuccessListSize, failListSize);
        // 状态转换
        AutoAdjustStatusEnum autoAdjustStatusEnum = AutoAdjustStatusEnum.FAIL;
        if (downPlanListSize == adjustSuccessListSize) {
            // 系统自动调增成功
            autoAdjustStatusEnum = AutoAdjustStatusEnum.SUCCESS;
        } else if (downPlanListSize == repaySuccessListSize) {
            // 约定期内还款成功
            autoAdjustStatusEnum = AutoAdjustStatusEnum.REPAY_SUCCESS;
        }else if(downPlanListSize > adjustSuccessListSize && adjustSuccessListSize >0){
            autoAdjustStatusEnum = AutoAdjustStatusEnum.PART_SUCCESS;
        }

        log.info("源工单号 = {}, 自动调增工单号 = {}， 调增结果 = {}", bo.getWorkOrderNo(), autoWorkOrder, JSON.toJSONString(autoAdjustStatusEnum));
        // 更新AdjustTransLog表状态
        updateAdjustTransLogStatusByPlan(result, autoWorkOrder);
        // 转换WorkOrderStatusEnum状态
        WorkOrderStatusEnum workOrderStatusEnum = convertWorkOrderStatusEnum(autoAdjustStatusEnum);
        // 更新account_adjust_work_order工单表状态
        accountAdjustWorkOrderRepository.updatetAccountAdjustWorkOrderStatus(autoWorkOrder, workOrderStatusEnum);
        if (!AutoAdjustStatusEnum.FAIL.matches(autoAdjustStatusEnum)) {
            log.info("调用loancore自动调增成功，更新状态...");
            // 更新account_adjust_auto_plan状态
            updateAccountAdjustAutoPlanStatus(bo.getId(),
                    autoWorkOrder,
                    autoAdjustStatusEnum,
                    null,
                    StringUtils.left(errorMsg, 255));

        } else {
            log.warn("调用loancore自动调增失败,更新状态...");
            LogMonitorUtils.logMonitor(AoLogMonitorEnum.ACCOUNT_ADJUST_AUTO_PLAN);
            // 更新account_adjust_auto_plan状态
            updateAccountAdjustAutoPlanStatus(bo.getId(),
                    autoWorkOrder,
                    autoAdjustStatusEnum,
                    null,
                    StringUtils.left(errorMsg, 255));
        }
    }

    private int getCollectionSize(List<String> list){
        return CollectionUtils.isNotEmpty(list) ? list.size() : 0;
    }


    /**
     * 更新AdjustTransLog表状态
     *
     * @param result
     */
    private void updateAdjustTransLogStatusByPlan(List<AutoAdjustBo> result, String autoWorkOrder) {
        // 系统自动调增成功的分期
        List<String> adjustSuccessList = Lists.newArrayList();
        // 系统自动调增失败的分期
        List<String> failList = Lists.newArrayList();
        for (AutoAdjustBo autoAdjustBo : result) {
            if (CollectionUtils.isNotEmpty(autoAdjustBo.getAdjustSuccessList())) {
                adjustSuccessList.addAll(autoAdjustBo.getAdjustSuccessList());
            }
            if (CollectionUtils.isNotEmpty(autoAdjustBo.getFailList())) {
                failList.addAll(autoAdjustBo.getFailList());
            }

        }
        if (CollectionUtils.isNotEmpty(adjustSuccessList)) {
            // 更新 account_adjust_trans_log 表状态
            accountAdjustTransLogRepository.updatAdjustTransLogStatusByPlan(autoWorkOrder, adjustSuccessList,
                    WorkOrderLockEnum.DOING, WorkOrderLockEnum.SUCCESS);
        }
        // 系统自动调增失败的分期
        if (CollectionUtils.isNotEmpty(failList)) {
            // 更新 account_adjust_trans_log 表状态
            accountAdjustTransLogRepository.updatAdjustTransLogStatusByPlan(autoWorkOrder, failList,
                    WorkOrderLockEnum.DOING, WorkOrderLockEnum.FAIL);
        }
    }


    /**
     * 查询工单号并检查状态
     *
     * @param workOrderNo 源工单号
     * @return
     */
    private AccountAdjustWorkOrder queryAndCheckStatus(String workOrderNo) {
        // 查询工单信息
        AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkInfo(workOrderNo, AccountAdjustTypeEnum.DOWN);
        String status = accountAdjustWorkOrder.getStatus();
        if (WorkOrderStatusEnum.SUCCESS_STATUS.contains(status)) {
            return accountAdjustWorkOrder;
        }
        // 异常描述不要随便更改，因为ADB里有对异常描述做监控，更改后也要和指标同步修改
        throw new CjjClientException(9999, String.format("源工单号 = %s, 状态 = %s, 非成功终态，系统终止自动调增",
                workOrderNo, status));
    }

    /**
     * 调账订单分期筛选，哪些分期已经结清，如果工单的分期已经全部结清，结束流程
     */
    public boolean handleTermSettleByStatus(List<String> payOffList, List<String> planNoCollect, List<String> repaySuccessList) {
        if(CollectionUtils.isNotEmpty(repaySuccessList)){
            if (isPayOff(repaySuccessList, payOffList, planNoCollect)) {
                log.info("调账订单分期已经全部结清");
                return true;
            }
        }
        return false;
    }

    /**
     * 分期是否已经全部结清
     */
    private boolean isPayOff(List<String> repaySuccessList, List<String> payOffList, List<String> stagePlanNoCollect){
        int i = 0;
        if (CollectionUtils.isNotEmpty(payOffList)) {
            for (String plan : repaySuccessList) {
                if (payOffList.contains(plan)) {
                    i++;
                }
            }
        }
        int n = CollectionUtils.isEmpty(repaySuccessList) ? 0 : repaySuccessList.size();
        return i >0 && i == n && stagePlanNoCollect.size() == i;
    }

    /**
     * 组装调增请求参数
     *
     * @param billNo                 订单号
     * @param accountAdjustTransLogs AO已经调减的分期信息对象
     */
    private AccountAdjustOrderReq buildAccountAdjustOrderReq(String billNo,
                                                             List<AccountAdjustTransLog> accountAdjustTransLogs) {
        // 组装调增请求参数
        AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
        List<AccountAdjustOrderReq.AdjustPlan> adjustPlans = new ArrayList<>();
        accountAdjustOrderReq.setAdjustSerial(UUID.randomUUID().toString());
        accountAdjustOrderReq.setOrderNo(billNo);

        // 未结清的分期
        for (AccountAdjustTransLog accountAdjustTransLog : accountAdjustTransLogs) {
            String stagePlanNo = accountAdjustTransLog.getStagePlanNo();
            // 未结清
            log.info("分期号 = {}, 未结清， 组装需要调增的分期和成分", stagePlanNo);
            AccountAdjustOrderReq.AdjustPlan adjustPlan = new AccountAdjustOrderReq.AdjustPlan();
            // 组装需要调增的分期和成分
            List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = buildAdjustDetail(accountAdjustTransLog);
            if (CollectionUtils.isEmpty(adjustDetails)) {
                continue;
            }
            adjustPlan.setStagePlanNo(stagePlanNo);
            adjustPlan.setAdjustDetails(adjustDetails);
            adjustPlans.add(adjustPlan);
        }
        accountAdjustOrderReq.setPlanList(adjustPlans);
        return accountAdjustOrderReq;
    }

    /**
     * 处理需要调增的分期
     *
     * @param bo                     待调增的分期计划
     * @param accountAdjustTransLogs AO已经调减的分期对象
     */
    public AutoAdjustBo handleUp(AccountAdjustAutoPlan bo, List<AccountAdjustTransLog> accountAdjustTransLogs, String autoWorkOrder, String adjustSerial) {
        String workOrderNo = bo.getWorkOrderNo();
        String stageOrderNo = accountAdjustTransLogs.get(0).getStageOrderNo();
        log.info("源调账工单号 = {}, 订单号 = {}, 开始调增处理", workOrderNo, stageOrderNo);
        AutoAdjustBo autoAdjustBo = new AutoAdjustBo();
        // 调账的分期
        List<String> adjustPlanCollect = accountAdjustTransLogs.stream().map(AccountAdjustTransLog::getStagePlanNo).collect(Collectors.toList());
        try {
            // 调用loancore调增
            CallbackFlowplusReq callbackFlowplusReq = new CallbackFlowplusReq();
            callbackFlowplusReq.setWorkOrderNo(autoWorkOrder);
            AccountAdjustOrderResultBo accountAdjustOrderResp = accountAdjustService.startAccountAdjust(callbackFlowplusReq, AdjustSourceEnum.AUTO_UP, accountAdjustTransLogs, adjustSerial, null);

            log.info("调账工单号 = {}, 调增结果 = {}", autoWorkOrder, JSON.toJSONString(accountAdjustOrderResp));
            if (Objects.nonNull(accountAdjustOrderResp) && Constants.SUCCESS.equals(accountAdjustOrderResp.getResult())) {
                autoAdjustBo.setAdjustSuccessList(adjustPlanCollect);
            } else {
                autoAdjustBo.setFailList(adjustPlanCollect);
                autoAdjustBo.setErrorMsg(accountAdjustOrderResp.getMessage());
            }
        } catch (Exception e) {
            log.warn("自动调增失败，工单号 = {}， 订单号 = {}", workOrderNo, stageOrderNo, e);
            autoAdjustBo.setFailList(adjustPlanCollect);
            autoAdjustBo.setErrorMsg("自动调增失败分期 = " + JSON.toJSONString(adjustPlanCollect));
        }
        return autoAdjustBo;
    }

    /**
     * 获取调减的金额
     * @param accountAdjustTransLog
     * @return
     */
    private int getDownAmount(AccountAdjustTransLog accountAdjustTransLog){
        // 手续费变化量(利息)
        int fee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee());
        // 滞纳金变化量（违约金）
        int lateFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee());
        // 罚息变化量
        int interest = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest());
        // 担保费变化量
        int warrantyFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee());
        // 提前结清手续费变化量
        int earlySettle = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle());
        //资产管理咨询费
        int amcFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getAmcFee());
        // 总金额
        return (fee + lateFee + interest + warrantyFee + earlySettle + amcFee);
    }


    /**
     * 组装调整明细信息
     *
     * @param accountAdjustTransLog
     * @return
     */
    private List<AccountAdjustOrderReq.AdjustDetail> buildAdjustDetail(AccountAdjustTransLog accountAdjustTransLog) {
        // 手续费变化量(利息)
        int fee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee());
        // 滞纳金变化量（违约金）
        int lateFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee());
        // 罚息变化量
        int interest = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest());
        // 担保费变化量
        int warrantyFee = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee());
        // 提前结清手续费变化量
        int earlySettle = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle());
        // 总调增的金额
        int amountUp = (fee + lateFee + interest + warrantyFee + earlySettle);
        log.info("总调增的金额 = {}", amountUp);
        if (amountUp <= 0) {
            log.info("amountUp <= 0");
            return null;
        }

        List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = new ArrayList<>();

        // 要调增的成分
        Map<ComponentsEnum, Integer> hashMap = new HashMap<>();
        if (fee > 0) {
            hashMap.put(ComponentsEnum.FEE, fee);
        }
        if (lateFee > 0) {
            hashMap.put(ComponentsEnum.LATE_FEE, lateFee);
        }
        if (interest > 0) {
            hashMap.put(ComponentsEnum.INTEREST, interest);
        }
        if (warrantyFee > 0) {
            hashMap.put(ComponentsEnum.WARRANTY_FEE, warrantyFee);
        }
        if (earlySettle > 0) {
            hashMap.put(ComponentsEnum.EARLY_SETTLE_FEE, earlySettle);
        }
        hashMap.forEach((componentsEnum, amount) -> {
            AccountAdjustOrderReq.AdjustDetail adjustDetail = new AccountAdjustOrderReq.AdjustDetail();
            adjustDetail.setDirection(AccountAdjustOrderDirectionEnum.UP);
            adjustDetail.setComponents(componentsEnum);
            adjustDetail.setAmount(amount);
            adjustDetails.add(adjustDetail);
        });
        return adjustDetails;
    }


    /**
     * 更新account_adjust_auto_plan状态
     *
     * @param id                   主键id
     * @param autoWorkOrderNo      自动调增工单号
     * @param autoAdjustStatusEnum
     * @param extend
     * @param remark
     */
    public void updateAccountAdjustAutoPlanStatus(Long id,
                                                  String autoWorkOrderNo,
                                                  AutoAdjustStatusEnum autoAdjustStatusEnum,
                                                  String extend,
                                                  String remark) {
        AccountAdjustAutoPlan record = new AccountAdjustAutoPlan();
        record.setId(id);
        record.setAutoWorkOrderNo(autoWorkOrderNo);
        record.setAutoAdjustStatus(autoAdjustStatusEnum.getValue());
        record.setAutoDate(new Date());
        record.setRemark(remark);
        record.setExtend(extend);
        int flag = accountAdjustAutoPlanMapper.updateByPrimaryKeySelective(record);
        log.info("更新account_adjust_auto_plan状态 flag = {}", flag);
    }


    /**
     * 转换成功状态
     *
     * @param accountAdjustTransLogs
     * @param accountAdjustOrderReq
     */
    public AutoAdjustStatusEnum convertSuccessStatus(List<AccountAdjustTransLog> accountAdjustTransLogs,
                                                     AccountAdjustOrderReq accountAdjustOrderReq) {
        List<AccountAdjustOrderReq.AdjustPlan> planList = accountAdjustOrderReq.getPlanList();
        // 有调账的分期
        List<AccountAdjustTransLog> collect = accountAdjustTransLogs.stream().filter(accountAdjustTransLog -> IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee()) > 0
                || IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee()) > 0
                || IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest()) > 0
                || IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee()) > 0
                || IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle()) > 0
        ).collect(Collectors.toList());

        log.info("planList.size() = {},  accountAdjustTransLogs.size() = {} ", planList.size(), collect.size());
        if (planList.size() >= collect.size()) {
            return AutoAdjustStatusEnum.SUCCESS;
        }
        return AutoAdjustStatusEnum.PART_SUCCESS;
    }


    /**
     * 转换WorkOrderStatusEnum状态
     */
    private WorkOrderStatusEnum convertWorkOrderStatusEnum(AutoAdjustStatusEnum autoAdjustStatusEnum) {
        WorkOrderStatusEnum workOrderStatusEnum = null;
        switch (autoAdjustStatusEnum) {
            case SUCCESS:
            case REPAY_SUCCESS:
                workOrderStatusEnum = WorkOrderStatusEnum.FINISHED;
                break;
            case PART_SUCCESS:
                workOrderStatusEnum = WorkOrderStatusEnum.PART_FINISHED;
                break;
            case FAIL:
                workOrderStatusEnum = WorkOrderStatusEnum.EXCEPTION;
                break;
            default:
                throw new CjjClientException(12000, String.format("转换WorkOrderStatusEnum状态错误，autoAdjustStatusEnum = %s", autoAdjustStatusEnum.getValue()));
        }
        return workOrderStatusEnum;
    }

    /**
     * 入库自动调增
     *
     * @param adjustTransLogInfoList
     */
    private void saveAdjustData(List<AccountAdjustTransLog> adjustTransLogInfoList,
                                AccountAdjustWorkOrder oldAdjustWorkOrder,
                                String autoWorkOrder) {
        // 客户最大逾期天数
        int maxOverDueDays = billClientProxy.getMaxOverDueDays(adjustTransLogInfoList.get(0).getUid(), RangeType.L);
        // 工单
        AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.buildAccountAdjustWorkOrder(adjustTransLogInfoList, oldAdjustWorkOrder,
                autoWorkOrder, maxOverDueDays);
        accountAdjustWorkOrderRepository.insertSelective(accountAdjustWorkOrder);
        log.info("工单表入库成功 = {}", autoWorkOrder);
        // 明细
        accountAdjustTransLogRepository.batchInsert(adjustTransLogInfoList);
        log.info("明细表入库成功 = {}", autoWorkOrder);
    }

    /**
     * 获取已结清的分期
     *
     * @param respFeign
     */
    private List<String> getPayOff(TnqBillRespFeignV2 respFeign) {
        // 已经结清的分期
        List<String> payOffPlan = Lists.newArrayList();
        if (CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return payOffPlan;
        }
        respFeign.getLoanList().forEach(loanInfoNewItemFeign -> {
            if (CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList())) {
                return;
            }
            List<LoanTermNewItemFeignV2> collect = loanInfoNewItemFeign.getTermList().stream()
                    .filter(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                            OrderStatusConverter.termStatus2StagePlanStatusV2(v))).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                List<String> collect1 = collect.stream().map(LoanTermNewItemFeignV2::getTermId).distinct().collect(Collectors.toList());
                payOffPlan.addAll(collect1);
            }
            // 过滤已结清的分期
//            loanInfoNewItemFeign.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
//                    OrderStatusConverter.termStatus2StagePlanStatusV2(v)));
        });
//        respFeign.getLoanList().removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        return payOffPlan;
    }

}
