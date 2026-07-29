package cn.caijiajia.accountingoperation.service.offlinerepay;


import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountbalance.common.resp.TransLogResp;
import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayPlanDeductStatus;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrder;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OfflineRepayRecoveryLimitService {

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;
    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private LoanRpcService loanRpcService;
    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;


    public static final String H5_APPLY = "H5_APPLY";
    public static final String H5_MICROCREDIT = "H5_MICROCREDIT";

    public void recoveryLimitFix(String externalData) throws CjjException {
        log.info("恢复额度修复数据job开始！！job参数：{}",externalData);
        if (StringUtils.isNotBlank(externalData)) {
            String[] datas = externalData.split("/");
            if (datas.length == 1) {//根据工单号具体来修复数据
                String workOrderNosStr = datas[0];
                String[] workOrderNos = workOrderNosStr.split(",");
                for (String workOrderNo : workOrderNos) {
                    List<OfflineRepayPlanDeductStatus> list = offlineRepayPlanDeductStatusService
                            .selectRecordWith(workOrderNo, WorkOrderStatusEnum.FINISHED.name());
                    if (CollectionUtils.isEmpty(list)) {
                        throw new CjjServerException(1100,"根据工单号没有查到状态为finish的该条数据");
                    }
                    process(workOrderNo, list);
                }
            } else if (datas.length > 1) {//根据日期范围来修复数据
                LocalDateTime startTime = LocalDateTime.parse(datas[0], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime endTime = LocalDateTime.parse(datas[1], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String[] orderStatus = null;
                if (datas.length > 2) {
                    String statusStr = datas[2];
                    orderStatus = statusStr.split(",");
                }
                int successCount = 0;
                int noProcessCount = 0;
                List<OfflineRepayWorkOrder> offlineRepayWorkOrders = offlineRepayWorkOrderService
                        .selectWorkOrderByDateTime(startTime, endTime, orderStatus);
                for (OfflineRepayWorkOrder offlineRepayWorkOrder : offlineRepayWorkOrders) {
                    List<OfflineRepayPlanDeductStatus> offlineRepayPlanDeductStatusList = offlineRepayPlanDeductStatusService
                            .selectRecordWith(offlineRepayWorkOrder.getWorkOrderNo(), WorkOrderStatusEnum.FINISHED.name());
                    if (CollectionUtils.isNotEmpty(offlineRepayPlanDeductStatusList)) {
                        process(offlineRepayWorkOrder.getWorkOrderNo(), offlineRepayPlanDeductStatusList);
                        successCount++;
                    } else {
                        noProcessCount++;
                        log.info("根据工单号没有找到对应的还款信息,工单号：{}",offlineRepayWorkOrder.getWorkOrderNo());
                    }
                }
                log.info("恢复额度修复数据job结束！一共处理了{}条工单,没有找到还款记录工单条数：{}",successCount,noProcessCount);
            }
        }
    }

    /**
     * 额度修复Job执行主流程
     * @param workOrderNo
     * @param list
     * @throws CjjException
     */
    private void process(String workOrderNo, List<OfflineRepayPlanDeductStatus> list) throws CjjException {
        if (!checkWorkOrder(workOrderNo)) {//判断是否是老线下还款
            Map<String,Integer> planDeductStatusMap = list.stream().filter(d -> d.getPrincipal() != null && d.getPrincipal() > 0)
                    .collect(Collectors.toMap(OfflineRepayPlanDeductStatus::getStagePlanNo,OfflineRepayPlanDeductStatus::getPrincipal));
            Set<String> stagePlanNos = planDeductStatusMap.keySet();
            //获取分期信息并过滤调没有本金的分期详情
            if (CollectionUtils.isNotEmpty(stagePlanNos)) {
                List<OfflineStagePlanResp> stagePlanResps = getStagePlans(new ArrayList<>(stagePlanNos));
                Map<String, List<OfflineStagePlanResp>> orderNoAllMap = stagePlanResps.stream()
                        .collect(Collectors.groupingBy(OfflineStagePlanResp::getOrderNo));
                StageOrdersResp stageOrdersResp = getOrderInfos(new ArrayList<>(orderNoAllMap.keySet()), null);
                Map<String, OrdersInfo> ordersInfoMap = new HashMap<>();
                Map<String, List<OfflineStagePlanResp>> commonOrdersNoMap = new HashMap<>();
                List<OfflineStagePlanResp> h5StagePlans = new ArrayList<>();
                List<OfflineStagePlanResp> commonStagePlans = new ArrayList<>();
                for (OrdersInfo ordersInfo : stageOrdersResp.getOrdersInfoList()) {
                    String businessType = ordersInfo.getBusinessType();
                    if (!BusinessTypeEnum.TT_CASH.toString().equals(businessType) && !BusinessTypeEnum.TRAFFIC_TRANSFER
                            .toString().equals(businessType)) {
                        ordersInfoMap.put(ordersInfo.getOrderNo(), ordersInfo);
                        List<OfflineStagePlanResp> stagePlans = orderNoAllMap.get(ordersInfo.getOrderNo());
                        if (isH5APPLY(ordersInfo.getChannel())) {
                            h5StagePlans.addAll(stagePlans);
                        } else {
                            commonOrdersNoMap.put(ordersInfo.getOrderNo(), stagePlans);
                            commonStagePlans.addAll(stagePlans);
                        }
                    } else {
                        //去掉不符合规则的
                        orderNoAllMap.remove(ordersInfo.getOrderNo());
                    }
                }
                log.info("h5的需要处理数据:{}",
                        h5StagePlans.stream().map(OfflineStagePlanResp::getStagePlanNo).collect(Collectors.toList()).toString());
                //判断h5
                h5Process(workOrderNo, h5StagePlans, planDeductStatusMap);
                //判断里面是否有大额贷
                hugeLoanCheck(workOrderNo, ordersInfoMap, commonOrdersNoMap);
                //处理其他的
                commonStagePlans.clear();
                commonOrdersNoMap.values().forEach(commonStagePlans::addAll);
                log.info("常规的需要处理数据:{}", commonStagePlans.stream().map(OfflineStagePlanResp::getStagePlanNo)
                        .collect(Collectors.toList()).toString());
                commonProcess(workOrderNo, ordersInfoMap, commonStagePlans, planDeductStatusMap);
            } else {
                log.info("根据工单号没有找到本金大于0符合条件的还款记录,工单号：{}",workOrderNo);
            }
        } else {
            log.info("该工单为新线下还款不需要修复数据！工单号：{}",workOrderNo);
        }
    }

    private void commonProcess(String workOrderNo, Map<String, OrdersInfo> ordersInfoMap,
                               List<OfflineStagePlanResp> commonStagePlans,
                               Map<String, Integer> planDeductStatusMap) {
        Map<String, List<OfflineStagePlanResp>> accountMap = commonStagePlans.stream()
                .collect(Collectors.groupingBy(OfflineStagePlanResp::getAccountNo));
        accountMap.forEach((k,v) ->{
            TransLogResp transLogResp = debitAccountFeignClient.searchTransLog(k+ "-" + workOrderNo);
            int needRecoverAmount = v.stream()
                    .map(i->planDeductStatusMap.get(i.getStagePlanNo()))
                    .reduce(Integer::sum)
                    .orElse(0);
            OrdersInfo ordersInfo = ordersInfoMap.get(v.get(0).getOrderNo());
            if (transLogResp != null) {
                Long recoveredAmount = transLogResp.getAmount();
                int difference = needRecoverAmount - recoveredAmount.intValue();
                if (difference > 0) {
                    //进行恢复
                    log.info("进行常规类型的额度恢复，在accountbalance的日志里找到记录，总共金额：{},已恢复金额：{}" +
                            "两边差值金额为{} ,账户号:{}，工单号为:{}", needRecoverAmount,recoveredAmount,difference, k, workOrderNo);
                    repay(ordersInfo.getUid(),ordersInfo.getAccountNo()+"-"+workOrderNo+"-fix", difference,
                            ordersInfo.getOrderNo(),ordersInfo.getBusinessType(), ordersInfo.getChannel());
                }
            } else {//补漏
                log.info("进行常规类型的额度恢复，没在accountbalance的日志里找到记录，" +
                        "说明是漏的，需要补！账户号：{},工单号：{},金额：{}", k, workOrderNo, needRecoverAmount);
                repay(ordersInfo.getUid(),ordersInfo.getAccountNo()+"-"+workOrderNo, needRecoverAmount,
                        ordersInfo.getOrderNo(),ordersInfo.getBusinessType(), ordersInfo.getChannel());
            }
        });
    }

    private void hugeLoanCheck(String workOrderNo, Map<String, OrdersInfo> ordersInfoMap,
                               Map<String, List<OfflineStagePlanResp>> commonOrdersNoMap) {
        Map<String,List<OfflineStagePlanResp>> bugeLoanOrdersNoMap = new HashMap();
        commonOrdersNoMap.forEach((k,v)->{
            OrdersInfo ordersInfo = ordersInfoMap.get(k);
            if (BusinessTypeEnum.HUGE_LOAN.toString().equals(ordersInfo.getBusinessType())) {
                bugeLoanOrdersNoMap.put(k, v);
            }
        });
        if (bugeLoanOrdersNoMap.size() > 0) {
            bugeLoanOrdersNoMap.forEach((k,v)->{
                OrdersInfo ordersInfo = ordersInfoMap.get(k);
                TransLogResp transLogRtesp = debitAccountFeignClient.searchTransLog(ordersInfo.getOrderNo() + "-" + workOrderNo);
                if (transLogRtesp != null) {
                    log.info("该大额订单已在loan服务额度恢复，订单号：{},工单号：{},金额：{}",
                            ordersInfo.getOrderNo(),workOrderNo,transLogRtesp.getAmount());
                    commonOrdersNoMap.remove(k);
                }
            });
        }
    }

    private void h5Process(String workOrderNo, List<OfflineStagePlanResp> h5StagePlans,
                           Map<String, Integer> planDeductStatusMap) {
        if (CollectionUtils.isNotEmpty(h5StagePlans)) {
            TransLogResp transLogResp = debitAccountFeignClient.searchTransLog(H5_MICROCREDIT+ "-" + workOrderNo);
            int needRecoverAmount = h5StagePlans.stream()
                    .map(i->planDeductStatusMap.get(i.getStagePlanNo()))
                    .reduce(Integer::sum)
                    .orElse(0);
            String uid = h5StagePlans.get(0).getUid();
            if (transLogResp != null) {
                //比较金额是否恢复完成
                Long recoveredAmount = transLogResp.getAmount();
                int difference = needRecoverAmount - recoveredAmount.intValue();
                log.info("进行h5额度恢复，在accountbalance的日志里找到记录，总共金额:{},已恢复金额:{}" +
                        "两边差值金额:{}，工单号为:{}", needRecoverAmount,recoveredAmount,difference, workOrderNo);
                if (difference > 0) {
                    repay(uid,H5_MICROCREDIT+"-"+workOrderNo+"-fix", difference,"",H5_MICROCREDIT, null);
                }
            } else {
                //需要补
                log.info("进行h5额度恢复，没在accountbalance的日志里找到记录，" +
                        "说明是漏的，需要补！工单号：{},金额：{}",workOrderNo,needRecoverAmount);
                repay(uid,H5_MICROCREDIT+"-"+workOrderNo, needRecoverAmount, "",H5_MICROCREDIT, null);
            }
        }
    }

    private void repay(String uid, String transSerial,int amount,String orderNo,
                       String businessType, String channel) {
        // 调用额度恢复接口时需要对 businessType 进行特殊处理。API_ASSET类型需要带上渠道参数。(拍拍贷问题修复)
        String heavyBusinessType = businessTypeBindUtil.bindHeavyBusinessType(businessType, channel);
        UpdateAvailableLimitReq updateAvailableLimitReq = UpdateAvailableLimitReq.builder()
                .uid(uid)
                .transSerial(transSerial)
//                .businessType(businessType)  // 对 businessType 进行特殊处理
                .businessType(heavyBusinessType)
                .limitLockedId(orderNo)
                .amount(amount)
                .event(AccountOperationTypeEnum.REPAY)
                .limitDeductType(LimitDeductTypeEnum.NORMAL)
                .build();
        creditAccountFeignClient.repay(updateAvailableLimitReq);
    }

    public StageOrdersResp getOrderInfos(List<String> orderNos, String uid) throws RuntimeException {
        //获取订单详情
        StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(uid, null,
                orderNos, null, false, null);
        if (stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            log.error("还款入账恢复额度获取订单详情失败！！{}",orderNos.toString());
            throw new RuntimeException("还款入账恢复额度获取订单详情失败！！");
        }
        return stageOrdersResp;
    }

    private List<OfflineStagePlanResp> getStagePlans(List<String> stagePlanNos) throws CjjException {
        try {
            List<OfflineStagePlanResp> stagePlanResps = loanRpcService.getStagePlan(stagePlanNos.toArray(new String[0]),
                    false);
            if (CollectionUtils.isEmpty(stagePlanNos)) {
                throw new CjjServerException(1101,"根据分期号获取分期信息失败！！");
            }
            return stagePlanResps;
        } catch (Exception e) {
            log.error("根据分期号获取分期信息失败！！");
            throw e;
        }
    }

    private boolean checkWorkOrder(String workOrderNo) throws CjjException {
        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        if (workOrder==null) {
            throw new CjjServerException(1102,"查询到的工单为空！！");
        }
        return offlineRepayWorkOrderService.isCallREWorkOrder(workOrder);
    }

    public boolean isH5APPLY(String channel){
        return H5_APPLY.equals(channel);
    }
}
