package cn.caijiajia.loancore.component.processor.logincome.forward;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 逾期结转出账处理器
 * 根据termLog的逾期天数判断是否需要出账
 *
 * @author wangzhicheng
 **/
@Slf4j
@Component
public class LogShiftOutAccountProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;

    private static final LoanEventEnum OUT_ACCOUNT = LoanEventEnum.OUT_ACCOUNT;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 获取termLog的逾期天数，判断是否需要出账
        List<TermLogDTO> termLogList = context.getTermLog();
        if (CollectionUtils.isEmpty(termLogList)) {
            log.info("termLog为空，无需出账");
            return ExecuteStatus.CONTINUE;
        }

        LocalDate bizDate = context.getBusinessDate();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        LoanDO loanDO = context.getPreLoanDO();
        LoanLogDTO loanLogDTO = context.getLoanLog();

        Map<Integer, TermDO> termDOMap = ClsCollectionUtil.toMap(preTermDOList, TermDO::getTermNo);
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);

        // 筛选需要出账的分期：根据termLog判断逾期天数>0 且 当前分期未出账
        List<TermDO> needOutAccountTermList = termLogList.stream()
                .filter(termLog -> {
                    TermDO termDO = termDOMap.get(termLog.getTermNo());
                    if (termDO == null || termDO.getTermStatus().isEnd()) {
                        return false;
                    }
                    // 判断逾期天数是否大于0
                    int overdueDays = termLog.getOverdueDays() == null ? 0 : termLog.getOverdueDays();
                    // 判断是否未出账
                    boolean isNotOutAccount = Indicator.Y != termDO.getOutAccount();
                    return overdueDays > 0 && isNotOutAccount;
                })
                .map(termLog -> termDOMap.get(termLog.getTermNo()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(needOutAccountTermList)) {
            log.info("无需出账的分期");
            return ExecuteStatus.CONTINUE;
        }

        log.info("检测到需要出账的分期数：{}", needOutAccountTermList.size());

        // 执行出账逻辑（参考executeOutAccountWithoutGuarantee）
        String bizSerial = SimpleUUIDUtils.generator();

        // 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = convertTermBOS(needOutAccountTermList, termExtDOMap);
        LoanBO loanBO = LoanQueryMapper.INSTANCE.convertLoan(loanDO);

        // 复制上期数据
        List<TermBO> postTermBoList = LoanQueryMapper.INSTANCE.copyTermBoList(preTermBoList);
        postTermBoList.forEach(termBO -> {
            termBO.setOutAccount(Indicator.Y);
            termBO.setAcctingInterest(0);
            termBO.setOutAccountAt(bizDate);
        });

        // 构建账务变更明细
        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(loanBO, loanBO, preTermBoList, postTermBoList);
        LoanCodeInputBO loanCodeInputBO = buildLoanCodeInputBO(context, bizSerial, loanChangeBO, DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()));

        // 生成账务码
        List<LoanCodeDO> loanCodeDOS = new LoanCodeGenerateService().loanCode(loanCodeInputBO);

        // 记录变更前快照
        List<TermDO> preTermDos = LoanQueryMapper.INSTANCE.snapshotTermDOList(needOutAccountTermList);
        List<TermExtDO> preTermExtDOS = LoanQueryMapper.INSTANCE.snapshotTermExtDOList(
                needOutAccountTermList.stream()
                        .map(term -> termExtDOMap.get(term.getTermId()))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())
        );

        // 更新借据和分期数据
        buildLoanWithCode(loanDO, needOutAccountTermList, termExtDOMap, loanCodeDOS, context);

        // 更新出账时间
        needOutAccountTermList.forEach(termDO -> termDO.setOutAccountAt(bizDate));

        // 生成借据日志记录
        LedgerSeqDO ledgerSeq = context.getPreLedgerSeqDO();
        LedgerManager.plusEventId(ledgerSeq);

        final LoanLogDO loanLog = ledgerManager.generateLoanLogWithSpecFiled(
                bizSerial,
                OUT_ACCOUNT,
                loanDO,
                loanDO,
                ledgerSeq,
                null,
                ClsCollectionUtil.extractDistinctToList(loanCodeDOS, LoanCodeDO::getTermNo),DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()));

        // 创建分期日志记录
        Map<String, TermDO> preTermDOMap = ClsCollectionUtil.toMap(preTermDos, TermDO::getTermId);
        Map<String, TermExtDO> preTermExtDOMap = ClsCollectionUtil.toMap(preTermExtDOS, TermExtDO::getTermId);

        // 提取受账务码影响的期数，只生成受影响分期termLog
        List<Integer> affectedTermNos = ClsCollectionUtil.extractDistinctToList(loanCodeDOS, LoanCodeDO::getTermNo);
        List<TermLogDO> termLogs = needOutAccountTermList.stream()
                .filter(term -> affectedTermNos.contains(term.getTermNo()))
                .map(term -> ledgerManager.generateTermLog(
                        loanLog,
                        preTermDOMap.get(term.getTermId()),
                        term,
                        null,
                        preTermExtDOMap.get(term.getTermId()),
                        termExtDOMap.get(term.getTermId()),
                        DateUtil.toLocalDateTime(loanLogDTO.getTransDate())
                )).collect(Collectors.toList());

        // 创建分期扩展日志记录
        List<TermExtLogDO> termExtLogs = termLogs.stream()
                .filter(Objects::nonNull)
                .map(termLog -> ledgerManager.generateTermExtLog(
                        preTermExtDOMap.get(termLog.getTermId()),
                        termExtDOMap.get(termLog.getTermId()),
                        termLog
                )).collect(Collectors.toList());

        // 将出账结果放入context
        mergeCutDayResultToContext(context, loanCodeDOS, loanLog, termLogs, termExtLogs);

        log.info("出账处理完成，出账分期数：{}", needOutAccountTermList.size());
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 转换TermDO为TermBO
     */
    private List<TermBO> convertTermBOS(List<TermDO> preTermDOList, Map<String, TermExtDO> preTermExtDOMap) {
        return preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, preTermExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());
    }

    /**
     * 构建账务码输入参数
     */
    private LoanCodeInputBO buildLoanCodeInputBO(LogIncomeContext context, String bizSerial,
                                                 LoanChangeBO loanChangeBO, LocalDateTime transTime) {
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setBizSerial(bizSerial);
        accountingCodeInput.setUid(context.getPreLoanDO().getUid());
        accountingCodeInput.setTransDate(transTime == null ? LocalDateTime.now() : transTime);
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventEnum(OUT_ACCOUNT);
        accountingCodeInput.setLoanEventMappingConfig(context.getLoanEventMappingConfigMap().get(OUT_ACCOUNT));
        accountingCodeInput.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        accountingCodeInput.setLoanChangeBO(loanChangeBO);
        return accountingCodeInput;
    }

    /**
     * 更新借据和分期数据
     */
    private void buildLoanWithCode(LoanDO loanDO, List<TermDO> outAccountTermList,
                                   Map<String, TermExtDO> termExtDOMap, List<LoanCodeDO> loanCodeDOS,
                                   LogIncomeContext context) {
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(loanDO);
        loanWithAccountingCode.setClsTermList(outAccountTermList);
        loanWithAccountingCode.setClsTermExtMap(termExtDOMap);
        loanWithAccountingCode.setLoanCodeDOS(loanCodeDOS);
        loanWithAccountingCode.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        loanCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);
    }

    /**
     * 合并结果到Context
     */
    private void mergeCutDayResultToContext(LogIncomeContext context, List<LoanCodeDO> loanCodes,
                                            LoanLogDO loanLogDO, List<TermLogDO> termLogDOs,
                                            List<TermExtLogDO> termExtLogDOs) {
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

        // 合并分期扩展表
        if (CollectionUtils.isNotEmpty(termExtLogDOs)) {
            if (CollectionUtils.isEmpty(context.getTermExtLogDOList())) {
                context.setTermExtLogDOList(Lists.newArrayList());
            }
            context.getTermExtLogDOList().addAll(termExtLogDOs);
        }
    }
}
