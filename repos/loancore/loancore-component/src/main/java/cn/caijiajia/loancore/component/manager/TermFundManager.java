package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.PaidOutType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;

/**
 * <pre>
 * 期供管理员
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/27
 */
@Component
public class TermFundManager {

    /**
     * 初始化分期计划
     *
     * @param lendConfig 借款配置
     * @param loanFund   资金借据
     * @param term       试算分期计划
     * @return 分期计划
     */
    public TermFundDO newTermFund(LendConfig lendConfig, LoanFundDO loanFund, TermWihBigDecimalBO term) {
        return new TermFundDO()
                .setTermId(term.getTermId())
                .setOrg(loanFund.getOrg())
                .setUid(loanFund.getUid())
                .setBillNo(loanFund.getBillNo())
                .setTermNo(term.getTermNo())
                .setPmtDueDate(term.getPmtDueDate())
                .setGraceDate(term.getPmtDueDate().plusDays(lendConfig.getPenGraceDays()))
                .setTermStatus(TermStatus.U)
                .setFund(loanFund.getBank())
                .setAssetId(loanFund.getAssetId())
                .setPayFlag(Indicator.N)
                ;
    }

    /**
     * 分期统计
     *
     * @param termFund     资金分期
     * @param businessDate 业务时间
     * @param rechargeRepayTime 充值还款时间
     */
    public void statTermFund(TermFundDO termFund, LocalDate businessDate,
                             Date rechargeRepayTime) {
        // 原始应还累加
        termFund.setOrigSchdAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.ORIG));
        // 应还累加
        termFund.setSchdTotalAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.SCHD));
        //调整累加
        termFund.setAdjAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.ADJUST));
        // 未还累加
        termFund.setUnpaidAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.UNPAID));
        // 应结累加
        termFund.setSchdActualAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.SCHD_ACL));
        // 实结累加
        termFund.setPaidAmt(LoanAmtReflectionUtil.fundTotalAmtByType(termFund, ComponentAmountType.PAID));
        // 未到期还款状态
        if (termFund.getUnpaidAmt() > 0 && termFund.getPaidAmt() > 0 && termFund.getPmtDueDate().compareTo(LocalDate.now()) < 0) {
            termFund.setTermStatus(TermStatus.X);
        }
        // 结清
        if (termFund.getUnpaidAmt().compareTo(IntegerUtil.ZERO) == 0) {
            termFund.setTermStatus(TermStatus.S);
            if (termFund.getPaidOutTime() == null) {
                if (rechargeRepayTime != null){
                    termFund.setPaidOutTime(DateUtil.toLocalDateTime(rechargeRepayTime));
                }else {
                    termFund.setPaidOutTime(LocalDateUtil.nowWithTargetDate(businessDate));
                }
            }
            if(termFund.getPaidOutTime() != null) {
                termFund.setPaidOutType(PaidOutType.computePaidOutType(termFund.getPaidOutTime().toLocalDate(), termFund.getPmtDueDate()));
            }
            return;
        }
        // 逾期
        int overdueDay = Math.max(LocalDateUtil.betweenDay(termFund.getPmtDueDate(), businessDate), 0);
        if (overdueDay > 0) {
            termFund.setTermStatus(TermStatus.O);
        }
    }


    /**
     * 生成期编号
     *
     * @param orderNo  订单编号
     * @param loanTerm 借款总期数
     * @param termNo   期数
     * @return 分期订单号 + 2位分期总期数 + 2位期数
     */
    public String generateTermId(String orderNo, int loanTerm, int termNo) {
        return orderNo + leftPadWithZero(loanTerm) + leftPadWithZero(termNo - 1);
    }

    /**
     * 左填充0
     *
     * @param value 值
     * @return 填充后的值
     */
    private String leftPadWithZero(Integer value) {
        return StringUtils.leftPad(String.valueOf(value), 2, '0');
    }
}
