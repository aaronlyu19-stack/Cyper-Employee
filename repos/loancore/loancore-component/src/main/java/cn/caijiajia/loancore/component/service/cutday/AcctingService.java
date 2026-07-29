package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.cutday.AcctingBO;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.accting.AcctingIncomeContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.enums.processor.accting.AcctingWithoutGuaranteeProcessorType;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/13 4:15 PM
 */
@Service
@Slf4j
public class AcctingService {

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private JoinMergeService joinMergeService;
    @Autowired
    private ProcessorChain processorChain;

    private static final LoanEventEnum CHANGE_EVENT = LoanEventEnum.ACCTING;

    private static final String ACCTING_CODE = "0005";


    /**
     * 计提
     * @param acctingBO 计提对象
     * @return 计提结果
     */
    public CutDayResult accting(AcctingBO acctingBO) {
        // 找到借据当前期
        TermDO thisTerm = getThisTerm(acctingBO.getTermDOList(), acctingBO.getBizDate());
        LoanDO loanDO = acctingBO.getLoanDO();
        if(loanDO.getGuarType() !=  null && loanDO.getGuarType().equals(GuaranteeType.UNSECURED)){
            return acctingWithOutGuarantee(acctingBO);
        }
        // 借据当前期计算更新
        updateLoanThisTermDate(thisTerm, loanDO);
        /*
        跳出计提处理：
        1. 无当前期
        2. 当前期已结束
        3. 当前期处在还款锁定中
        4. 应还金额已全部计提
         */
        if (thisTerm == null || thisTerm.getTermStatus().isEnd() || IntegerUtil.compare(thisTerm.getAcctingInt(), thisTerm.getSchdTotalInt()) == 0
                || Indicator.isTrue(thisTerm.getPayFlag())) {
            return new CutDayResult();
        }
        // 计息天数
        int usedDays = getCalcInterestDays(acctingBO.getBizDate(), thisTerm, loanDO, acctingBO.getTermDOList());

        if (usedDays <= 0) {// 防止当日重跑或者跑历史天数日切，理论上不会出现，先做忽略处理
            return new CutDayResult();
        }

        // ~ 生成业务流水号
        String bizSerial = SimpleUUIDUtils.generator();
        if (Indicator.isTrue(acctingBO.getLoanDO().getIsJointLoan())) {
            // ~ 联合贷处理
            return joinLoanAccting(acctingBO, usedDays, bizSerial);
        } else {
            // ~ 非联合贷
            return executeAccting(acctingBO, usedDays, bizSerial);
        }
    }

    /**
     * 无担保计提
     * @param acctingBO 计提上下文
     * @return  CurtDayResult
     */
    public CutDayResult acctingWithOutGuarantee(AcctingBO acctingBO){
        AcctingIncomeContext context = new AcctingIncomeContext();
        context.setBizSerial(SimpleUUIDUtils.generator());
        context.setLoanDO(acctingBO.getLoanDO());
        context.setTermDOList(acctingBO.getTermDOList());
        context.setTermExtDOList(acctingBO.getTermExtDOList());
        context.setCurrentLedgerSeqMap(acctingBO.getCurrentLedgerSeqMap());
        context.setLoanExtDO(acctingBO.getLoanExtDO());
        context.setLoanCodeConfigMap(acctingBO.getLoanCodeConfigMap());
        context.setLoanEventMappingConfig(acctingBO.getLoanEventMappingConfig());
        context.setBusinessDate(acctingBO.getBizDate());
        context.setOrg(acctingBO.getOrg());
        processorChain.doProcess(context, AcctingWithoutGuaranteeProcessorType.getProcessorList());
        return context.getCutDayResult();
    }

    /**
     * 联合贷处理
     *
     * @param acctingBO 主计提对象
     * @param usedDays  本金使用天数
     * @param bizSerial 流水号
     * @return 子计提结果
     */
    private CutDayResult joinLoanAccting(AcctingBO acctingBO, int usedDays, String bizSerial) {
        CutDayResult mianCutDayResult = new CutDayResult();
        // ~ 子借据执行计提
        List<LoanDO> subLoanDos = acctingBO.getSubLoanDos();
        List<CutDayResult> subCutDayResult = subLoanDos.stream().map(
                        subLoanDO -> {
                            AcctingBO subAcctingBO = buildSubAcctingBo(acctingBO, subLoanDO);
                            // ~ 子订单依次执行计提
                            return executeAccting(subAcctingBO, usedDays, bizSerial);
                        }
                ).filter(cutDayResult -> Objects.nonNull(cutDayResult) && Objects.nonNull(cutDayResult.getLoanLogDO()))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(subCutDayResult)){
            return new CutDayResult();
        }
        // ~ 执行主借据变更
        joinMergeService.mergeMainLoanAndTerm(mianCutDayResult,acctingBO, bizSerial, subCutDayResult,CHANGE_EVENT);
        // ~ 保存tc
        mianCutDayResult.setLoanCodeDOS(subCutDayResult,acctingBO.getTermDOList(),acctingBO.getLoanDO());
        mianCutDayResult.setSubLoanLogDOS(subCutDayResult);
        mianCutDayResult.setSubTermLogDOS(subCutDayResult);
        return mianCutDayResult;
    }

    /**
     * 计提处理
     *
     * @param acctingBO 计提对象
     * @param usedDays  本金使用天数
     * @param bizSerial 业务流水号
     * @return 计提结果
     */
    private CutDayResult executeAccting(AcctingBO acctingBO, int usedDays,
                                        String bizSerial) {
        // ~ 获取当期
        TermDO thisTerm = getThisTerm(acctingBO.getTermDOList(), acctingBO.getBizDate());
        // 计提计算基数(在贷本金)
        int acctCalcAmt = acctingBO.getTermDOList().stream().filter(termDO -> IntegerUtil.compare(termDO.getTermNo(), thisTerm.getTermNo()) >= 0).mapToInt(TermDO::getUnpaidPrin).sum();
        LoanDO loanDO = acctingBO.getLoanDO();
        // 计算计提金额
        int changeAcctingAmt = calcAcctingAmt(acctingBO.getBizDate(), acctCalcAmt, loanDO.getIntRate(), usedDays, thisTerm, acctingBO.getLoanExtDO());
        if (changeAcctingAmt == 0) {
            return new CutDayResult();
        }

        // 记录变更前借据分期快照
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
        TermDO preTermDO = LoanQueryMapper.INSTANCE.snapshotTermDO(thisTerm);
        // 计提数据更新
        updateLoanData(thisTerm, acctingBO, changeAcctingAmt);
        // ~ 生成tc
        List<LoanCodeDO> loanCodeDOS = getLoanCodeDOS(acctingBO, changeAcctingAmt, bizSerial, thisTerm);
        // 更新借据变更序列号
        LedgerSeqDO ledgerSeqDO = acctingBO.getCurrentLedgerSeqMap().get(loanDO.getBillNo());
        LedgerManager.plusEventId(ledgerSeqDO);
        // 生成变更log
        Pair<LoanLogDO, List<TermLogDO>> pair = ledgerManager.getChangeLogPair(bizSerial, CHANGE_EVENT, preLoanDO, Lists.newArrayList(preTermDO),
                ledgerSeqDO, acctingBO.getLoanDO(), Lists.newArrayList(thisTerm));
        return CutDayResult.builder().loanCodeDOS(loanCodeDOS).loanLogDO(pair.getLeft()).termLogDOS(pair.getRight()).build();
    }

    /**
     * 计提本次金额计算
     * 本次计提金额 = 上一次计提日期到当前日按日计息
     * 计提金额不大于剩余未计提金额
     * 到期日当天将所有剩余未计提金额一次性计提
     * @param bizDate 业务日期
     * @param acctCalcAmt 计提计算基数
     * @param intRate 利息
     * @param usedDays 使用天数
     * @param thisTerm 当前期
     * @param loanExtDO 借据扩展信息
     * @param termExtDO 期扩展信息
     * @return 本次计提金额
     */
    public int calcAcctingAmt(LocalDate bizDate, int acctCalcAmt, BigDecimal intRate, int usedDays, TermDO thisTerm, LoanExtDO loanExtDO) {
        BigDecimal changeAcctingAmtDecimal = FeeFunctionUtils.calcFeeByDayRate(BigDecimal.valueOf(acctCalcAmt), FeeFunctionUtils.toDayFeeRate(intRate), usedDays);
        BigDecimal historyAccuracyAmt = loanExtDO.getExtension() != null ? loanExtDO.getExtension().getAcctingAccuracyAmt() : BigDecimal.ZERO;
        int calcAcctingAmt = BigDecimalUtil.intValue(changeAcctingAmtDecimal.add(historyAccuracyAmt));
        int leftAmt = IntegerUtil.minus(thisTerm.getSchdTotalInt(), thisTerm.getAcctingInt());
        // 本次计提金额
        int changeAcctingAmt = Integer.min(calcAcctingAmt, leftAmt);
        if (bizDate.isEqual(thisTerm.getPmtDueDate())) {
            changeAcctingAmt = leftAmt;
        }
        // 最新计提精度差
        BigDecimal accuracyAmt = changeAcctingAmtDecimal.subtract(BigDecimal.valueOf(changeAcctingAmt)).add(historyAccuracyAmt);
        if (changeAcctingAmt == leftAmt) {
            accuracyAmt = BigDecimal.ZERO;
        }
        // 更新计提维计算尾差
        if (loanExtDO.getExtension() == null) {
            loanExtDO.setExtension(LoanExtensionInfoDO.builder().acctingAccuracyAmt(accuracyAmt).build());
        } else {
            loanExtDO.getExtension().setAcctingAccuracyAmt(accuracyAmt);
        }
        return changeAcctingAmt;
    }

    /**
     * 计提本次金额计算
     * 本次计提金额 = 上一次计提日期到当前日按日计息
     * 计提金额不大于剩余未计提金额
     * 到期日当天将所有剩余未计提金额一次性计提
     * @param bizDate 业务日期
     * @param acctCalcAmt 计提计算基数
     * @param intRate 利息
     * @param usedDays 使用天数
     * @param thisTerm 当前期
     * @param loanExtDO 借据扩展信息
     * @param termExtDO 期扩展信息
     * @return 本次计提金额
     */
    public int calcAcctingNoGuaAmt(LocalDate bizDate, int acctCalcAmt, BigDecimal intRate, int usedDays, TermDO thisTerm, LoanExtDO loanExtDO,TermExtDO termExtDO) {
        BigDecimal changeAcctingAmtDecimal = FeeFunctionUtils.calcFeeByDayRate(BigDecimal.valueOf(acctCalcAmt), FeeFunctionUtils.toDayFeeRate(intRate), usedDays);
        BigDecimal historyAccuracyAmt = loanExtDO.getExtension() != null ? loanExtDO.getExtension().getAcctingAccuracyAmt() : BigDecimal.ZERO;
        int calcAcctingAmt = BigDecimalUtil.intValue(changeAcctingAmtDecimal.add(historyAccuracyAmt));
        int leftAmt = termExtDO.getOriUnAcctingInt();
        int changeAcctingAmt = Integer.min(calcAcctingAmt, leftAmt);
        if (bizDate.isEqual(thisTerm.getPmtDueDate())) {
            changeAcctingAmt = leftAmt;
        }
        // 最新计提精度差
        BigDecimal accuracyAmt = changeAcctingAmtDecimal.subtract(BigDecimal.valueOf(changeAcctingAmt)).add(historyAccuracyAmt);
        if (changeAcctingAmt == leftAmt) {
            accuracyAmt = BigDecimal.ZERO;
        }
        // 更新计提维计算尾差
        if (loanExtDO.getExtension() == null) {
            loanExtDO.setExtension(LoanExtensionInfoDO.builder().acctingAccuracyAmt(accuracyAmt).build());
        } else {
            loanExtDO.getExtension().setAcctingAccuracyAmt(accuracyAmt);
        }
        return changeAcctingAmt;
    }

    /**
     * 更新借据信息
     * @param thisTerm 当前期
     * @param loanDO 借据对象
     */
    public void updateLoanThisTermDate(TermDO thisTerm, LoanDO loanDO) {
        if (thisTerm != null) {
            loanDO.setTermNo(thisTerm.getTermNo());
            loanDO.setPmtDueDate(thisTerm.getPmtDueDate());
            loanDO.setGraceDate(thisTerm.getGraceDate());
        }
    }

    private static List<LoanCodeDO> getLoanCodeDOS(AcctingBO acctingBO, int changeAcctingAmt, String bizSerial, TermDO thisTerm) {
        List<LoanCodeDO> loanCodeDOS = Lists.newArrayList();
        if (changeAcctingAmt > 0) {
            LoanCodeDO loanCodeDO = LoanCodeUtils.buildBaseLoanCodeDOWithTerm(bizSerial, acctingBO.getBizDate(), acctingBO.getLoanDO(), thisTerm,
                    changeAcctingAmt, acctingBO.getLoanCodeConfigMap().get(ACCTING_CODE).get(0), CHANGE_EVENT, TermComponentType.INTEREST);
            loanCodeDOS.add(loanCodeDO);
        }
        return loanCodeDOS;
    }

    private static void updateLoanData(TermDO thisTerm, AcctingBO acctingBO, int changeAcctingAmt) {
        thisTerm.setAcctingInt(IntegerUtil.sum(thisTerm.getAcctingInt(), changeAcctingAmt));
        thisTerm.setLastAcctingAt(acctingBO.getBizDate());
        acctingBO.getLoanDO().setLastAcctingDate(acctingBO.getBizDate());
    }

    /**
     * 获取订单当前期
     * @param bizDate 业务日期
     * @param thisTerm 当前期
     * @param loanDO 借据
     * @param termDOList 分期
     * @return 当前期
     */
    public int getCalcInterestDays(LocalDate bizDate, TermDO thisTerm, LoanDO loanDO, List<TermDO> termDOList) {
        LocalDate startAcctingDate;
        if (loanDO.getLastAcctingDate() != null || thisTerm.getLastAcctingAt() != null) {
            startAcctingDate = ObjectUtils.defaultIfNull(loanDO.getLastAcctingDate(), thisTerm.getLastAcctingAt());
        } else if (thisTerm.getTermNo() == 1) {
            startAcctingDate = loanDO.getWithdrawDate().minusDays(1);
        } else {
            // 上一期 理论上不存在
            TermDO lastTerm = termDOList.stream().filter(termDO -> termDO.getTermNo() == thisTerm.getTermNo() - 1).findFirst().orElseThrow(() -> new RuntimeException("not found last term"));
            startAcctingDate = lastTerm.getPmtDueDate();
        }
        return LocalDateUtil.betweenDay(startAcctingDate, bizDate);
    }

    /**
     * 获取订单当前期
     *
     * @param termDOList 分期
     * @param bizDate 业务日期
     * @return 当前期
     */
    public TermDO getThisTerm(List<TermDO> termDOList, LocalDate bizDate) {
        return termDOList.stream()
                .filter(termDO -> !bizDate.isAfter(termDO.getPmtDueDate()))
                .min(Comparator.comparingInt(TermDO::getTermNo)).orElse(null);
    }

    /**
     * 构建子计提对象
     *
     * @param acctingBO 主计提对象
     * @param subLoanDO 子借据
     * @return 子计提对象
     */
    private static AcctingBO buildSubAcctingBo(AcctingBO acctingBO, LoanDO subLoanDO) {
        Map<String, List<TermDO>> subTemMap = acctingBO.getSubTemMap();
        AcctingBO subAcctingBO = new AcctingBO();
        subAcctingBO.setBizDate(acctingBO.getBizDate());
        subAcctingBO.setLoanDO(subLoanDO);
        subAcctingBO.setTermDOList(subTemMap.get(subLoanDO.getBillNo()));
        LoanExtDO subLoanExtDO = acctingBO.getSubLoanExtDos().get(subLoanDO.getBillNo());
        subAcctingBO.setLoanExtDO(subLoanExtDO);
        subAcctingBO.setLoanCodeConfigMap(acctingBO.getLoanCodeConfigMap());
        subAcctingBO.setLoanEventMappingConfig(acctingBO.getLoanEventMappingConfig());
        subAcctingBO.setCurrentLedgerSeqMap(acctingBO.getCurrentLedgerSeqMap());
        return subAcctingBO;
    }

    /**
     * 构建变更信息
     * @param loanBO 借据
     * @param thisTerm 当前期
     * @param preTermBo 当期快照
     * @return 变更信息
     */
    public LoanChangeBO buildLoanChangeBo(LoanBO loanBO, TermBO thisTerm,TermBO preTermBo) {
        // 构建期变更信息
        List<TermComponentChangeBO> termComponentChangeBOS = LoanAmtReflectionUtil.buildNewTermChangeBO(preTermBo, thisTerm);
        TermChangeBO termChangeBO = TermChangeBO.builder()
                .termNo(thisTerm.getTermNo())
                .billNo(thisTerm.getBillNo())
                .termId(thisTerm.getTermId())
                .termComponentChangeBOS(termComponentChangeBOS)
                .preOutAccountStatus(preTermBo.getOutAccount())
                .postOutAccountStatus(thisTerm.getOutAccount())
                .preCompensatedStatus(preTermBo.getCompensated())
                .postCompensatedStatus(thisTerm.getCompensated())
                .preBuybackStatus(preTermBo.getBuyback())
                .postBuybackStatus(thisTerm.getBuyback())
                .preOwnedOrg(preTermBo.getOwnedOrg())
                .postOwnedOrg(thisTerm.getOwnedOrg())
                .build();

        // 构建借据变更对象
        return LoanChangeBO.builder()
                .termChangeBOS(Lists.newArrayList(termChangeBO))
                .billNo(loanBO.getBillNo())
                .assetId(loanBO.getAssetId())
                .productCd(loanBO.getProductCd())
                .channel(loanBO.getChannel())
                .termNo(thisTerm.getTermNo())
                .preCutDayExceedStatus(loanBO.getCutOverDueStage())
                .postCutDayExceedStatus(loanBO.getCutOverDueStage())
                .build();
    }


}
