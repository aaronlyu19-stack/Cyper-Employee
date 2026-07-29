package cn.sunline.cls.own.service.datarecovery;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.delegator.BankGatewayDelegator;
import cn.sunline.cls.own.service.delegator.FeecalculatorEnhanceDelegator;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.PRODUCT_CD_SPLIT;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2020/8/13.
 */
@Service
public class LoanReIncomeService {
    public Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private FeecalculatorEnhanceDelegator feecalculatorEnhanceDelegator;
    @Autowired
    private RClsTermLog rClsTermLog;
    @Autowired
    private RClsTerm rClsTerm;
    @Autowired
    private RClsLoan rclsLoan;
    @Autowired
    private BankGatewayDelegator bankGatewayDelegator;
    @Autowired
    private UnifiedParameterFacility facility;

    /**
     * 订单制无资方还款计划
     *
     * @param billNo
     * @param isTrial
     */
    public void trialAndIncomeWithOrder(String billNo, boolean isTrial, boolean queryBank) {
        QClsLoan qClsLoan = QClsLoan.clsLoan;
        List<ClsLoan> clsLoans = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                .where(qClsLoan.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isEmpty(clsLoans)) {
            log.info("billNO {} not exist", billNo);
            return;
        }
        for (ClsLoan clsLoan : clsLoans) {
            LoanTrialReq loanTrialReq = buildLoanTrialReq(clsLoan, queryBank);
            if (Objects.isNull(loanTrialReq)) {
                log.info("billNo {} buildLoanTrialReq fail", billNo);
                continue;
            }
            LoanTrialResp loanTrial = feecalculatorEnhanceDelegator.getLoanTrial(loanTrialReq);
            if (loanTrial == null) {
                log.info("billNo {} loanTrial fail", billNo);
                continue;
            }
            log.info("billNo {} origin clsLoan is {}", billNo, JSONObject.toJSONString(clsLoan));
            // 修改loan
            clsLoan.setIntRate(Optional.ofNullable(loanTrial.getActualAnnualFeeRate()).map(feeRate -> feeRate.setScale(8, RoundingMode.HALF_UP)).orElse(null));
            clsLoan.setFundCostIntRate(Optional.ofNullable(loanTrial.getCapitalIRR()).map(feeRate -> feeRate.setScale(8, RoundingMode.HALF_UP)).orElse(null));
            clsLoan.setGuaranteeFee(Optional.ofNullable(loanTrial.getTotalWarrantyFee()).map(BigDecimal::new).orElse(BigDecimal.ZERO));
            clsLoan.setSchdTotalAmt(Optional.ofNullable(loanTrial.getTotalAmount()).map(BigDecimal::new).orElse(BigDecimal.ZERO));
            clsLoan.setUnpaidAmt(Optional.ofNullable(loanTrial.getTotalAmount()).map(BigDecimal::new).orElse(BigDecimal.ZERO));

            // 重建loan
            log.info("billNo {} gene clsLoan is {}", billNo, JSONObject.toJSONString(clsLoan));
            if (!isTrial) {
                rclsLoan.save(clsLoan);
            }

            // 查询term
            QClsTerm qClsTerm = QClsTerm.clsTerm;
            List<ClsTerm> clsTerms = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                    .where(qClsTerm.billNo.eq(billNo)).fetch();
            List<TrialStagePlan> trialStagePlans = loanTrial.getTrialStagePlans();
            if (CollectionUtils.isNotEmpty(clsTerms) && CollectionUtils.isNotEmpty(trialStagePlans)) {
                Map<Integer, List<TrialStagePlan>> trialStagePlanMap = trialStagePlans.stream().collect(Collectors.groupingBy(TrialStagePlan::getStageNo));
                for (ClsTerm clsTerm : clsTerms) {
                    checkClsTerm(clsTerm);
                    List<TrialStagePlan> trialStagePlanList = trialStagePlanMap.get(clsTerm.getTermNo());
                    if (CollectionUtils.isNotEmpty(trialStagePlanList)) {
                        log.info("clsTerm {} origin clsTerm is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsTerm));
                        TrialStagePlan trialStagePlan = trialStagePlanList.get(0);
                        // 应还金额
                        BigDecimal totalAmt = covertBigDecimal(trialStagePlan.getOriginalTotalAmount())
                                .subtract(covertBigDecimal(trialStagePlan.getCouponPrincipal()))
                                .subtract(covertBigDecimal(trialStagePlan.getCouponInterest()))
                                .subtract(covertBigDecimal(trialStagePlan.getCouponWarrantyFee()));
                        BigDecimal principal = covertBigDecimal(trialStagePlan.getOriginalPrincipal())
                                .subtract(covertBigDecimal(trialStagePlan.getCouponPrincipal()));
                        BigDecimal interest = covertBigDecimal(trialStagePlan.getOriginalInterest())
                                .subtract(covertBigDecimal(trialStagePlan.getCouponInterest()));
                        BigDecimal warrantyFee = covertBigDecimal(trialStagePlan.getOriginalWarrantyFee())
                                .subtract(covertBigDecimal(trialStagePlan.getCouponWarrantyFee()));

                        clsTerm.setSchdTotalPrin(principal);
                        clsTerm.setSchdTotalInt(interest);
                        clsTerm.setSchdTotalGuarFee(warrantyFee);
                        clsTerm.setSchdAmt(totalAmt);
                        clsTerm.setSchdPrin(principal);
                        clsTerm.setSchdInt(interest);
                        clsTerm.setSchdGuaranteeFee(warrantyFee);
                        clsTerm.setSchdTotalAmt(totalAmt);
                        // 原始应还金额
                        clsTerm.setOrigSchdPrin(covertBigDecimal(trialStagePlan.getOriginalPrincipal()));
                        clsTerm.setOrigSchdInt(covertBigDecimal(trialStagePlan.getOriginalInterest()));
                        clsTerm.setOrigSchdGuarFee(covertBigDecimal(trialStagePlan.getOriginalWarrantyFee()));
                        clsTerm.setOrigSchdAmt(covertBigDecimal(trialStagePlan.getOriginalTotalAmount()));
                        clsTerm.setOrigLoanAmt(covertBigDecimal(trialStagePlan.getOriginalTotalAmount()));
                        // 未还金额
                        clsTerm.setUnpaidPrin(principal);
                        clsTerm.setUnpaidInt(interest);
                        clsTerm.setUnpaidGuarFee(warrantyFee);
                        clsTerm.setUnpaidAmt(totalAmt);
                        // 设置调整值
                        clsTerm.setAdjPrin(BigDecimal.ZERO);
                        clsTerm.setAdjInt(BigDecimal.ZERO);
                        clsTerm.setAdjGuarFee(BigDecimal.ZERO);
                        // 设置优惠值
                        clsTerm.setCoupPrin(covertBigDecimal(trialStagePlan.getCouponPrincipal()));
                        clsTerm.setCoupInt(covertBigDecimal(trialStagePlan.getCouponInterest()));
                        clsTerm.setCoupGuarFee(covertBigDecimal(trialStagePlan.getCouponWarrantyFee()));
                        clsTerm.setCoupAmt(clsTerm.getCoupPrin().add(clsTerm.getCoupInt()).add(clsTerm.getCoupGuarFee()));
                        // 设置利率
                        clsTerm.setIntRate(Optional.ofNullable(loanTrial.getActualAnnualFeeRate()).map(feeRate -> feeRate.setScale(8, RoundingMode.HALF_UP)).orElse(null));

                        QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
                        // 重建CREATION类型termLog
                        ClsTermLog clsCreationTermLog = new JPAQueryFactory(clsEm).select(qClsTermLog).from(qClsTermLog)
                                .where(qClsTermLog.billNo.eq(clsTerm.getBillNo()).and(qClsTermLog.termId.eq(clsTerm.getTermId()).and(qClsTermLog.adjustType.eq(AdjustType.CREATION)))).fetchFirst();
                        if (clsCreationTermLog != null) {
                            log.info("clsTerm {} origin newCreationTermLog is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsCreationTermLog));
                            ClsTermLog newCreationTermLog = buildTermLog(null, clsTerm, AdjustType.CREATION);
                            BeanUtils.copyProperties(newCreationTermLog, clsCreationTermLog, getNullPropertyNames(newCreationTermLog));
                            log.info("clsTerm {} gene newCreationTermLog is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsCreationTermLog));
                            if (!isTrial) {
                                rClsTermLog.save(clsCreationTermLog);
                            }

                        }

                        // 保存前值
                        ClsTerm preClsTerm = new ClsTerm();
                        BeanUtils.copyProperties(clsTerm, preClsTerm);

                        // 设置调整值
                        clsTerm.setAdjPrin(covertBigDecimal(trialStagePlan.getAdjustPrincipal()));
                        clsTerm.setAdjInt(covertBigDecimal(trialStagePlan.getAdjustInterest()));
                        clsTerm.setAdjGuarFee(covertBigDecimal(trialStagePlan.getAdjustWarrantyFee()));

                        // 应还金额
                        clsTerm.setSchdTotalPrin(covertBigDecimal(trialStagePlan.getPrincipal()));
                        clsTerm.setSchdTotalInt(covertBigDecimal(trialStagePlan.getInterest()));
                        clsTerm.setSchdTotalGuarFee(covertBigDecimal(trialStagePlan.getWarrantyFee()));
                        clsTerm.setSchdAmt(covertBigDecimal(trialStagePlan.getTotalAmount()));
                        clsTerm.setSchdPrin(covertBigDecimal(trialStagePlan.getPrincipal()));
                        clsTerm.setSchdInt(covertBigDecimal(trialStagePlan.getInterest()));
                        clsTerm.setSchdGuaranteeFee(covertBigDecimal(trialStagePlan.getWarrantyFee()));
                        clsTerm.setSchdTotalAmt(covertBigDecimal(trialStagePlan.getTotalAmount()));
                        // 未还金额
                        clsTerm.setUnpaidPrin(covertBigDecimal(trialStagePlan.getPrincipal()));
                        clsTerm.setUnpaidInt(covertBigDecimal(trialStagePlan.getInterest()));
                        clsTerm.setUnpaidGuarFee(covertBigDecimal(trialStagePlan.getWarrantyFee()));
                        clsTerm.setUnpaidAmt(covertBigDecimal(trialStagePlan.getTotalAmount()));

                        // 重建ADJUST类型termLog
                        ClsTermLog clsAdjustTermLog = new JPAQueryFactory(clsEm).select(qClsTermLog).from(qClsTermLog)
                                .where(qClsTermLog.billNo.eq(clsTerm.getBillNo()).and(qClsTermLog.termId.eq(clsTerm.getTermId()).and(qClsTermLog.adjustType.eq(AdjustType.ADJUST)))).fetchFirst();
                        if (clsAdjustTermLog != null) {
                            log.info("clsTerm {} origin clsAdjustTermLog is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsAdjustTermLog));
                            ClsTermLog newAdjustTermLog = buildTermLog(preClsTerm, clsTerm, AdjustType.ADJUST);
                            BeanUtils.copyProperties(newAdjustTermLog, clsAdjustTermLog, getNullPropertyNames(newAdjustTermLog));
                            log.info("clsTerm {} gene clsAdjustTermLog is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsAdjustTermLog));
                            if (!isTrial) {
                                rClsTermLog.save(clsAdjustTermLog);
                            }
                        }

                        // 重建term
                        log.info("clsTerm {} gene clsTerm is {}", clsTerm.getTermId(), JSONObject.toJSONString(clsTerm));
                        if (!isTrial) {
                            rClsTerm.save(clsTerm);
                        }
                    }
                }
            }


        }
    }

    /**
     * 增加分期状态校验
     *
     * @param clsTerm
     */
    private void checkClsTerm(ClsTerm clsTerm) {
        if (!TermStatus.U.equals(clsTerm.getTermStatus()) || Indicator.Y.name().equals(clsTerm.getPayFlag())) {
            RespCode.E_000.exception("数据异常");
        }
    }

    private BigDecimal covertBigDecimal(Integer value) {
        return Optional.ofNullable(value).map(BigDecimal::new).orElse(BigDecimal.ZERO);
    }

    /**
     * 获取null值属性
     *
     * @param source
     * @return
     */
    public String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<String>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }


    /**
     * 构建termLog
     *
     * @param preClsTerm
     * @param postClsTerm
     * @param adjustType
     * @return
     */
    public ClsTermLog buildTermLog(ClsTerm preClsTerm, ClsTerm postClsTerm, AdjustType adjustType) {
        ClsTermLog termLog = new ClsTermLog();
        // 前值赋值
        if (null != preClsTerm) {
            termLog.setPreTermStatus(preClsTerm.getTermStatus());
            termLog.setPreOverdueStatus(preClsTerm.getOverDueStage());
            // 原始应还前值
            termLog.setPreOrigSchdComp(preClsTerm.getOrigSchdComp());
            termLog.setPreOrigSchdGuarFee(preClsTerm.getOrigSchdGuarFee());
            termLog.setPreOrigSchdInt(preClsTerm.getOrigSchdInt());
            termLog.setPreOrigSchdLateFee(preClsTerm.getOrigSchdLateFee());
            termLog.setPreOrigSchdPen(preClsTerm.getOrigSchdPen());
            termLog.setPreOrigSchdPrin(preClsTerm.getOrigSchdPrin());
            termLog.setPreOrigSchdPreFee(preClsTerm.getOrigSchdPreFee());
            // 应还前值
            termLog.setPreSchdTotalPrin(preClsTerm.getSchdTotalPrin());
            termLog.setPreSchdTotalInt(preClsTerm.getSchdTotalInt());
            termLog.setPreSchdTotalGuarFee(preClsTerm.getSchdTotalGuarFee());
            termLog.setPreSchdTotalPen(preClsTerm.getSchdTotalPen());
            termLog.setPreSchdTotalLateFee(preClsTerm.getSchdTotalLateFee());
            termLog.setPreSchdTotalComp(preClsTerm.getSchdTotalComp());
            termLog.setPreSchdTotalPreFee(preClsTerm.getSchdTotalPreFee());
            // 未还前值
            termLog.setPreUnpaidPrin(preClsTerm.getUnpaidPrin());
            termLog.setPreUnpaidInt(preClsTerm.getUnpaidInt());
            termLog.setPreUnpaidGuarFee(preClsTerm.getUnpaidGuarFee());
            termLog.setPreUnpaidPen(preClsTerm.getUnpaidPen());
            termLog.setPreUnpaidComp(preClsTerm.getUnpaidComp());
            termLog.setPreUnpaidLateFee(preClsTerm.getUnpaidLateFee());
            termLog.setPreUnpaidPreFee(preClsTerm.getUnpaidPreFee());

            // 已还前值
            termLog.setPrePaidPrin(preClsTerm.getPaidPrin());
            termLog.setPrePaidInt(preClsTerm.getPaidInt());
            termLog.setPrePaidGuarFee(preClsTerm.getPaidGuaranteeFee());
            termLog.setPrePaidPen(preClsTerm.getPaidPen());
            termLog.setPrePaidComp(preClsTerm.getPaidComp());
            termLog.setPrePaidLateFee(preClsTerm.getPaidLateFee());
            termLog.setPrePaidPreFee(preClsTerm.getPaidPreFee());

            // 优惠前值
            termLog.setPreCoupPrin(preClsTerm.getCoupPrin());
            termLog.setPreCoupInt(preClsTerm.getCoupInt());
            termLog.setPreCoupGuarFee(preClsTerm.getCoupGuarFee());

            // 减免前值
            termLog.setPreWavPrin(preClsTerm.getWavPrin());
            termLog.setPreWavInt(preClsTerm.getWavInt());
            termLog.setPreWavGuarFee(preClsTerm.getWavGuaranteeFee());
            termLog.setPreWavPen(preClsTerm.getWavPen());
            termLog.setPreWavComp(preClsTerm.getWavComp());
            termLog.setPreWavLateFee(preClsTerm.getWavLateFee());

            // 调整前值
            termLog.setPreAdjPrin(preClsTerm.getAdjPrin());
            termLog.setPreAdjInt(preClsTerm.getAdjInt());
            termLog.setPreAdjGuarFee(preClsTerm.getAdjGuarFee());
            termLog.setPreAdjPen(preClsTerm.getAdjPen());
            termLog.setPreAdjComp(preClsTerm.getAdjComp());
            termLog.setPreAdjLateFee(preClsTerm.getAdjLateFee());
            termLog.setPreAdjPreFee(preClsTerm.getAdjPreFee());

            // 退货前值
            termLog.setPreRefundPrin(preClsTerm.getRefundPrin());
            termLog.setPreRefundInt(preClsTerm.getRefundInt());
            termLog.setPreRefundGuarFee(preClsTerm.getRefundGuarFee());
            termLog.setPreRefundDepBal(preClsTerm.getReturnDepositBal());

        }
        // 后值赋值
        termLog.setTermId(postClsTerm.getTermId());
        termLog.setTermNo(postClsTerm.getTermNo());
        termLog.setAdjustType(adjustType);
        termLog.setBillNo(postClsTerm.getBillNo());
        termLog.setPostTermStatus(postClsTerm.getTermStatus());
        termLog.setPostOverdueStatus(postClsTerm.getOverDueStage());
        termLog.setOverdueDays(postClsTerm.getOverdueDays());
        termLog.setPostDueBal(postClsTerm.getDueBal());

        // 原始应还后值
        termLog.setPostOrigSchdComp(postClsTerm.getOrigSchdComp());
        termLog.setPostOrigSchdGuarFee(postClsTerm.getOrigSchdGuarFee());
        termLog.setPostOrigSchdInt(postClsTerm.getOrigSchdInt());
        termLog.setPostOrigSchdLateFee(postClsTerm.getOrigSchdLateFee());
        termLog.setPostOrigSchdPen(postClsTerm.getOrigSchdPen());
        termLog.setPostOrigSchdPrin(postClsTerm.getOrigSchdPrin());
        termLog.setPostOrigSchdPreFee(postClsTerm.getOrigSchdPreFee());
        // 应还后值
        termLog.setPostSchdTotalPrin(postClsTerm.getSchdTotalPrin());
        termLog.setPostSchdTotalInt(postClsTerm.getSchdTotalInt());
        termLog.setPostSchdTotalGuarFee(postClsTerm.getSchdTotalGuarFee());
        termLog.setPostSchdTotalPen(postClsTerm.getSchdTotalPen());
        termLog.setPostSchdTotalLateFee(postClsTerm.getSchdTotalLateFee());
        termLog.setPostSchdTotalComp(postClsTerm.getSchdTotalComp());
        termLog.setPostSchdTotalPreFee(postClsTerm.getSchdTotalPreFee());

        // 已还后值
        termLog.setPostPaidPrin(postClsTerm.getPaidPrin());
        termLog.setPostPaidInt(postClsTerm.getPaidInt());
        termLog.setPostPaidGuaranteeFee(postClsTerm.getPaidGuaranteeFee());
        termLog.setPostPaidPen(postClsTerm.getPaidPen());
        termLog.setPostPaidComp(postClsTerm.getPaidComp());
        termLog.setPostPaidLateFee(postClsTerm.getPaidLateFee());
        termLog.setPostPaidPreFee(postClsTerm.getPaidPreFee());

        // 未还后值
        termLog.setPostUnpaidPrin(postClsTerm.getUnpaidPrin());
        termLog.setPostUnpaidInt(postClsTerm.getUnpaidInt());
        termLog.setPostUnpaidGuarFee(postClsTerm.getUnpaidGuarFee());
        termLog.setPostUnpaidPen(postClsTerm.getUnpaidPen());
        termLog.setPostUnpaidComp(postClsTerm.getUnpaidComp());
        termLog.setPostUnpaidLateFee(postClsTerm.getUnpaidLateFee());
        termLog.setPostUnpaidPreFee(postClsTerm.getUnpaidPreFee());

        // 优惠后值
        termLog.setPostCoupPrin(postClsTerm.getCoupPrin());
        termLog.setPostCoupInt(postClsTerm.getCoupInt());
        termLog.setPostCoupGuarFee(postClsTerm.getCoupGuarFee());

        // 减免后值
        termLog.setPostWavPrin(postClsTerm.getWavPrin());
        termLog.setPostWavInt(postClsTerm.getWavInt());
        termLog.setPostWavGuarFee(postClsTerm.getWavGuaranteeFee());
        termLog.setPostWavPen(postClsTerm.getWavPen());
        termLog.setPostWavComp(postClsTerm.getWavComp());
        termLog.setPostWavLateFee(postClsTerm.getWavLateFee());

        // 调整后值
        termLog.setPostAdjPrin(postClsTerm.getAdjPrin());
        termLog.setPostAdjInt(postClsTerm.getAdjInt());
        termLog.setPostAdjGuarFee(postClsTerm.getAdjGuarFee());
        termLog.setPostAdjPen(postClsTerm.getAdjPen());
        termLog.setPostAdjComp(postClsTerm.getAdjComp());
        termLog.setPostAdjLateFee(postClsTerm.getAdjLateFee());
        termLog.setPostAdjPreFee(postClsTerm.getAdjPreFee());

        // 退货后值
        termLog.setPostRefundPrin(postClsTerm.getRefundPrin());
        termLog.setPostRefundInt(postClsTerm.getRefundInt());
        termLog.setPostRefundGuarFee(postClsTerm.getRefundGuarFee());
        termLog.setPostRefundDepBal(postClsTerm.getReturnDepositBal());

        // 调整值赋值
        // 原始应还调整值
        termLog.setOrigSchdCompAdjust(adjustValue(termLog.getPostOrigSchdComp(), termLog.getPreOrigSchdComp()));
        termLog.setOrigSchdGuarFeeAdjust(
                adjustValue(termLog.getPostOrigSchdGuarFee(), termLog.getPreOrigSchdGuarFee()));
        termLog.setOrigSchdIntAdjust(adjustValue(termLog.getPostOrigSchdInt(), termLog.getPreOrigSchdInt()));
        termLog.setOrigSchdLateFeeAdjust(
                adjustValue(termLog.getPostOrigSchdLateFee(), termLog.getPreOrigSchdLateFee()));
        termLog.setOrigSchdPenAdjust(adjustValue(termLog.getPostOrigSchdPen(), termLog.getPreOrigSchdPen()));
        termLog.setOrigSchdPrinAdjust(adjustValue(termLog.getPostOrigSchdPrin(), termLog.getPreOrigSchdPrin()));
        termLog.setOrigSchdPreFeeAdjust(
                adjustValue(termLog.getPostOrigSchdPreFee(), termLog.getPreOrigSchdPreFee()));
        // 应还调整值
        termLog.setSchdTotalCompAdjust(adjustValue(termLog.getPostSchdTotalComp(), termLog.getPreSchdTotalComp()));
        termLog.setSchdTotalGuarFeeAdjust(
                adjustValue(termLog.getPostSchdTotalGuarFee(), termLog.getPreSchdTotalGuarFee()));
        termLog.setSchdTotalIntAdjust(adjustValue(termLog.getPostSchdTotalInt(), termLog.getPreSchdTotalInt()));
        termLog.setSchdTotalLateFeeAdjust(
                adjustValue(termLog.getPostSchdTotalLateFee(), termLog.getPreSchdTotalLateFee()));
        termLog.setSchdTotalPenAdjust(adjustValue(termLog.getPostSchdTotalPen(), termLog.getPreSchdTotalPen()));
        termLog.setSchdTotalPrinAdjust(adjustValue(termLog.getPostSchdTotalPrin(), termLog.getPreSchdTotalPrin()));
        termLog.setSchdTotalPreFeeAdjust(
                adjustValue(termLog.getPostSchdTotalPreFee(), termLog.getPreSchdTotalPreFee()));

        // 已还调整值
        termLog.setPaidCompAdjust(adjustValue(termLog.getPostPaidComp(), termLog.getPrePaidComp()));
        termLog.setPaidGuarFeeAdjust(adjustValue(termLog.getPostPaidGuaranteeFee(), termLog.getPrePaidGuarFee()));
        termLog.setPaidIntAdjust(adjustValue(termLog.getPostPaidInt(), termLog.getPrePaidInt()));
        termLog.setPaidLateFeeAdjust(adjustValue(termLog.getPostPaidLateFee(), termLog.getPrePaidLateFee()));
        termLog.setPaidPenAdjust(adjustValue(termLog.getPostPaidPen(), termLog.getPrePaidPen()));
        termLog.setPaidPrinAdjust(adjustValue(termLog.getPostPaidPrin(), termLog.getPrePaidPrin()));
        termLog.setPaidPreFeeAdjust(adjustValue(termLog.getPostPaidPreFee(), termLog.getPrePaidPreFee()));

        // 未还调整值
        termLog.setUnpaidCompAdjust(adjustValue(termLog.getPostUnpaidComp(), termLog.getPreUnpaidComp()));
        termLog.setUnpaidGuarFeeAdjust(adjustValue(termLog.getPostUnpaidGuarFee(), termLog.getPreUnpaidGuarFee()));
        termLog.setUnpaidIntAdjust(adjustValue(termLog.getPostUnpaidInt(), termLog.getPreUnpaidInt()));
        termLog.setUnpaidLateFeeAdjust(adjustValue(termLog.getPostUnpaidLateFee(), termLog.getPreUnpaidLateFee()));
        termLog.setUnpaidPenAdjust(adjustValue(termLog.getPostUnpaidPen(), termLog.getPreUnpaidPen()));
        termLog.setUnpaidPrinAdjust(adjustValue(termLog.getPostUnpaidPrin(), termLog.getPreUnpaidPrin()));
        termLog.setUnpaidPreFeeAdjust(adjustValue(termLog.getPostUnpaidPreFee(), termLog.getPreUnpaidPreFee()));
        // 优惠调整值
        termLog.setCoupCompAdjust(adjustValue(termLog.getPostCoupComp(), termLog.getPreCoupComp()));
        termLog.setCoupGuarFeeAdjust(adjustValue(termLog.getPostCoupGuarFee(), termLog.getPreCoupGuarFee()));
        termLog.setCoupIntAdjust(adjustValue(termLog.getPostCoupInt(), termLog.getPreCoupInt()));
        termLog.setCoupLateFeeAdjust(adjustValue(termLog.getPostCoupLateFee(), termLog.getPreCoupLateFee()));
        termLog.setCoupPenAdjust(adjustValue(termLog.getPostCoupPen(), termLog.getPreCoupPen()));
        termLog.setCoupPrinAdjust(adjustValue(termLog.getPostCoupPrin(), termLog.getPreCoupPrin()));
        termLog.setCoupPreFeeAdjust(adjustValue(termLog.getPostCoupPreFee(), termLog.getPreCoupPreFee()));

        // 减免调整值
        termLog.setWavCompAdjust(adjustValue(termLog.getPostWavComp(), termLog.getPreWavComp()));
        termLog.setWavGuarFeeAdjust(adjustValue(termLog.getPostWavGuarFee(), termLog.getPreWavGuarFee()));
        termLog.setWavIntAdjust(adjustValue(termLog.getPostWavInt(), termLog.getPreWavInt()));
        termLog.setWavLateFeeAdjust(adjustValue(termLog.getPostWavLateFee(), termLog.getPreWavLateFee()));
        termLog.setWavPenAdjust(adjustValue(termLog.getPostWavPen(), termLog.getPreWavPen()));
        termLog.setWavPrinAdjust(adjustValue(termLog.getPostWavPrin(), termLog.getPreWavPrin()));
        termLog.setWavPreFeeAdjust(adjustValue(termLog.getPostWavPreFee(), termLog.getPreWavPreFee()));

        // 调整调整值
        termLog.setAdjCompAdjust(adjustValue(termLog.getPostAdjComp(), termLog.getPreAdjComp()));
        termLog.setAdjGuarFeeAdjust(adjustValue(termLog.getPostAdjGuarFee(), termLog.getPreAdjGuarFee()));
        termLog.setAdjIntAdjust(adjustValue(termLog.getPostAdjInt(), termLog.getPreAdjInt()));
        termLog.setAdjLateFeeAdjust(adjustValue(termLog.getPostAdjLateFee(), termLog.getPreAdjLateFee()));
        termLog.setAdjPenAdjust(adjustValue(termLog.getPostAdjPen(), termLog.getPreAdjPen()));
        termLog.setAdjPrinAdjust(adjustValue(termLog.getPostAdjPrin(), termLog.getPreAdjPrin()));
        termLog.setAdjPreFeeAdjust(adjustValue(termLog.getPostAdjPreFee(), termLog.getPreAdjPreFee()));

        // 退货调整值
        termLog.setRefundCompAdjust(adjustValue(termLog.getPostRefundComp(), termLog.getPreRefundComp()));
        termLog.setRefundGuarFeeAdjust(adjustValue(termLog.getPostRefundGuarFee(), termLog.getPreRefundGuarFee()));
        termLog.setRefundIntAdjust(adjustValue(termLog.getPostRefundInt(), termLog.getPreRefundInt()));
        termLog.setRefundLateFeeAdjust(adjustValue(termLog.getPostRefundLateFee(), termLog.getPreRefundLateFee()));
        termLog.setRefundPenAdjust(adjustValue(termLog.getPostRefundPen(), termLog.getPreRefundPen()));
        termLog.setRefundPrinAdjust(adjustValue(termLog.getPostRefundPrin(), termLog.getPreRefundPrin()));
        termLog.setRefundPreFeeAdjust(adjustValue(termLog.getPostRefundPreFee(), termLog.getPreRefundPreFee()));
        termLog.setRefundDepBalAdjust(adjustValue(termLog.getPostRefundDepBal(), termLog.getPreRefundDepBal()));

        return termLog;
    }

    /**
     * 计算调账调账值
     *
     * @param pre
     * @param post
     */
    public BigDecimal adjustValue(BigDecimal post, BigDecimal pre) {
        BigDecimal preint = bigD2Int(pre);
        BigDecimal postint = bigD2Int(post);
        return postint.subtract(preint).setScale(0);
    }

    /**
     * BigDecimal转Integer
     */
    public BigDecimal bigD2Int(BigDecimal bigDecimal) {
        BigDecimal inte = BigDecimal.ZERO;
        if (null == bigDecimal) {
            return inte;
        }
        return bigDecimal;
    }

    /**
     * 构建放款试算请求
     *
     * @param clsLoan
     * @param queryBank
     * @return
     */
    private LoanTrialReq buildLoanTrialReq(ClsLoan clsLoan, boolean queryBank) {
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        loanTrialReq.setProductGroupCd(clsLoan.getProductGroupCd());
        loanTrialReq.setProductCd(clsLoan.getProductCd());
        String productSubCd = clsLoan.getProductSubCd();
        if (StringUtils.isNotBlank(productSubCd)) {
            loanTrialReq.setProductSubCd(productSubCd.substring(productSubCd.indexOf(PRODUCT_CD_SPLIT) + 1));
        }
        loanTrialReq.setUid(clsLoan.getUid());
        loanTrialReq.setPrincipal(Optional.ofNullable(clsLoan.getLoanPrin()).map(BigDecimal::intValue).orElse(0));
        loanTrialReq.setBusinessType(clsLoan.getBusinessType());
        loanTrialReq.setAnnualFeeRate(clsLoan.getRiskIntRate());
        loanTrialReq.setBank(clsLoan.getBank());
        loanTrialReq.setAssetId(clsLoan.getAssetId());
        loanTrialReq.setTotalStage(clsLoan.getLoanTerm());
        String coupInfo = clsLoan.getCoupInfo();
        if (StringUtils.isNotBlank(coupInfo)) {
            Coupon couponInfo = JSONObject.parseObject(coupInfo, Coupon.class);
            if (couponInfo != null) {
                loanTrialReq.setCoupon(couponInfo);
            }
        }
        loanTrialReq.setLendDate(clsLoan.getWithdrawDate());

        if (Boolean.TRUE.equals(queryBank)) {
            BankStageOrderBo bankStageOrderBo = bankGatewayDelegator.queryStageOrder(buildStageOrderReq(clsLoan));
            //组装还款分期
            if (bankStageOrderBo != null && CollectionUtils.isNotEmpty(bankStageOrderBo.getStagePlans())) {
                List<BankStagePlan> bankStagePlans = bankStageOrderBo.getStagePlans().stream().map(item -> {
                    BankStagePlanBo.BalanceItem balanceItem = CollectionUtils.isEmpty(item.getComponents()) ?
                            new BankStagePlanBo.BalanceItem() : item.getComponents().stream()
                            .filter(it -> ComponentsEnum.WARRANTY_FEE.name().equals(it.getType())).findFirst()
                            .orElse(new BankStagePlanBo.BalanceItem());
                    return BankStagePlan.builder()
                            .stageNo(item.getStageNo())
                            .principal(item.getPrincipal())
                            .interest(item.getInterest())
                            .repaymentDate(item.getRepayDate())
                            .warrantyFee(balanceItem.getAmount())
                            .build();
                }).collect(Collectors.toList());

                loanTrialReq.setBankStagePlans(bankStagePlans);
            }else{
                log.warn("查询资方分期计划为空,订单号:{}",clsLoan.getBillNo());
                return null;
            }

        }

        ProductGroup productGroup = facility.retrieveParameterObject(clsLoan.getProductGroupCd(), ProductGroup.class);
        if (productGroup != null && ProductGroupType.Z.equals(productGroup.getProductGroupType())) {
            QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
            ClsLoanAcct loanAcct = new JPAQueryFactory(clsEm).select(qClsLoanAcct).from(qClsLoanAcct)
                    .where(qClsLoanAcct.loanAcctNo.eq(clsLoan.getLoanAcctNo())).fetchOne();
            if (loanAcct != null) {
                AccountConfig accountConfig = new AccountConfig();
                accountConfig.setRepayDay(loanAcct.getPmtDay());
                accountConfig.setOutAccountDay(loanAcct.getStmtDay());
                loanTrialReq.setAccountConfig(accountConfig);
            }
        }
        return loanTrialReq;

    }

    private QueryTradeReq buildQueryTradeReq(ClsLoan clsLoan) {
        QueryTradeReq queryTradeReq = new QueryTradeReq();
        queryTradeReq.setBizSerial(clsLoan.getExBizOrderId());
        queryTradeReq.setStageOrderNo(clsLoan.getBillNo());
        queryTradeReq.setUid(clsLoan.getUid());
        queryTradeReq.setBank(clsLoan.getBank());
        return queryTradeReq;
    }

    private GetStageOrderReq buildStageOrderReq(ClsLoan clsLoan) {
        GetStageOrderReq stageOrderReq = new GetStageOrderReq();
        stageOrderReq.setOrderNo(clsLoan.getBillNo());
        stageOrderReq.setBank(clsLoan.getBank());
        stageOrderReq.setUid(clsLoan.getUid());
        stageOrderReq.setQueryBank(false);
        return stageOrderReq;
    }

}
