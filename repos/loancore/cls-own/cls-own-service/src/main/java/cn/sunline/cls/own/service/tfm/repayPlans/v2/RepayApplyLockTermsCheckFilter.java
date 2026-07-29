package cn.sunline.cls.own.service.tfm.repayPlans.v2;

import cn.sunline.cls.base.facility.bo.RepayIncomeCheckConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.context.RepayInfo;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款锁分期数据校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/7
 */
public class RepayApplyLockTermsCheckFilter extends AbstractProcessFilter<ClsRepayContext<RepayApplyReq, RepayApplyResp>> {

    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LogMonitorUtils logMonitorUtils;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayApplyReq, RepayApplyResp> context) {
        RepayApplyReq req = context.getReqInfo();
        List<RepayInfo> repayInfos = context.getRepayInfos();
        List<ClsStmt> repayStmts = context.getRepayStmts();

        try {
            // 跨账期还款校验
            if (CollectionUtils.isNotEmpty(repayStmts)) {
                checkBillJumpRepay(repayStmts, req);
            }
            // 跨分期还款校验
            List<RepayClsLoanInfo> repayClsLoanInfos = repayInfos.stream().map(RepayInfo::getRepayClsLoanInfos).flatMap(Collection::parallelStream)
                    .filter(c -> !checkMerge(c)).collect(Collectors.toList());
            List<ClsLoan> clsLoanList = repayClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).collect(Collectors.toList());
            List<ClsTerm> clsTermList = repayClsLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsTerms).flatMap(Collection::stream).collect(Collectors.toList());
            List<String> lockBillNos = clsLoanList.stream().map(ClsLoan::getBillNo).collect(Collectors.toList());
            List<ClsTerm> allUnSettleTerms = loanInquirer.findTermByBillNoAndStatus(lockBillNos, Lists.newArrayList(TermStatus.O, TermStatus.U, TermStatus.X));
            Map<String, List<ClsTerm>> lockTermMap = clsTermList.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));

            Map<String, List<ClsTerm>> unlockTermMap = allUnSettleTerms.stream()
                    .collect(Collectors.groupingBy(ClsTerm::getBillNo));

            for (Map.Entry<String, List<ClsTerm>> entry : unlockTermMap.entrySet()) {
                String billNo = entry.getKey();
                List<Integer> unlockTerms = entry.getValue().stream().map(ClsTerm::getTermNo).collect(Collectors.toList());
                List<Integer> lockTerms = lockTermMap.get(billNo).stream().map(ClsTerm::getTermNo).collect(Collectors.toList());
                List<Integer> difference = new ArrayList<>(unlockTerms);
                difference.removeAll(lockTerms);
                if (CollectionUtils.isEmpty(difference)) {
                    continue;
                }
                Integer minUnDiffLockTerm = difference.stream().min(Comparator.comparing(x->x)).orElse(null);
                boolean match = lockTerms.stream().anyMatch(termNo -> minUnDiffLockTerm != null && termNo >= minUnDiffLockTerm);
                if (match) {
                    String msg = String.format("流水号:%s,跳期还款", req.getOrigExtBizOrderId());
                    logMonitorUtils.logMonitor(LogMonitorKey.REPAY_ORDER_ERROR, msg);
                    throw new ProcessException(LogMonitorKey.REPAY_ORDER_ERROR.getKey(), LogMonitorKey.REPAY_ORDER_ERROR.getDesc());
                }
            }

        } catch (ProcessException e) {
            log.warn("RepayApplyLockTermsCheckFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            context.getRespInfo().setOrigExtBizOrderId(req.getOrigExtBizOrderId());
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 跳期还款兼容资方
     * 1. 中原消金且逾期90天以上
     *
     * @param clsLoanInfo
     * @return
     */
    private boolean checkMerge(RepayClsLoanInfo clsLoanInfo) {
        RepayIncomeCheckConfig incomeCheckConfig = loanCoreAppConfig.getIncomeCheckConfig();
        Map<String, Integer> repayCheckMergeMap = incomeCheckConfig.getSkipCheckRepayOrder();
        ClsLoan clsLoan = clsLoanInfo.getRepayClsLoan();
        return repayCheckMergeMap.containsKey(clsLoan.getBank())
                && ObjectUtils.defaultIfNull(clsLoan.getOverdueDays(), 0) >= ObjectUtils.defaultIfNull(repayCheckMergeMap.get(clsLoan.getBank()), 0);
    }

    /**
     * 账单制跳期校验
     * @param repayStmts
     * @param req
     */
    private void checkBillJumpRepay(List<ClsStmt> repayStmts, RepayApplyReq req){

        List<String> loanAcctNos = repayStmts.stream().map(ClsStmt::getLoanAcctNo).collect(Collectors.toList());
        List<ClsStmt> stmtByContrNo = loanInquirer.findStmtByContrNos(loanAcctNos);
        if (CollectionUtils.isNotEmpty(stmtByContrNo)) {
            // 过滤用户所有已出账单,未结清的账单
            List<ClsStmt> allUnSettleStmts = stmtByContrNo.stream()
                    .filter(clsStmt -> StmtStatus.N.equals(clsStmt.getStmtStatus()) || StmtStatus.D.equals(clsStmt.getStmtStatus()))
                    .filter(clsStmt -> RepayStatus.U.name().equals(clsStmt.getRepayStatus()))
                    .filter(this::checkBillUnSettle)
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(allUnSettleStmts)) {
                ClsStmt lockStmt = repayStmts.stream().max(Comparator.comparing(ClsStmt::getPmtDueDate)).orElse(null);

                List<Date> lockPmtDueDates = repayStmts.stream().map(ClsStmt::getPmtDueDate).collect(Collectors.toList());
                List<Date> allUnSettlePmtDueDates = allUnSettleStmts.stream().map(ClsStmt::getPmtDueDate).collect(Collectors.toList());
                List<Date> difference = new ArrayList<>(allUnSettlePmtDueDates);
                difference.removeAll(lockPmtDueDates);
                if (CollectionUtils.isEmpty(difference)) {
                    return;
                }
                Date maxLockPmtDueDate = lockStmt.getPmtDueDate();
                boolean anyMatch = difference.stream().anyMatch(date -> maxLockPmtDueDate != null && date.before(maxLockPmtDueDate));
                if (anyMatch) {
                    String msg = String.format("流水号:%s,跳账期还款", req.getOrigExtBizOrderId());
                    logMonitorUtils.logMonitor(LogMonitorKey.REPAY_ORDER_ERROR, msg);
                    throw new ProcessException(LogMonitorKey.REPAY_ORDER_ERROR.getKey(), LogMonitorKey.REPAY_ORDER_ERROR.getDesc());
                }
            }
        }

    }

    /**
     * 检查账单非结清: 查询账单下存在待还分期(排除已结清和出让分期)
     *
     * @param stmt 账单
     * @return 账单是否结清: true:非结清, false:结清
     */
    private boolean checkBillUnSettle(ClsStmt stmt) {
        final List<ClsTerm> unSettleTermByUidAndStmtNo = loanInquirer.findUnSettleTermByUidAndStmtNo(stmt.getUid(), Lists.newArrayList(stmt.getStmtNo()));
        return CollectionUtils.isNotEmpty(unSettleTermByUidAndStmtNo);
    }

}
