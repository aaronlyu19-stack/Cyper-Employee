package cn.caijiajia.lendengine.lendapply.service.loancore.loancore;


import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderInfoForFeeRate;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.caijiajia.loan.feignclient.constant.RepayMethodEnum;
import cn.caijiajia.loan.feignclient.util.FeeRateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import cn.sunline.feignclient.model.tnq.LoanBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class StageOrderInfoAdaptService {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private FundConfigService fundConfigService;

    public static StageOrderBfAdaptInfo buildStageOrderBfAdaptInfo(StageOrderInfo orderInfo) {
        StageOrderBfAdaptInfo feeInfo = null;
        try {
            feeInfo = doBuildStageOrderBfAdaptInfo(orderInfo);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "防御性异常捕获，测试用老核心分期订单相关信息");
        }

        return feeInfo;
    }

    private static StageOrderBfAdaptInfo doBuildStageOrderBfAdaptInfo(StageOrderInfo orderInfo) {
        StageOrderBfAdaptInfo adaptInfo = new StageOrderBfAdaptInfo();
        adaptInfo.setFirstInterestDate(orderInfo.getFirstInterestDate());
        adaptInfo.setLastPlanRepaymentDate(orderInfo.getPlanInfoList().get(orderInfo.getPlanInfoList().size() - 1).getRepaymentDate());
        adaptInfo.setInterestAprRate(orderInfo.getInterestAprRate());
        adaptInfo.setCalculatorVersion(orderInfo.getCalculatorVersion());
        adaptInfo.setCostBaffleTypeFromSettleConfigs(Optional.ofNullable(orderInfo.getSettleConfigs()).map(SettleConfigs::getCostBaffleType).orElse(null));
        adaptInfo.setCapitalIRR(orderInfo.getCapitalIRR());

        adaptInfo.setOriginAnnualFeeRate(orderInfo.getOriginAnnualFeeRate());
        adaptInfo.setAnnualFeeRate(orderInfo.getAnnualFeeRate());
        adaptInfo.setFeeRate(orderInfo.getFeeRate());

        Integer fee = 0;
        if (CollectionUtils.isNotEmpty(orderInfo.getPlanInfoList())) {
            StageOrderInfo.PlanInfo plan = orderInfo.getPlanInfoList().get(0);
            adaptInfo.setFirstPlanAmount(plan.getAmount());
            adaptInfo.setFirstPlanRepaymentDate(plan.getRepaymentDate());

            for (StageOrderInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
                fee += planInfo.getFee();
            }
        }
        adaptInfo.setStagePlanFeeSum(fee);
        return adaptInfo;
    }

    private static Integer adaptBigDecimal(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.intValue();
    }

    /**
     * 通用查询订单信息接口
     */
    public StageOrderBfAdaptInfo queryStageOrderInfos(String uid, String stageOrderNo) {
        StageOrderBfAdaptInfo adaptInfo = new StageOrderBfAdaptInfo();
        TNQBillRespFeign tnqBillResp = loanCoreService.queryTnqBillWithPlan(uid, stageOrderNo);
        LoanInfoNewItemFeign loan = tnqBillResp.getLoanList().get(0);
        StageOrderInfoForFeeRate stageOrderInfo = convertStageOrder(loan);
        List<LoanTermNewItemFeign> termList = loan.getTermList();

        assembleFeeInfo(termList, adaptInfo);
        calcFeeRate(stageOrderInfo);

        adaptInfo.setAnnualFeeRate(stageOrderInfo.getAnnualFeeRate());
        adaptInfo.setOriginAnnualFeeRate(stageOrderInfo.getOriginAnnualFeeRate());
        adaptInfo.setFeeRate(stageOrderInfo.getFeeRate());

        if (adaptInfo.getOriginAnnualFeeRate() == null) {
            adaptInfo.setOriginAnnualFeeRate(adaptInfo.getAnnualFeeRate());
        }

        adaptInfo.setFirstInterestDate(loan.getWithdrawDate());
        adaptInfo.setLastPlanRepaymentDate(fetchLastPlanRepaymentDate(termList));
        adaptInfo.setInterestAprRate(loan.getInterestAprRate());
        adaptInfo.setCalculatorVersion(loan.getCalculatorVersion());
        adaptInfo.setCostBaffleTypeFromSettleConfigs(fetchCostBaffleTypeFromSettleConfigs(loan));
        adaptInfo.setCapitalIRR(loan.getFundCostIntRate());
        return adaptInfo;
    }

    private LoanCalcType fetchCostBaffleTypeFromSettleConfigs(LoanInfoNewItemFeign loan) {
        if (loan.getSettleConfigs() == null) {
            return null;
        }
        return loan.getSettleConfigs().getCostBaffleType();
    }

    private Date fetchLastPlanRepaymentDate(List<LoanTermNewItemFeign> termList) {
        return termList.stream()
                .max(Comparator.comparingInt(plan -> Integer.parseInt(plan.getTermNo())))
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.STAGE_PLAN_CAN_NOT_FETCH))
                .getPmtDueDate();
    }

    private void calcFeeRate(StageOrderInfoForFeeRate stageOrderInfo) {
        if (stageOrderInfo.getAnnualFeeRate() != null && BankEnum.FOCUS_LOAN.name().equals(stageOrderInfo.getBank())) {
            stageOrderInfo.setFeeRate(FeeRateUtils.feeRateFrom(stageOrderInfo.getAnnualFeeRate()));
        } else {
            // 等本等费
            if (RepayMethodEnum.XF.name().equals(stageOrderInfo.getCalculationMethodForFeeRate())) {
                Integer stage = stageOrderInfo.getStage();
                BigDecimal annualFeeRate = stageOrderInfo.getLoancoreAnnualFeeRate();
                if (annualFeeRate != null && annualFeeRate.compareTo(BigDecimal.ZERO) > 0 && stage != null && stage > 0) {
                    stageOrderInfo.setFeeRate(FunctionTools.calcMonthFeeRate(annualFeeRate, stage, stageOrderInfo.getPrincipal()));
                }
            } else if (Boolean.TRUE.equals(containWarrantyFee(stageOrderInfo))) {
                stageOrderInfo.setFeeRate(RateType.MonthRate.convert(stageOrderInfo.getCapitalIRR(), RateType.YearRate));
            } else {
                BigDecimal annualFeeRate = stageOrderInfo.getAnnualFeeRate();
                if (annualFeeRate != null && annualFeeRate.compareTo(BigDecimal.ZERO) > 0) {
                    stageOrderInfo.setFeeRate(FeeRateUtils.feeRateFrom(stageOrderInfo.getAnnualFeeRate()));
                }
            }
        }
    }

    /**
     * 判断订单资方是否包含保费
     */
    private Boolean containWarrantyFee(StageOrderInfoForFeeRate stageOrderInfo) {
        if (StringUtils.isAnyBlank(stageOrderInfo.getBank(), stageOrderInfo.getAssetId())
                || stageOrderInfo.getCapitalIRR() == null || stageOrderInfo.getCapitalIRR().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(stageOrderInfo.getBank(), stageOrderInfo.getAssetId());
        if (lendConfig == null) {
            return false;
        }
        FundBasicConfigModule basicConfigModule = lendConfig.getFundBasicConfigModule();
        if (basicConfigModule != null && Boolean.TRUE.equals(basicConfigModule.getContainWarrantyFee())) {
            return true;
        }
        return false;
    }

    /**
     * 借据查询结果转换成订单信息列表
     */
    private void assembleFeeInfo(List<LoanTermNewItemFeign> termList, StageOrderBfAdaptInfo feeInfo) {
        int stagePlanFeeSum = termList.stream().map(term -> getBnpSchdAmt(BnpTypeEnum.INTEREST, term)).mapToInt(Integer::intValue).sum();
        feeInfo.setStagePlanFeeSum(stagePlanFeeSum);
        LoanTermNewItemFeign term = termList.get(0);

        int firstPlanAmount = getTermAmt(term);
        Date firstPlanRepaymentDate = term.getPmtDueDate();
        feeInfo.setFirstPlanAmount(firstPlanAmount);
        feeInfo.setFirstPlanRepaymentDate(firstPlanRepaymentDate);
    }

    /**
     * 借据对象转订单
     *
     * <ol>
     *     <li>cn.caijiajia.loan.common.bo.OrdersInfo -> cn.caijiajia.loan.feignclient.bo.StageOrderInfo -> cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan</li>
     *     <li>firstInterestDate -> firstInterestDate -> cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan#withdrawDate</li>
     *     <li>cn.caijiajia.loan.common.bo.OrdersInfo.PlanInfo#repaymentDate「最后一期」 -> cn.caijiajia.loan.feignclient.bo.StageOrderInfo.PlanInfo#repaymentDate -> cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan.Term#pmtDueDate</li>
     *     <li>feeRate -> feeRate -> 复杂计算</li>
     *     <li>interestAprRate -> interestAprRate -> cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan#interestAprRate</li>
     *     <li>calculatorVersion -> calculatorVersion -> EnumConverter.valueOfCalculatorVersion(loan.getCalculatorVersion())</li>
     *     <li>settleConfigs.costBaffleType -> settleConfigs.costBaffleType -> JSON.parseObject(loan.getSettleConfigs(), SettleConfigs.class)</li>
     *     <li>annualFeeRate -> annualFeeRate -> handlerFeeRate(loan.getInterestRate())</li>
     *     <li>capitalIRR -> capitalIRR -> cn.caijiajia.loan.intergration.resp.TNQBillResp.Loan#fundCostIntRate</li>
     * </ol>
     *
     * @param loan 借据对象
     * @return StageOrderInfo
     */
    private StageOrderInfoForFeeRate convertStageOrder(LoanInfoNewItemFeign loan) {
        StageOrderInfoForFeeRate stageOrderInfo = new StageOrderInfoForFeeRate();
        stageOrderInfo.setBank(loan.getBank());
        stageOrderInfo.setAssetId(loan.getAssetId());
        stageOrderInfo.setOriginAnnualFeeRate(handlerFeeRate(loan.getRiskIntRate()));
        stageOrderInfo.setAnnualFeeRate(handlerFeeRate(loan.getInterestRate()));
        stageOrderInfo.setCapitalIRR(loan.getFundCostIntRate());
        stageOrderInfo.setPrincipal(adaptBigDecimal(loan.getLoanPrin()));
        stageOrderInfo.setStage(loan.getLoanTerm());
        stageOrderInfo.setWarrantyFee(adaptBigDecimal(loan.getGuaranteeFee()));
        stageOrderInfo.setLeftWarrantyFee(adaptBigDecimal(loan.getUpaidGuarnteeFee()));
        stageOrderInfo.setCalculationMethodForFeeRate(loan.getCalculationMethod());
        stageOrderInfo.setLoancoreAnnualFeeRate(loan.getInterestRate());
        return stageOrderInfo;
    }

    /**
     * 处理客户风险定价和资金方靠档利率
     * 当费率小于1时乘以100
     */
    private BigDecimal handlerFeeRate(BigDecimal feeRate) {
        if (feeRate != null && feeRate.compareTo(new BigDecimal(1)) < 0) {
            return feeRate.multiply(new BigDecimal(100));
        }
        return feeRate;
    }

    /**
     * 获取分期应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return getBnpPaidAmt(bnpType, term) + getBnpLeftAmt(bnpType, term);
    }

    /**
     * 获取分期已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeign::getPaidAmt)
                .map(BigDecimal::intValue)
                .orElse(0);
    }

    /**
     * 获取分期剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeign::getUnpaidAmt)
                .map(BigDecimal::intValue)
                .orElse(0);
    }

    /**
     * 获取分期总余额
     * 应还总金额兼容老系统
     * 接口应还=  已还 + 未还
     *
     * @return Integer
     */
    private Integer getTermAmt(LoanTermNewItemFeign term) {
        List<Integer> termAmt = Lists.newArrayList();
        Arrays.stream(BnpTypeEnum.values())
                .forEach(bnpTypeEnum -> termAmt.add(getBnpSchdAmt(bnpTypeEnum, term)));
        return CollectionUtils.isEmpty(termAmt) ? 0 : termAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private LoanBnpNewItemFeign getBnp(String bnpType, LoanTermNewItemFeign term) {
        List<LoanBnpNewItemFeign> bnpList = Optional.ofNullable(term)
                .map(LoanTermNewItemFeign::getBnpList)
                .orElse(null);
        return CollectionUtils.isEmpty(bnpList) ? null : bnpList.stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);
    }
}
