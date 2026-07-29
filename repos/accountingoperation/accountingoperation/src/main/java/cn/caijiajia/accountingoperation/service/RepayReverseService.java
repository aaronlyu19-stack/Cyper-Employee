package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountentry.feignclient.AccountEntryFeignDelegator;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.bo.RepayReverseConfig;
import cn.caijiajia.accountingoperation.common.bo.workorder.RepayReverseBo;
import cn.caijiajia.accountingoperation.common.constants.ErrorCodeMsgEnum;
import cn.caijiajia.accountingoperation.common.constants.RepayReverseAuditStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.RepayReverseBpmApproveReq;
import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderWithUidResp;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.converter.RepayReverseConverter;
import cn.caijiajia.accountingoperation.converter.WorkOrderRepayReverseWithBLOBsConverter;
import cn.caijiajia.accountingoperation.delegator.OaPlusFeignDelegator;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.TChargeOffDetailMapper;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRepayReverseMapper;
import cn.caijiajia.accountingoperation.proxy.CooperationWithChargeUpProxy;
import cn.caijiajia.accountingoperation.proxy.RepayReverseProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.order.orderinfo.StageOrderService;
import cn.caijiajia.accountingoperation.service.repayreverse.AoRepayReverseAccountTradeService;
import cn.caijiajia.accountingoperation.service.repayreverse.LoanCoreReverseRepayService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayDetail;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayOrder;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayPlan;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.loan.common.resp.StageOrderPlanRepaymentAmountInfo;
import cn.caijiajia.loan.common.resp.repayreverse.ReverseRepayResp;
import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.TransferLimitByEventReq;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.enums.DeductType.OFFLINE_REPAY;


/**
 * @author LiLinZhi
 * @date 2018-05-08 上午10:54
 */
@Slf4j
@Service
public class RepayReverseService {

    private static final String PROCESS_KEY = "REPAY_REVERSE";
    private static final String START_USER_ID = "startUserId";
    @Autowired
    private Configs configs;

    @Autowired
    private RepayReverseConverter repayReverseConverter;

    @Autowired
    private WorkOrderRepayReverseMapper workOrderRepayReverseMapper;

    @Autowired
    private WorkOrderRepayReverseWithBLOBsConverter workOrderRepayReverseWithBLOBsConverter;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private RepayReverseProxy repayReverseProxy;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private AccountEntryFeignDelegator accountEntryFeignDelegator;

    @Autowired
    private CooperationWithChargeUpProxy cooperationWithChargeUpProxy;

    @Autowired
    AoRepayReverseAccountTradeService aoRepayReverseAccountTradeService;

    @Autowired
    LoanCoreFeignClient loanCoreFeignClient;

    @Autowired
    TChargeOffDetailMapper chargeOffDetailMapper;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private OaPlusFeignDelegator oaPlusFeignDelegator;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private PostLoanService postLoanService;
    @Autowired
    private LoanCoreReverseRepayService loanCoreReverseRepayService;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;

    private static final Set<String> NOT_FINISHED_STATUS = Sets.newHashSet(WorkOrderStatusEnum.PENDING.name(),
            WorkOrderStatusEnum.APPROVING.name(),
            WorkOrderStatusEnum.SUCCESS.name());

    private static final String SUCCESS = "SUCCESS";

    /**
     * 查询还款冲销入账数据
     * @param req req
     * @return RepayReverseWorkOrderWithUidResp
     */
    public RepayReverseWorkOrderWithUidResp getIncomeTradeInfo(IncomeTradeQueryReq req) {
        return getIncomeTradeInfoNew(req);
    }

    /**
     * 查询还款冲销入账数据
     * @param req req
     * @return  RepayReverseWorkOrderWithUidResp
     */
    public RepayReverseWorkOrderWithUidResp getIncomeTradeInfoOld(IncomeTradeQueryReq req) {

        assertNotBlank(req);

        List<RepayReverseAccountTradResp> accountTradeRespPage = aoRepayReverseAccountTradeService.selectRepayAccountTrade(req, true);

        return repayReverseConverter.toRepayReverseWorkOrderResp(accountTradeRespPage, req.getPageNo(), req.getPageSize());
    }

    /**
     * 还款冲销灰度逻辑
     * @param req req
     * @return boolean
     */
    public boolean getGrayFlag(IncomeTradeQueryReq req) {
        String uid = null;
        if (StringUtils.isNotBlank(req.getOfflineWorkOrderNo())) {
            OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderService.selectWithBLOBsByWorkOrderNo(req.getOfflineWorkOrderNo());
            String customerId = Optional.ofNullable(offlineRepayWorkOrderWithBLOBs)
                    .map(OfflineRepayWorkOrderWithBLOBs::getCustomerNo).orElse(null);
            if (StringUtils.isNotBlank(customerId)) {
                uid = personasFeignClientProxy.findCustomerByCustomerNo(customerId).getUid();
            }
        } else {
            TNQOrderRespFeign tnqOrderRespFeign = aoRepayReverseAccountTradeService.getTnqOrderRespFeign(req);
            List<LoanOrderItemFeign> loanOrderItemFeigns = Optional.ofNullable(tnqOrderRespFeign).map(TNQOrderRespFeign::getOrderList).orElse(null);
            if (!CollectionUtils.isEmpty(loanOrderItemFeigns)) {
                uid = loanOrderItemFeigns.get(0).getUid();
            }
        }
        return getRepayReverseNewSwitch(uid);
    }

    /**
     * 查询还款冲销入账数据
     * @param req req
     * @return RepayReverseWorkOrderWithUidResp
     */
    public RepayReverseWorkOrderWithUidResp getIncomeTradeInfoNew(IncomeTradeQueryReq req) {
        assertNotBlank(req);
        // 获取还款工单下的所有入账明细
        List<IncomeTradeResp> incomeTradeResp = getIncomeTradeResp(req);
        // 根据条件进行过滤
        List<IncomeTradeResp> collectIncomeTradeResp = filterTradeResp(incomeTradeResp, req);

        // 结果组装
        return buildRes(collectIncomeTradeResp, req);
    }

    private List<IncomeTradeResp> filterTradeResp(List<IncomeTradeResp> incomeTradeResp, IncomeTradeQueryReq req) {
        List<IncomeTradeResp> collectResp = mergeOfflineRepayByStagePlan(incomeTradeResp);
        List<IncomeTradeResp> filteredResp = collectResp.stream()
                .filter(e -> this.filterByReq(e, req)).collect(Collectors.toList());
        return sortIncomeTradeResp(filteredResp);
    }

    /**
     * 对分期展示进行排序
     * 优先按照入账日期升序排序
     * 相同入账日期下，按照订单放款日升序排序
     * 相同订单下，按照分期计划升序排序
     *
     * @param incomeTradeRespList 待排序的分期列表
     * @return 排序后的列表
     */
    private List<IncomeTradeResp> sortIncomeTradeResp(List<IncomeTradeResp> incomeTradeRespList) {
        if (CollectionUtils.isEmpty(incomeTradeRespList)) {
            return incomeTradeRespList;
        }
        
        // 收集所有唯一的订单号
        Set<String> uniqueOrderNos = incomeTradeRespList.stream()
                .map(IncomeTradeResp::getStageOrderNo)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        
        // 构建订单号到放款日期的映射
        Map<String, Date> orderLendingDateMap = getOrderLendingDateMap(uniqueOrderNos);
        
        // 排序
        return incomeTradeRespList.stream()
                .sorted(Comparator
                        // 1. 优先按照入账日期升序排序
                        .comparing(
                                IncomeTradeResp::getIncomeDate,
                                Comparator.nullsFirst(Comparator.naturalOrder())
                        )
                        // 2. 相同入账日期下，按照订单放款日升序排序
                        .thenComparing(
                                (IncomeTradeResp resp) -> {
                                    String orderNo = resp.getStageOrderNo();
                                    return StringUtils.isNotBlank(orderNo) ? orderLendingDateMap.get(orderNo) : null;
                                },
                                Comparator.nullsLast(Comparator.naturalOrder())
                        )
                        // 3. 相同入账日期和放款日期下，先按订单号排序
                        .thenComparing(resp -> StringUtils.defaultString(resp.getStageOrderNo()))
                        // 4. 相同订单下，按照分期计划升序排序
                        .thenComparing(resp -> StringUtils.defaultString(resp.getStagePlanNo())))
                .collect(Collectors.toList());
    }

    /**
     * 批量获取订单放款日期映射
     *
     * @param orderNos 订单号集合
     * @return 订单号到放款日期的映射
     */
    private Map<String, Date> getOrderLendingDateMap(Set<String> orderNos) {
        Map<String, Date> orderLendingDateMap = new HashMap<>();
        if (CollectionUtils.isEmpty(orderNos)) {
            return orderLendingDateMap;
        }
        
        try {
            // 通过订单号查询订单信息，获取放款日期
            for (String orderNo : orderNos) {
                try {
                    if (StringUtils.isNotBlank(orderNo) && tnqBillClientProxy != null) {
                        LoanInfoNewItemFeignV2 billInfo = tnqBillClientProxy.findByBillNo(orderNo, RangeType.L);
                        if (billInfo != null && billInfo.getWithdrawDate() != null) {
                            orderLendingDateMap.put(orderNo, billInfo.getWithdrawDate());
                        }
                    }
                } catch (Exception e) {
                    log.debug("查询订单放款日期失败，订单号：{}，错误：{}", orderNo, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("获取订单放款日期映射失败：{}", e.getMessage());
        }
        
        return orderLendingDateMap;
    }

    private RepayReverseWorkOrderWithUidResp buildRes(List<IncomeTradeResp> collectResp, IncomeTradeQueryReq req) {

        RepayReverseWorkOrderWithUidResp resp = new RepayReverseWorkOrderWithUidResp();
        Integer pageNo = req.getPageNo();
        Integer pageSize = req.getPageSize();
        resp.setList(collectResp);
        int size = resp.getList().size();
        int totalPage = (int) Math.ceil((double) size/pageSize);
        String uid = "";
        if (totalPage > 0) {
            uid = getUidFromOrder(collectResp.get(0).getStageOrderNo());
        }
        resp.setTotalPages(totalPage);
        resp.setTotalNum(size);
        resp.setUid(uid);
        resp.setTotalAmount(resp.getList().stream().mapToInt(IncomeTradeResp::getAmount).sum());

        //列表分页展示
        resp.setList(repayReverseConverter.getPageListByParam(pageNo, pageSize, resp.getList()));
        return resp;
    }

    private String getUidFromOrder(String stageOrderNo) {
        LoanInfoNewItemFeignV2 byBillNo = tnqBillClientProxy.findByBillNo(stageOrderNo, RangeType.L);
        return byBillNo.getUid();
    }

    private IncomeTradeResp mergeIncomeTradeResp(List<IncomeTradeResp> incomeTradeRespList) {
        IncomeTradeResp resp = new IncomeTradeResp();
        IncomeTradeResp incomeTradeResp = incomeTradeRespList.get(0);
        BeanUtils.copyProperties(incomeTradeResp, resp);
        List<String> collectIncomeSerials = incomeTradeRespList.stream()
                .map(IncomeTradeResp::getIncomeSerial).collect(Collectors.toList());
        resp.setIncomeSerial(StringUtils.join(collectIncomeSerials, ","));
        List<IncomeTradeResp> collectSubIncomeTrades = incomeTradeRespList.stream().map(IncomeTradeResp::getSubIncomeTrades)
                .flatMap(Collection::stream).collect(Collectors.toList());
        resp.setSubIncomeTrades(collectSubIncomeTrades);
        int sum = incomeTradeRespList.stream().mapToInt(IncomeTradeResp::getAmount).sum();
        resp.setAmount(sum);
        return resp;
    }

    /**
     * 合并线下还款的相同分期
     * 线下还款，一个工单下的同一分期合并在一起，多个扣款流水号用逗号分隔
     * 同一次线下还款下，相同分期多扣款流水号合并展示逗号分隔，逻辑同发起页
     *
     * @param tradeRespList 原始列表
     * @return 合并后的列表
     */
    private List<IncomeTradeResp> mergeOfflineRepayByStagePlan(List<IncomeTradeResp> tradeRespList) {
        if (CollectionUtils.isEmpty(tradeRespList)) {
            return tradeRespList;
        }

        List<IncomeTradeResp> onLineResp = tradeRespList.stream()
                .filter(e -> StringUtils.isBlank(e.getOfflineWorkOrderNo()))
                .collect(Collectors.toList());
        List<IncomeTradeResp> offlineResp = tradeRespList.stream()
                .filter(e -> StringUtils.isNotBlank(e.getOfflineWorkOrderNo()))
                .collect(Collectors.toList());

        List<IncomeTradeResp> result = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(onLineResp)) {
            result.addAll(onLineResp);
        }

        // 线下还款，一个工单下的同一分期合并在一起
        if (CollectionUtil.isNotEmpty(offlineResp)) {
            Map<String, List<IncomeTradeResp>> groupedMap = offlineResp.stream()
                    .collect(Collectors.groupingBy(
                            resp -> resp.getOfflineWorkOrderNo() + "-" + resp.getStagePlanNo()
                    ));
            for (Map.Entry<String, List<IncomeTradeResp>> entry : groupedMap.entrySet()) {
                List<IncomeTradeResp> incomeTradeRespList = entry.getValue();
                IncomeTradeResp offlineMergeResp = mergeIncomeTradeResp(incomeTradeRespList);
                result.add(offlineMergeResp);
            }
        }

        return result;
    }

    private boolean filterByReq(IncomeTradeResp incomeTradeResp, IncomeTradeQueryReq req) {
        if (StringUtils.isNotBlank(req.getOfflineWorkOrderNo())
                && !req.getOfflineWorkOrderNo().equals(incomeTradeResp.getOfflineWorkOrderNo())) {
            return false;
        }
        if (StringUtils.isNotBlank(req.getIncomeSerial()) && !incomeTradeResp.getIncomeSerial().contains((req.getIncomeSerial()))) {
            return false;
        }
        if (StringUtils.isNotBlank(req.getStagePlanNo()) && !req.getStagePlanNo().equals(incomeTradeResp.getStagePlanNo())) {
            return false;
        }
        if (StringUtils.isNotBlank(req.getStageOrderNo())) {
            String order = incomeTradeResp.getStageOrderNo();
            return req.getStageOrderNo().equals(order);
        }
        return true;
    }

    /**
     * 如果工单号或者流水号非空，就获取所有扣款流水的明细，其他筛选条件后置
     * 如果分期号非空，就获取分期下的所有明细，其他筛选条件后置
     * @param req
     * @return
     */
    private List<IncomeTradeResp> getIncomeTradeResp(IncomeTradeQueryReq req) {
        // 获取还款工单号下的所有扣款流水号
        if (!StringUtils.isAllBlank(req.getOfflineWorkOrderNo(), req.getIncomeSerial())) {
            List<String> incomeSerialsByWorkOrderNos = getWorkOrderIncomeSerials(req.getOfflineWorkOrderNo(), req.getIncomeSerial());
            List<String> enterpriseValues = Lists.newArrayList("aaa","bbb");
//            List<String> enterpriseValues = ParameterThreadLocal.getEnterpriseValues();
            if (!CollectionUtils.isEmpty(incomeSerialsByWorkOrderNos)) {
                return incomeSerialsByWorkOrderNos.parallelStream().map(incomeSerial -> this.transferRepayReverseWorkOrderWithUidResp(req, incomeSerial,enterpriseValues)).flatMap(Collection::stream).collect(Collectors.toList());
            }
        }
        if (!StringUtils.isAllBlank(req.getStagePlanNo(), req.getStageOrderNo())) {
            return getRepayReverseWorkOrderWithUidResp(req);
        }
        return Lists.newArrayList();
    }

    private List<IncomeTradeResp> transferRepayReverseWorkOrderWithUidResp(IncomeTradeQueryReq req, String incomeSerialsByWorkOrderNo, List<String> enterpriseValues) {
        IncomeTradeQueryReq incomeTradeQueryReq = new IncomeTradeQueryReq();
        incomeTradeQueryReq.setIncomeDateFrom(req.getIncomeDateFrom());
        incomeTradeQueryReq.setIncomeSerial(incomeSerialsByWorkOrderNo);
        incomeTradeQueryReq.setIncomeDateTo(req.getIncomeDateTo());
        ParameterThreadLocal.setEnterprise(enterpriseValues.get(0));
        return getRepayReverseWorkOrderWithUidResp(incomeTradeQueryReq);

    }

    private List<IncomeTradeResp> getRepayReverseWorkOrderWithUidResp(IncomeTradeQueryReq req) {
        return getIncomeTradeInfo(req, true);
    }

    /**
     * 获取还款流水详情
     * @param req  req
     * @param isFilter 是否过滤还款冲销中的流水
     * @return list
     */
    public List<IncomeTradeResp> getIncomeTradeInfo(IncomeTradeQueryReq req, boolean isFilter) {
        List<RepayReverseAccountTradResp> accountTradeRespPage = aoRepayReverseAccountTradeService.selectRepayAccountTrade(req, isFilter);
        List<IncomeTradeResp> incomeTradeResps = repayReverseConverter.toIncomeTradeResps(accountTradeRespPage);
        if (CollectionUtil.isNotEmpty(incomeTradeResps)) {
            incomeTradeResps.forEach(this::enhanceWorkOrderInfo);
        }
        return incomeTradeResps;
    }

    private void enhanceWorkOrderInfo(IncomeTradeResp incomeTradeResp) {
        String incomeSerial = incomeTradeResp.getIncomeSerial();
        String offlineWorkOrderNoByIncomeSerial = offlineRepayService.getOfflineWorkOrderNoByIncomeSerial(incomeSerial);
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderService.selectWithBLOBsByWorkOrderNo(offlineWorkOrderNoByIncomeSerial);
        if (offlineRepayWorkOrderWithBLOBs != null) {
            OfflineRepayChargeRelation offlineRepayChargeRelation = offlineRepayChargeRelationRepository.findOneByDeductNo(incomeSerial);
            String bankSerial = Optional.ofNullable(offlineRepayChargeRelation).map(OfflineRepayChargeRelation::getBankSerial).orElse(null);
            incomeTradeResp.setOfflineWorkOrderNo(offlineRepayWorkOrderWithBLOBs.getWorkOrderNo());
            incomeTradeResp.setBankSerial(bankSerial);
        } else {
            incomeTradeResp.setOfflineWorkOrderNo(null);
        }
    }

    private List<String> getWorkOrderIncomeSerials(String offlineWorkOrderNo, String incomeSerial) {
        List<String> incomeSerialsByWorkOrderNo = Lists.newArrayList();
        if (StringUtils.isNotBlank(offlineWorkOrderNo)) {
            OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderService.selectWithBLOBsByWorkOrderNo(offlineWorkOrderNo);
            Checker.checkAndThrowException(offlineRepayWorkOrderWithBLOBs == null, "根据工单号找不到对应工单信息：workorderNo:" + offlineWorkOrderNo);
            incomeSerialsByWorkOrderNo = offlineRepayService.getIncomeSerialsByWorkOrderNo(offlineWorkOrderNo);
            if (StringUtils.isNotBlank(incomeSerial)) {
                Checker.checkAndThrowException(!incomeSerialsByWorkOrderNo.contains(incomeSerial), "线下还款工单号：" + offlineWorkOrderNo + "，扣款流水号：" + incomeSerial + "不匹配");
            }
            return incomeSerialsByWorkOrderNo;
        }
        if (StringUtils.isNotBlank(incomeSerial)) {
            String offlineWorkOrderNoByIncomeSerial = offlineRepayService.getOfflineWorkOrderNoByIncomeSerial(incomeSerial);
            return offlineRepayService.getIncomeSerialsByWorkOrderNo(offlineWorkOrderNoByIncomeSerial);
        }
        return incomeSerialsByWorkOrderNo;
    }





    private void verify(Collection<IncomeTradeReq> reqList) {
        if (CollectionUtils.isEmpty(reqList)) {
            throw new CjjClientException(ErrorResponseConstants.SUBMIT_IS_EMPTY_CODE, ErrorResponseConstants.SUBMIT_IS_EMPTY_MSG);
        }
        for (IncomeTradeReq req : reqList) {
            RepayReverseBo repayReverseBo = RepayReverseBo.builder()
                    .stagePlanNo(req.getStagePlanNo())
                    .incomeSerial(req.getIncomeSerial())
                    .build();
            List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByRepayReverseBo(repayReverseBo);
            if (!CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                workOrderRepayReverseWithBLOBs.forEach(v -> {
                    if (StringUtils.equals(v.getStatus(), WorkOrderStatusEnum.FINISHED.name())) {
                        throw new CjjClientException(12001, String.format("该分期[%s]的入账流水已经被冲销处理", v.getStageOrderNo()));
                    }
                });
            }
            Long accountTradeId = req.getAccountTradeId();
            if (!isFinishedWorkOrder(accountTradeId)) {
                log.warn("已经有正在处理的冲销工单,accountTradeId:{}", accountTradeId);
                throw new CjjClientException(ErrorResponseConstants.SUBMIT_DUPLICATE_9002, "已经有正在处理的冲销工单,核对后请稍后重试");
            }
        }

    }

    /**
     * 校验流水号、订单号、分期计划号不能同时为空
     * @param req
     */
    private static void assertNotBlank(IncomeTradeQueryReq req) {
        if (StringUtils.isBlank(req.getIncomeSerial())
                && StringUtils.isBlank(req.getStagePlanNo())
                && StringUtils.isBlank(req.getStageOrderNo())
                && StringUtils.isBlank(req.getOfflineWorkOrderNo())) {
            throw new CjjClientException(ErrorResponseConstants.ORDER_NO_PLAN_NO_BOTH_BLANK_CODE,
                    ErrorResponseConstants.ORDER_NO_PLAN_NO_BOTH_BLANK_MSG);
        }
    }

    /**
     * 获取冲销工单
     * @param req req
     * @return repayReverseWorkOrderResp
     */
    public RepayReverseWorkOrderResp getRepayReverseWorkOrder(GetWorkOrderRepayReverseReq req) {
        final WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        createCriteria(req, example).andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode());
        example.setOrderByClause("`trade_date` desc");
        PageHelper.startPage(req.getPageNo(), req.getPageSize(), true);
        final List<WorkOrderRepayReverseWithBLOBs> list = workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
        final PageInfo<WorkOrderRepayReverseWithBLOBs> pageInfo = new PageInfo<>(list);
        final RepayReverseWorkOrderResp resp = new RepayReverseWorkOrderResp();
        resp.setTotalNum(pageInfo.getTotal());
        resp.setTotalPages(pageInfo.getPages());
        if (CollectionUtils.isEmpty(list)) {
            resp.setList(Collections.emptyList());
            return resp;
        }
        final List<WorkOrderRepayReverseWithBLOBs> bloBsList = list.stream().flatMap(input -> {
            final WorkOrderRepayReverseExample repayReverseExample = new WorkOrderRepayReverseExample();
            WorkOrderRepayReverseExample.Criteria criteria = createCriteria(req, repayReverseExample).andStagePlanNoEqualTo(input.getStagePlanNo());
            if (StringUtils.isNotBlank(input.getIncomeSerial())) {
                criteria.andIncomeSerialEqualTo(input.getIncomeSerial());
            }
            return workOrderRepayReverseMapper.selectByExampleWithBLOBs(repayReverseExample).stream();
        }).collect(Collectors.toList());
        List<IncomeTradeResp> tradeRespList = workOrderRepayReverseWithBLOBsConverter.toIncomeTradeRespList(bloBsList);

        // 设置线下还款工单号
        tradeRespList.forEach(this::enhanceWorkOrderInfo);

        // 处理同一次线下还款下，相同分期多扣款流水号合并展示
        tradeRespList = mergeOfflineRepayByStagePlan(tradeRespList);

        //分期号对应的成分列表
        List<String> billNoList = tradeRespList.stream().map(IncomeTradeResp::getStageOrderNo)
                .collect(Collectors.toList());

        Map<String, String> termStatus = stageOrderService.getRepaymentStatusMap(billNoList);
        tradeRespList.forEach(incomeTradeResp -> {
            incomeTradeResp.setStatus(termStatus.get(incomeTradeResp.getStagePlanNo()));
        });

        // 排序
        tradeRespList = sortIncomeTradeResp(tradeRespList);
        resp.setList(tradeRespList);
        resp.setUid(getUidByCustomNo(list.get(0).getCustomerNo()));
        resp.setTotalAmount(getTotalAmount(req.getWorkOrderNo()));
        return resp;
    }

    /**
     * 获取总金额
     * @param
     * @return
     */
    private Integer getTotalAmount(String workOrderNo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo)
                .andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode());
        List<WorkOrderRepayReverse> workOrderRepayReverseList = workOrderRepayReverseMapper.selectByExample(example);
        return workOrderRepayReverseList.stream()
                .mapToInt(WorkOrderRepayReverse::getAmount).sum();
    }


    /**
     * 根据客户号查用户信息
     * @param customerNo
     * @return
     */
    private String getUidByCustomNo(String customerNo) {
        CustomerInfoReq customerInfoReq = new CustomerInfoReq();
        customerInfoReq.setCustomerNo(customerNo);
        customerInfoReq.setQueryAllStatus(true);
        try {
            CustomerInfoRes customerInfoRes = personasFeignClientProxy.queryCustomerInfo(customerInfoReq);

            if (customerInfoRes == null) {
                throw new CjjClientException(1001, "客户号对应的用户信息不存在");
            }
            return customerInfoRes.getUid();
        } catch (Exception e) {
            log.warn("查询用户uid发生错误", e);
            return "";
        }
    }

    private static WorkOrderRepayReverseExample.Criteria createCriteria(GetWorkOrderRepayReverseReq req, WorkOrderRepayReverseExample example) {
        return createCriteria(req.getWorkOrderNo(), example);
    }

    private static WorkOrderRepayReverseExample.Criteria createCriteria(String workOrderNo, WorkOrderRepayReverseExample example) {
        return example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
    }

    /**
     * 更新冲销工单状态
     * @param workOrder workOrder
     */
    public void updateAdjustStatus(String workOrder) {
        final WorkOrderRepayReverseWithBLOBs record = new WorkOrderRepayReverseWithBLOBs();
        record.setStatus(RepayReverseAuditStatusEnum.ADJUST_SUCCESS.toString());
        final WorkOrderRepayReverseExample example = createExampleWith(workOrder);
        workOrderRepayReverseMapper.updateByExampleSelective(record, example);
    }

    private static WorkOrderRepayReverseExample createExampleWith(String workOrder) {
        final WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        createCriteria(workOrder, example);
        return example;
    }

    /**
     * 根据工单号获取工单信息
     * @param orderNo  工单号
     * @return GetRepayReverseWorkOrderResp
     */
    public GetRepayReverseWorkOrderResp getRepayReverseWorkOrder(String orderNo) {
        final WorkOrderRepayReverseExample example = createExampleWith(orderNo);
        return repayReverseConverter.toGetRepayReverseWorkOrderResp(workOrderRepayReverseMapper.selectByExampleWithBLOBs(example));
    }


    /**
     * 调用 flowplus 如果失败就 rollback
     * @param req req
     */
    @Transactional(transactionManager = "transactionManager0")
    public void reSubmitWorkOrder(ReSubmitReverseWorkOrderReq req) {
        final WorkOrderRepayReverseWithBLOBs record = new WorkOrderRepayReverseWithBLOBs();
        record.setStatus(RepayReverseAuditStatusEnum.INIT.toString());
        record.setReverseRemark(req.getReverseRemark());
        record.setReverseReason(req.getReverseReason());
        record.setOperator(req.getOperator());
        final WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        createCriteria(req.getWorkOrderNo(), example).
                andStatusEqualTo(RepayReverseAuditStatusEnum.REJECTED.toString());
        int updatedNum = workOrderRepayReverseMapper.updateByExampleSelective(record, example);
        if (updatedNum == 0) {
            throw new CjjClientException(ErrorResponseConstants.ORDER_NOT_EXIST_CODE, "不存在工单号" + req.getWorkOrderNo() + "在踢退状态");
        }
        flowplusFeignDelegator.completeTask(req.getTaskId(), ImmutableMap.of());
    }

    /**
     * 结案状态的工单可以让他再发单，操作中的工单不显示
     *
     * @param accountTradeId accountTradeId
     * @return boolean
     */
    public boolean isFinishedWorkOrder(Long accountTradeId) {
        int count = repayReverseProxy.countByStatus(accountTradeId, Lists.newArrayList(NOT_FINISHED_STATUS));
        return count <= 0;
    }

    /**
     * 根据工单号和状态查询工单数量
     * @param accountTradeId id
     * @param status status
     * @return int
     */
    public int countByAccountTradeIdAndStatus(Long accountTradeId, RepayReverseAuditStatusEnum status) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andStatusEqualTo(status.toString()).andAccountTradeIdEqualTo(accountTradeId);
        return workOrderRepayReverseMapper.countByExample(example);
    }

    /**
     * 新发单页面
     *
     * @param req req
     */
    public void startWrokOrder(SubmitReverseWorkOrderReq req) {
        // 检查交易详情
        final List<IncomeTradeReq> reqList = req.getIncomeTradeReqList();
        verify(reqList);
        // 获取工单系统的工单号
        // 调用工单系统：发起工单
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startRepayReverseProcess(req);
        } catch (Exception e) {
            throw new CjjClientException(12001, "调用工单系统异常，请稍后重新发单", e);
        }
        String workOrderNo = processInstanceResp.getOrderNo();
        req.setWorkOrderNo(workOrderNo);
        req.setOperator(ParameterThreadLocal.getUid());
        boolean graySwitch = getRepayReverseNewSwitch(req.getUid());
        // save
        for (IncomeTradeReq tradeReq : reqList) {
            List<WorkOrderRepayReverseWithBLOBs> reverseWithBLOBs = null;
            if (graySwitch) {
                reverseWithBLOBs = RepayReverseConverter.toWorkOrderRepayReverseWithBLOBsNew(tradeReq, req);
            } else {
                reverseWithBLOBs = RepayReverseConverter.toWorkOrderRepayReverseWithBLOBs(tradeReq, req);
            }
            for (WorkOrderRepayReverseWithBLOBs item : reverseWithBLOBs) {
                workOrderRepayReverseMapper.insertSelective(item);
            }
        }
    }
    /**
     * 灰度使用流水新流程
     * @param uid uid
     * @return boolean
     */
    public boolean getRepayReverseNewSwitch(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getRepayReverseNewSwitch();
        // 判断是否在灰度内
        //灰度已全量开启
        return CommonGrayUtil.inGray(configBo, uid);
    }

    /**
     * 新审核工单
     *
     * @param form form
     */
    public void approveWorkOrder(WorkOrderForm form) {
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByWorkOrderNo(form.getWorkOrderNo());
        if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            log.warn("根据任务号{}找不到对应工单信息", form.getWorkOrderNo());
            throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
        }
        checkWorkOrderStatus(workOrderRepayReverseWithBLOBs);
        checkAccountTradeId(workOrderRepayReverseWithBLOBs);

        //校验是否有提前结清手续费
        checkSettleFee(workOrderRepayReverseWithBLOBs);
        //校验线下还款挂帐记录存在
        checkOfflineRepayChargeOff(workOrderRepayReverseWithBLOBs);

        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "yes");
        try {
            flowplusRpcService.completeTask(form.getTaskId(), variables);
        } catch (Exception e) {
            throw new CjjClientException(12003, "调用工单系统审核失败，请稍后重试", e);
        }
    }

    /**
     * 校验线下还款是否有挂帐记录
     * @param repayReverseList list
     */
    private void checkOfflineRepayChargeOff(List<WorkOrderRepayReverseWithBLOBs> repayReverseList) {
        for (WorkOrderRepayReverseWithBLOBs repayReverse : repayReverseList) {
            if (OFFLINE_REPAY.name().equals(repayReverse.getDeductType())) {
                TChargeOffDetailExample example = new TChargeOffDetailExample();
                example.createCriteria().andStagePlanNoEqualTo(repayReverse.getStagePlanNo());

                List<TChargeOffDetail> chargeOffDetailList = chargeOffDetailMapper.selectByExample(example);
                if (CollectionUtils.isEmpty(chargeOffDetailList)) {
                    throw new CjjClientException(12006, "选中的流水无法自动挂账，请注意冲销后续操作");
                }
            }
        }
    }

    /**
     * 校验是否有提前结清手续费
     * @param repayReverseList
     */
    private void checkSettleFee(List<WorkOrderRepayReverseWithBLOBs> repayReverseList) {
        List<String> billNoList = repayReverseList.stream()
                .map(WorkOrderRepayReverseWithBLOBs::getStageOrderNo)
                .collect(Collectors.toList());
        TNQBillQueryReq tnqBillQueryReq = TNQBillQueryReq.builder()
                .billNos(billNoList)
                .range("T")
                .build();

        TNQBillResp tnqBillResp = null;
        try {
            tnqBillResp = loanCoreFeignClient.tnqBill(tnqBillQueryReq);
        } catch (Exception e) {
            log.error("调用loancore 异常", e);
        }

        if (tnqBillResp == null || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            return;
        }

        for (TNQBillResp.Loan loan: tnqBillResp.getLoanList()) {
            loan.getTermList().forEach(term -> {
                List<TNQBillResp.Loan.Term.Bnp> settleFeeList = term.getBnpList().stream()
                        .filter(e -> BnpTypeEnum.ADV_SETTLE_FEE.name().equals(e.getBnpType()))
                        .filter(e -> e.getPaidAmt() > 0)
                        .collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(settleFeeList)) {
                    throw new CjjClientException(12005, "选中的流水对应的订单有提前结清手续费，请注意冲销后续操作");
                }
            });
        }
    }

    private void checkAccountTradeId(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        workOrderRepayReverseWithBLOBs.forEach(v -> {
            List<WorkOrderRepayReverseWithBLOBs> accountTradeIds = repayReverseProxy.selectRecordByAccountTradeId(v.getAccountTradeId());
            List<WorkOrderRepayReverseWithBLOBs> notFinishedReocrds = accountTradeIds.stream()
                    .filter(k -> NOT_FINISHED_STATUS.contains(k.getStatus()))
                    .filter(k -> !StringUtils.equals(k.getWorkOrderNo(), v.getWorkOrderNo()))
                    .collect(Collectors.toList());
            if (notFinishedReocrds.size() > 1) {
                log.warn("该分期TC{}记录正在被处理，发单人员{}", v.getAccountTradeId(), v.getOperator());
                throw new CjjClientException(12001, String.format("该分期TC%s记录正在被处理，请联系该发单人员%s", v.getAccountTradeId(), v.getOperator()));
            }
        });
    }

    private void checkWorkOrderStatus(List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs) {
        workOrderRepayReverseWithBLOBs.forEach(v -> {
            switch (EnumUtils.getEnum(WorkOrderStatusEnum.class, v.getStatus())) {
                case APPROVING:
                    return;
                case PENDING:
                    return;
                default:
                    log.warn("工单状态异常，工单号:{}，工单状态:{}", v.getWorkOrderNo(), v.getStatus());
                    throw new CjjClientException(12001, "工单状态异常，请踢退");
            }
        });
    }

    /**
     * 新踢退
     *
     * @param form 踢退工单参数
     */
    public void rejectWorkOrder(WorkOrderForm form) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "no");
        variables.put("rejectReason", form.getRejectReason());
        try {
            flowplusRpcService.rejectWorkOrder(form.getTaskId(), variables);
        } catch (Exception e) {
            throw new CjjClientException(12001, "调用工单系统踢退出现异常，请稍后重试", e);
        }
    }

    /**
     * 回调
     * @param callbackFlowplusReq req
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void callback(CallbackFlowplusReq callbackFlowplusReq, ChargeSubTypeEnum chargeSubTypeEnum) {
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus());
        String workOrderNo = callbackFlowplusReq.getOrderNo();
        distributedLock.lock(Constants.REPAY_REVERSE_LOCK_PRE + workOrderNo);
        try {
            String operator = callbackFlowplusReq.getOperator();
            List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                log.warn("冲销工单不存在记录，workOrderNo:{}", workOrderNo);
                return;
            }
            workOrderRepayReverseWithBLOBs.removeIf(v -> !NOT_FINISHED_STATUS.contains(v.getStatus()));
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                log.info("冲销工单状态已经是入账结束状态，请核对");
                return;
            }
            switch (workOrderStatusEnum) {
                case EXPIRED:
                    RepayReverseBo expireRepayReverseBo = RepayReverseBo.builder()
                            .workOrderNo(workOrderNo)
                            .auditor(operator)
                            .date(new Date())
                            .workOrderStatusEnum(WorkOrderStatusEnum.EXPIRED)
                            .rejectReason("工单过期")
                            .build();
                    repayReverseProxy.expireWorkOrder(expireRepayReverseBo);
                    log.info("冲销工单过期结案，工单号:{}", workOrderNo);
                    break;
                case REJECTED:
                    RepayReverseBo rejectRepayReverseBo = RepayReverseBo.builder()
                            .workOrderNo(workOrderNo)
                            .auditor(operator)
                            .date(new Date())
                            .workOrderStatusEnum(WorkOrderStatusEnum.REJECTED)
                            .rejectReason(callbackFlowplusReq.getRejectReason())
                            .build();
                    repayReverseProxy.rejectWorkOrder(rejectRepayReverseBo);
                    log.info("冲销工单踢退结案，工单号:{}", workOrderNo);
                    break;
                case SUCCESS:
                    RepayReverseBo successRepayReverseBo = RepayReverseBo.builder()
                            .workOrderNo(workOrderNo)
                            .auditor(operator)
                            .date(new Date())
                            .workOrderStatusEnum(WorkOrderStatusEnum.SUCCESS)
                            .build();
                    repayReverseProxy.successWorkOrder(successRepayReverseBo);
                    log.info("冲销工单成功结案，开始正式冲销！工单号:{}", workOrderNo);
                    doingRepayReverse(callbackFlowplusReq.getEnterprise(), workOrderNo, operator, false, chargeSubTypeEnum);
                    break;
                default:
                    break;
            }
        } finally {
            distributedLock.unlock(Constants.REPAY_REVERSE_LOCK_PRE + workOrderNo);
        }
    }

    private void doingRepayReverse(String enterprise, String workOrderNo, String operator, boolean retryJobUpdateErrorRecord, ChargeSubTypeEnum chargeSubTypeEnum) {
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            throw new CjjClientException(12001, "该冲销工单号搜索不到对应记录");
        }
        workOrderRepayReverseWithBLOBs.removeIf(v -> !StringUtils.equals(SUCCESS, v.getStatus()));
        if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            log.info("冲销工单状态不满足冲销的状态，请核对");
            return;
        }
        ReverseRepayReq reverseRepayReq = transToReverseRepayReq(workOrderNo);
        ReverseRepayResp reverseRepayResp;
        try {
            log.info("冲销工单号:{}", workOrderNo);
            reverseRepayResp = startRepayReverse(reverseRepayReq);
            log.info("{}还款冲销结果:{}", workOrderNo, JsonUtil.toJSONString(reverseRepayResp));
        } catch (Exception e) {
            log.warn("冲销工单异常,工单号:{}", workOrderNo);
            RepayReverseBo repayReverseBo = buildRepayReverseBo(workOrderNo, "loancore冲销异常", operator, WorkOrderStatusEnum.EXCEPTION);
            repayReverseProxy.updateRecordByWorkOrderNo(repayReverseBo);
            throw new CjjClientException(12001, "冲销工单异常，请联系相关开发人员");
        }

        if ("SUCCESS".equals(reverseRepayResp.getResult())) {
            // 更新调整流水表，更新工单状态
            log.info("冲销工单成功,工单号:{}", workOrderNo);
            //冲销联动挂销账
            cooperationWithChargeUpProxy.cooperationWithChargeUp(workOrderRepayReverseWithBLOBs, enterprise, chargeSubTypeEnum);

            if (!CollectionUtils.isEmpty(reverseRepayResp.getRepaymentAmountInfos())) {
                postLoanService.deletePostLoanQueryCache(Collections.singletonList(reverseRepayResp.getRepaymentAmountInfos().get(0).getUid()));
            }
            //恢复额度
            try {
                recoveryLimit(reverseRepayResp);
                RepayReverseBo repayReverseBo = buildRepayReverseBo(workOrderNo, reverseRepayResp.getMsg(), operator, WorkOrderStatusEnum.FINISHED);
                repayReverseProxy.updateRecordByWorkOrderNo(repayReverseBo);
            } catch (Exception e) {
                log.error("还款冲销后，恢复额度异常！！工单号：{}",workOrderNo);
                RepayReverseBo repayReverseBo = buildRepayReverseBo(workOrderNo, "恢复额度失败！！", operator, WorkOrderStatusEnum.EXCEPTION);
                repayReverseProxy.updateRecordByWorkOrderNo(repayReverseBo);
                throw new CjjClientException(12001, "冲销工单失败，请联系相关开发人员");
            }
        } else if ("FAIL".equals(reverseRepayResp.getResult())) {
            RepayReverseBo repayReverseBo = buildRepayReverseBo(workOrderNo, reverseRepayResp.getMsg(), operator, WorkOrderStatusEnum.EXCEPTION);
            repayReverseProxy.updateRecordByWorkOrderNo(repayReverseBo);
            log.warn("冲销工单失败,工单号:{}", workOrderNo);
            throw new CjjClientException(12001, "冲销工单失败，请联系相关开发人员");
        } else {
            if (retryJobUpdateErrorRecord) {
                log.warn("冲销工单状态未知，本次重试job需要修改冲销工单表状态。工单号:{}", workOrderNo);
                RepayReverseBo repayReverseBo = buildRepayReverseBo(workOrderNo, "重试冲销工单手动job异常", operator, WorkOrderStatusEnum.EXCEPTION);
                repayReverseProxy.updateRecordByWorkOrderNo(repayReverseBo);
                throw new CjjClientException(12001, "冲销工单状态未知,请联系相关开发人员");

            } else {
                log.warn("冲销工单状态未知，本次重试job不会修改冲销工单表状态。工单号:{}", workOrderNo);
                throw new CjjClientException(12001, "冲销工单状态未知,请联系相关开发人员");
            }
        }
    }

    /**
     * 恢复额度
     * @param reverseRepayResp 冲销工单返回结果
     * @throws Exception e
     */
    public void recoveryLimit(ReverseRepayResp reverseRepayResp) throws Exception {
        List<StageOrderPlanRepaymentAmountInfo> repaymentAmountInfos = reverseRepayResp.getRepaymentAmountInfos();
        if (!CollectionUtils.isEmpty(repaymentAmountInfos)) {
            int i = 0;
            for (StageOrderPlanRepaymentAmountInfo repaymentAmountInfo : repaymentAmountInfos) {
                TransferLimitByEventReq limitByEventReq = new TransferLimitByEventReq();
                limitByEventReq.setUid(repaymentAmountInfo.getUid());
                limitByEventReq.setBizSerial(repaymentAmountInfo.getTransSerial() + "_" + i);
                limitByEventReq.setBusinessType(repaymentAmountInfo.getBusinessType());
                limitByEventReq.setEvent(AccountOperationTypeEnum.REPAYMENT_REVERSAL.toString());
                limitByEventReq.setOffsetAmount(repaymentAmountInfo.getReversePrincipalAmount());
                limitByEventReq.setLimitLockedId(repaymentAmountInfo.getOrderNo());
                creditAccountFeignClient.transferLimitByEvent(limitByEventReq);
                i++;
            }
        }
    }

    private RepayReverseBo buildRepayReverseBo(String workOrderNo, String message, String operator, WorkOrderStatusEnum workOrderStatusEnum) {
        return RepayReverseBo.builder()
                .auditor(operator)
                .date(new Date())
                .workOrderNo(workOrderNo)
                .rejectReason(message)
                .workOrderStatusEnum(workOrderStatusEnum)
                .build();
    }

    /**
     * 还款冲销
     * @param reverseRepayReq
     * @return
     */
    private ReverseRepayResp startRepayReverse(ReverseRepayReq reverseRepayReq) {
        reverseRepayReq.setIgnoreLimit(true);
        log.info("还款冲销，调用loancore");
        return loanCoreReverseRepayService.reverseRepay(reverseRepayReq);
    }

    /**
     * 还款冲销入参转换
     * @param workOrderNo 工单号
     * @return req
     */
    public ReverseRepayReq transToReverseRepayReq(String workOrderNo) {
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByWorkOrderNo(workOrderNo);
        workOrderRepayReverseWithBLOBs.removeIf(v -> !StringUtils.equals(v.getTcCode(), TradeTypeEnum.REPAYMENT.getTcCode()));
        Map<String, List<WorkOrderRepayReverseWithBLOBs>> incomeSerialMap = workOrderRepayReverseWithBLOBs.stream().collect(Collectors.groupingBy(WorkOrderRepayReverse::getIncomeSerial));
        List<ReverseRepayDetail> reverseRepayDetails = Lists.newArrayList();
        for (Map.Entry<String, List<WorkOrderRepayReverseWithBLOBs>> entry : incomeSerialMap.entrySet()) {
            ReverseRepayDetail reverseRepayDetail = new ReverseRepayDetail();

            Map<String, List<WorkOrderRepayReverseWithBLOBs>> stageOrdeNoMap = entry.getValue().stream().collect(Collectors.groupingBy(v -> v.getStageOrderNo()));
            List<ReverseRepayOrder> reverseRepayOrders = Lists.newArrayList();
            for (Map.Entry<String, List<WorkOrderRepayReverseWithBLOBs>> tempEntry : stageOrdeNoMap.entrySet()) {
                // 设置订单
                ReverseRepayOrder reverseRepayOrder = new ReverseRepayOrder();
                // 多分期列表
                List<ReverseRepayPlan> reverseRepayPlans = Lists.newArrayList();
                tempEntry.getValue().forEach(k -> {
                    ReverseRepayPlan reverseRepayPlan = ReverseRepayPlan.builder()
                            .stagePlanNo(k.getStagePlanNo())
                            .build();
                    reverseRepayPlans.add(reverseRepayPlan);
                });

                reverseRepayOrder.setOrderNo(tempEntry.getKey());
                reverseRepayOrder.setReverseRepayPlans(reverseRepayPlans);
                reverseRepayOrders.add(reverseRepayOrder);
            }
            // 设置流水号
            reverseRepayDetail.setIncomeSerial(entry.getKey());
            // 设置多订单（对应多分期）列表详情
            reverseRepayDetail.setReverseRepayOrders(reverseRepayOrders);
            reverseRepayDetails.add(reverseRepayDetail);
        }
        return ReverseRepayReq.builder()
                .reverseSerial(workOrderNo)
                .repayDetails(reverseRepayDetails)
                .build();
    }

    /**
     * 接收flowplus消息
     * @param message message
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message, ChargeSubTypeEnum chargeSubTypeEnum) {
        CallbackFlowplusReq req = workOrderCommonService.transToCallbackFlowplusReq(message);
        callback(req, chargeSubTypeEnum);
    }

    /**
     * 工单重试
     * @param workOrderNos workOrderNos
     * @param retryJobUpdateErrorRecord 记录
     * @param chargeSubTypeEnum chargeSubTypeEnum
     */
    public void retryRepayReverse(String workOrderNos, boolean retryJobUpdateErrorRecord, ChargeSubTypeEnum chargeSubTypeEnum) {
        String[] splits = workOrderNos.split(",");
        if (splits.length != 2) {
            throw new CjjClientException(12001, "参数有问题，请核对");
        }
        doingRepayReverse(splits[1], splits[0], null, retryJobUpdateErrorRecord, chargeSubTypeEnum);
        log.info("重试冲销工单job手动触发完成，工单号:{}", splits[0]);

    }

    /**
     * 废弃工单
     * @param workOrderNos workOrderNos
     */
    public void abortRepayReverse(String workOrderNos) {
        String[] splits = workOrderNos.split(",");
        List<String> workOrderNoList = new ArrayList<>(Arrays.asList(splits));
        workOrderNoList.forEach(v -> {
            callback(CallbackFlowplusReq.builder()
                    .workOrderNo(v)
                    .status("STATUS_REJECTED")
                    .orderNo(v)
                    .build(), null);
            log.info("废弃工单job手动触发完成，工单号:{}", v);
        });
    }

    /**
     * 调用会计系统的上传接口
     * jsonResponse.put("fileId", fileId);
     * jsonResponse.put("fileName", fileName);
     * jsonResponse.put("url", url);
     *
     * @param file
     * @return json
     */
    public JSON uploadAttachment(MultipartFile file) {
        RepayReverseConfig repayReverseConfig = configs.getRepayReverseConfig();
        String folderPath = repayReverseConfig.getFolderPath();
        if (StringUtils.isBlank(folderPath)) {
            throw new CjjClientException(12001, "附件路径未配置，请核对");
        }
        return accountEntryFeignDelegator.upload(file, folderPath);
    }

    /**
     * 审批预校验
     * @param repayReverseBpmApproveReq repayReverseBpmApproveReq
     */
    public void approvalPreCheck(RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        log.info("执行还款冲销bpm审批：{}", repayReverseBpmApproveReq.getWorkOrderNo());
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy
                .selectRecordByWorkOrderNo(repayReverseBpmApproveReq.getWorkOrderNo());
        if ("同意".equals(repayReverseBpmApproveReq.getActionName())) {
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                return;
            }

            //校验是否有提前结清手续费
            checkSettleFee(workOrderRepayReverseWithBLOBs);
            //校验线下还款挂帐记录存在
            checkOfflineRepayChargeOff(workOrderRepayReverseWithBLOBs);
        }
    }

    /**
     * 审批预校验
     * @param repayReverseBpmApproveReq repayReverseBpmApproveReq
     */
    public String approvalPreCheckV2(RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        log.info("执行还款冲销bpm审批预校验V2：{}", repayReverseBpmApproveReq.getWorkOrderNo());
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy
                .selectRecordByWorkOrderNo(repayReverseBpmApproveReq.getWorkOrderNo());
        String tips = "";
        if ("同意".equals(repayReverseBpmApproveReq.getActionName())) {
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                log.warn("根据任务号{}找不到对应工单信息", repayReverseBpmApproveReq.getWorkOrderNo());
                throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
            }

            checkAccountTradeId(workOrderRepayReverseWithBLOBs);
            try {
                //校验是否有提前结清手续费
                checkSettleFee(workOrderRepayReverseWithBLOBs);
            }catch (CjjClientException ex){
                tips = ex.getMessage();
            }catch (Exception ex){
                log.warn("approvalPreCheckV2 errMsg:{}", ex.getMessage());
                tips = ErrorCodeMsgEnum.SYSTEM_ERROR.getDesc();
            }
        }
        return tips;
    }

    /**
     * 还款冲销bpm审批
     * @param repayReverseBpmApproveReq req
     */
    public void repayReverseBpmWorkOrderApprove(RepayReverseBpmApproveReq repayReverseBpmApproveReq) {
        log.info("执行还款冲销bpm审批：{}", repayReverseBpmApproveReq.getWorkOrderNo());
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy
                .selectRecordByWorkOrderNo(repayReverseBpmApproveReq.getWorkOrderNo());
        if ("同意".equals(repayReverseBpmApproveReq.getActionName())) {
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                log.warn("根据任务号{}找不到对应工单信息", repayReverseBpmApproveReq.getWorkOrderNo());
                throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
            }
            checkWorkOrderStatus(workOrderRepayReverseWithBLOBs);
            checkAccountTradeId(workOrderRepayReverseWithBLOBs);
        }
        RepayReverseConfig repayReverseConfig = configs.getRepayReverseConfig();
        String uid = ParameterThreadLocal.getUid();
        Map<String, String> param = new HashMap<>();
        param.put("submitUid", uid); //审批人（摩卡系统uuid和下面的p_u相同）
        param.put("processKey", repayReverseConfig.getProcessKey()); //processKey
        param.put("taskInstId", repayReverseBpmApproveReq.getTaskInstId()); //任务实例ID
        param.put("processInstId", repayReverseBpmApproveReq.getProcessInstId()); //e流程实例ID
        param.put("actionName", repayReverseBpmApproveReq.getActionName()); //审核动作（默认为同意/不同意）
        param.put("commentMsg", repayReverseBpmApproveReq.getCommentMsg()); //审批意见/留言
        oaPlusFeignDelegator.completeTask(param);
    }
}
