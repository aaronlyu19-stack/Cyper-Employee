package cn.caijiajia.loancore.component.service.sync;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.BuybackStatus;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.service.loancode.FundLoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.dto.SyncTermDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 调账工具类
 */
@Service
public class AdjustUtilService {
    @Autowired
    private LoanCodeServiceUtil loanCodeServiceUtil;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private FundLoanCodeServiceUtil fundLoanCodeServiceUtil;
    @Autowired
    private TermQueryService termQueryService;

    /**
     * 提前结清回灌,缩额的补全未来分期。
     *
     * @param uid
     * @param billNo
     * @param repayTermRechargeList
     * @return
     */
    public List<SyncTermItemBO> rechargeEarlySettleEnhance(String uid,
                                                           String billNo,
                                                           List<SyncTermItemBO> repayTermRechargeList) {
        List<TermBO> term = termQueryService.loadTermMap(uid, Lists.newArrayList(billNo)).get(billNo);
        return rechargeEarlySettleEnhance(repayTermRechargeList, term);
    }

    public static List<SyncTermItemBO> rechargeEarlySettleEnhance(List<SyncTermItemBO> rechargeList,
                                                                  List<TermBO> term) {
        //未结清的分期
        List<TermBO> unpaidTerms = term.stream().filter(it -> !it.getTermStatus().isEnd()).collect(Collectors.toList());
        Set<Integer> unpaidTermNos = unpaidTerms.stream().map(TermBO::getTermNo).collect(Collectors.toSet());
        //未结清的回灌分期
        List<SyncTermItemBO> unpaidRecharge = rechargeList.stream()
                .filter(it->unpaidTermNos.contains(it.getTermNo())).collect(Collectors.toList());
        Set<Integer> unpaidRechargeTermNos = unpaidRecharge.stream().map(SyncTermItemBO::getTermNo)
                .collect(Collectors.toSet());

        int unpaidPrincipal = unpaidTerms.stream().mapToInt(TermBO::getPrincipal).sum();
        int unpaidRechargePrincipal = unpaidRecharge.stream().mapToInt(SyncTermItemBO::getPrincipal).sum();

        //回灌金额和未结清的回灌金额相等，处理缩期
        if (unpaidPrincipal == unpaidRechargePrincipal) {
            unpaidRecharge.addAll(unpaidTermNos.stream()
                    .filter(it -> !unpaidRechargeTermNos.contains(it))
                    .map(RepayTermRechargeBO::buildZero).collect(Collectors.toList()));
        }
        //排序处理一下
        unpaidRecharge.sort(Comparator.comparingInt(SyncTermItemBO::getTermNo));
        return unpaidRecharge;
    }

    /**
     * 调账数据转换
     *
     * @param termContext 调账上下文
     * @param loanCodeDOS loanCodeDOS
     * @param loanDOMap loanDOMap
     * @param termDOMap termDOMap
     * @param ledgerSeqDOMap ledgerSeqDOMap
     * @return 调账数据
     */
    public SyncTermDTO transferAdjustDTO(SyncTermContext termContext,
                                         List<LoanCodeDO> loanCodeDOS,
                                         Map<String, LoanDO> loanDOMap,
                                         Map<String, List<TermDO>> termDOMap,
                                         Map<String, LedgerSeqDO> ledgerSeqDOMap) {
        // 账务调整账务码
        List<LoanLogDO> loanLogDOS = Lists.newArrayList();
        List<TermLogDO> termLogDOS = Lists.newArrayList();
        updateDataAndLogByCode(termContext.getSyncTermBO(), termContext.getLoanCodeConfigMap(),
                loanCodeDOS, loanDOMap, termDOMap, ledgerSeqDOMap, loanLogDOS, termLogDOS);
        // 本次总tc
        // 过滤出本次实际变更term
        List<TermDO> dbTermList = LoanCodeUtils.filterChangeTermList(loanCodeDOS, termDOMap);
        List<LoanDO> dbLoanList = LoanCodeUtils.filterChangeLoanList(loanCodeDOS, loanDOMap);
        List<LedgerSeqDO> ledgerSeqDOS = LoanCodeUtils.filterChangeSeqList(loanCodeDOS, ledgerSeqDOMap);
        // 还款入账数据库对象
        return new SyncTermDTO()
                .setLedgerSeqDOList(ledgerSeqDOS)
                .setLoanDOList(dbLoanList)
                .setTermList(dbTermList)
                .setLoanLogDOList(loanLogDOS)
                .setTermLogDOList(termLogDOS)
                .setLoanCodeDOList(loanCodeDOS);
    }

    private void updateDataAndLogByCode(SyncTermBO syncTermBO,
                                        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                        List<LoanCodeDO> loanCodeDOS,
                                        Map<String, LoanDO> loanDOMap,
                                        Map<String, List<TermDO>> termDOMap,
                                        Map<String, LedgerSeqDO> seqDOMap,
                                        List<LoanLogDO> loanLogDOS,
                                        List<TermLogDO> termLogDOS) {
        // 暂存初始对象
        Map<String, LoanDO> preLoanDOMap = LoanQueryMapper.INSTANCE.snapshotLoanDOMap(loanDOMap);
        Map<String, List<TermDO>> preTermMap = LoanQueryMapper.INSTANCE.snapshotTermDOByBillNoMap(termDOMap);
        Map<String, OrderDO> orderDOMap = Maps.newHashMap();
        orderDOMap.put(syncTermBO.getBillNo(), buildAdjustOrderDO(syncTermBO));
        // 更新DO数据
        loanCodeServiceUtil.updateLoanDataByLoanCode(loanCodeDOS, loanCodeConfigMap,
                syncTermBO.getBusinessDate(), loanDOMap, termDOMap,null);
        // 订单维度本次变更分期
        Map<String, List<Integer>> adjustTermMap = LoanCodeUtils.getChangeTermNos(loanCodeDOS);
        // 基于变更前、后DO，生成loan_log\term_log
        List<LoanLogDO> changedLoanLogs = buildAdjustLoanLog(preLoanDOMap, loanDOMap, seqDOMap,
                adjustTermMap, orderDOMap);
        List<TermLogDO> changedTermsLogs = buildAdjustTermLog(preTermMap, termDOMap, changedLoanLogs,
                adjustTermMap);
        loanLogDOS.addAll(changedLoanLogs);
        termLogDOS.addAll(changedTermsLogs);
    }

    private List<LoanLogDO> buildAdjustLoanLog(Map<String, LoanDO> preLoanDOMap,
                                               Map<String, LoanDO> postLoanDOMap,
                                               Map<String, LedgerSeqDO> ledgerSeqDOMap,
                                               Map<String, List<Integer>> adjustTermMap,
                                               Map<String, OrderDO> orderDOMap) {
        return adjustTermMap.keySet().stream().map(billNo -> {
            OrderDO incomeOrder = orderDOMap.get(billNo);
            ExceptionUtils.checkNotNull(incomeOrder, String.format("%s参数校验失败 incomeOrder", billNo));
            ExceptionUtils.checkNotNull(preLoanDOMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanDOMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LedgerSeqDO ledgerSeqDO = ledgerSeqDOMap.get(billNo);
            LedgerManager.plusEventId(ledgerSeqDO);
            return ledgerManager.generateLoanLog(LoanEventEnum.ADJUST,
                    preLoanDOMap.get(billNo), postLoanDOMap.get(billNo), ledgerSeqDO,
                    incomeOrder, adjustTermMap.get(billNo));
        }).collect(Collectors.toList());
    }

    private List<TermLogDO> buildAdjustTermLog(Map<String, List<TermDO>> preTermMap,
                                               Map<String, List<TermDO>> postTermDOMap,
                                               List<LoanLogDO> loanLogDOS,
                                               Map<String, List<Integer>> adjustTermMap) {
        // 各分期本次还款场景
        return loanLogDOS.stream().map(loanLogDO -> {
            List<TermDO> preTermList = preTermMap.get(loanLogDO.getBillNo());
            List<Integer> repayTermNos = adjustTermMap.get(loanLogDO.getBillNo());
            return postTermDOMap.get(loanLogDO.getBillNo()).stream()
                    .filter(term -> repayTermNos.contains(term.getTermNo()))
                    .map(postTerm -> {
                        TermDO preTerm = preTermList.stream()
                                .filter(term -> term.getTermNo().equals(postTerm.getTermNo()))
                                .findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                        if (CompensateStatus.P == preTerm.getCompensated()) {
                            preTerm.setCompensated(CompensateStatus.N);
                        }
                        if (BuybackStatus.P == preTerm.getBuyback()) {
                            preTerm.setBuyback(BuybackStatus.N);
                        }
                        TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                        termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                        return ledgerManager.generateTermLog(loanLogDO, preTerm, postTerm,
                                termLogSpecFiled, null, null);
                    }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private OrderDO buildAdjustOrderDO(SyncTermBO syncTermBO) {
        return new OrderDO().setBillNo(syncTermBO.getBillNo()).setExtBizOrderId(syncTermBO.getAdjustSerialNo());
    }
}
