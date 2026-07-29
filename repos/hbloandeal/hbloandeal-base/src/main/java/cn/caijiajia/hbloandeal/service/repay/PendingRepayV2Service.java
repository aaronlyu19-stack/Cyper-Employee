package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.resp.feign.UserReapplyInfoResponse;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.UserAuditStatusInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import cn.caijiajia.hbloandeal.config.ApiChannelCoreConfiguration;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.HbapplycollectFeignClient;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountAddUpLimitService;
import cn.caijiajia.hbloandeal.service.repay.builder.ConcurrentPendingRepayBuildService;
import cn.caijiajia.hbloandeal.service.repay.builder.PendingRepayBuildParams;
import cn.caijiajia.hbloandeal.service.repay.builder.PendingRepayGroupInfo;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.TransLogLendExtendResp;
import cn.caijiajia.loanproduct.common.constant.AuditStatusEnum;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.ReapplyStatusEnum;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanproduct.common.constant.enjoypay.BillTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PendingRepayV2Service {

    @Autowired
    private Configs configs;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private AccountAddUpLimitService accountAddUpLimitService;

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClient;

    @Autowired
    private HbapplycollectFeignClient hbapplycollectFeignClient;

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ConcurrentPendingRepayBuildService concurrentPendingRepayBuildService;

    @Autowired
    private ApiChannelCoreConfiguration apiChannelCoreConfiguration;

    private static final String AUDIT = "AUDIT";

    private static final String H5_REPAY_JUMP_URL = "h5RepayJumpUrl";

    @BizAopSlice(scenario = BizScenario.LOAD_PACK_REPAY_LIST)
    public PendingRepayInfoResp getPendingRepaymentInfo() {
        List<PendingRepayInfoResp.PendingRepayment> repayments = Lists.newArrayList();
        String uid = ParameterThreadLocal.getUid();

        // 异步获取账户信息
        Future<List<Map>> accountsFuture = getAccountsFuture(uid);

        // 异步获取用户状态
        Future<String> userStatusFuture = getUserStatusFuture(uid);

        // 异步还享未结清花账单
        Future<BillQueryResp> billQueryRespFuture = getBillQueryRespFuture(uid);

        // 传入参数请求订单分期计划查询接口   284.24 ms
        List<StagePlanDom> stagePlanDomList = getStagePlanDoms(uid);

        // 是否是组合订单 和 getLoanDetailUrl
        List<String> orderList = stagePlanDomList.stream().map(StagePlanDom::getOrderNo).distinct().collect(Collectors.toList());
        List<String> combineOrderList = Lists.newArrayList();
        Map<String, TransLogLendExtendResp> loanDetailMap = getLoanDetailUrl(orderList, combineOrderList);


        List<Map> accounts;
        try {
            accounts = accountsFuture.get();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }

        // 待处理数据组装
        PendingRepayBuildParams pendingRepayBuildParams = PendingRepayBuildParams.builder()
                .uid(uid)
                .stagePlanDoms(stagePlanDomList)
                .accounts(accounts)
                .loanDetailMap(loanDetailMap)
                .combineOrderList(combineOrderList)
                .build();

        // 分期数据处理: 30日待还 和 总待还
        PendingRepayGroupInfo pendingRepayGroupInfo = concurrentPendingRepayBuildService.buildPendingRepayGroup(pendingRepayBuildParams);

        // 30日待还
        PendingRepayInfoResp.PendingRepayment thirtyPendingRepayment = pendingRepayGroupInfo.getThirtyDaysRepayInfo();

        // 总待还
        PendingRepayInfoResp.PendingRepayment totalPendingRepayment = pendingRepayGroupInfo.getTotalRepayInfo();

        List<PendingRepayInfoResp.RepaymentGroups> thirtyGroups = thirtyPendingRepayment.getRepaymentGroups();
        List<PendingRepayInfoResp.RepaymentGroups> totalGroups = totalPendingRepayment.getRepaymentGroups();

        // 还享花未还清账单
        BillQueryResp billQueryResp;
        try {
            billQueryResp = billQueryRespFuture.get();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }
        if (billQueryResp != null) {
            buildEnjoyPayBill(thirtyPendingRepayment, billQueryResp, PendingRepaymentTypeEnum.THIRTY_DAY);
            buildEnjoyPayBill(totalPendingRepayment, billQueryResp, PendingRepaymentTypeEnum.TOTAL);
        }

        if (CollectionUtils.isNotEmpty(thirtyGroups)) {
            repayments.add(thirtyPendingRepayment);
        }

        if (CollectionUtils.isEmpty(thirtyGroups) && CollectionUtils.isNotEmpty(totalGroups)) {
            repayments.add(thirtyPendingRepayment);
        }

        if (CollectionUtils.isNotEmpty(totalGroups)) {
            repayments.add(totalPendingRepayment);
        }

        String userStatus;
        try {
            userStatus = userStatusFuture.get();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }
        return PendingRepayInfoResp.builder()
                .pendingRepayment(repayments)
                .userStatus(userStatus)
                .buttonName(AUDIT.equals(userStatus) ? "立即借款" : "")
                .build();
    }

    /**
     * 异步获取账户信息
     *
     * @param uid
     * @return
     */
    private Future<List<Map>> getAccountsFuture(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            List<String> businessTypes = Lists.newArrayList(cn.caijiajia.loanutil.enums.BusinessTypeEnum.BALANCE_TRANSFER.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.CASH.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.CREDIT_TRANSACTION.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.HUGE_LOAN.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.HB_IMPREST.toString(),
                    cn.caijiajia.loanutil.enums.BusinessTypeEnum.BUSINESS_LOAN.toString());
            return accountAddUpLimitService.listAccountLimitMaps(uid, businessTypes);
        });
    }

    /**
     * 异步 获取用户授信状态
     *
     * @param uid
     * @return
     */
    private Future<String> getUserStatusFuture(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            UserAuditStatusInfo userInfo = hbapplycollectFeignClient.getUserAuditStatusInfo(uid);
            String status = userInfo.getAuditStatus();
            UserReapplyInfoResponse userReapplyInfo = applyCollectorFeignClient.getUserReapplyInfo(uid);
            if (userReapplyInfo != null && ReapplyStatusEnum.fromCode(userReapplyInfo.getStatus()) == ReapplyStatusEnum.NOT_START && userReapplyInfo.getSteps() != null) {
                if (isOverReapplyTime(userReapplyInfo)) {
                    status = "AUDIT";
                } else {
                    status = "APPLY";
                }
            } else {
                if (AuditStatusEnum.CREATED.toString().equals(status)) {
                    status = "APPLY";
                } else if (AuditStatusEnum.DENIED.toString().equals(status) || AuditStatusEnum.AUDITING.toString().equals(status)) {
                    status = "AUDIT";
                } else if (AuditStatusEnum.ACCEPTED.toString().equals(status)) {
                    status = "ACCEPT";
                }
            }
            return status;
        });
    }

    /**
     * 异步获取还享花账单
     *
     * @param uid
     * @return
     */
    private Future<BillQueryResp> getBillQueryRespFuture(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
                BillQueryReq billQueryReq = new BillQueryReq();
                billQueryReq.setUid(uid);
                billQueryReq.setExcludePayOff(true);
                return loanBillFeignClient.billQuery(billQueryReq);
            }
            return null;
        });
    }

    /**
     * 分期计划
     *
     * @param uid
     * @return
     */
    private List<StagePlanDom> getStagePlanDoms(String uid) {
        //传入参数请求订单分期计划查询接口
        List<StagePlanDom> stagePlanDomList = Lists.newArrayList();
        StagePlanQueryReq stagePlanQueryReq = new StagePlanQueryReq();
        stagePlanQueryReq.setUid(uid);
        stagePlanQueryReq.setFetchPendingPlan(true);
        List<StagePlanDom> stagePlanDoms = tradeOrderFeignClient.queryStagePlan(stagePlanQueryReq);

        //过滤拍拍贷订单
        List<String> filterChannelList = apiChannelCoreConfiguration.filterChannelList();
        stagePlanDoms = stagePlanDoms.stream().filter(x-> !filterChannelList.contains(x.getChannel())).collect(Collectors.toList());
        log.info("获取所有待还分期 stagePlanDomList:{}",JSONObject.toJSONString(stagePlanDoms));
        
        //先筛选出非还享花的逾期，在借，处理中的分期订单
        List<String> bizTypeCodes = Lists.newArrayList(BizTypeCode.ENJOY_PAY.name(), BizTypeCode.FOCUS_LOAN_CORE.name());
        List<String> stageOrderStatuses = Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.THIRD_PAYING.name());

        for (StagePlanDom stagePlanDom : stagePlanDoms) {
            // TODO: stagePlanDom 为空表示 tradeorder 未从 docking 获取到订单信息 (可能因为超时, 都是轻资产订单), 需要产品给出轻资产的展示方案
            if (stagePlanDom == null) {
                throw new CjjClientException(ErrorResponseConstants.LOAD_REPAY_TIMEOUT_CODE, ErrorResponseConstants.LOAD_REPAY_TIMEOUT_MSG);
            }
            String accountType = stagePlanDom.getAccountType();
            String planStatus = stagePlanDom.getPlanStatus();
            if (!bizTypeCodes.contains(accountType) && stageOrderStatuses.contains(planStatus)) {
                stagePlanDomList.add(stagePlanDom);
            }
        }
        return stagePlanDomList;
    }


    private Map<String, TransLogLendExtendResp> getLoanDetailUrl(List<String> orderList, List<String> combineOrderList) {
        Map<String, TransLogLendExtendResp> loanDetailMap = Maps.newHashMap();
        List<TransLogLendExtendResp> transLogLendExtendRespList = transLogService.getTransLogLendExtend(orderList);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(transLogLendExtendRespList)) {
            transLogLendExtendRespList.forEach(transLogLendExtendResp -> {
                if (transLogLendExtendResp.isCombine()) {
                    combineOrderList.add(transLogLendExtendResp.getOrderNo());
                }
                loanDetailMap.put(transLogLendExtendResp.getOrderNo(), transLogLendExtendResp);
            });
        }
        return loanDetailMap;
    }


    private boolean isOverReapplyTime(UserReapplyInfoResponse userReapplyInfo) {
        return new Date().after(userReapplyInfo.getEffectiveEnd());
    }


    /**
     * 还享未结清花账单
     *
     * @return
     * @Param
     */
    private void buildEnjoyPayBill(PendingRepayInfoResp.PendingRepayment pendingRepayment, BillQueryResp billQueryResp, PendingRepaymentTypeEnum typeEnum) {
        if (CollectionUtils.isEmpty(billQueryResp.getBills())) {
            return;
        }
        List<PendingRepayInfoResp.RepaymentItems> repaymentItemsList = Lists.newArrayList();
        Integer payingAmount = billQueryResp.getPayingAmount();
        payingAmount = (payingAmount > 0 ? payingAmount : 0);
        Integer repaymentAmount = 0;

        boolean isGray = false;
        String repayingAmountDesc = null;
        // 处理中的账单
        if (payingAmount > 0) {
            isGray = true;
            repayingAmountDesc = "还款处理中-" + TradeUtils.decimalFormatFromFen(payingAmount);
        }

        List<BillDetailBo> list = billQueryResp.getBills();
        list.sort((o1, o2) -> {
            Integer int1 = Integer.parseInt(o1.getBillCycle());
            Integer int2 = Integer.parseInt(o2.getBillCycle());
            return int1.compareTo(int2);
        });

        int i = 0;
        for (BillDetailBo billDetailBo : list) {
            // 还款日期
            Date repayDate = billDetailBo.getRepayDate();
            // 30日内 非待还
            if (PendingRepaymentTypeEnum.THIRTY_DAY.equals(typeEnum) && DateUtil.getDiffDays(new Date(), repayDate) > 30) {
                continue;
            }
            Integer amount = billDetailBo.getLeftAmount();
            String billCycle = billDetailBo.getBillCycle();

            // 账单话术
            String orderInfo;
            String createdAt;
            if (BillStatusEnum.EXCEED.equals(billDetailBo.getStatus())) {
                orderInfo = "账单周期 " + DateUtil.convert2Str(billDetailBo.getBillCycleStartDate(), DateUtil.MMDD) + "-" + DateUtil.convert2Str(billDetailBo.getOutAccountDate(), DateUtil.MMDD);
                createdAt = "<font size=12 color='FF322C'>已逾期" + DateUtil.getDiffDays(repayDate, new Date()) + "天</font>";
            } else {
                orderInfo = "最晚还款日为" + DateUtil.convert2Str(repayDate, DateUtil.MD);
                createdAt = "还剩<font color='FF322C'>" + DateUtil.getDiffDays(new Date(), repayDate) + "</font>天还款";
            }

            String remindInfo = null;
            if (BillStatusEnum.OUT_ACCOUNT.equals(billDetailBo.getStatus())) {
                remindInfo = "已出账";
            } else if (BillStatusEnum.NOT_OUT_ACCOUNT.equals(billDetailBo.getStatus())) {
                remindInfo = "未出账";
            }

            // 计算待还金额
            if (amount > payingAmount) {
                amount -= payingAmount;
                payingAmount = 0;
            } else {
                payingAmount -= amount;
                amount = 0;
            }
            repaymentAmount += amount;

            // 详细信息 url
            String detailUrl = null;
            boolean isShowEnjoyPayNew = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_NEW, configs);
            if (isShowEnjoyPayNew && billCycle != null) {
                detailUrl = buildDetailUrlForLoanCore(billCycle);
            }
            repaymentItemsList.add(PendingRepayInfoResp.RepaymentItems.builder()
                    .amount(amount)
                    .amountStr("¥" + TradeUtils.decimalFormatFromFen(amount))
                    .createdAt(createdAt)
                    .orderInfo(orderInfo)
                    .remindInfo(remindInfo)
                    .businessType(cn.caijiajia.cardengine.common.constant.BizTypeCode.ENJOY_PAY.name())
                    .gray(isGray)
                    .productType(BizTypeCode.ENJOY_PAY.name())
                    .billCycle(billCycle)
                    .detailUrl(detailUrl)
                    .build());
        }

        // 如果 30日内无待还 或者 总待还里无待还，直接返回
        if(CollectionUtils.isEmpty(repaymentItemsList)){
            return;
        }
        pendingRepayment.getRepaymentGroups().add(
                PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName("还享花")
                        .repayingAmountDesc(repayingAmountDesc)
                        .repaymentItems(repaymentItemsList)
                        .repaymentAmount(TradeUtils.decimalFormatFromFen(repaymentAmount))
                        .build());
    }

    private String buildDetailUrlForLoanCore(String billCycle) {
        String repayJumpUrl = String.valueOf(configs.getEnjoyPayNewConfig().get(H5_REPAY_JUMP_URL));
        String billType = "";
        String nowDateStr = DateUtil.convert2Str(new Date(), DateUtil.YYYYMM);
        int compare = DateUtil.compareDate(billCycle, nowDateStr);
        if (compare == 0) {
            billType = BillTypeEnum.REPAY.name();
        } else if (compare == -1) {
            billType = BillTypeEnum.TO_REPAY.name();
        } else if (compare == 1) {
            billType = BillTypeEnum.HISTORY.name();
        }
        return repayJumpUrl + billType;
    }
}

