package cn.caijiajia.loancore.component.processor.reverse.fund;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.PaidOutType;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.manager.LedgerFundManager;
import cn.caijiajia.loancore.component.mapper.FundLoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.component.processor.reverse.BaseReverseLoanCodeProcess;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeFundContext;
import cn.caijiajia.loancore.component.service.loancode.FundLoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.ILoanFundLogDao;
import cn.caijiajia.loancore.dal.dao.ITermFundLogDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.ReverseRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.FundReverseDTO;
import cn.caijiajia.loancore.repository.dto.ReverseDTO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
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
public class FundReverseIncomeProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeFundContext> {

    @Autowired
    private FundLoanQueryService loanQueryService;
    @Autowired
    private TermFundQueryService termQueryService;
    @Autowired
    private LedgerFundManager ledgerManager;
    @Autowired
    private FundLoanCodeServiceUtil fundLoanCodeServiceUtil;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ReverseRepositoryProxy reverseRepositoryProxy;
    @Autowired
    private LedgerFundManager ledgerFundManager;

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeFundContext context) {
        String uid = context.getUid();
        List<LoanCodeFundDO> reverseLoanCodeList = context.getReverseLoanCodeList();
        List<String> billNos = reverseLoanCodeList.stream().map(LoanCodeDO::getBillNo).collect(Collectors.toList());
        // 加载最新借据、分期数据、变更序列号
        Map<String, List<TermFundDO>> termFundDoMap = termQueryService.loadTermBOByBillNosMap(uid, billNos);
        Map<String, LoanFundDO> incomeLoanDOMap = loanQueryService.loadLoanDOMap(uid, billNos);
        Map<String, LedgerSeqFundDO> ledgerSeqDOMap = ledgerManager.getCurrentLedgerSeqFundMap(uid, billNos);
        // 暂存初始对象
        Map<String, LoanFundDO> preLoanFundMap = FundLoanQueryMapper.INSTANCE.snapshotLoanDOMap(incomeLoanDOMap);
        Map<String, List<TermFundDO>> preTermMap = FundLoanQueryMapper.INSTANCE.snapshotTermDOByBillNoMap(termFundDoMap);
        List<LoanCodeDO> loanCodeDOS = LoanCodeMapper.INSTANCE.convertLoanCode(reverseLoanCodeList);
        // 更新DO数据
        fundLoanCodeServiceUtil.updateLoanDataByLoanCode(loanCodeDOS, context.getLoanCodeConfigMap(),
                context.getBusinessDate(), incomeLoanDOMap, termFundDoMap,
                DateUtil.toDate(reverseLoanCodeList.get(0).getTradeDate()));
        // 查找原流水
        ILoanFundLogDao dao = daoFactory.getDao(ILoanFundLogDao.class);
        List<LoanFundLogDO> loanLogList = dao.findLoanLogList(uid, context.getBizSerial());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanLogList), "loanLogList 不存在");
        // 订单维度本次变更分期
        Map<String, List<Integer>> incomeTermNosByBill = LoanCodeUtils.getChangeTermNos(loanCodeDOS);
        // 基于变更前、后DO，生成loan_log\term_log
        Map<String, LoanFundLogDO> loanLogDOMap = loanLogList.stream()
                .collect(Collectors.toMap(LoanFundLogDO::getBillNo, Function.identity()));
        List<LoanFundLogDO> loanFundLogList = this.buildRepayLoanLogs(context.getReverseBizSerial(), preLoanFundMap, incomeLoanDOMap, ledgerSeqDOMap,
                incomeTermNosByBill, loanLogDOMap);
        // 基于变更前、后DO，生成term_log
        ITermFundLogDao termLogDao = daoFactory.getDao(ITermFundLogDao.class);
        List<TermFundLogDO> oriTermLogList = termLogDao.findByUid(uid, context.getBizSerial());
        List<TermFundLogDO> termFundLogsList = this.buildRepayTermLogs(preTermMap, termFundDoMap, loanFundLogList,
                incomeTermNosByBill, oriTermLogList);
        // 本次总tc
        // 过滤出本次实际变更term
        List<TermFundDO> dbTermList = LoanCodeUtils.filterFundChangeTermList(loanCodeDOS, termFundDoMap);
        FundReverseDTO reverseDTO = new FundReverseDTO().setBizSerial(context.getBizSerial())
                .setLoanCodeDOS(reverseLoanCodeList)
                .setLoanList(Lists.newArrayList(incomeLoanDOMap.values()))
                .setTermList(dbTermList)
                .setLedgerSeqDOMap(ledgerSeqDOMap)
                .setTermLogList(termFundLogsList)
                .setLoanLogDOS(loanFundLogList);
        reverseRepositoryProxy.repayIncome(reverseDTO);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建借据变更日志
     *
     * @param preLoanFundMap      借据前值
     * @param postLoanFundMap     借据后值
     * @param ledgerSeqFundMap    台账事件序列
     * @param incomeOrderFundList 借据交易流水
     * @param repayTermNosByBill  订单变更分期
     * @param repayBO             还款业务对象
     * @return List<LoanFundLogDO>
     */
    private List<LoanFundLogDO> buildRepayLoanLogs(String reverseBizSerial,
                                                   Map<String, LoanFundDO> preLoanFundMap,
                                                   Map<String, LoanFundDO> postLoanFundMap,
                                                   Map<String, LedgerSeqFundDO> ledgerSeqFundMap,
                                                   Map<String, List<Integer>> repayTermNosByBill,
                                                   Map<String, LoanFundLogDO> loanLogDOMap) {
        List<LoanFundLogDO> fundLogDOS = repayTermNosByBill.keySet().stream().map(billNo -> {
            ExceptionUtils.checkNotNull(preLoanFundMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanFundMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LoanFundLogDO loanLogDO = loanLogDOMap.get(billNo);
            ExceptionUtils.checkNotNull(loanLogDO, String.format("%s参数校验失败 loanLogDO", billNo));
            LedgerSeqFundDO ledgerSeqFundDO = ledgerSeqFundMap.get(billNo);
            ledgerFundManager.plusEventId(ledgerSeqFundDO);
            return ledgerFundManager.generateLoanFundLog(reverseBizSerial, LoanEventEnum.valueOf(loanLogDO.getAdjustType().getReverseEvent()),
                    preLoanFundMap.get(billNo), postLoanFundMap.get(billNo), ledgerSeqFundDO, loanLogDO, repayTermNosByBill.get(billNo));
        }).collect(Collectors.toList());
        unionDeal(fundLogDOS);
        return fundLogDOS;
    }

    /**
     * 构建期供变更日志
     *
     * @param preTermFundMap     期供前值
     * @param postTermFundMap    期供后值
     * @param loanFundLogList    借据变更日志
     * @param repayTermNosByBill 订单变更分期
     * @param repayDeductBO      扣款对象
     * @param repayLoanList      还款订单对象
     * @param repayBO            还款对象
     * @return List<TermFundLogDO>
     */
    private List<TermFundLogDO> buildRepayTermLogs(Map<String, List<TermFundDO>> preTermFundMap,
                                                   Map<String, List<TermFundDO>> postTermFundMap,
                                                   List<LoanFundLogDO> loanFundLogList,
                                                   Map<String, List<Integer>> repayTermNosByBill,
                                                   List<TermFundLogDO> oriTermLogList) {
        Map<String, TermFundLogDO> oriTermLogMap = oriTermLogList.stream()
                .collect(Collectors.toMap(TermFundLogDO::getTermId, Function.identity()));

        List<TermFundLogDO> termFundLogDOS = loanFundLogList.stream().map(loanLogDO -> {
            List<TermFundDO> preTermList = preTermFundMap.get(loanLogDO.getBillNo());
            List<Integer> repayTermNos = repayTermNosByBill.get(loanLogDO.getBillNo());
            return postTermFundMap.get(loanLogDO.getBillNo()).stream().filter(term -> repayTermNos.contains(term.getTermNo())).map(postTerm -> {
                TermFundLogDO termLogDO = oriTermLogMap.get(postTerm.getTermId());
                TermFundDO preTerm = preTermList.stream().filter(term -> term.getTermNo().equals(postTerm.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                termLogSpecFiled.setPayChannel(loanLogDO.getChannel());
                termLogSpecFiled.setRepayScene(StringUtils.isEmpty(termLogDO.getRepayScene()) ? null : RepaySceneEnum.valueOf(termLogDO.getRepayScene()));
                return ledgerFundManager.generateTermFundLog(loanLogDO, preTerm, postTerm, termLogSpecFiled, termLogDO.getTransTime());
            }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
        unionDealTerm(termFundLogDOS);
        return termFundLogDOS;
    }


    /**
     * 多扣款单的处理
     *
     * @param collect 待处理数据
     */
    private void unionDeal(List<LoanFundLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(LoanFundLogDO::getBillNo, LoanFundLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getBillNo())));
    }

    private void unionDealTerm(List<TermFundLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(TermFundLogDO::getTermId, TermFundLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getTermId())));
    }

}
