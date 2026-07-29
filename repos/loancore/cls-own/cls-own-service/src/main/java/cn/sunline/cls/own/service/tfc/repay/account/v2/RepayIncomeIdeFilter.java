package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.facility.bo.RepayIncomeCheckConfig;
import cn.sunline.cls.base.facility.config.BizLogConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeNegotiatePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayLoanInfo.RepayTermInfo;
import cn.sunline.cls.own.service.api.tfm.proto.v2.*;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;

import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款入账基础校验
 * 1.入参非空
 * 2.幂等
 * 3.锁单和入账数据一致性
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeIdeFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private OrderInquirer orderInquirer;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;
    @Autowired
    private NegotiateInquirer negotiateInquirer;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();
        String origExtBizOrderId = req.getOrigExtBizOrderId();

        try {
            final BizLogConfig bizLogConfig = loanCoreAppConfig.getBizLogConfig();
            if (bizLogConfig.isPrintRepayIncomeReq()) {
                final String reqData = JSON.toJSONString(req);
                log.info("repay income req is:{},", reqData);
            }
            // 加载订单产品
            checkOrderProduct(req);
            // 参数校验
            this.paramCheck(req);
            // 加载锁单数据
            List<ClsOrder> clsOrders = this.loadRepayOrders(origExtBizOrderId);
            // 幂等校验
            RepayIncomeV2Resp repayIncomeV2Resp = this.idempotentCheck(req, clsOrders);
            if (repayIncomeV2Resp != null) {
                log.info("流水号:{},还款入账幂等,入账流水号已存在库中,不做重复入账", origExtBizOrderId);
                repayIncomeV2Resp.setRespCode(RespCode.S_000.name());
                repayIncomeV2Resp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
                repayIncomeV2Resp.setSuccessInd(SuccessType.Y.name());
                context.setRespInfo(repayIncomeV2Resp);
                return ExecuteStatus.STOP;
            }

            // 检查入账数据和锁单数据是否一致
            checkIncomeDetails(req, clsOrders);

            // 过滤已结清订单
            clsOrders = clsOrders.stream()
                    .filter(clsOrder -> OrderStatus.J.equals(clsOrder.getOrderStatus()))
                    .collect(Collectors.toList());

            // 设置订单流水信息
            Map<String, ClsOrder> orderMap = clsOrders.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getBillNo()))
                    .collect(Collectors.toMap(clsOrder -> Optional.ofNullable(clsOrder.getStmtNo()).orElse("null") + clsOrder.getBillNo(), clsOrder -> clsOrder));
            ClsOrder parentOrder = clsOrders.stream().filter(clsOrder -> StringUtils.isBlank(clsOrder.getBillNo())).findFirst().orElse(null);
            context.setParentOrder(parentOrder);
            context.setClsOrderList(clsOrders);
            context.getLoanInfo().setOrderMap(orderMap);

            // 设置业务时间
            Date bizDateTime = globalManagementService.getSystemStatus().getBizDateTime();
            context.setProcessDate(bizDateTime);
            context.getLoanInfo().setProcessDate(bizDateTime);

            // ~ 加载扩展表
            List<String> billNos = clsOrders.stream().map(ClsOrder::getBillNo).filter(Objects::nonNull).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(billNos)){
                Map<String, ClsLoanExt> loanExtMap = loanInquirer.findClsLoanExtByBillNos(billNos);
                context.getLoanInfo().setClsLoanExtMap(loanExtMap);

                Map<String, ClsLoanMonitor> loanMonitorMap = loanInquirer.findClsLoanMonitorByBillNos(billNos, Constants.REFUND_AMOUNT);
                context.getLoanInfo().setClsLoanMonitorMap(loanMonitorMap);
            }

            // 增加协商还款校验
            this.checkIncomeNegotiatePlanTrial(req, billNos);

            return ExecuteStatus.CONTINUE;
        } catch (ProcessException e) {
            log.warn("RepayIncomeIdeFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 协商还款入账检查
     *
     * @param req
     * @param billNos
     */
    private void checkIncomeNegotiatePlanTrial(RepayIncomeV2Req req, List<String> billNos) {
        final List<RepaymentDetail> repaymentDetails = req.getRepaymentDetails();
        if (CollectionUtils.isEmpty(repaymentDetails)) {
            return;
        }
        final Map<String, ClsNegotiateFlow> clsNegotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(billNos, NegotiateStatus.S);
        if (clsNegotiateFlowMap != null && !clsNegotiateFlowMap.isEmpty()) {
            for (RepaymentDetail repaymentDetail : repaymentDetails) {
                final List<IncomeOrderTrial> repaymentOrderInfos = repaymentDetail.getRepaymentOrderInfos();
                if (CollectionUtils.isNotEmpty(repaymentOrderInfos)) {
                    for (IncomeOrderTrial repaymentOrderInfo : repaymentOrderInfos) {
                        String billNo = repaymentOrderInfo.getBillNo();
                        final ClsNegotiateFlow clsNegotiateFlow = clsNegotiateFlowMap.get(billNo);
                        final List<IncomeNegotiatePlanTrial> incomeNegotiatePlanTrialList = repaymentOrderInfo.getIncomeNegotiatePlanTrialList();
                        if (clsNegotiateFlow != null && CollectionUtils.isEmpty(incomeNegotiatePlanTrialList)) {
                            RespCode.E_001.exception("协商还款订单无协商还款冲销分期计划" + billNo);
                        }
                        if (clsNegotiateFlow == null && CollectionUtils.isNotEmpty(incomeNegotiatePlanTrialList)) {
                            RespCode.E_001.exception("非协商还款订单存在协商还款冲销分期计划" + billNo);
                        }
                    }
                }
            }
        }
    }

    /**
     * 加载订单产品
     * 暂不兼容只传账单场景
     * 如果只传订单号未传分期明细，同时产品支持随借随还，加载订单下所有分期
     *
     * @param req 还款请求
     * @return 产品列表
     */
    private void checkOrderProduct(RepayIncomeV2Req req) {
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            List<String> lockBillNos = repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).collect(Collectors.toList());
            List<ClsLoan> lockLoans = loanInquirer.findLoanByBillNos(lockBillNos);
            if (CollectionUtils.isNotEmpty(lockLoans)) {
                Map<String, ClsLoan> loanMaps = lockLoans.stream().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
                for (RepayLoanInfo repayDetail : repayLoanInfos) {
                    String billNo = repayDetail.getBillNo();
                    List<RepayTermInfo> repayTermInfos = repayDetail.getRepayTermInfos();
                    if (StringUtils.isNotBlank(billNo) && CollectionUtils.isEmpty(repayTermInfos)) {
                        repayTermInfos = Lists.newArrayList();
                        ClsLoan clsLoan = loanMaps.get(billNo);
                        if (this.supportFreeRepayProduct(clsLoan.getProductCd())) {
                            List<ClsTerm> termByBillNo = loanInquirer.findTermByBillNo(billNo);
                            for (ClsTerm clsTerm : termByBillNo) {
                                RepayTermInfo repayTermInfo = new RepayTermInfo();
                                repayTermInfo.setTermNo(clsTerm.getTermNo());
                                repayTermInfo.setTermId(clsTerm.getTermId());
                                repayTermInfos.add(repayTermInfo);
                            }
                            repayDetail.setRepayTermInfos(repayTermInfos);
                        } else {
                            RespCode.E_003.exception(String.format("流水号:%s,还款分期为空", req.getOrigExtBizOrderId()));
                        }
                    }
                }
            }
        }
    }
    /**
     * 检查当前产品是否支持随借随还
     *
     * @param productCd  产品码
     * @return
     */
    private Boolean supportFreeRepayProduct(String productCd) {
        Product product = unifiedParameterFacility.retrieveParameterObject(productCd, Product.class);
        if (product != null) {
            if (SuccessType.Y.name().equals(product.getSupportAnyRepayInd())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 校验入账订单
     *
     * @param req
     * @param clsOrders
     */
    private void checkIncomeDetails(RepayIncomeV2Req req, List<ClsOrder> clsOrders) {
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            List<String> incomeBillNos = repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).distinct().collect(Collectors.toList());
            List<String> incomeTermIds = repayLoanInfos.stream().map(RepayLoanInfo::getRepayTermInfos).flatMap(Collection::parallelStream).map(RepayTermInfo::getTermId).distinct().collect(Collectors.toList());

            List<ClsLoan> loanByBillNos = loanInquirer.findLoanByBillNos(incomeBillNos);
            boolean skip = false;
            if (CollectionUtils.isNotEmpty(loanByBillNos)) {
                RepayIncomeCheckConfig incomeCheckConfig = loanCoreAppConfig.getIncomeCheckConfig();
                List<String> skipCheckBanks = incomeCheckConfig.getSkipCheckBanks();
                skip = loanByBillNos.stream().anyMatch(clsLoan -> skipCheckBanks.contains(clsLoan.getBank()) || this.recalculateStagePlan(clsLoan.getBillNo(), req.getRepaymentLoanResultsNew()));
            }

            if (!skip) {
                List<String> repayBillNos = clsOrders.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getBillNo())).map(ClsOrder::getBillNo).distinct().collect(Collectors.toList());
                List<String> repayTermIds = clsOrders.stream().map(ClsOrder::getLockTermDetails).map(this::parseLockTermDetails).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList());

                boolean billNoNotMatch = incomeBillNos.stream().anyMatch(billNo -> !repayBillNos.contains(billNo));
                boolean termIdNotMatch = incomeTermIds.stream().anyMatch(termId -> !repayTermIds.contains(termId));
                if (billNoNotMatch || termIdNotMatch) {
                    RespCode.E_003.exception(String.format("流水号:%s,锁单信息和入账订单信息不一致", req.getOrigExtBizOrderId()));
                }
            }

        }

        List<String> incomeStmts = req.getRepayStmts();
        if (CollectionUtils.isNotEmpty(incomeStmts)) {
            List<String> repayStmts = clsOrders.stream().map(ClsOrder::getStmtNo).collect(Collectors.toList());
            boolean stmtNotMatch = incomeStmts.stream().anyMatch(stmtNo -> !repayStmts.contains(stmtNo));
            if (stmtNotMatch) {
                RespCode.E_003.exception(String.format("流水号:%s,锁单信息和入账账单信息不一致", req.getOrigExtBizOrderId()));
            }
        }
    }

    /**
     * 根据算费返回是否支持还未来期
     *
     * @param billNo
     * @param repaymentLoanResults
     * @return
     */
    private boolean recalculateStagePlan(String billNo, Map<String, RepaymentLoanResult> repaymentLoanResults) {
        if (repaymentLoanResults == null) {
            return false;
        }
        final RepaymentLoanResult repaymentLoanResult = repaymentLoanResults.get(billNo);
        if (repaymentLoanResult == null) {
            return false;
        }
        return repaymentLoanResult.isRecalculateStagePlan();
    }



    /**
     * 幂等校验
     *
     * @param clsOrders
     */
    private RepayIncomeV2Resp idempotentCheck(RepayIncomeV2Req req, List<ClsOrder> clsOrders) {
        List<String> bizOrderIds = req.getIncomeDetails().stream().map(IncomeDetail::getExtBizOrderId).distinct().collect(Collectors.toList());
        List<ClsOrder> incomeOrders = clsOrders.stream()
                .filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getBillNo()) && StringUtils.isNotBlank(clsOrder.getExtBizOrderId()) && bizOrderIds.contains(clsOrder.getExtBizOrderId())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(incomeOrders)) {
            List<String> extBizOrderIds = req.getIncomeDetails().stream().map(IncomeDetail::getExtBizOrderId).collect(Collectors.toList());
            boolean anyMatch = incomeOrders.stream().anyMatch(clsOrder -> !extBizOrderIds.contains(clsOrder.getExtBizOrderId()));
            if (anyMatch) {
                RespCode.E_003.exception(String.format("流水号:%s,入账流水与幂等数据不匹配", req.getOrigExtBizOrderId()));
            }
            return getConfirmRepayResp(req, incomeOrders);
        }
        return null;
    }

    /**
     * 构建幂等返回对象
     *
     * @param req
     * @param incomeOrders
     * @return
     */
    private RepayIncomeV2Resp getConfirmRepayResp(RepayIncomeV2Req req, List<ClsOrder> incomeOrders) {
        RepayIncomeV2Resp repayIncomeV2Resp = new RepayIncomeV2Resp();
        repayIncomeV2Resp.setUid(req.getUid());
        repayIncomeV2Resp.setRepayAmount(req.getTotalAmount());
        repayIncomeV2Resp.setRepayStatus(RepayIncomeV2Resp.SUCCESS_REPAY_STATUS);
        repayIncomeV2Resp.setIncomeDate(globalManagementService.getSystemStatus().getBizDateTime());
        int incomeAmt = incomeOrders.stream().mapToInt(clsOrder -> Optional.ofNullable(clsOrder.getDealAmt()).map(BigDecimal::intValue).orElse(0)).sum();
        repayIncomeV2Resp.setIncomeAmount(incomeAmt);
        List<String> repayStmts = incomeOrders.stream().filter(clsOrder -> StringUtils.isNotBlank(clsOrder.getStmtNo())).map(ClsOrder::getStmtNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(repayStmts)) {
            List<ClsStmt> clsStmts = stmtInquirer.findClsStmtByUidAndStmNo(req.getUid(), repayStmts);
            if (CollectionUtils.isNotEmpty(clsStmts)) {
                repayIncomeV2Resp.setSettleStmtList(clsStmts.stream().filter(clsStmt -> RepayStatus.S.name().equals(clsStmt.getRepayStatus()))
                        .map(ClsStmt::getStmtNo).collect(Collectors.toList()));
            }
        }
        List<String> repayBillNos = incomeOrders.stream().map(ClsOrder::getBillNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(repayBillNos)) {
            List<ClsLoan> clsLoans = loanInquirer.findLoanByBillNos(repayBillNos);
            if (CollectionUtils.isNotEmpty(clsLoans)) {
                repayIncomeV2Resp.setSettleLoanList(clsLoans.stream().filter(clsLoan -> LoanStatus.S.equals(clsLoan.getLoanStatus()) || LoanStatus.A.equals(clsLoan.getLoanStatus()))
                        .map(ClsLoan::getBillNo).collect(Collectors.toList()));
            }
        }
        List<String> repayTermIds = incomeOrders.stream().map(ClsOrder::getLockTermDetails).map(this::parseLockTermDetails).flatMap(Collection::stream).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(repayTermIds)) {
            List<ClsTerm> clsTerms = loanInquirer.findTermByBillNoAndTermId(repayBillNos, repayTermIds);
            if (CollectionUtils.isNotEmpty(clsTerms)) {
                repayIncomeV2Resp.setSettleTermList(clsTerms.stream().filter(clsTerm -> TermStatus.S.equals(clsTerm.getTermStatus()) || TermStatus.A.equals(clsTerm.getTermStatus()))
                        .map(ClsTerm::getTermId).collect(Collectors.toList()));
            }
        }
        repayIncomeV2Resp.setRepayIdempotent(true);
        return repayIncomeV2Resp;
    }

    private List<String> parseLockTermDetails(String lockTermDetails) {
        List<String> lockTerms = Lists.newArrayList();
        if (cn.sunline.common.StringUtils.isNotBlank(lockTermDetails)) {
            LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
            String loanTermDetails = details.getLoanTermDetails();
            if (cn.sunline.common.StringUtils.isNotBlank(loanTermDetails)) {
                List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>(){}.getType());
                lockTerms.addAll(lockDetails);
            }
        }
        return lockTerms;
    }

    /**
     * 加载并校验还款流水号对应订单流水
     * 1. 校验父订单
     *
     * @param origExtBizOrderId
     * @return
     */
    private List<ClsOrder> loadRepayOrders(String origExtBizOrderId) {
        List<ClsOrder> clsOrders = orderInquirer.findOrderByOrigOrderIdList(origExtBizOrderId);
        if (CollectionUtils.isEmpty(clsOrders)) {
            RespCode.E_003.exception(String.format("流水号:%s,根据还款流水号,未找到对应的订单", origExtBizOrderId));
        }
        ClsOrder parentOrder = clsOrders.stream().filter(clsOrder -> StringUtils.isBlank(clsOrder.getBillNo())).findFirst().orElse(null);
        if (parentOrder == null) {
            RespCode.E_003.exception(String.format("流水号:%s,加载支付订单失败,找不到还款流水号的父订单", origExtBizOrderId));
        }
        if (!OrderStatus.J.equals(parentOrder.getOrderStatus())) {
            RespCode.E_003.exception(String.format("流水号:%s,还款入账幂等,还款流水号的父账单状态为%s,没有上锁不执行还款入账", origExtBizOrderId, parentOrder.getOrderStatus()));
        }
        return clsOrders;
    }


    /**
     * 入参校验
     * 还款账期和还款订单不能同时为空
     *
     * @param req
     */
    private void paramCheck(RepayIncomeV2Req req) {
        List<IncomeDetail> incomeDetails = req.getIncomeDetails();
        List<RepaymentDetail> repaymentDetails = req.getRepaymentDetails();
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtil.isEmpty(incomeDetails) && CollectionUtils.isEmpty(repaymentDetails)) {
            RespCode.E_001.exception(String.format("流水号:%s,扣款入账明细不能为空", req.getOrigExtBizOrderId()));
        }
        boolean anyMatch = CollectionUtils.isEmpty(req.getRepayStmts()) && CollectionUtils.isEmpty(repayLoanInfos);
        if (anyMatch) {
            RespCode.E_001.exception(String.format("流水号:%s,还款账期和还款订单不能同时为空", req.getOrigExtBizOrderId()));
        }
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            for (RepayLoanInfo repayLoanInfo : repayLoanInfos) {
                String billNo = repayLoanInfo.getBillNo();
                List<RepayTermInfo> repayTermInfos = repayLoanInfo.getRepayTermInfos();
                if (StringUtils.isBlank(billNo) || CollectionUtils.isEmpty(repayTermInfos)) {
                    RespCode.E_001.exception(String.format("流水号:%s,还款订单数据错误", req.getOrigExtBizOrderId()));
                }
            }
        }
        if (CollectionUtils.isNotEmpty(req.getRepayStmts())) {
            req.setRepayStmts(req.getRepayStmts().stream().distinct().collect(Collectors.toList()));
        }
    }
}
