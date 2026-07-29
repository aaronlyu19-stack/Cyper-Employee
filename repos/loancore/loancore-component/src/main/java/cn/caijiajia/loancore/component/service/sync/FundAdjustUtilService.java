package cn.caijiajia.loancore.component.service.sync;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.manager.LedgerFundManager;
import cn.caijiajia.loancore.component.mapper.FundLoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.service.loancode.FundLoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.dto.SyncTermFundDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 调账工具类
 */
@Service
public class FundAdjustUtilService {
    @Autowired
    private FundLoanCodeServiceUtil loanCodeServiceUtil;
    @Autowired
    private LedgerFundManager ledgerManager;
    @Autowired
    private TermFundQueryService termQueryService;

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
        return AdjustUtilService.rechargeEarlySettleEnhance(repayTermRechargeList, term);
    }

    /**
     * 资金账调账数据转换
     * @param termContext 调账上下文
     * @param loanCodeDOS 账务码列表
     * @param loanDOMap 借据映射
     * @param termDOMap 分期映射
     * @param ledgerSeqDOMap 账本序列映射
     * @return 资金账调账数据
     */
    public SyncTermFundDTO transferAdjustDTO(SyncTermContext termContext,
                                             List<LoanCodeDO> loanCodeDOS,
                                             Map<String, LoanFundDO> loanDOMap,
                                             Map<String, List<TermFundDO>> termDOMap,
                                             Map<String, LedgerSeqFundDO> ledgerSeqDOMap) {
        // 账务调整账务码
        List<LoanFundLogDO> loanLogDOS = Lists.newArrayList();
        List<TermFundLogDO> termLogDOS = Lists.newArrayList();
        updateDataAndLogByCode(termContext.getSyncTermBO(), termContext.getLoanCodeConfigMap(),
                loanCodeDOS, loanDOMap, termDOMap, ledgerSeqDOMap, loanLogDOS, termLogDOS);
        // 本次总tc
        // 过滤出本次实际变更term
        List<TermFundDO> dbTermList = LoanCodeUtils.filterFundChangeTermList(loanCodeDOS, termDOMap);
        List<LoanFundDO> dbLoanList = LoanCodeUtils.filterFundChangeLoanList(loanCodeDOS, loanDOMap);
        List<LedgerSeqFundDO> ledgerSeqDOS = LoanCodeUtils.filterFundChangeSeqList(loanCodeDOS, ledgerSeqDOMap);
        List<LoanCodeFundDO> loanCodeFundDOS = LoanCodeMapper.INSTANCE.convertLoanCodeFund(loanCodeDOS);
        // 还款入账数据库对象
        return new SyncTermFundDTO()
                .setLedgerSeqDOList(ledgerSeqDOS)
                .setLoanDOList(dbLoanList)
                .setTermList(dbTermList)
                .setLoanLogDOList(loanLogDOS)
                .setTermLogDOList(termLogDOS)
                .setLoanCodeDOList(loanCodeFundDOS);
    }

    private void updateDataAndLogByCode(SyncTermBO syncTermBO,
                                        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                        List<LoanCodeDO> loanCodeDOS,
                                        Map<String, LoanFundDO> loanDOMap,
                                        Map<String, List<TermFundDO>> termDOMap,
                                        Map<String, LedgerSeqFundDO> seqDOMap,
                                        List<LoanFundLogDO> loanLogDOS,
                                        List<TermFundLogDO> termLogDOS) {
        // 暂存初始对象
        Map<String, LoanFundDO> preLoanDOMap = FundLoanQueryMapper.INSTANCE.snapshotLoanDOMap(loanDOMap);
        Map<String, List<TermFundDO>> preTermMap = FundLoanQueryMapper.INSTANCE.snapshotTermDOByBillNoMap(termDOMap);
        Map<String, OrderFundDO> orderDOMap = Maps.newHashMap();
        orderDOMap.put(syncTermBO.getBillNo(), buildAdjustOrderDO(syncTermBO));
        // 更新DO数据
        loanCodeServiceUtil.updateLoanDataByLoanCode(loanCodeDOS, loanCodeConfigMap,
                syncTermBO.getBusinessDate(), loanDOMap, termDOMap,null);
        // 订单维度本次变更分期
        Map<String, List<Integer>> adjustTermMap = LoanCodeUtils.getChangeTermNos(loanCodeDOS);
        // 基于变更前、后DO，生成loan_log\term_log
        List<LoanFundLogDO> changedLoanLogs = buildAdjustLoanLog(preLoanDOMap, loanDOMap, seqDOMap,
                adjustTermMap, orderDOMap);
        List<TermFundLogDO> changedTermsLogs = buildAdjustTermLog(preTermMap, termDOMap, changedLoanLogs,
                adjustTermMap);
        loanLogDOS.addAll(changedLoanLogs);
        termLogDOS.addAll(changedTermsLogs);
    }

    private List<LoanFundLogDO> buildAdjustLoanLog(Map<String, LoanFundDO> preLoanDOMap,
                                                   Map<String, LoanFundDO> postLoanDOMap,
                                                   Map<String, LedgerSeqFundDO> ledgerSeqDOMap,
                                                   Map<String, List<Integer>> adjustTermMap,
                                                   Map<String, OrderFundDO> orderDOMap) {
        return adjustTermMap.keySet().stream().map(billNo -> {
            OrderFundDO incomeOrder = orderDOMap.get(billNo);
            ExceptionUtils.checkNotNull(incomeOrder, String.format("%s参数校验失败 incomeOrder", billNo));
            ExceptionUtils.checkNotNull(preLoanDOMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanDOMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LedgerSeqFundDO ledgerSeqDO = ledgerSeqDOMap.get(billNo);
            ledgerManager.plusEventId(ledgerSeqDO);
            return ledgerManager.generateLoanFundLog(LoanEventEnum.DUE_ADJUST,
                    preLoanDOMap.get(billNo), postLoanDOMap.get(billNo), ledgerSeqDO,
                    incomeOrder, adjustTermMap.get(billNo));
        }).collect(Collectors.toList());
    }

    private List<TermFundLogDO> buildAdjustTermLog(Map<String, List<TermFundDO>> preTermMap,
                                                   Map<String, List<TermFundDO>> postTermDOMap,
                                                   List<LoanFundLogDO> loanLogDOS,
                                                   Map<String, List<Integer>> adjustTermMap) {
        // 各分期本次还款场景
        return loanLogDOS.stream().map(loanLogDO -> {
            List<TermFundDO> preTermList = preTermMap.get(loanLogDO.getBillNo());
            List<Integer> repayTermNos = adjustTermMap.get(loanLogDO.getBillNo());
            return postTermDOMap.get(loanLogDO.getBillNo()).stream()
                    .filter(term -> repayTermNos.contains(term.getTermNo()))
                    .map(postTerm -> {
                        TermFundDO preTerm = preTermList.stream()
                                .filter(term -> term.getTermNo().equals(postTerm.getTermNo()))
                                .findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                        if (CompensateStatus.P.name().equals(preTerm.getCompensated())) {
                            preTerm.setCompensated(CompensateStatus.N.name());
                        }
                        TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                        termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                        return ledgerManager.generateTermFundLog(loanLogDO, preTerm, postTerm,
                                termLogSpecFiled);
                    }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private OrderFundDO buildAdjustOrderDO(SyncTermBO syncTermBO) {
        return new OrderFundDO().setBillNo(syncTermBO.getBillNo()).setExtBizOrderId(syncTermBO.getAdjustSerialNo());
    }
}
