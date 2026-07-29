package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 期供管理员
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/27
 */
@Component
public class TermManager {

    /**
     * 初始化分期计划
     *
     * @param lendConfig 借款配置
     * @param loan       借据
     * @param term       试算分期计划
     * @return 分期计划
     */
    public TermDO newTerm(LendConfig lendConfig, LoanDO loan, TermWihBigDecimalBO term) {
        return new TermDO()
                .setTermId(term.getTermId())
                .setOrg(loan.getOrg())
                .setLoanRegId(loan.getLoanRegId())
                .setCustId(loan.getCustId())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setUid(loan.getUid())
                .setBillNo(loan.getBillNo())
                .setProductCd(loan.getProductCd())
                .setProductSubCd(loan.getProductSubCd())
                .setTermNo(term.getTermNo())
                .setPmtDueDate(term.getPmtDueDate())
                .setGraceDate(term.getPmtDueDate().plusDays(lendConfig.getPenGraceDays()))
                .setTermStatus(TermStatus.U)
                .setAgeCd(Constants.AGE_CD_0)
                .setDueBal(IntegerUtil.ZERO)
                .setSetupDate(loan.getSetupDate())
                .setPenRate(loan.getPenRate())
                .setCompRate(loan.getCompRate())
                .setOverdueStage(OverDueStage.M0)
                .setHstMaxOverdueStage(OverDueStage.M0)
                .setOverdueDays(IntegerUtil.ZERO)
                .setHstMaxOverdueDays(IntegerUtil.ZERO)
                .setFund(loan.getBank())
                .setAssetId(loan.getAssetId())
                .setCompensated(CompensateStatus.N)
                .setBuyback(BuybackStatus.N)
                .setOutAccount(Indicator.N)
                .setIntRate(loan.getIntRate())
                .setPayFlag(Indicator.N)
                .setOwnedOrg(loan.getBank())
                ;
    }

    /**
     * 初始化分期计划
     *
     * @param loan       借据
     * @return 分期计划
     */
    public TermDO newTerm(LoanDO loan) {
        return new TermDO()
                .setOrg(loan.getOrg())
                .setLoanRegId(loan.getLoanRegId())
                .setCustId(loan.getCustId())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setUid(loan.getUid())
                .setBillNo(loan.getBillNo())
                .setProductCd(loan.getProductCd())
                .setProductSubCd(loan.getProductSubCd())
                .setTermStatus(TermStatus.U)
                .setAgeCd(Constants.AGE_CD_0)
                .setSetupDate(loan.getSetupDate())
                .setPenRate(loan.getPenRate())
                .setCompRate(loan.getCompRate())
                .setOverdueStage(OverDueStage.M0)
                .setHstMaxOverdueStage(OverDueStage.M0)
                .setOverdueDays(IntegerUtil.ZERO)
                .setHstMaxOverdueDays(IntegerUtil.ZERO)
                .setFund(loan.getBank())
                .setAssetId(loan.getAssetId())
                .setCompensated(CompensateStatus.N)
                .setBuyback(BuybackStatus.N)
                .setOutAccount(Indicator.N)
                .setIntRate(loan.getIntRate())
                ;
    }

    /**
     * 新增分期扩展信息
     *
     * @param term 分期
     * @return 分期扩展信息
     */
    public TermExtDO newTermExt(TermDO term) {
        return new TermExtDO()
                .setTermId(term.getTermId())
                .setUid(term.getUid())
                .setBillNo(term.getBillNo())
                .setTermId(term.getTermId())
                .setOriAcctingInt(0)
                .setAdjAcctingInt(0)
                .setAdjUnAcctingInt(0)
                .setUnAcctingInt(0)
                ;
    }

    /**
     * 分期统计
     *
     * @param term         分期
     * @param businessDate 业务时间
     * @param rechargeRepayTime 回灌还款时间
     */
    public void statTerm(TermDO term, LocalDate businessDate, Date rechargeRepayTime) {
        statTerm(term, null, businessDate, rechargeRepayTime, null);
    }

    /**
     * 分期统计
     *
     * @param term         分期
     * @param termExtDO    分期扩展信息
     * @param businessDate 业务时间
     * @param rechargeRepayTime 回灌还款时间
     */
    public void statTerm(TermDO term, TermExtDO termExtDO, LocalDate businessDate, Date rechargeRepayTime) {
        statTerm(term, termExtDO, businessDate, rechargeRepayTime, null);
    }

    /**
     * 分期统计
     *
     * @param term         分期
     * @param termExtDO    分期扩展信息
     * @param businessDate 业务时间
     * @param rechargeRepayTime 回灌还款时间
     * @param loanEventEnum 账务事件
     */
    public void statTerm(TermDO term, TermExtDO termExtDO, LocalDate businessDate, Date rechargeRepayTime, LoanEventEnum loanEventEnum) {
        // 原始应还累加
        term.setOrigSchdAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.ORIG));
        // 应还累加
        term.setSchdTotalAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.SCHD));
        // 实际应还累加
        if (term.getSchdPrin() == null) {
            term.setSchdPrin(term.getSchdTotalPrin());
        }
        if (term.getSchdInt() == null) {
            term.setSchdInt(term.getSchdTotalInt());
        }
        if (term.getSchdGuaranteeFee() == null) {
            term.setSchdGuaranteeFee(term.getSchdTotalGuarFee());
        }
        if (Indicator.isTrue(term.getOutAccount()) && term.getOutAccountAt() == null) {
            if(rechargeRepayTime != null){
                term.setOutAccountAt(DateUtil.toLocalDate(rechargeRepayTime));
            }else {
                term.setOutAccountAt(businessDate);
            }
        }
        // 出账冲销
        if (Indicator.isFalse(term.getOutAccount()) && term.getOutAccountAt() != null) {
            term.setOutAccountAt(null);
        }

        //调整累加
        term.setAdjAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.ADJUST));
        //优惠累加
        term.setCoupAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.COUPON));

        term.setSchdAmt(IntegerUtil.sum(term.getSchdPrin(), term.getSchdInt(), term.getSchdGuaranteeFee()));
        // 未还累加
        term.setUnpaidAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.UNPAID));
        // 已还累加
        term.setPaidAmt(LoanAmtReflectionUtil.totalAmtByType(term, ComponentAmountType.PAID));

        // 分期扩展信息Amt累加
        if (termExtDO != null) {
            termExtDO.setOriginRebateAmt(LoanAmtReflectionUtil.totalAmtByType(termExtDO, ComponentAmountType.ORIG_REBATE));
            termExtDO.setSchdTotalRebateAmt(LoanAmtReflectionUtil.totalAmtByType(termExtDO, ComponentAmountType.SCHD_REBATE));
            termExtDO.setRebatedAmt(LoanAmtReflectionUtil.totalAmtByType(termExtDO, ComponentAmountType.REBATED));
        }

        if (term.getUnpaidAmt() > 0 && term.getPaidAmt() > 0 && OverDueStage.M0 == term.getOverdueStage()) {
            term.setTermStatus(TermStatus.X);
        }
        // 结清
        if (term.getUnpaidAmt().compareTo(IntegerUtil.ZERO) == 0) {
            term.setTermStatus(TermStatus.S)
                    .setOverdueDays(IntegerUtil.ZERO)
                    .setOverdueStage(OverDueStage.M0);
            if (term.getPaidOutTime() == null) {
                if(rechargeRepayTime != null){
                    term.setPaidOutDate(DateUtil.toLocalDate(rechargeRepayTime));
                    term.setPaidOutTime(DateUtil.toLocalDateTime(rechargeRepayTime));
                }else {
                    term.setPaidOutDate(businessDate);
                    term.setPaidOutTime(LocalDateUtil.nowWithTargetDate(businessDate));
                }

            }
            if(term.getPaidOutTime() != null) {
                term.setPaidOutType(PaidOutType.computePaidOutType(term.getPaidOutTime().toLocalDate(), term.getPmtDueDate()));
            }
            // 冲销场景
            if (Objects.nonNull(loanEventEnum) && LoanEventEnum.ORDER_LEND_REVERSE.equals(loanEventEnum)) {
                term.setTermStatus(TermStatus.R);
            }
            return;
        }
        if(term.getPaidOutTime() != null && term.getUnpaidAmt().compareTo(IntegerUtil.ZERO) >0){
            term.setTermStatus(TermStatus.U);
            term.setPaidOutTime( null);
            term.setPaidOutDate( null);
        }
        // 逾期
        if (businessDate.isAfter(term.getPmtDueDate())) {
            term.setTermStatus(TermStatus.O);
            int overdueDays = IntegerUtil.null2Zero(term.getOverdueDays());
            // 最大逾期天数
            final int hstMaxOverdueDays = IntegerUtil.null2Zero(term.getHstMaxOverdueDays());
            if (overdueDays > hstMaxOverdueDays) {
                term.setHstMaxOverdueDays(overdueDays);
            }
            // 最大逾期阶段
            final OverDueStage hstMaxOverdueStage = ObjectUtils.defaultIfNull(term.getHstMaxOverdueStage(), OverDueStage.M0);
            final OverDueStage overDueStage = ObjectUtils.defaultIfNull(term.getOverdueStage(), OverDueStage.M0);
            if (overDueStage.getMin() > hstMaxOverdueStage.getMin()) {
                term.setHstMaxOverdueStage(overDueStage);
            }
        }
    }


    /**
     * @return 分期订单号 + 2位分期总期数 + 2位期数
     */
    public String generateTermId(String orderNo, int loanTerm, int termNo) {
        return orderNo + leftPadWithZero(loanTerm) + leftPadWithZero(termNo-1);
    }


    /**
     * 新增分期标签
     * @param billNo 账单号
     * @param uid 用户id
     * @param termId 分期id
     * @return  TermTagBo
     */
    public TermTagBo newTermTagBo(String billNo, String uid,String termId){
         return TermTagBo.builder()
                .uid(uid)
                .billNo(billNo)
                .termId(termId).build();
    }

    /**
     * 新增分期标签
     * @param billNo 账单号
     * @param uid 用户id
     * @param termId 分期id
     * @return termTagBo
     * @return TermTagDO
     */
    public TermTagDO newTermTagDo(TermTagBo termTagBo){
        TermTagDO termTagDO = new TermTagDO();
        termTagDO.setUid(termTagBo.getUid());
        termTagDO.setTermId(termTagBo.getTermId());
        termTagDO.setBillNo(termTagBo.getBillNo());
        return termTagDO;
    }

    private String leftPadWithZero(Integer value) {
        return StringUtils.leftPad(String.valueOf(value), 2, '0');
    }


    /**
     * 根据子分期计划更新主分期计划
     * @param termDO 分期对象
     * @param subTermDos 子分期对象
     * @param businessDate 业务日期
     */
    public void updateTermDoBySubTermDos(TermDO termDO, List<TermDO> subTermDos,LocalDate businessDate){
        ExceptionUtils.checkArgument(subTermDos.size() > 1 && subTermDos.stream().map(TermDO::getTermNo).distinct().count() == 1,  "subTermDos size error");
        ExceptionUtils.checkArgument(subTermDos.stream().map(TermDO::getTermNo).distinct().count() == 1,  "该方法入参只能为同一期");
        TermDO subTermDO = subTermDos.get(0);

        termDO.setTermStatus(subTermDO.getTermStatus());
        LocalDateTime paidOutTime = subTermDos.get(0).getPaidOutTime();
        termDO.setPaidOutDate(paidOutTime != null ? paidOutTime.toLocalDate() : null);
        termDO.setPaidOutTime(paidOutTime);
        termDO.setAgeCd(subTermDO.getAgeCd());
        // ~ 放款已单独实现，非放款场景原始成分只有罚息变
        termDO.setOrigSchdPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getOrigSchdPen())).sum());
        termDO.setOrigSchdAmt(subTermDos.stream().mapToInt(subTerm -> IntegerUtil.null2Zero(subTerm.getOrigSchdAmt())).sum());
        // ~ 添加累计罚息，宽限期以内出
        termDO.setAcruPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAcruPen())).sum());
        // ~ 添加计提金额
        termDO.setAcctingInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAcctingInt())).sum());
        termDO.setAcctingPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAcctingPen())).sum());
        // ~ 添加优惠成分
        termDO.setCoupPrin(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getCoupPrin())).sum());
        termDO.setCoupInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getCoupInt())).sum());
        termDO.setCoupGuarFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getCoupGuarFee())).sum());
        termDO.setCoupAmt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getCoupAmt())).sum());

        termDO.setAdjPrin((subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjPrin())).sum()));
        termDO.setAdjInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjInt())).sum());
        termDO.setAdjGuarFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjGuarFee())).sum());
        termDO.setAdjPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjPen())).sum());
        termDO.setAdjPreFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjPreFee())).sum());
        termDO.setAdjAmt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getAdjAmt())).sum());
        // ~ 应值
        termDO.setSchdTotalPrin(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalPrin())).sum());
        termDO.setSchdTotalInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalInt())).sum());
        termDO.setSchdTotalGuarFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalGuarFee())).sum());
        termDO.setSchdTotalPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalPen())).sum());
        termDO.setSchdTotalPreFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalPreFee())).sum());
        termDO.setSchdTotalAmt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getSchdTotalAmt())).sum());

        // ~ 已还
        termDO.setPaidPrin(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidPrin())).sum());
        termDO.setPaidInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidInt())).sum());
        termDO.setPaidPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidPen())).sum());
        termDO.setPaidGuaranteeFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidGuaranteeFee())).sum());
        termDO.setPaidPreFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidPreFee())).sum());
        termDO.setPaidAmt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getPaidAmt())).sum());

        // ~ 未还
        termDO.setUnpaidPrin(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidPrin())).sum());
        termDO.setUnpaidInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidInt())).sum());
        termDO.setUnpaidGuarFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidGuarFee())).sum());
        termDO.setUnpaidPen(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidPen())).sum());
        termDO.setUnpaidPreFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidPreFee())).sum());
        termDO.setUnpaidAmt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getUnpaidAmt())).sum());

        termDO.setRefundInt(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getRefundInt())).sum());
        termDO.setRefundPrin(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getRefundPrin())).sum());
        termDO.setRefundGuarFee(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getRefundGuarFee())).sum());
        termDO.setReturnDepositBal(subTermDos.stream().mapToInt(subTerm->IntegerUtil.null2Zero(subTerm.getReturnDepositBal())).sum());

        termDO.setDeductType(subTermDO.getDeductType());
        termDO.setOverdueStage(subTermDO.getOverdueStage());
        termDO.setHstMaxOverdueStage(subTermDO.getHstMaxOverdueStage());
        termDO.setOverdueDays(subTermDO.getOverdueDays());
        termDO.setHstMaxOverdueDays(subTermDO.getHstMaxOverdueDays());
        termDO.setTermDealType(subTermDO.getTermDealType());
        termDO.setPayFlag(subTermDO.getPayFlag());

        termDO.setLastPenAt(subTermDO.getLastPenAt());
        termDO.setLastAcctingAt(subTermDO.getLastAcctingAt());
//        termDO.setCompensated(subTermDO.getCompensated());
        termDO.setBuyback(subTermDO.getBuyback());
        termDO.setOutAccount(subTermDO.getOutAccount());
        termDO.setOutAccountAt(subTermDO.getOutAccountAt());

        // ~ 分期统计
//        this.statTerm( termDO, businessDate);
    }
}
