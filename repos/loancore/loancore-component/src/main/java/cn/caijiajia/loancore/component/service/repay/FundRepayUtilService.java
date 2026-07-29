package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.mapper.FundLoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.component.mapper.RepayFundMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.FundLoanCodeServiceUtil;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.FundRepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 资金还款工具类
 */
@Service
public class FundRepayUtilService {
    @Autowired
    private LedgerFundManager ledgerFundManager;
    @Autowired
    private OrderFundManager orderFundManager;
    @Autowired
    private LoanFundManager loanFundManager;
    @Autowired
    private TermFundManager termFundManager;
    @Autowired
    private FundRepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private RepayFundMapperProxy repayFundMapperProxy;
    @Autowired
    private LoanFundCheckManager loanFundCheckManager;
    @Autowired
    private FundLoanQueryMapper fundLoanQueryMapper;
    @Autowired
    private FundLoanCodeServiceUtil fundLoanCodeServiceUtil;
    /**
     * 构建还款保存的DTO。
     * @return
     */
    public RepayFundDTO transferRepayDTO(RepayIncomeContext context,
                                         Map<String, LoanFundDO> incomeLoanFundMap,
                                         Map<String, List<TermFundDO>> termFundMap,
                                         Map<String, LedgerSeqFundDO> ledgerSeqFundMap,
                                         Date rechargeRepayTime) {
        RepayBO repayBO = context.getRepayBO();
        // 账务调整账务码
        List<LoanCodeDO> repayAdjustLoanCodes = context.getRepayAdjustLoanCodes();
        // 还款入账账务码
        Map<String, List<LoanCodeDO>> repayLoanCodeByDeduct = context.getRepayLoanCodeByDeduct();
        // 构建入账交易流水
        Map<String, List<OrderFundDO>> incomeOrderMap = this.buildIncomeOrder(context);

        List<LoanFundLogDO> dbLoanFundLogList = Lists.newArrayList();
        List<TermFundLogDO> dbTermFundLogList = Lists.newArrayList();

        // 按顺序执行扣款单进行入账处理
        List<RepayDeductBO> repayDeductSortList = repayBO.getRepayDeductList().stream()
                .sorted(Comparator.comparingInt(RepayDeductBO::getOrder)).collect(Collectors.toList());
        List<LoanCodeDO> allLoanCodes = LoanCodeUtils.mergeCode(repayAdjustLoanCodes, repayLoanCodeByDeduct);
        // 所有流水合并，合并所有账务码一次性更新还款计划并产出log。扣款信息先默认取第一个，后续台账改造后去掉
        this.updateDataAndLogByCode(context, incomeLoanFundMap, termFundMap, allLoanCodes, ledgerSeqFundMap,
                repayDeductSortList.get(0), incomeOrderMap.get(repayDeductSortList.get(0).getDeductBizSerialNo()),
                repayBO, dbLoanFundLogList, dbTermFundLogList, rechargeRepayTime);
        // 过滤出本次实际变更term
        List<TermFundDO> dbTermFundList = LoanCodeUtils.filterFundChangeTermList(allLoanCodes, termFundMap);
        // 还款入账数据库操作
        List<LoanCodeFundDO> loanCodeFundList = LoanCodeMapper.INSTANCE.convertLoanCodeFund(allLoanCodes);
        RepayFundDTO repayFundDTO = new RepayFundDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setOrderFundList(incomeOrderMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList()))
                .setTermFundList(dbTermFundList)
                .setLoanFundList(new ArrayList<>(incomeLoanFundMap.values()))
                .setLoanFundLogList(dbLoanFundLogList)
                .setTermFundLogList(dbTermFundLogList)
                .setLoanCodeList(loanCodeFundList)
                .setLedgerSeqFundList(new ArrayList<>(ledgerSeqFundMap.values()));
        return repayFundDTO;

    }

    /**
     * 生成订单交易流水
     * 应结-REPAY_SCHD_ACTUAL
     *
     * @param context 还款上下文
     * @return Map<String, List < OrderFundDO>>
     */
    private Map<String, List<OrderFundDO>> buildIncomeOrder(RepayContext context) {
        final RepayBO repayBO = context.getRepayBO();
        Indicator schdActual = repayBO.getSchdActual();
        Map<String, RepayDeductBO> repayDeductMap = repayBO.getRepayDeductList().stream().collect(Collectors.toMap(RepayDeductBO::getDeductBizSerialNo, Function.identity()));
        return context.getRepayIncomeResult().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entryResult -> {
            List<LoanChangeBO> loanChangeBOList = RepayUtilService.filterUnChangeChangeBOS(entryResult.getValue());
            // 订单维度本次实际入账金额
            ComponentAmountType componentAmountType = Indicator.Y.equals(schdActual) ? ComponentAmountType.SCHD_ACL : ComponentAmountType.PAID;
            Map<String, Integer> incomeAmtByBill = loanChangeBOList
                    .stream()
                    .collect(Collectors.toMap(
                            LoanChangeBO::getBillNo,
                            loanChangeBO -> this.calcIncomeAmt(loanChangeBO, componentAmountType))
                    );
            Date rechargeRepayTime = context.getRepayBO().getRechargeRepayTime();
            return loanChangeBOList.stream()
                    .map(loanChangeBO -> {
                        final OrderFundDO orderFundDO = orderFundManager.newRepayIncomeOrder(repayBO,
                                context.getLoanMap().get(loanChangeBO.getBillNo()), rechargeRepayTime == null ? context.getBusinessDateTime() : DateUtil.toLocalDateTime(rechargeRepayTime), context.getOrg(),
                                repayDeductMap.get(entryResult.getKey()), incomeAmtByBill.get(loanChangeBO.getBillNo()), loanChangeBO);
                        if (Indicator.Y.equals(schdActual)) {
                            orderFundDO.setOrderType(OrderType.REPAY_SCHD_ACTUAL);
                        }
                        return orderFundDO;
                    })
                    .collect(Collectors.toList());
        }));
    }

    /**
     * 基于账务码更新数据并产出log
     *
     * @param context context
     * @param incomeLoanFundMap 借据数据
     * @param termFundMap       分期数据
     * @param loanCodeDOList    本次变更账务码
     * @param ledgerSeqFundMap  借据变更流水序列号
     * @param repayDeductBO     扣款单信息
     * @param orderFundList     借据交易流水
     * @param repayBO           还款业务对象
     * @param dbLoanFundLogList 借据变更记录
     * @param dbTermFundLogList 期供变更记录
     * @param rechargeRepayTime 回灌还款时间
     */
    private void updateDataAndLogByCode(RepayIncomeContext context,
                                        Map<String, LoanFundDO> incomeLoanFundMap,
                                        Map<String, List<TermFundDO>> termFundMap,
                                        List<LoanCodeDO> loanCodeDOList,
                                        Map<String, LedgerSeqFundDO> ledgerSeqFundMap,
                                        RepayDeductBO repayDeductBO,
                                        List<OrderFundDO> orderFundList,
                                        RepayBO repayBO,
                                        List<LoanFundLogDO> dbLoanFundLogList,
                                        List<TermFundLogDO> dbTermFundLogList,
                                        Date rechargeRepayTime) {
        // 暂存初始对象
        Map<String, LoanFundDO> preLoanFundMap = fundLoanQueryMapper.snapshotLoanDOMap(incomeLoanFundMap);
        Map<String, List<TermFundDO>> preTermFundMap = fundLoanQueryMapper.snapshotTermDOByBillNoMap(termFundMap);
        // 更新DO数据
        fundLoanCodeServiceUtil.updateLoanDataByLoanCode(loanCodeDOList, context.getLoanCodeConfigMap(), context.getBusinessDate(), incomeLoanFundMap, termFundMap, rechargeRepayTime);
        // 订单维度本次变更分期meiy
        Map<String, List<Integer>> incomeTermNosByBill = LoanCodeUtils.getChangeTermNos(loanCodeDOList);
        // 基于变更前、后DO，生成loan_log
        List<LoanFundLogDO> loanFundLogList = this.buildRepayLoanLogs(preLoanFundMap, incomeLoanFundMap, ledgerSeqFundMap,
                orderFundList, incomeTermNosByBill, repayBO);
        dbLoanFundLogList.addAll(loanFundLogList);
        // 基于变更前、后DO，生成term_log
        List<TermFundLogDO> termFundLogsList = this.buildRepayTermLogs(preTermFundMap, termFundMap, loanFundLogList,
                incomeTermNosByBill, repayDeductBO, repayBO.getRepayLoanList(), repayBO,rechargeRepayTime ==  null ? LocalDateTime.now() : DateUtil.toLocalDateTime(rechargeRepayTime));
        dbTermFundLogList.addAll(termFundLogsList);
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
                                                   RepayDeductBO repayDeductBO,
                                                   List<RepayLoanBO> repayLoanList,
                                                   RepayBO repayBO,
                                                   LocalDateTime transTime) {
        Indicator schdActual = repayBO.getSchdActual();
        // 各分期本次还款场景
        Map<String, RepaySceneEnum> repaySceneEnumMap = repayLoanList.stream().map(RepayLoanBO::getRepayTermList)
                .flatMap(List::stream).collect(Collectors.toMap(RepayTermBO::getTermId, RepayTermBO::getRepaySceneEnum));
        List<TermFundLogDO> termFundLogDOS = loanFundLogList.stream().map(loanLogDO -> {
            List<TermFundDO> preTermList = preTermFundMap.get(loanLogDO.getBillNo());
            List<Integer> repayTermNos = repayTermNosByBill.get(loanLogDO.getBillNo());
            return postTermFundMap.get(loanLogDO.getBillNo()).stream().filter(term -> repayTermNos.contains(term.getTermNo())).map(postTerm -> {
                TermFundDO preTerm = preTermList.stream().filter(term -> term.getTermNo().equals(postTerm.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException("not found pre term"));
                TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
                if (!Indicator.Y.equals(schdActual)) {
                    termLogSpecFiled.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
                    termLogSpecFiled.setPayChannel(repayDeductBO.getDeductChannel());
                    termLogSpecFiled.setRepayScene(repaySceneEnumMap.get(preTerm.getTermId()));
                }
                return ledgerFundManager.generateTermFundLog(loanLogDO, preTerm, postTerm, termLogSpecFiled,transTime);
            }).collect(Collectors.toList());
        }).flatMap(Collection::stream).collect(Collectors.toList());
        unionDealTerm(termFundLogDOS);
        return termFundLogDOS;
    }

    private void unionDealTerm(List<TermFundLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(TermFundLogDO::getTermId, TermFundLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getTermId())));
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
    private List<LoanFundLogDO> buildRepayLoanLogs(Map<String, LoanFundDO> preLoanFundMap,
                                                   Map<String, LoanFundDO> postLoanFundMap,
                                                   Map<String, LedgerSeqFundDO> ledgerSeqFundMap,
                                                   List<OrderFundDO> incomeOrderFundList,
                                                   Map<String, List<Integer>> repayTermNosByBill,
                                                   RepayBO repayBO) {
        Indicator schdActual = repayBO.getSchdActual();
        List<LoanFundLogDO> fundLogDOS = repayTermNosByBill.keySet().stream().map(billNo -> {
            OrderFundDO incomeOrderFund = incomeOrderFundList.stream().filter(order -> order.getBillNo().equals(billNo)).findFirst().orElse(null);
            ExceptionUtils.checkNotNull(incomeOrderFund, String.format("%s参数校验失败 incomeOrder", billNo));
            ExceptionUtils.checkNotNull(preLoanFundMap.get(billNo), String.format("%s参数校验失败 preLoanDO", billNo));
            ExceptionUtils.checkNotNull(postLoanFundMap.get(billNo), String.format("%s参数校验失败 postLoanDO", billNo));
            LedgerSeqFundDO ledgerSeqFundDO = ledgerSeqFundMap.get(billNo);
            ledgerFundManager.plusEventId(ledgerSeqFundDO);
            return ledgerFundManager.generateLoanFundLog(getLoanEventEnum(schdActual,repayBO),
                    preLoanFundMap.get(billNo), postLoanFundMap.get(billNo), ledgerSeqFundDO, incomeOrderFund, repayTermNosByBill.get(billNo));
        }).collect(Collectors.toList());
        unionDeal(fundLogDOS);
        return fundLogDOS;
    }

    /**
     * 获取借据事件
     * @param schdActual 应还标记
     * @param repayBO 还款业务对象
     * @return LoanEventEnum
     */
    private LoanEventEnum getLoanEventEnum(Indicator schdActual,RepayBO repayBO){
        if(repayBO.getLoanEventEnum() != null){
            return repayBO.getLoanEventEnum();
        }
        return Indicator.Y.equals(schdActual) ? LoanEventEnum.REPAY : LoanEventEnum.SETTLEMENT;
    }

    /**
     * 多扣款单的处理
     * @param collect
     */
    private void unionDeal(List<LoanFundLogDO> collect) {
        if (CollectionUtils.isNotEmpty(collect)) {
            return;
        }
        Map<String, PaidOutType> paidOutTypeMap = collect.stream().filter(it -> it.getPaidOutType() != null)
                .collect(Collectors.toMap(LoanFundLogDO::getBillNo, LoanFundLogDO::getPaidOutType));
        collect.forEach(it -> it.setPaidOutType(paidOutTypeMap.get(it.getBillNo())));
    }


    /**
     * 计算入账金额
     *
     * @param loanChangeBO 订单变更对象
     * @return 入账金额
     */
    private int calcIncomeAmt(LoanChangeBO loanChangeBO,
                              ComponentAmountType componentAmountType) {
        return loanChangeBO.getTermChangeBOS().stream()
                .map(TermChangeBO::getTermComponentChangeBOS)
                .flatMap(List::stream)
                .filter(e -> componentAmountType == e.getComponentAmountType())
                .mapToInt(e -> e.getAmountBO().getChangeVal()).sum();
    }
}
