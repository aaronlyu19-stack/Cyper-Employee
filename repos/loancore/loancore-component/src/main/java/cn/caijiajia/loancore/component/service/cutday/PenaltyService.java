package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyBO;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/25 2:01 PM
 */
@Component
public class PenaltyService {

    // 出息出费账务码code
    private static final String PENALTY_LOAN_CODE = "2010";
    public static final LoanEventEnum CHANGE_EVENT = LoanEventEnum.INTEREST_AND_LATE_FEE;

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private JoinMergeService joinMergeService;

    /**
     * 执行罚息计算
     * @param penaltyBO 罚息对象
     * @return 日切结果
     */
    public CutDayResult penalty(@Valid PenaltyBO penaltyBO) {

        String bizSerial = SimpleUUIDUtils.generator();
        if (Indicator.isTrue(penaltyBO.getLoanDO().getIsJointLoan())) {
            // ~ 联合贷处理
            return joinPenalty(penaltyBO, bizSerial);
        } else {
            // ~ 非联合贷
            return executePenalty(penaltyBO, bizSerial);
        }
    }


    /**
     * 联合贷处理
     *
     * @param penaltyBO 罚息对象
     * @param bizSerial 流水号
     * @return 出息日切结果
     */
    private CutDayResult joinPenalty(PenaltyBO penaltyBO, String bizSerial) {
        CutDayResult mianCutDayResult = new CutDayResult();
        // ~ 联合贷处理
        List<LoanDO> subLoanDos = penaltyBO.getSubLoanDos();
        List<CutDayResult> subCutDayResult = subLoanDos.stream()
                .map(subLoanDo -> {
                    PenaltyBO subOutAccountBO = buildSubPenaltyBO(penaltyBO, subLoanDo);
                    return executePenalty(subOutAccountBO, bizSerial);
                }).filter(cutDayResult -> Objects.nonNull(cutDayResult) && Objects.nonNull(cutDayResult.getLoanLogDO()))
                .collect(Collectors.toList());
        // ~ 执行主借据变更
        joinMergeService.mergeMainLoanAndTerm(mianCutDayResult, penaltyBO, bizSerial, subCutDayResult, CHANGE_EVENT);
        // ~ 保存tc
        mianCutDayResult.setLoanCodeDOS(subCutDayResult, penaltyBO.getTermDOList(), penaltyBO.getLoanDO());
        mianCutDayResult.setSubLoanLogDOS(subCutDayResult);
        mianCutDayResult.setSubTermLogDOS(subCutDayResult);
        return mianCutDayResult;
    }

    /**
     * 计算宽限期内主分期
     *
     * @param penaltyBO 罚息对象
     */
    private static void calcInGraceMainPenalty(PenaltyBO penaltyBO) {
        Map<Integer, List<TermDO>> subTermMap = penaltyBO.getSubTemMap()
                .values().stream()
                .flatMap(List::stream).collect(Collectors.groupingBy(TermDO::getTermNo));
        penaltyBO.getTermDOList().forEach(
                termDO -> {
                    TermDO subTerm = subTermMap.get(termDO.getTermNo()).get(0);
                    termDO.setLastPenAt(subTerm.getLastPenAt());
                    if (Objects.nonNull(subTerm.getAcruPen())) {
                        termDO.setAcruPen(subTermMap.get(termDO.getTermNo()).stream().mapToInt(TermDO::getAcruPen).sum());
                    }
                }
        );
    }

    /**
     * 罚息计算
     *
     * @param bizSerial 流水号
     * @param penaltyBO 反洗对象
     * @return 罚息计算日切对象
     */
    private CutDayResult executePenalty(PenaltyBO penaltyBO, String bizSerial) {
        // 获取罚息利率
        BigDecimal penaltyRate = getPenaltyRate(penaltyBO.getPenaltyConfig().getPenParameter());
        // 宽限期内 只计算累计值，更新分期，不出tc，不出log
        calcInGracePenalty(penaltyBO, penaltyRate);

        // 获取宽限期外各期罚息,更新分期 出tc 出log
        Map<String, Integer> termPenMap = calcOutGracePenalty(penaltyBO, penaltyRate);
        if (MapUtils.isEmpty(termPenMap)) {
            // 无待处理数据
            return new CutDayResult();
        }
        // 需出息分期
        List<TermDO> penaltyTermDOList = penaltyBO.getTermDOList().stream()
                .filter(termDO -> termPenMap.containsKey(termDO.getTermId())).collect(Collectors.toList());
        // 记录变更前借据分期快照
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(penaltyBO.getLoanDO());
        List<TermDO> preTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(penaltyTermDOList);
        // 生成账务码
        List<LoanCodeDO> loanCodeDOS = buildLoanCodeDO(bizSerial, penaltyTermDOList, termPenMap, penaltyBO.getLoanDO(),
                penaltyBO.getBizDate(), penaltyBO.getLoanCodeConfigMap()).stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                .collect(Collectors.toList());
        // 更新借据、分期数据
        updateLoanBOByCode(penaltyBO, penaltyBO.getTermDOList(), loanCodeDOS);
        // 更新借据变更序列号
        LedgerSeqDO ledgerSeqDO = penaltyBO.getCurrentLedgerSeqMap().get(penaltyBO.getLoanDO().getBillNo());
        LedgerManager.plusEventId(ledgerSeqDO);
        // 生成变更log
        Pair<LoanLogDO, List<TermLogDO>> pair = ledgerManager.getChangeLogPair(bizSerial, CHANGE_EVENT, preLoanDO, preTermDOList,
                ledgerSeqDO, penaltyBO.getLoanDO(), penaltyTermDOList);
        return CutDayResult.builder().loanCodeDOS(loanCodeDOS).loanLogDO(pair.getLeft()).termLogDOS(pair.getRight()).build();
    }

    private Map<String, Integer> calcOutGracePenalty(PenaltyBO penaltyBO, BigDecimal penaltyRate) {
        // 逾期且宽限期外分期
        List<TermDO> penaltyTermDOList = getOutGraceTermDOList(penaltyBO);
        // 计算各期罚息金额
        Map<String, Integer> termPenMap = Maps.newHashMap();
        for (TermDO termDO : penaltyTermDOList) {
            // 判断是否停息停费，并更新标识
            if (stopPenalty(termDO, penaltyBO.getPenaltyConfig().getPenParameter())) {
                continue;
            }
            // 计算罚息金额，结转累计值
            int penaltyAmt = calcPenaltyAmt(penaltyBO.getBizDate(), penaltyBO.getPenaltyConfig(), penaltyRate, termDO) + IntegerUtil.null2Zero(termDO.getAcruPen());
            if (penaltyAmt > 0) {
                termPenMap.put(termDO.getTermId(), penaltyAmt);
                // 清空累计罚息
                termDO.setAcruPen(0);
                // 更新上次罚息时间
                termDO.setLastPenAt(penaltyBO.getBizDate());
            }
        }
        return termPenMap;
    }

    /**
     * 宽限期内 1.计算累计罚息 2.更新计算罚息时间
     */
    private void calcInGracePenalty(PenaltyBO penaltyBO, BigDecimal penaltyRate) {
        // 逾期切宽限期内分期
        List<TermDO> graceTermDOList = getInGraceTermDOList(penaltyBO);
        graceTermDOList.forEach(termDO -> {
            int penaltyAmt = calcPenaltyAmt(penaltyBO.getBizDate(), penaltyBO.getPenaltyConfig(), penaltyRate, termDO);
            termDO.setAcruPen(IntegerUtil.plus(termDO.getAcruPen(), penaltyAmt));
            termDO.setLastPenAt(penaltyBO.getBizDate());
        });
    }

    private static List<TermDO> filterBasePenaltyTermDOList(PenaltyBO penaltyBO) {
        return penaltyBO.getTermDOList().stream()
                .filter(termDO -> !termDO.getTermStatus().isEnd()
                        && CompensateStatus.notCompensated(termDO.getCompensated())
                )
                .filter(termDO -> penaltyBO.getBizDate().isAfter(termDO.getPmtDueDate())).collect(Collectors.toList());
    }

    private static List<TermDO> getOutGraceTermDOList(PenaltyBO penaltyBO) {
        return filterBasePenaltyTermDOList(penaltyBO).stream()
                .filter(termDO -> termDO.getOverdueDays() != null && termDO.getOverdueDays() > penaltyBO.getPenaltyConfig().getPenGraceDays()).collect(Collectors.toList());
    }

    private static List<TermDO> getInGraceTermDOList(PenaltyBO penaltyBO) {
        return filterBasePenaltyTermDOList(penaltyBO).stream()
                .filter(termDO -> termDO.getOverdueDays() != null && termDO.getOverdueDays() <= penaltyBO.getPenaltyConfig().getPenGraceDays()).collect(Collectors.toList());
    }

    private List<LoanCodeDO> buildLoanCodeDO(String bizSerial, List<TermDO> penaltyTermDOList, Map<String, Integer> penaltyComponentMap,
                                             LoanDO loanDO, LocalDate bizDate, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        LoanCodeConfigDO loanCodeConfigDO = loanCodeConfigMap.get(PENALTY_LOAN_CODE).get(0);
        return penaltyTermDOList.stream().filter(termDO -> penaltyComponentMap.containsKey(termDO.getTermId())).
                map(termDO -> LoanCodeUtils.buildBaseLoanCodeDOWithTerm(bizSerial, bizDate, loanDO, termDO,
                        penaltyComponentMap.get(termDO.getTermId()), loanCodeConfigDO, CHANGE_EVENT, TermComponentType.PENALTY)).
                collect(Collectors.toList());
    }

    private void updateLoanBOByCode(PenaltyBO penaltyBO, List<TermDO> termDOList, List<LoanCodeDO> loanCodeDOS) {
        LoanWithCode loanWithCode = LoanWithCode.builder()
                .clsLoan(penaltyBO.getLoanDO())
                .clsTermList(termDOList)
                .loanCodeDOS(loanCodeDOS)
                .loanCodeConfigMap(penaltyBO.getLoanCodeConfigMap())
                .build();
        loanCodeOperationService.updateLoanByLoanCode(loanWithCode);
        // 统计分期状态
        termDOList.forEach(term -> termManager.statTerm(term, penaltyBO.getBizDate(), null));
        // 统计订单
        loanManager.statLoan(penaltyBO.getLoanDO(), termDOList);
        // 分期金额自平衡校验
//        loanCheckManager.checkTermAmtList(termDOList);
        loanCheckManager.checkLoan(penaltyBO.getLoanDO(), termDOList);
    }

    private int calcPenaltyAmt(LocalDate bizDate, PenaltyConfig penaltyConfig, BigDecimal penaltyRate, TermDO termDO) {
        // 获取计息基数
        Integer penCalcAmt = getBasePrincipal(bizDate, termDO, penaltyConfig.getPenParameter());
        // 计息天数
        int usedDays = getUsedDays(bizDate, termDO);
        // 当日应出罚息
        return BigDecimalUtil.intValue(FeeFunctionUtils.calcFeeByDayRate(BigDecimal.valueOf(penCalcAmt), penaltyRate, usedDays));
    }

    private static int getUsedDays(LocalDate bizDate, TermDO termDO) {
        LocalDate startPenaltyDate = ObjectUtils.defaultIfNull(termDO.getLastPenAt(), termDO.getPmtDueDate());
        // 占用天数
        return LocalDateUtil.betweenDay(startPenaltyDate, bizDate);
    }

    /**
     * 是否停息停费，并更新对应停息标识
     *
     * @param termDO
     * @param penParameter
     * @return
     */
    private boolean stopPenalty(TermDO termDO, PenParameter penParameter) {
        if (termDO.getTermDealType() != null && !termDO.getTermDealType().isAcruPen()) {
            return true;
        }
        boolean stopPenalty = false;
        switch (penParameter.getPenTerminalType()) {
            case OVER_DUE_DAYS:
                stopPenalty = termDO.getOverdueDays() != null && termDO.getOverdueDays().compareTo(Integer.valueOf(penParameter.getPenTerminalValue())) > 0;
                break;
            case OVER_DUE_STAGE:
                stopPenalty = termDO.getOverdueStage() != null
                        && OverDueStage.valueFrom(penParameter.getPenTerminalValue()) != null
                        && termDO.getOverdueStage().getMin() >= Objects.requireNonNull(OverDueStage.valueFrom(penParameter.getPenTerminalValue())).getMin();
                break;
            case NONE:
            default:
        }
        if (stopPenalty) {
            // 更新逾期停息标识
            termDO.setTermDealType(TermDealType.S);
        }
        return stopPenalty;
    }

    private Integer getBasePrincipal(LocalDate bizDate,
                                     TermDO termDO, PenParameter penParameter) {
        switch (penParameter.getPenCalcAmtType()) {
            case TERM_UNPAID_PRINCIPAL:
                return termDO.getUnpaidPrin();
            case TERM_UNPAID_PRINCIPAL_INTEREST:
                return IntegerUtil.plus(termDO.getUnpaidPrin(), termDO.getUnpaidInt());
            default:
                throw new LoanBizException(ErrorResponseEnum.PEN_CONFIG_UN_SUPPORT);
        }
    }

    private BigDecimal getPenaltyRate(PenParameter penParameter) {
        switch (penParameter.getPenRateType()) {
            case FIX:
                return penParameter.getFixPenDayRate().min(penParameter.getMaxPenDayRate());
            case FLOAT:
            default:
                throw new LoanBizException(ErrorResponseEnum.PEN_CONFIG_UN_SUPPORT);
        }
    }


    /**
     * 构建子出息出费对象
     *
     * @param mainOutPenaltyBO 出息出费对象
     * @param subLoanDO        子借据
     * @return 子出息出费对象
     */
    private static PenaltyBO buildSubPenaltyBO(PenaltyBO mainOutPenaltyBO, LoanDO subLoanDO) {
        Map<String, List<TermDO>> subTemMap = mainOutPenaltyBO.getSubTemMap();
        PenaltyBO penaltyBO = new PenaltyBO();
        penaltyBO.setPenaltyConfig(mainOutPenaltyBO.getPenaltyConfig());
        penaltyBO.setLoanCodeConfigMap(mainOutPenaltyBO.getLoanCodeConfigMap());
        penaltyBO.setBizDate(mainOutPenaltyBO.getBizDate());
        penaltyBO.setLoanDO(subLoanDO);
        penaltyBO.setTermDOList(subTemMap.get(subLoanDO.getBillNo()));
        penaltyBO.setCurrentLedgerSeqMap(mainOutPenaltyBO.getCurrentLedgerSeqMap());
        return penaltyBO;
    }
}
