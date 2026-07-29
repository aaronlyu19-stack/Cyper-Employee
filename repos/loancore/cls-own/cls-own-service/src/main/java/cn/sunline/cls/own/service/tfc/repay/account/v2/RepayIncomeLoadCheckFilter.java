package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.IncomeInfo;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.facility.util.ClsCollectionUtil;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <pre>
 * 还款入账数据加载并检查
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeLoadCheckFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {

    private Logger log = LoggerFactory.getLogger(RepayIncomeLoadCheckFilter.class);

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private SystemStatusService globalManagementService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private TermExtManager termExtManager;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();

        try {
            // 账单制还款校验
            repayStmtCheck(req);
            // 加载还款信息
            loadRepayInfo(req, context);
            // 加载入账信息
            List<IncomeInfo> incomeInfos = loadIncomeInfos(req, context.getParentOrder());
            context.setIncomeInfos(incomeInfos);
            // 加载loanInfo对象
            loadLoanInfo(context, req);

            return ExecuteStatus.CONTINUE;

        } catch (ProcessException e) {
            log.warn("RepayIncomeLoadCheckFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 加载上下文还款信息
     *
     * @param req
     * @param context
     */
    private void loadRepayInfo(RepayIncomeV2Req req, ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        List<String> repayStmts = req.getRepayStmts();
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayStmts)) {
            List<ClsStmt> clsStmts = stmtInquirer.findClsStmtByUidAndStmNo(req.getUid(), repayStmts);
            if (CollectionUtils.isEmpty(clsStmts) || clsStmts.size() != repayStmts.size()) {
                RespCode.E_003.exception(String.format("流水号:%s,还款账单信息错误", req.getOrigExtBizOrderId()));
            }
            context.setRepayStmts(clsStmts);
        }
        List<String> incomeBillNos = null;
        List<ClsTerm> incomeClsTerms = null;
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            incomeBillNos = repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).collect(Collectors.toList());
            List<String> incomeTermIds = repayLoanInfos.stream().map(RepayLoanInfo::getRepayTermInfos).flatMap(Collection::stream)
                    .map(RepayLoanInfo.RepayTermInfo::getTermId).collect(Collectors.toList());
            incomeClsTerms = loanInquirer.findTermByBillNoAndTermId(incomeBillNos, incomeTermIds);
        }
        if (CollectionUtils.isEmpty(repayLoanInfos) && CollectionUtils.isNotEmpty(repayStmts)) {
            incomeClsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(req.getUid(), repayStmts);
            if (CollectionUtils.isNotEmpty(incomeClsTerms)) {
                incomeBillNos = incomeClsTerms.stream().map(ClsTerm::getBillNo).collect(Collectors.toList());
            }
        }
        List<ClsLoan> incomeClsLoans = null;
        if (CollectionUtils.isNotEmpty(incomeBillNos)) {
            incomeClsLoans = loanInquirer.findLoanByBillNos(incomeBillNos);
        }
        if (CollectionUtils.isEmpty(incomeClsTerms) || CollectionUtils.isEmpty(incomeClsLoans)) {
            RespCode.E_003.exception(String.format("流水号:%s,还款订单信息错误", req.getOrigExtBizOrderId()));
        }
        context.setRepayLoanInfos(convertRepayClsLoanInfos(req.getOrigExtBizOrderId(), incomeClsLoans, incomeClsTerms));
    }

    /**
     * 加载loanInfo对象
     *
     * @param context
     * @param req
     */
    private void loadLoanInfo(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context, RepayIncomeV2Req req) {
        List<ClsStmt> repayStmts = context.getRepayStmts();
        List<RepayClsLoanInfo> repayClsLoanInfos = context.getRepayLoanInfos();

        List<ClsLoan> loanList = repayClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).collect(Collectors.toList());
        List<ClsTerm> termList = repayClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms).flatMap(Collection::parallelStream).collect(Collectors.toList());

        Map<String, ClsLoan> loanMap = loanList.stream().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
        List<String> billNos = loanList.stream().map(ClsLoan::getBillNo).collect(Collectors.toList());
        // 兼容中原逾期纵向入账
        termList = mergeTermList(req, termList, loanMap);
        Map<String, ClsTerm> termIdMap = convertTermIdMap(termList);

        Map<String, List<ClsTerm>> collect = termList.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        Map<String, Map<Integer, ClsTerm>> termsMap = collect.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> convertTermMap(entry.getValue())));
        Map<String, Map<String, ClsTerm>> mapInfo = collect.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> convertTermIdMap(entry.getValue())));

        LoanInfo loanInfo = context.getLoanInfo();
        loanInfo.setTermsMap(termsMap);
        loanInfo.setTermIdMap(termIdMap);
        loanInfo.setBillNos(billNos);
        loanInfo.setClsLoanList(loanList);

        // 加载分期扩展表
        List<String> termIds = termList.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
        List<ClsTermExt> clsTermExts = termExtManager.findTermExts(req.getUid(), billNos, termIds);
        Map<String, ClsTermExt> clsTermExtMap = ClsCollectionUtil.toMap(clsTermExts, ClsTermExt::getTermId, clsTermExt -> clsTermExt);
        loanInfo.setTermExtMap(clsTermExtMap);

        context.setMapInfo(mapInfo);
        context.setLoanMap(loanMap);
        context.setClsStmtList(repayStmts);
    }

    /**
     * 兼容中原逾期纵向入账
     * 兼容提前还当期纵向入账未来账期
     *
     * @param req
     * @param termList
     * @param loanMap
     * @return
     */
    private List<ClsTerm> mergeTermList(RepayIncomeV2Req req, List<ClsTerm> termList, Map<String, ClsLoan> loanMap) {
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        for (RepayLoanInfo repayLoanInfo : repayLoanInfos) {
            String billNo = repayLoanInfo.getBillNo();
            ClsLoan clsLoan = loanMap.get(billNo);
            // 指定配置资金包纵向入账
            Map<String, Integer> incomeMergeTermMap = loanCoreAppConfig.getIncomeMergeTermMap();
            if (clsLoan != null
                    && incomeMergeTermMap.containsKey(clsLoan.getBank())
                    && ObjectUtils.defaultIfNull(clsLoan.getOverdueDays(), 0) >= ObjectUtils.defaultIfNull(incomeMergeTermMap.get(clsLoan.getBank()), 0)) {
                termList.addAll(loanInquirer.findTermByBillNo(billNo));
            }
            // 算费返回提前还未来期
            final Map<String, RepaymentLoanResult> repaymentLoanResults = req.getRepaymentLoanResultsNew();
            if (repaymentLoanResults != null
                    && repaymentLoanResults.get(billNo) != null
                    && repaymentLoanResults.get(billNo).isRecalculateStagePlan()) {
                termList.addAll(loanInquirer.findTermByBillNo(billNo));
            }
        }
        termList = termList.stream().distinct().collect(Collectors.toList());
        return termList;
    }

    private Map<Integer, ClsTerm> convertTermMap(List<ClsTerm> termList) {
        return ClsCollectionUtil.toMap(termList, ClsTerm::getTermNo, clsTerm -> clsTerm);
    }

    private Map<String, ClsTerm> convertTermIdMap(List<ClsTerm> termList) {
        return ClsCollectionUtil.toMap(termList, ClsTerm::getTermId, clsTerm -> clsTerm);
    }

    private Map<String, ClsTermExt> convertTermExtMap(List<ClsTermExt> termExtList) {
        return ClsCollectionUtil.toMap(termExtList, ClsTermExt::getTermId, clsTermExt -> clsTermExt);
    }

    /**
     * 加载还款数据
     *
     * @param req
     * @param parentOrder
     */
    private List<IncomeInfo> loadIncomeInfos(RepayIncomeV2Req req, ClsOrder parentOrder) {
        List<IncomeInfo> incomeInfos = Lists.newArrayList();
        List<IncomeDetail> incomeDetails = req.getIncomeDetails();
        for (IncomeDetail incomeDetail : incomeDetails) {
            IncomeInfo incomeInfo = new IncomeInfo();
            incomeInfo.setIncomeNo(incomeDetail.getIncomeNo());
            incomeInfo.setChannel(incomeDetail.getChannel());
            incomeInfo.setDeductType(parentOrder.getOrderType().name());
            incomeInfo.setExtBizOrderId(incomeDetail.getExtBizOrderId());
            incomeInfo.setDockingIncomeDate(incomeDetail.getDockingIncomeDate());
            incomeInfos.add(incomeInfo);
        }
        return incomeInfos;
    }

    /**
     * 转换RepayClsLoanInfo对象
     *
     * @param extBizOrderId
     * @param incomeClsLoans
     * @param incomeClsTerms
     * @return
     */
    private List<RepayClsLoanInfo> convertRepayClsLoanInfos(String extBizOrderId, List<ClsLoan> incomeClsLoans, List<ClsTerm> incomeClsTerms) {
        List<RepayClsLoanInfo> repayClsLoanInfos = Lists.newArrayList();
        Map<String, List<ClsTerm>> incomeClsTermsGroup = incomeClsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        for (ClsLoan incomeClsLoan : incomeClsLoans) {
            RepayClsLoanInfo repayClsLoanInfo = new RepayClsLoanInfo();
            repayClsLoanInfo.setRepayClsLoan(incomeClsLoan);
            if (!incomeClsTermsGroup.containsKey(incomeClsLoan.getBillNo())) {
                RespCode.E_003.exception(String.format("流水号:%s,还款订单信息错误", extBizOrderId));
            }
            repayClsLoanInfo.setRepayClsTerms(incomeClsTermsGroup.get(incomeClsLoan.getBillNo()));
            repayClsLoanInfos.add(repayClsLoanInfo);
        }
        return repayClsLoanInfos;
    }


    /**
     * 账单制还款数据校验
     * 兼容账单制还款:账期未传但还的是账单制订单
     *
     * @param req
     */
    private void repayStmtCheck(RepayIncomeV2Req req) {
        List<String> repayStmts = req.getRepayStmts();
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();

        List<String> termWithStmts = null;
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            List<String> repayBillNos = repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).distinct().collect(Collectors.toList());
            List<String> repayTermIds = repayLoanInfos.stream().map(RepayLoanInfo::getRepayTermInfos)
                    .flatMap(Collection::stream).map(RepayLoanInfo.RepayTermInfo::getTermId).distinct().collect(Collectors.toList());
            List<ClsTerm> repayClsTerms = loanInquirer.findTermByBillNoAndTermId(repayBillNos, repayTermIds);
            if (CollectionUtils.isEmpty(repayClsTerms) || repayClsTerms.size() != repayTermIds.size()) {
                RespCode.E_003.exception(String.format("流水号:%s,还款分期信息错误", req.getOrigExtBizOrderId()));
            }
            termWithStmts = repayClsTerms.stream().filter(clsTerm -> StringUtils.isNotBlank(clsTerm.getStmtNo())).map(ClsTerm::getStmtNo).distinct().collect(Collectors.toList());
            List<ClsTerm> termWithoutStmts = repayClsTerms.stream().filter(clsTerm -> StringUtils.isBlank(clsTerm.getStmtNo())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(termWithStmts) && CollectionUtils.isNotEmpty(termWithoutStmts)) {
                RespCode.E_003.exception(String.format("流水号:%s,不允许账单制订单制同时还款", req.getOrigExtBizOrderId()));
            }
        }

        if (CollectionUtils.isNotEmpty(termWithStmts)) {
            if (CollectionUtils.isNotEmpty(repayStmts)) {
                boolean anyMatch = termWithStmts.stream().anyMatch(s -> !repayStmts.contains(s));
                if (anyMatch || termWithStmts.size() != repayStmts.size()) {
                    RespCode.E_003.exception(String.format("流水号:%s,还款分期和账期不匹配", req.getOrigExtBizOrderId()));
                }
            } else {
                req.setRepayStmts(termWithStmts);
            }
        }
    }

}
