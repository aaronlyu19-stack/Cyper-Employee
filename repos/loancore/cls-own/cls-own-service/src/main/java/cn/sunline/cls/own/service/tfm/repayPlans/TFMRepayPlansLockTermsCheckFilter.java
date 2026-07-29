package cn.sunline.cls.own.service.tfm.repayPlans;

import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansResp;
import cn.sunline.cls.param.enums.*;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款锁分期数据校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/7
 */
public class TFMRepayPlansLockTermsCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMRepayPlansReq, TFMRepayPlansResp>> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LogMonitorUtils logMonitorUtils;

    @Override
    public ExecuteStatus process(ClsTxnContext<TFMRepayPlansReq, TFMRepayPlansResp> context) {
        TFMRepayPlansReq req = context.getReqInfo();

        if (ProductGroupType.Z.equals(req.getProductGroupType())) {
            // 跨账期还款校验
            String stmtNo = req.getStmtNo();
            String contrNo = req.getContrNo();
            if (StringUtils.isNotEmpty(contrNo)) {
                List<ClsStmt> stmtByContrNo = loanInquirer.findStmtByContrNo(contrNo);
                if (CollectionUtils.isNotEmpty(stmtByContrNo)) {
                    // 过滤用户所有已出账单,未结清的账单
                    List<ClsStmt> allUnSettleStmts = stmtByContrNo.stream()
                            .filter(clsStmt -> StmtStatus.N.equals(clsStmt.getStmtStatus()) || StmtStatus.D.equals(clsStmt.getStmtStatus()))
                            .filter(clsStmt -> RepayStatus.U.name().equals(clsStmt.getRepayStatus()))
                            .collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(allUnSettleStmts)) {
                        ClsStmt lockStmt = allUnSettleStmts.stream().filter(clsStmt -> clsStmt.getStmtNo().equals(stmtNo)).findFirst().orElse(null);
                        boolean anyMatch = allUnSettleStmts.stream()
                                .filter(clsStmt -> !clsStmt.getStmtNo().equals(stmtNo))
                                .anyMatch(clsStmt -> lockStmt != null && clsStmt.getPmtDueDate().before(lockStmt.getPmtDueDate()));
                        if (anyMatch) {
                            String msg = String.format("流水号:%s,跳账期还款", req.getOrigExtBizOrderId());
                            logMonitorUtils.logMonitor(LogMonitorKey.REPAY_ORDER_ERROR, msg);
                            RespCode.E_999.exception(msg);
                        }
                    }
                }
            }
        } else {
            // 订单跨分期还款校验
            List<String> billNoList = req.getBillNoList();
            String lockTermDetails = req.getLockTermDetails();
            if (StringUtils.isNotBlank(lockTermDetails) && CollectionUtils.isNotEmpty(billNoList)) {
                List<ClsTerm> allUnSettleTerms = loanInquirer.findTermByBillNoAndStatus(billNoList, Lists.newArrayList(TermStatus.O, TermStatus.U, TermStatus.X));
                LockTermDetail lockTermDetail = new Gson().fromJson(lockTermDetails, LockTermDetail.class);
                String loanTermDetails = lockTermDetail.getLoanTermDetails();

                if (CollectionUtils.isNotEmpty(allUnSettleTerms) && StringUtils.isNotEmpty(loanTermDetails)) {
                    List<String> loanTermDetailList = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>() {
                    }.getType());
                    List<ClsTerm> allLockTerms = loanInquirer.findTermByBillNoAndTermId(billNoList, loanTermDetailList);
                    Map<String, List<ClsTerm>> lockTermMap = allLockTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));

                    Map<String, List<ClsTerm>> unlockTermMap = allUnSettleTerms.stream()
                            .collect(Collectors.groupingBy(ClsTerm::getBillNo));

                    for (Map.Entry<String, List<ClsTerm>> entry : unlockTermMap.entrySet()) {
                        String billNo = entry.getKey();
                        List<ClsTerm> unlockTerms = entry.getValue();
                        List<Integer> unlockTermNos = unlockTerms.stream().map(ClsTerm::getTermNo).collect(Collectors.toList());
                        List<Integer> lockTermNos = lockTermMap.get(billNo).stream().map(ClsTerm::getTermNo).collect(Collectors.toList());
                        List<Integer> difference = new ArrayList<>(unlockTermNos);
                        difference.removeAll(lockTermNos);
                        if (CollectionUtils.isEmpty(difference)) {
                            continue;
                        }
                        Integer minUnDiffLockTerm = difference.stream().min(Comparator.comparing(x -> x)).orElse(null);
                        boolean match = lockTermNos.stream().anyMatch(termNo -> minUnDiffLockTerm != null && termNo >= minUnDiffLockTerm);

                        if (match) {
                            String msg = String.format("流水号:%s,跳期还款", req.getOrigExtBizOrderId());
                            logMonitorUtils.logMonitor(LogMonitorKey.REPAY_ORDER_ERROR, msg);
                            RespCode.E_999.exception(msg);
                        }
                    }
                }

            }
        }
        return ExecuteStatus.CONTINUE;
    }

    public static class LockTermDetail {

        private String loanTermDetails;

        public String getLoanTermDetails() {
            return loanTermDetails;
        }

        public void setLoanTermDetails(String loanTermDetails) {
            this.loanTermDetails = loanTermDetails;
        }
    }
}
