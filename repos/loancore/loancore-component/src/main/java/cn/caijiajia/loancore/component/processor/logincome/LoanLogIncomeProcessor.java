package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.bean.LoanLogSpecFiled;
import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *  数禾回灌入账配置处理器
 *
 * @author wangzhicheng
 **/
@Component
public class LoanLogIncomeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    @Setter
    protected ConfigsProxy configs;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanSyncManager loanSyncManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 备份
        LoanDO postLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(context.getPreLoanDO());
        List<TermDO> postTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(context.getPreTermDOList());
        List<TermExtDO> postTermExtDOList = LoanQueryMapper.INSTANCE.snapshotTermExtDOList(context.getPreTermExtDOList());
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(postTermExtDOList, TermExtDO::getTermId);

        // 账务码事件映射配置
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(postLoanDO);
        loanWithAccountingCode.setClsTermList(postTermDOList);
        loanWithAccountingCode.setClsTermExtMap(termExtDOMap);
        loanWithAccountingCode.setLoanCodeDOS(context.getLoanCodeDOS());
        loanWithAccountingCode.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        context.setLoanEventMappingConfigMap(configs.getLoanEventMappingConfigMap());
        loanCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);

        Map<String, TermLogDTO> termLogDTOMap = ClsCollectionUtil.toMap(context.getTermLog(), TermLogDTO::getTermId);
        // 统计分期状态
        for (TermDO termDO : postTermDOList) {
            // 出息出费事件更新逾期天数
            if (LoanEventEnum.INTEREST_AND_LATE_FEE.equals(context.getLoanEventEnum())) {
                TermLogDTO termLogDTO = termLogDTOMap.get(termDO.getTermId());
                if (termLogDTO != null && termLogDTO.getOverdueDays() != null) {
                    termDO.setOverdueDays(termLogDTO.getOverdueDays());
                }
            }
            termManager.statTerm(
                    termDO,
                    termExtDOMap.get(termDO.getTermId()),
                    DateUtil.toLocalDate(context.getLoanLog().getTransDate()),
                    null,
                    context.getLoanEventEnum()
            );
        }

        // 统计订单
        loanManager.statLoan(postLoanDO, postTermDOList);
        // 订单校验
        loanCheckManager.checkLoan(postLoanDO, postTermDOList);
        // todo 计提信息校验

        LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(postLoanDO.getUid(), postLoanDO.getBillNo());
        // 创建借据日志记录
        final LoanLogDO loanLog = ledgerManager.generateLoanLogWithSpecFiled(
                context.getAdjustId() ,
                context.getLoanEventEnum(),
                context.getPreLoanDO(),
                postLoanDO,
                ledgerSeq,
                convertLoanLogSpecFiled(context.getLoanEventEnum(), context.getLoanLog()),
                ClsCollectionUtil.extractDistinctToList(context.getLoanCodeDOS(), LoanCodeDO::getTermNo),
                DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()));
        // 创建分期日志记录
        Map<String, TermDO> preTermDOMap = ClsCollectionUtil.toMap(context.getPreTermDOList(), TermDO::getTermId);
        Map<String, TermExtDO> preTermExtDOMap = ClsCollectionUtil.toMap(context.getPreTermExtDOList(), TermExtDO::getTermId);

        // 提取受账务码影响的期数，只生成受影响分期termLog
        List<Integer> affectedTermNos = ClsCollectionUtil.extractDistinctToList(context.getLoanCodeDOS(), LoanCodeDO::getTermNo);
        List<TermLogDO> termLogs = postTermDOList.stream()
                .filter(term -> affectedTermNos.contains(term.getTermNo()))
                .map(term -> {
                    TermLogSpecFiled filed = buildTermLogSpecFiled(context, term, preTermDOMap.get(term.getTermId()));
                    return ledgerManager.generateTermLog(
                            loanLog,
                            preTermDOMap.get(term.getTermId()),
                            term,
                            filed,
                            preTermExtDOMap.get(term.getTermId()),
                            termExtDOMap.get(term.getTermId()),
                            DateUtil.toLocalDateTime(context.getLoanLog().getTransDate())
                    );
                }).collect(Collectors.toList());
        // 创建分期扩展日志记录
        List<TermExtLogDO> termExtLogs = termLogs.stream()
                .filter(Objects::nonNull)
                .filter(termLog -> termExtDOMap.containsKey(termLog.getTermId()))
                .map(termLog -> ledgerManager.generateTermExtLog(
                        preTermExtDOMap.get(termLog.getTermId()),
                        termExtDOMap.get(termLog.getTermId()),
                        termLog
                )).collect(Collectors.toList());

        // 保存
        LoanSaveDTO loanSaveDTO = new LoanSaveDTO()
                .setExBizOrderId(postLoanDO.getExBizOrderId())
                .setLoan(postLoanDO)
                .setTermList(postTermDOList)
                .setTermExtDOList(postTermExtDOList)
                .setAccountingCodeList(context.getLoanCodeDOS())
                .setLoanLog(Lists.newArrayList(loanLog))
                .setTermLogList(termLogs)
                .setTermExtLogDOList(termExtLogs)
                .setLedgerSeq(ledgerSeq)
                .setLoanExt(context.getLoanExtDO());
        loanRepositoryProxy.saveLoanWithNull(loanSaveDTO);

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 转换借据日志字段
     *
     * @param loanEventEnum 事件枚举
     * @param loanLog 日志
     * @return 日志字段
     */
    /**
     * 构建分期日志特殊字段（还款金额、还款方式、还款渠道）
     *
     * @param context  上下文
     * @param postTerm 后值分期
     * @param preTerm  前值分期
     * @return TermLogSpecFiled，非还款入账事件返回null
     */
    private TermLogSpecFiled buildTermLogSpecFiled(LogIncomeContext context, TermDO postTerm, TermDO preTerm) {
        if (preTerm == null) {
            return null;
        }
        TermLogSpecFiled filed = new TermLogSpecFiled();
        if(LoanEventEnum.REPAY.equals(context.getLoanEventEnum())){
            // 每期还款金额 = 后值已还总额 - 前值已还总额
            filed.setAmount(IntegerUtil.minus(postTerm.getPaidAmt(), preTerm.getPaidAmt()));
            // 还款场景
            Map<String, RepaySceneEnum> repaySceneMap = context.getRepaySceneMap();
            if (MapUtils.isNotEmpty(repaySceneMap)) {
                filed.setRepayScene(repaySceneMap.get(postTerm.getTermId()));
            }
        }
        // 还款渠道
        filed.setPayChannel(context.getLoanLog().getChannel());
        return filed;
    }

    private LoanLogSpecFiled convertLoanLogSpecFiled(LoanEventEnum loanEventEnum, LoanLogDTO loanLog) {
        LoanLogSpecFiled loanLogSpecFiled = new LoanLogSpecFiled();
        loanLogSpecFiled.setTransDate(loanLog.getTransDate());
        loanLogSpecFiled.setRefundType(loanLog.getRefundType());
        loanLogSpecFiled.setRebateDetails(loanLog.getRebateDetails());
        loanLogSpecFiled.setIncomeSerial(loanLog.getInComeserial());
        loanLogSpecFiled.setBatchNo(loanLog.getBatchNo());
        loanLogSpecFiled.setChannel(loanLog.getChannel());
        loanLogSpecFiled.setRepayAmount(loanLog.getRepayAmount());
        // 应退事件
        if (LoanEventEnum.REFUND_AMOUNT.equals(loanEventEnum)) {
            loanLogSpecFiled.setSchRefundAmt(loanLog.getRefundedAmount().intValue());
        }
        // 实退事件
        if (LoanEventEnum.REFUNDED_AMOUNT.equals(loanEventEnum)) {
            loanLogSpecFiled.setRefundAmt(loanLog.getRefundedAmount().intValue());
            loanLogSpecFiled.setRefundChannel(loanLog.getRefundChannel());
        }
        return loanLogSpecFiled;
    }

}
