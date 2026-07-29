package cn.caijiajia.loancore.component.processor.reverse;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.PaidOutType;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.ReverseRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.ReverseDTO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 冲销入账处理
 *
 * @description: ReverseIncomeProcessor
 * @author: zfl
 * @create: 2025-10-23 17:25
 **/
@Slf4j
@Component
public class ReverseIncomeProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCodeServiceUtil loanCodeServiceUtil;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ReverseRepositoryProxy reverseRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeContext context) {
        String uid = context.getUid();
        List<LoanCodeDO> reverseLoanCodeList = context.getReverseLoanCodeList();
        List<String> billNos = reverseLoanCodeList.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toList());
        // 加载最新借据、分期数据、变更序列号
        Map<String, List<TermDO>> termDOMap = termQueryService.loadTermBOByBillNosMap(uid, billNos);
        Map<String, LoanDO> incomeLoanDOMap = loanQueryService.loadLoanDOMap(uid, billNos);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = ledgerManager.getCurrentLedgerSeqMap(uid, billNos);
        // 暂存初始对象
        Map<String, LoanDO> preLoanDOMap = LoanQueryMapper.INSTANCE.snapshotLoanDOMap(incomeLoanDOMap);
        Map<String, List<TermDO>> preTermMap = LoanQueryMapper.INSTANCE.snapshotTermDOByBillNoMap(termDOMap);
        // 更新DO数据
        loanCodeServiceUtil.updateLoanDataByLoanCode(reverseLoanCodeList, context.getLoanCodeConfigMap(),
                context.getBusinessDate(), incomeLoanDOMap, termDOMap,
                DateUtil.toDate(reverseLoanCodeList.get(0).getTradeDate()));
        // 基于变更前、后DO，生成loan_log\term_log
        ILoanLogDao dao = daoFactory.getDao(ILoanLogDao.class);
        List<LoanLogDO> loanLogList = dao.findLoanLogList(uid, context.getBizSerial());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanLogList), "loanLogList 不存在");
        Map<String, LoanLogDO> loanLogDOMap = loanLogList.stream()
                .collect(Collectors.toMap(LoanLogDO::getBillNo, Function.identity()));
        List<LoanLogDO> loanLogDOS = buildLoanLogs(context.getReverseBizSerial(), preLoanDOMap, incomeLoanDOMap, ledgerSeqDOMap,
                loanLogDOMap);
        ITermLogDao termLogDao = daoFactory.getDao(ITermLogDao.class);
        List<TermLogDO> oriTermLogList = termLogDao.findByAdjustId(uid, context.getBizSerial());
        List<TermLogDO> termLogs = buildTermLogs(preTermMap, termDOMap, loanLogDOS, oriTermLogList);

        // 本次总tc
        // 过滤出本次实际变更term
        List<TermDO> dbTermList = LoanCodeUtils.filterChangeTermList(reverseLoanCodeList, termDOMap);
        ReverseDTO reverseDTO = new ReverseDTO().setBizSerial(context.getBizSerial())
                .setLoanCodeDOS(reverseLoanCodeList)
                .setLoanList(Lists.newArrayList(incomeLoanDOMap.values()))
                .setTermList(dbTermList)
                .setLedgerSeqDOMap(ledgerSeqDOMap)
                .setTermLogList(termLogs)
                .setLoanLogDOS(loanLogDOS);
        reverseRepositoryProxy.repayIncome(reverseDTO);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 生成LoanLog
     *
     * @param preLoanDOMap   借据
     * @param postLoanDOMap  借据
     * @param ledgerSeqDOMap 借据
     * @param loanLogDOMap   loanLog
     * @return loanLog
     */
    private List<LoanLogDO> buildLoanLogs(String reverseBizSerial, Map<String, LoanDO> preLoanDOMap, Map<String, LoanDO> postLoanDOMap,
                                          Map<String, LedgerSeqDO> ledgerSeqDOMap, Map<String, LoanLogDO> loanLogDOMap) {

        return postLoanDOMap.entrySet().stream().map(entry -> {
            String billNo = entry.getKey();
            LoanDO loanDO = entry.getValue();
            LedgerSeqDO ledgerSeqDO = ledgerSeqDOMap.get(billNo);
            ExceptionUtils.checkNotNull(preLoanDOMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanDOMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LedgerManager.plusEventId(ledgerSeqDO);
            LoanLogDO loanLogDO = loanLogDOMap.get(billNo);
            LoanLogDO newLoanLog = ledgerManager.generateLoanLog(reverseBizSerial, LoanEventEnum.valueOf(loanLogDO.getAdjustType().getReverseEvent()), preLoanDOMap.get(billNo), loanDO,
                    ledgerSeqDO, loanLogDO);
            loanLogDO.setOriBizSerial(loanLogDO.getAdjustId());
            return newLoanLog;
        }).collect(Collectors.toList());
    }

    /**
     * 构建还款流水
     *
     * @param loanLogDOS         账务流水
     * @param preTermMap         账务码前期
     * @param postTermDOMap      账务码后期
     * @param repayTermNosByBill 账务码还款期号
     * @param repayDeductBO      账务码还款抵扣信息
     * @param repayLoanList      账务码还款信息
     * @return 还款流水
     */
    private List<TermLogDO> buildTermLogs(Map<String, List<TermDO>> preTermMap,
                                          Map<String, List<TermDO>> postTermDOMap,
                                          List<LoanLogDO> loanLogDOS,
                                          List<TermLogDO> oriTermLogList) {
        if (CollectionUtils.isEmpty(oriTermLogList)) {
            return Collections.emptyList();
        }
        Map<String, TermLogDO> oriTermLogMap = oriTermLogList.stream()
                .collect(Collectors.toMap(TermLogDO::getTermId, Function.identity()));
        List<TermLogDO> termLogDOS = loanLogDOS.stream().map(loanLogDO -> {
            List<TermDO> preTermList = preTermMap.get(loanLogDO.getBillNo());
            return postTermDOMap.get(loanLogDO.getBillNo()).stream()
                    .filter(term -> Objects.nonNull(oriTermLogMap.get(term.getTermId())))
                    .map(postTerm -> {
                        TermLogDO termLogDO = oriTermLogMap.get(postTerm.getTermId());
                        TermDO preTerm = preTermList.stream().filter(term -> term.getTermNo().equals(postTerm.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                        TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                        termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                        termLogSpecFiled.setPayChannel(termLogDO.getPayChannel());
                        termLogSpecFiled.setRepayScene(termLogDO.getRepayScene() == null ? null : RepaySceneEnum.valueOf(termLogDO.getRepayScene()));
                        return ledgerManager.generateTermLog(loanLogDO, preTerm, postTerm, termLogSpecFiled, null, null, termLogDO.getTransTime());
                    }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
        unionDealTerm(termLogDOS);
        return termLogDOS;
    }

    /**
     * <<<<<<< HEAD
     * 多扣款单的处理
     *
     * @param collect collect
     */
    private void unionDealTerm(List<TermLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(TermLogDO::getTermId, TermLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getTermId())));
    }
}
