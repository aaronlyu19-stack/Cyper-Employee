package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.req.RepayIncomeReq;
import cn.caijiajia.loancore.common.resp.JointRepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.JointRepayIncomeTermDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeTermDetail;
import cn.caijiajia.loancore.common.type.EarlySettleGuaranteeFeeCalcType;
import cn.caijiajia.loancore.common.type.EarlySettleInterestCalcType;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RepayMapperProxy {

    @Autowired
    private LoanCodeMapperProxy loanCodeMapperProxy;

    /**
     * 转换为RepayBO
     *
     * @param incomeReq 入账请求
     * @return RepayBO
     */
    public RepayBO convertRepay(RepayIncomeReq incomeReq) {
        return RepayMapper.INSTANCE.convertRepay(incomeReq);
    }

    public RepayOrderContext buildRepayOrderContext(RepayContext repayContext,
                                                    RepayLoanBO repayLoanBO,
                                                    List<TermBO> currentTermBOList) {
        RepayOrderContext orderContext = new RepayOrderContext();
        orderContext.setRepayLoanBO(repayLoanBO);
        orderContext.setLendConfig(repayContext.getLendConfigMap().get(repayLoanBO.getBillNo()));
        orderContext.setRepayConfig(repayContext.getRepayConfigMap().get(repayLoanBO.getBillNo()));
        orderContext.setRepayDay(repayContext.getRepayBO().getRepayDay());
        orderContext.setLoanBO(repayContext.getLoanMap().get(repayLoanBO.getBillNo()));
        orderContext.setCurrentTermBOList(currentTermBOList);
        return orderContext;
    }

    public void updateTermBO(TermBO calcTerm, TermBO currentTerm) {
        RepayMapper.INSTANCE.copy(calcTerm, currentTerm);
    }

    public List<TermWihBigDecimalBO> transferFromTermBO(List<TermBO> origin) {
        return origin.stream().map(RepayMapper.INSTANCE::transferBigDecimalTermBO).collect(Collectors.toList());
    }

    public List<TermBO> copyFromTermBO(List<TermBO> origin) {
        return origin.stream().map(RepayMapper.INSTANCE::copy).collect(Collectors.toList());
    }

    public List<TermDO> copyTermDO(List<TermDO> origin) {
        return origin.stream().map(RepayMapper.INSTANCE::copy).collect(Collectors.toList());
    }

    public EarlySettleCalcInterest buildEarlySettleCalcInterest(RepayOrderContext orderContext,
                                                                List<TermWihBigDecimalBO> termWihBigDecimalBOS, EarlySettleInterestCalcType interestCalcType,
                                                                BigDecimal annualRate) {
        EarlySettleCalcInterest calcInterest = new EarlySettleCalcInterest();
        calcInterest.setAnnualRate(annualRate);
        calcInterest.setEarlySettleInterestCalcType(interestCalcType);
        calcInterest.setInterestDay(orderContext.getLoanBO().getInterestDate());
        calcInterest.setWithdrawDay(orderContext.getLoanBO().getWithdrawDate());
        calcInterest.setRepayDay(orderContext.getRepayDay());
        calcInterest.setRepayInterests(copyRepayInterest(termWihBigDecimalBOS));
        List<Integer> repayTermIds = orderContext.getRepayLoanBO().getRepayTermList().stream().map(RepayTermBO::getTermNo).distinct().collect(Collectors.toList());
        calcInterest.setRepayTermNos(repayTermIds);
        return calcInterest;
    }

    public List<RepayInterest> copyRepayInterest(List<TermWihBigDecimalBO> origin) {
        return origin.stream().map(RepayMapper.INSTANCE::copyRepayInterest).collect(Collectors.toList());
    }

    public EarlySettleCalcGuaranteeFee buildEarlySettleCalcGuaranteeFee(RepayOrderContext orderContext,
                                                                        List<TermWihBigDecimalBO> termWihBigDecimalBOS,
                                                                        EarlySettleGuaranteeFeeCalcType guaranteeFeeCalcType,
                                                                        BigDecimal annualRate) {
        EarlySettleCalcGuaranteeFee guaranteeFee = new EarlySettleCalcGuaranteeFee();
        guaranteeFee.setAnnualRate(annualRate);
        guaranteeFee.setEarlySettleGuaranteeFeeCalcType(guaranteeFeeCalcType);
        guaranteeFee.setRepayDay(orderContext.getRepayDay());
        guaranteeFee.setRepayGuaranteeFees(copyRepayGuaranteeFee(termWihBigDecimalBOS));
        guaranteeFee.setRepayTermNos(orderContext.getRepayLoanBO().repayTermNos());
        return guaranteeFee;
    }

    public List<RepayGuaranteeFee> copyRepayGuaranteeFee(List<TermWihBigDecimalBO> origin) {
        return origin.stream().map(RepayMapper.INSTANCE::copyRepayGuaranteeFee).collect(Collectors.toList());
    }


    public void copyInterest2TermWihBigDecimalBO(List<RepayInterest> repayInterest, List<TermWihBigDecimalBO> current) {
        Map<Integer, TermWihBigDecimalBO> map = current.stream().collect(Collectors.toMap(TermWihBigDecimalBO::getTermNo, Function.identity()));
        for (RepayInterest item : repayInterest) {
            TermWihBigDecimalBO termWihBigDecimalBO = map.get(item.getTermNo());
            RepayMapper.INSTANCE.copy(item, termWihBigDecimalBO);
        }
    }

    public void copyGuaranteeFee2TermWihBigDecimalBO(List<RepayGuaranteeFee> guaranteeFees, List<TermWihBigDecimalBO> current) {
        Map<Integer, TermWihBigDecimalBO> map = current.stream().collect(Collectors.toMap(TermWihBigDecimalBO::getTermNo, Function.identity()));
        for (RepayInterest item : guaranteeFees) {
            TermWihBigDecimalBO termWihBigDecimalBO = map.get(item.getTermNo());
            RepayMapper.INSTANCE.copy(item, termWihBigDecimalBO);
        }
    }

    public Map<String, TermBO> transferRepayTermMap(Map<String, List<TermBO>> origTermsMap) {
        return origTermsMap.values().stream().flatMap(List::stream).collect(Collectors.toMap(TermBO::getTermId, RepayMapper.INSTANCE::copy));
    }

    public Map<String, List<TermBO>> copyTermMap(Map<String, List<TermBO>> origTermsMap) {
        return origTermsMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                e -> e.getValue().stream().map(RepayMapper.INSTANCE::copy).collect(Collectors.toList())));
    }



    public List<LoanChangeBO> copyTermChangeBOMap(Map<String, LoanBO> loanMap,
                                                  Map<String, List<TermChangeBO>> termChangeMap) {
        return termChangeMap.keySet().stream().map(billNo -> {
            LoanBO loanBO = loanMap.get(billNo);
            // 分期变更明细
            List<TermChangeBO> termChangeBOS = termChangeMap.get(billNo);
            return loanCodeMapperProxy.transferLoanChangeBO(loanBO, termChangeBOS);
        }).collect(Collectors.toList());
    }

    public RepayIncomeByDeductBO buildIncomeByDeduct(RepayDeductBO deductBO, Map<RepaySceneEnum, List<RepayLoanBO>> repaySceneEnumListMap,
                                                     Map<String, LoanBO> loanMap, Map<String, List<TermBO>> termsMap, Map<String, RepayConfig> repayConfigMap) {
        return RepayIncomeByDeductBO.builder()
                .deductBO(deductBO)
                .repaySceneEnumListMap(repaySceneEnumListMap)
                .termsMap(termsMap)
                .loanMap(loanMap)
                .repayConfigMap(repayConfigMap)
                .build();
    }

    /**
     * termLog转还款入账明细
     *
     * @param uid
     * @param termLogs
     * @return
     */
    public Map<String, List<RepayIncomeLoanDetail>> convertRepayIncomeLoanMap(String uid, List<TermLogDO> termLogs) {
        Map<String, Map<String, List<TermLogDO>>> repayTermMap = Maps.newHashMap();
        Map<String, List<TermLogDO>> termLogMap = termLogs.stream().collect(Collectors.groupingBy(TermLogDO::getAdjustId));
        termLogMap.forEach((adjustId, termLogList) -> {
            final Map<String, List<TermLogDO>> loanTermLogMap = termLogList.stream().collect(Collectors.groupingBy(TermLogDO::getBillNo));
            repayTermMap.put(adjustId, loanTermLogMap);
        });
        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = Maps.newHashMap();
        repayTermMap.forEach((repayIncomeSerialNo, loanTermLogMap) -> {
            final List<RepayIncomeLoanDetail> incomeLoanDetailList = loanTermLogMap
                    .entrySet().stream().map(entry -> {
                        final List<RepayIncomeTermDetail> incomeTermDetailList = entry.getValue().stream()
                                .map(this::convertRepayIncomeTermDetail).filter(e -> e.getRepayAmount() > 0)
                                .collect(Collectors.toList());
                        return this.convertRepayIncomeLoanDetail(uid, entry.getKey(), incomeTermDetailList);
                    }).collect(Collectors.toList());
            repayIncomeLoanMap.put(repayIncomeSerialNo, incomeLoanDetailList);
        });
        return repayIncomeLoanMap;
    }

    /**
     * termLog转还款入账明细
     *
     * @param uid 用户id
     * @param termLogs 分期日志
     *@param subLoanDOs 子借据
     ** @param subTermLogs 子分期日志
     * @return 还款入账明细
     */
    public Map<String, List<RepayIncomeLoanDetail>> convertRepayIncomeDetail(String uid, List<TermLogDO> termLogs, List<SubLoanDO> subLoanDOs, List<SubTermLogDO> subTermLogs) {
        // 主入账明细
        final Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = convertRepayIncomeLoanMap(uid, termLogs);
        // 子入账明细
        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> subRepayIncomeDetail = convertSubIncomeLoanMap(subLoanDOs, subTermLogs);
        // 合并主、子入账结果
        repayIncomeLoanMap.forEach((adjustId, loanDetails) -> {
            if (subRepayIncomeDetail.containsKey(adjustId)) {
                Map<String, List<JointRepayIncomeLoanDetail>> stringListMap = subRepayIncomeDetail.get(adjustId);
                loanDetails.forEach(loanDetail -> {
                    if (stringListMap.containsKey(loanDetail.getBillNo())) {
                        loanDetail.setJointRepayIncomeLoanDetails(stringListMap.get(loanDetail.getBillNo()));
                    }
                });
            }
        });
        return repayIncomeLoanMap;
    }

    /**
     * 子分期入账明细
     *
     * @param subLoanDOs  子借据
     * @param subTermLogs 子分期入账流水
     * @return 子分期入账明细
     */
    public Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> convertSubIncomeLoanMap(List<SubLoanDO> subLoanDOs, List<SubTermLogDO> subTermLogs) {
        if (CollectionUtils.isEmpty(subLoanDOs) || CollectionUtils.isEmpty(subTermLogs)) {
            return Maps.newHashMap();
        }
        List<String> extBizOrderIdList = subTermLogs.stream().map(SubTermLogDO::getAdjustId).distinct().collect(Collectors.toList());
        Map<String, List<SubLoanDO>> subLoanDOMap = subLoanDOs.stream().collect(Collectors.groupingBy(SubLoanDO::getMainBillNo));
        Map<String, Map<String, List<JointRepayIncomeLoanDetail>>> subRepayIncomeDetail = extBizOrderIdList.stream().collect(Collectors.toMap(key -> key, adjustId -> {
            Map<String, List<SubTermLogDO>> stringListMap = subTermLogs.stream().filter(subTermLogDO ->
                    adjustId.equals(subTermLogDO.getAdjustId())).collect(Collectors.groupingBy(SubTermLogDO::getSubBillNo));
            if (MapUtils.isEmpty(stringListMap)) {
                return Maps.newHashMap();
            }
            // key: mainBillNo
            return subLoanDOMap.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey, entry -> {
                                List<SubLoanDO> subLoanDOS = entry.getValue();
                                return subLoanDOS.stream().filter(subLoanDO -> stringListMap.containsKey(subLoanDO.getSubBillNo())).map(subLoanDO -> {
                                    List<SubTermLogDO> subTermLogDOS = stringListMap.get(subLoanDO.getSubBillNo());
                                    JointRepayIncomeLoanDetail jointRepayIncomeLoanDetail = new JointRepayIncomeLoanDetail();
                                    jointRepayIncomeLoanDetail.setSubBillNo(subLoanDO.getSubBillNo());
                                    jointRepayIncomeLoanDetail.setSubAssetId(subLoanDO.getAssetId());
                                    jointRepayIncomeLoanDetail.setBackup(subLoanDO.getBackUp());
                                    List<JointRepayIncomeTermDetail> repayIncomeTermList = subTermLogDOS.stream()
                                            .map(this::convertRepayIncomeTermDetail).collect(Collectors.toList());
                                    jointRepayIncomeLoanDetail.setRepayIncomeTermList(repayIncomeTermList);
                                    return jointRepayIncomeLoanDetail;
                                }).collect(Collectors.toList());
                            }));
        }));

        subRepayIncomeDetail.values().forEach(stringListMap -> stringListMap.values().forEach(jointRepayIncomeLoanDetail ->
                jointRepayIncomeLoanDetail.forEach(jointRepayIncomeDetail ->
                        jointRepayIncomeDetail.getRepayIncomeTermList().forEach(jointRepayIncomeTermDetail ->
                                RepayMapper.INSTANCE.fillSubLoanRepayAmount(jointRepayIncomeDetail, jointRepayIncomeTermDetail)
                        )

                )));
        return subRepayIncomeDetail.entrySet().stream().filter(entry -> MapUtils.isNotEmpty(entry.getValue())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    }

    /**
     * 构建订单维度还款明细
     *
     * @param uid 用户id
     * @param billNo 借据号
     * @param incomeTermDetailList 还款明细
     * @return RepayIncomeLoanDetail
     */
    private RepayIncomeLoanDetail convertRepayIncomeLoanDetail(String uid, String billNo, List<RepayIncomeTermDetail> incomeTermDetailList) {
        final RepayIncomeLoanDetail repayIncomeLoanDetail = new RepayIncomeLoanDetail()
                .setUid(uid)
                .setBillNo(billNo)
                .setRepayIncomeTermList(incomeTermDetailList);
        // 借据金额汇总
        if (CollectionUtils.isNotEmpty(incomeTermDetailList)) {
            incomeTermDetailList.forEach(repayIncomeTermDetail -> RepayMapper.INSTANCE.fillLoanRepayAmount(repayIncomeLoanDetail, repayIncomeTermDetail));
        }
        return repayIncomeLoanDetail;
    }

    /**
     * 构建分期维度还款明细
     *
     * @param termLogDO 期日志
     * @return RepayIn
     */
    private RepayIncomeTermDetail convertRepayIncomeTermDetail(TermLogDO termLogDO) {
        return new RepayIncomeTermDetail()
                .setRepayScene(termLogDO.getRepayScene())
                .setTermId(termLogDO.getTermId())
                .setTermNo(termLogDO.getTermNo())
                .setRepayPrincipal(termLogDO.getPaidPrinAdjust())
                .setRepayInterest(termLogDO.getPaidIntAdjust())
                .setRepayGuaranteeFee(termLogDO.getPaidGuarFeeAdjust())
                .setRepayPen(termLogDO.getPaidPenAdjust())
                .setRepayPreFee(termLogDO.getPaidPreFeeAdjust())
                .setRepayLateFee(termLogDO.getPaidLateFeeAdjust())
                .setRepayCompFee(termLogDO.getPaidCompAdjust())
                .setRepayAmount(IntegerUtil.sum(termLogDO.getPaidPrinAdjust(), termLogDO.getPaidIntAdjust(), termLogDO.getPaidGuarFeeAdjust(),
                        termLogDO.getPaidPenAdjust(), termLogDO.getPaidPreFeeAdjust(), termLogDO.getPaidLateFeeAdjust(), termLogDO.getPaidCompAdjust()));
    }

    /**
     * 构建子分期还款明细
     *
     * @param termLogDO 子期日志
     * @return JointRepayIncomeTermDetail
     */
    private JointRepayIncomeTermDetail convertRepayIncomeTermDetail(SubTermLogDO termLogDO) {
        return new JointRepayIncomeTermDetail()
                .setTermId(termLogDO.getTermId())
                .setTermNo(termLogDO.getTermNo())
                .setRepayPrincipal(termLogDO.getPaidPrinAdjust())
                .setRepayInterest(termLogDO.getPaidIntAdjust())
                .setRepayGuaranteeFee(termLogDO.getPaidGuarFeeAdjust())
                .setRepayPen(termLogDO.getPaidPenAdjust())
                .setRepayPreFee(termLogDO.getPaidPreFeeAdjust())
                .setRepayAmount(IntegerUtil.sum(termLogDO.getPaidPrinAdjust(), termLogDO.getPaidIntAdjust(), termLogDO.getPaidGuarFeeAdjust(),
                        termLogDO.getPaidPenAdjust(), termLogDO.getPaidPreFeeAdjust()));
    }
}
