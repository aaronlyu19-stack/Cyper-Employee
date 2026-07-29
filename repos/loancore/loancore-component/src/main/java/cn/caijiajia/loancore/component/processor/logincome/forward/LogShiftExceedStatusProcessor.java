package cn.caijiajia.loancore.component.processor.logincome.forward;

import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 逾期结转处理器
 * 根据termLog的日切逾期状态变更来执行逾期结转
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class LogShiftExceedStatusProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;

    private static final LoanEventEnum EVENT_ENUM = LoanEventEnum.SHIFT_EXCEED_STATUS;
    private static final String BACKWARD_PENALTY_LOAN_CODE = "8001";
    private static final String FORWARD_SHIFT_OVERDUE_LOAN_CODE = "8002";

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        List<TermLogDTO> termLogList = context.getTermLog();
        if (CollectionUtils.isEmpty(termLogList)) {
            log.info("termLog为空，无需逾期结转");
            return ExecuteStatus.CONTINUE;
        }

        LocalDate bizDate = context.getBusinessDate();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        LoanDO preLoanDO = context.getPreLoanDO();

        // 筛选逾期状态发生变更的分期
        List<TermLogDTO> overdueStatusChangedTermLogs = termLogList.stream()
                .filter(termLog -> {
                    String preOverdueStatus = termLog.getPreOverdueStatus();
                    String postOverdueStatus = termLog.getPostOverdueStatus();
                    // 判断逾期状态是否发生变更
                    return preOverdueStatus != null && postOverdueStatus != null
                            && !preOverdueStatus.equals(postOverdueStatus);
                })
                .collect(Collectors.toList());

        log.info("检测到逾期状态变更的分期数：{}", overdueStatusChangedTermLogs.size());

        // 执行逾期结转
        String bizSerial = context.getAdjustId();

        // 获取未结清分期
        List<TermDO> unSettleTermList = preTermDOList.stream()
                .filter(termDO -> !termDO.getTermStatus().isEnd())
                .collect(Collectors.toList());

        // 记录变更前借据分期快照
        LoanDO snapshotLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(preLoanDO);
        List<TermDO> snapshotTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(unSettleTermList);

        // 根据termLog更新分期逾期状态
        Map<Integer, TermDO> termDOMap = ClsCollectionUtil.toMap(unSettleTermList, TermDO::getTermNo);
        List<TermDO> overOverStageChangeTerms = Lists.newArrayList();

        if(CollectionUtils.isNotEmpty(overdueStatusChangedTermLogs)){
            overdueStatusChangedTermLogs.forEach(termLog -> {
                TermDO termDO = termDOMap.get(termLog.getTermNo());
                if (termDO != null) {
                    OverDueStage postOverdueStage = OverDueStage.valueFrom(termLog.getPostOverdueStatus());
                    if (postOverdueStage != null && postOverdueStage != termDO.getOverdueStage()) {
                        termDO.setOverdueDays(termLog.getOverdueDays());
                        termDO.setOverdueStage(postOverdueStage);
                        overOverStageChangeTerms.add(termDO);
                    }
                }
            });
        }


        // 计算借据最新逾期状态
        OverDueStage maxOverDueStage = unSettleTermList.stream()
                .map(TermDO::getOverdueStage)
                .max(OverDueStage::compareTo)
                .orElse(OverDueStage.M0);

        // 更新借据数据
        updateLoanData(preLoanDO, maxOverDueStage, preTermDOList);

        // 生成账务码
        List<LoanCodeDO> loanCodes = Lists.newArrayList();
        if (maxOverDueStage != snapshotLoanDO.getCutOverDueStage()) {
            loanCodes = buildLoanCodeDOS(bizSerial, context.getLoanCodeConfigMap(), bizDate,
                    unSettleTermList, snapshotLoanDO, preLoanDO).stream()
                    .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                    .collect(Collectors.toList());
        }

        // 生成变更log
        Pair<LoanLogDO, List<TermLogDO>> pair = Pair.of(null, new ArrayList<>());
        if (maxOverDueStage != snapshotLoanDO.getCutOverDueStage() || CollectionUtils.isNotEmpty(overOverStageChangeTerms)) {
            LedgerSeqDO ledgerSeqDO = context.getPreLedgerSeqDO();
            LedgerManager.plusEventId(ledgerSeqDO);
            pair = ledgerManager.getChangeLogPair(bizSerial, EVENT_ENUM, snapshotLoanDO, snapshotTermDOList,
                    ledgerSeqDO, preLoanDO, overOverStageChangeTerms);
        }

        // 将结果放入context
        mergeCutDayResultToContext(context, loanCodes, pair.getLeft(), pair.getRight());

        log.info("逾期结转处理完成，借据逾期状态：{} -> {}", snapshotLoanDO.getCutOverDueStage(), maxOverDueStage);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 更新借据数据
     */
    private void updateLoanData(LoanDO loanDO, OverDueStage maxOverDueStage, List<TermDO> termDOList) {
        loanDO.setOverDueStage(maxOverDueStage);
        loanDO.setCutOverDueStage(maxOverDueStage);
        termDOList.forEach(
                term -> {
                    Integer overdueDays = term.getOverdueDays();
                    if (overdueDays != null && overdueDays > 0) {
                        term.setTermStatus(TermStatus.O);
                        // 最大逾期天数
                        // 最大逾期阶段
                        final OverDueStage hstMaxOverdueStage = ObjectUtils.defaultIfNull(term.getHstMaxOverdueStage(), OverDueStage.M0);
                        final OverDueStage overDueStage = ObjectUtils.defaultIfNull(term.getOverdueStage(), OverDueStage.M0);
                        if (overDueStage.getMin() > hstMaxOverdueStage.getMin()) {
                            term.setHstMaxOverdueStage(overDueStage);
                        }
                        final int hstMaxOverdueDays = IntegerUtil.null2Zero(term.getHstMaxOverdueDays());
                        if (overdueDays > hstMaxOverdueDays) {
                            term.setHstMaxOverdueDays(overdueDays);
                        }
                    }
                }
        );

        // 统计订单
        loanManager.statLoan(loanDO, termDOList);
        // 分期金额自平衡校验
        loanCheckManager.checkLoan(loanDO, termDOList);
    }

    /**
     * 构建账务码
     */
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
                        }).collect(Collectors.toList())).flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .filter(loanCodeDO -> loanCodeDO.getAmount() != 0)
                .collect(Collectors.toList());

        // 扩展字段赋值
        LoanCodeExtraInfoBO loanCodeExtraInfoBO = LoanCodeExtraInfoBO.builder()
                .preCutDayOverdueStage(preLoan.getCutOverDueStage().name())
                .build();
        loanCodes.forEach(loanCodeDO -> loanCodeDO.setExtraInfo(JSONObject.toJSONString(loanCodeExtraInfoBO)));

        return loanCodes;
    }

    /**
     * 合并结果到Context
     */
    private void mergeCutDayResultToContext(LogIncomeContext context, List<LoanCodeDO> loanCodes,
                                            LoanLogDO loanLogDO, List<TermLogDO> termLogDOs) {
        // 合并账务码
        if (CollectionUtils.isNotEmpty(loanCodes)) {
            if (CollectionUtils.isEmpty(context.getLoanCodeDOS())) {
                context.setLoanCodeDOS(Lists.newArrayList());
            }
            context.getLoanCodeDOS().addAll(loanCodes);
        }

        // 合并借据变更记录
        if (loanLogDO != null) {
            if (CollectionUtils.isEmpty(context.getLoanLogDOs())) {
                context.setLoanLogDOs(Lists.newArrayList());
            }
            context.getLoanLogDOs().add(loanLogDO);
        }

        // 合并分期变更记录
        if (CollectionUtils.isNotEmpty(termLogDOs)) {
            if (CollectionUtils.isEmpty(context.getTermLogDOs())) {
                context.setTermLogDOs(Lists.newArrayList());
            }
            context.getTermLogDOs().addAll(termLogDOs);
        }
    }
}
