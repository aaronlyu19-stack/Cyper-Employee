package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TNQBillQueryReq;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan;
import cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan.Term;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：退款订单校验
 *
 * @author 刘豪
 * @date 2024/5/24 15:49
 */
@Service
@Slf4j
public class RefundCheckService extends CheckService {

    public static final String PATH = "/loancore/tnqBill";
    public static final String REFUND_REASON = "存在{}笔未退款完成的订单，订单号: {}";
    public static final String REBATE_REASON = "存在{}笔未返现完成的订单分期，分期号: {}";
    public static final String NO_REBATE_REASON = "无返现订单分期";
    public static final String NO_REFUND_REASON = "无退款订单";
    public static final String T = "T";
    @Resource
    private LoanCoreFeignClient loanCoreFeignClient;

    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.REFUND.getDesc())
                .stepType(CloseCheckTypeEnum.REFUND.name())
                .customerUid(uid)
                .dataSource(PATH)
                .build();

        try {
            //获取订单信息
            TNQBillResp billResp = getBillResp(uid);

            //获取退款订单校验报告
            return generateRefundCheckReport(billResp, auditReport);

        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(e.getMessage());
        }

        return auditReport;
    }

    /**
     * 生成退款检查报告。
     * 此方法会根据提供的账单响应信息和审计报告，筛选出待退款订单和待返现分期，并更新审计报告的状态和原因。
     *
     * @param billResp    账单响应对象，包含订单和分期信息。
     * @param auditReport 审计报告对象，用于记录审计结果。
     * @return 返回更新后的审计报告对象。
     */
    private CustomerCloseAuditReport generateRefundCheckReport(TNQBillResp billResp,
                                                               CustomerCloseAuditReport auditReport) {

        // 获取退款和返现的订单信息
        RefundCheckResult result = getRefundCheckResult(billResp);

        if (CollectionUtils.isNotEmpty(result.refoundList)) {
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(StrUtil.format(REFUND_REASON,
                    // 未来可以提供“剩余总需退款金额”信息；目前不清楚金额单位暂罢
                    result.refoundList.size(),
                    result.refoundList.stream().map(Loan::getBillNo).collect(Collectors.joining(",\n"))
            ));
        } else {
            auditReport.setAuditFlag(true);
            auditReport.setAuditReason(NO_REFUND_REASON);
        }

        if (CollectionUtils.isNotEmpty(result.rebateList)) {
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(false);
            auditReport.setAuditReason(Joiner.on(";").skipNulls().join(
                    auditReport.getAuditReason(),
                    StrUtil.format(REBATE_REASON,
                            result.rebateList.size(),
                            result.rebateList.stream().map(Term::getTermId).collect(Collectors.joining(",\n"))
                    )
            ));
        } else {
            auditReport.setAuditReason(Joiner.on(";").skipNulls().join(auditReport.getAuditReason(), NO_REBATE_REASON));
        }
        return auditReport;
    }

    /**
     * 获取退款检查订单结果。
     *
     * @param billResp 订单信息
     * @return 退款检查过滤。
     */
    private RefundCheckResult getRefundCheckResult(TNQBillResp billResp) {
        List<Loan> loanList = billResp.getLoanList();
        List<Loan> refoundList = Lists.newArrayList(); // 待退款订单
        List<Term> rebateList = Lists.newArrayList(); // 待返现分期

        for (Loan loan : loanList) {
            // 订单应退款金额（schRefundAmt）
            // 订单实际退款金额（totRefundAmt）
            // 累计补偿退款金额（totCompensateRefund）
            if (loan.getSchRefundAmt() != null) {
                if (loan.getTotRefundAmt() != null) { // 订单应退款金额 > 订单实际退款金额
                    if (loan.getSchRefundAmt() > loan.getTotRefundAmt()) {
                        refoundList.add(loan);
                    }
                } else {
                    refoundList.add(loan);
                }
            }

            // 分期应返现总金额（schdTotRebateAmt）
            // 分期剩余返现总金额（leftRebateAmt）
            // 分期应已返现总金额（rebatedAmt）
            List<Term> termList = loan.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                rebateList.addAll(termList.stream()
                        .filter(term -> {
                            if (term.getLeftRebateAmt() != null && term.getLeftRebateAmt() > 0) {
                                return true;
                            }
                            if (term.getSchdTotRebateAmt() == null) {
                                return false;
                            }
                            if (term.getRebatedAmt() != null) {
                                return term.getSchdTotRebateAmt() > term.getRebatedAmt();
                            } else {
                                return true;
                            }
                        })
                        .collect(Collectors.toList()));
            }
        }
        return new RefundCheckResult(refoundList, rebateList);
    }

    /**
     * 退款检查过滤结果
     */
    @AllArgsConstructor
    private static class RefundCheckResult {
        public final List<Loan> refoundList;
        public final List<Term> rebateList;
    }

    /**
     * 获取退款订单情况查询的响应信息
     *
     * @param uid 用户标识，用于查询用户的退款订单情况
     * @return TNQBillResp 对象，包含退款订单的查询结果
     */
    private TNQBillResp getBillResp(String uid) {
        TNQBillResp billResp = null;
        String datasourceName = "退款订单情况查询"; // 数据源名称，用于日志记录和异常信息提示

        try {
            // 构建查询请求对象，设置用户标识和数据维度
            TNQBillQueryReq queryReq = TNQBillQueryReq.builder()
                    .uid(uid)
                    .range(T) // T表示查询订单+分期明细的数据维度
                    .build();
            billResp = loanCoreFeignClient.tnqBill(queryReq);

        } catch (Exception e) {
            // 记录日志，并抛出状态检查异常，提示请求失败
            log.warn("{} - 请求失败 - {}", datasourceName, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", datasourceName);
        }

        // 确保返回的响应对象不为空，防止返回空值给上层逻辑处理
        Preconditions.checkState(billResp != null, "%s - 返回为空(null)", datasourceName);
        return billResp;
    }

}
