package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.ShiftOverDueStageBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/25 11:28 AM
 */
@Component
public class ShiftOverDueStageService {

    private static final LoanEventEnum EVENT_ENUM = LoanEventEnum.SHIFT_EXCEED_STATUS;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private JoinMergeService joinMergeService;
    /*
    逾期向后结转账务码code
     */
    private static final String BACKWARD_PENALTY_LOAN_CODE = "8001";
    /*
    逾期向前结转账务码code
     */
    private static final String FORWARD_SHIFT_OVERDUE_LOAN_CODE = "8002";

    public CutDayResult shiftOverdueStage(@Valid ShiftOverDueStageBO shiftBo) {
        String bizSerial = SimpleUUIDUtils.generator();
        if (Indicator.isTrue(shiftBo.getLoanDO().getIsJointLoan())) {
            // ~ 联合贷处理
            return joinLoanShiftOverDueStage(shiftBo, bizSerial);
        } else {
            // ~ 非联合贷
            return executeShiftOverDueStage(shiftBo, bizSerial);
        }
    }


    /**
     * 联合贷处理
     *
     * @param shiftBo   出账对象
     * @param bizSerial 流水号
     * @return 出账日切结果
     */
    private CutDayResult joinLoanShiftOverDueStage(ShiftOverDueStageBO shiftBo, String bizSerial) {
        // ~ 联合贷处理
        List<LoanDO> subLoanDos = shiftBo.getSubLoanDos();
        List<CutDayResult> subCutDayResult = subLoanDos.stream()
                .map(subLoanDo -> {
                    ShiftOverDueStageBO shiftOverDueStageBO = buildSubShiftBo(shiftBo, subLoanDo);
                    return executeShiftOverDueStage(shiftOverDueStageBO, bizSerial);
                }).filter(cutDayResult -> Objects.nonNull(cutDayResult) && Objects.nonNull(cutDayResult.getLoanLogDO()))
                .collect(Collectors.toList());
        CutDayResult mianCutDayResult = new CutDayResult();
        // ~ 执行主借据变更
        joinMergeService.mergeMainLoanAndTerm(mianCutDayResult, shiftBo, bizSerial, subCutDayResult, EVENT_ENUM);
        // ~ 保存tc
        mianCutDayResult.setLoanCodeDOS(subCutDayResult, shiftBo.getTermDOList(), shiftBo.getLoanDO());
        mianCutDayResult.setSubLoanLogDOS(subCutDayResult);
        mianCutDayResult.setSubTermLogDOS(subCutDayResult);
        return mianCutDayResult;
    }

    /**
     * 逾期结转 执行
     *
     * @param shiftBo 逾期结转对象
     * @return 逾期结转日切结果
     */
    private CutDayResult executeShiftOverDueStage(ShiftOverDueStageBO shiftBo, String bizSerial) {
        LoanDO loanDO = shiftBo.getLoanDO();
        LocalDate bizDate = shiftBo.getBizDate();
        // 未结清分期，结转为订单维度，所有未结清分期都应结转
        List<TermDO> unSettleTermList = shiftBo.getTermDOList().stream().filter(termDO -> !termDO.getTermStatus().isEnd()).collect(Collectors.toList());
        // 记录变更前借据分期快照
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
        List<TermDO> preTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(unSettleTermList);

        // 重算、更新各分期逾期阶段、天数，并返回变更分期
        List<TermDO> overOverStageChange = reCalcTermOverdueStage(unSettleTermList, bizDate);
        // 借据最新逾期状态
        OverDueStage maxOverDueStage = unSettleTermList.stream().map(TermDO::getOverdueStage).max(OverDueStage::compareTo)
                .orElseThrow(() -> new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL));
        List<LoanCodeDO> loanCodes = Lists.newArrayList();
        // 借据对象更新（不经过TC）
        updateLoanData(loanDO, maxOverDueStage, shiftBo.getTermDOList(), bizDate);
        if (maxOverDueStage != preLoanDO.getCutOverDueStage()) {
            // 生成结转相关TC（借据逾期状态未变更时不出tc）
            loanCodes = buildLoanCodeDOS(bizSerial, shiftBo.getLoanCodeConfigMap(), bizDate, unSettleTermList, preLoanDO, loanDO).stream()
                    .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                    .collect(Collectors.toList());
        }
        Pair<LoanLogDO, List<TermLogDO>> pair = Pair.of(null, new ArrayList<>());
        if (maxOverDueStage != preLoanDO.getCutOverDueStage() || CollectionUtils.isNotEmpty(overOverStageChange)) {
            // 更新借据变更序列号
            LedgerSeqDO ledgerSeqDO = shiftBo.getCurrentLedgerSeqMap().get(shiftBo.getLoanDO().getBillNo());
            LedgerManager.plusEventId(ledgerSeqDO);
            // 生成变更log
            pair = ledgerManager.getChangeLogPair(bizSerial, EVENT_ENUM, preLoanDO, preTermDOList,
                    ledgerSeqDO, loanDO, overOverStageChange);
        }
        return CutDayResult.builder().loanCodeDOS(loanCodes).loanLogDO(pair.getLeft()).termLogDOS(pair.getRight()).build();
    }

    private void updateLoanData(LoanDO loanDO, OverDueStage maxOverDueStage, List<TermDO> termDOList, LocalDate bizDate) {
        loanDO.setOverDueStage(maxOverDueStage);
        loanDO.setCutOverDueStage(maxOverDueStage);
        // 统计分期状态
        termDOList.forEach(term -> termManager.statTerm(term, bizDate,null));
        // 统计订单
        loanManager.statLoan(loanDO, termDOList);
        // 分期金额自平衡校验
        loanCheckManager.checkLoan(loanDO, termDOList);
    }

    private List<LoanCodeDO> buildLoanCodeDOS(String bizSerial, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                              LocalDate bizDate, List<TermDO> termList, LoanDO preLoan, LoanDO postLoan) {
        // 借据逾期阶段未变更，不产生TC
        if (postLoan.getCutOverDueStage() == preLoan.getCutOverDueStage()) {
            return Lists.newArrayList();
        }
        String loanCode;
        if (postLoan.getCutOverDueStage().compareTo(preLoan.getCutOverDueStage()) > 0) {
            loanCode = BACKWARD_PENALTY_LOAN_CODE;
        } else {
            loanCode = FORWARD_SHIFT_OVERDUE_LOAN_CODE;
        }
        LoanCodeConfigDO loanCodeConfigDO = loanCodeConfigMap.get(loanCode).get(0);
        List<LoanCodeDO> loanCodes = termList.stream().map(termDO ->
                loanCodeConfigDO.getComponentList().stream().map(component -> {
                    TermComponentType componentType = TermComponentType.getByAlias(component);
                    int amt = LoanAmtReflectionUtil.getTermIntAmt(termDO, componentType, loanCodeConfigDO.getSourceAmtType());
                    return LoanCodeUtils.buildBaseLoanCodeDOWithTerm(bizSerial, bizDate, postLoan, termDO,
                            amt, loanCodeConfigDO, EVENT_ENUM, componentType);
                }).collect(Collectors.toList())).flatMap(Collection::stream).filter(Objects::nonNull).filter(loanCodeDO -> loanCodeDO.getAmount() != 0).collect(Collectors.toList());
        // 扩展字段赋值
        LoanCodeExtraInfoBO loanCodeExtraInfoBO = LoanCodeExtraInfoBO.builder().preCutDayOverdueStage(preLoan.getCutOverDueStage().name()).build();
        loanCodes.forEach(loanCodeDO -> loanCodeDO.setExtraInfo(JSONObject.toJSONString(loanCodeExtraInfoBO)));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanCodes));
        return loanCodes;
    }

    /**
     * 更新分期逾期状态、天数，并返回状态变更分期
     *
     * @param dueTermList
     * @param bizDate
     * @return
     */
    private List<TermDO> reCalcTermOverdueStage(List<TermDO> dueTermList, LocalDate bizDate) {
        List<TermDO> overOverStageChange = Lists.newArrayList();
        dueTermList.forEach(
                termDO -> {
                    int overdueDay = Math.max(LocalDateUtil.betweenDay(termDO.getPmtDueDate(), bizDate), 0);
                    termDO.setOverdueDays(overdueDay);
                    if (OverDueStage.calOverDueStage(overdueDay) != termDO.getOverdueStage()) {
                        termDO.setOverdueStage(OverDueStage.calOverDueStage(overdueDay));
                        overOverStageChange.add(termDO);
                    }
                });
        return overOverStageChange;
    }

    /**
     * 构建子逾期结转对象
     *
     * @param mainShiftBo 逾期结转对象
     * @param subLoanDO   子借据
     * @return 逾期结转对象
     */
    private static ShiftOverDueStageBO buildSubShiftBo(ShiftOverDueStageBO mainShiftBo, LoanDO subLoanDO) {
        Map<String, List<TermDO>> subTemMap = mainShiftBo.getSubTemMap();
        ShiftOverDueStageBO shiftOverDueStageBO = new ShiftOverDueStageBO();
        shiftOverDueStageBO.setBizDate(mainShiftBo.getBizDate());
        shiftOverDueStageBO.setLoanDO(subLoanDO);
        shiftOverDueStageBO.setTermDOList(subTemMap.get(subLoanDO.getBillNo()));
        shiftOverDueStageBO.setCurrentLedgerSeqMap(mainShiftBo.getCurrentLedgerSeqMap());
        shiftOverDueStageBO.setLoanCodeConfigMap(mainShiftBo.getLoanCodeConfigMap());
        shiftOverDueStageBO.setLoanCodeConfigMap(mainShiftBo.getLoanCodeConfigMap());
        return shiftOverDueStageBO;
    }

}
