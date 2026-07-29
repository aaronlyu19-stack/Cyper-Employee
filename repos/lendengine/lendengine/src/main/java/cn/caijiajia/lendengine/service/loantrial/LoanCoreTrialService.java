package cn.caijiajia.lendengine.service.loantrial;

import cn.caijiajia.feecalculator.common.v2.bo.ExtraTrialPlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanExtraFeeTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanExtraFeeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.feecalculator.FeeCalculatorTrailService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.model.tnq.TNQBillDayRespFeign;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.lendengine.service.loantrial.utils.LeLoanTrialBuilder.*;

/**
 * 核心试算服务
 * 职责: 协调试算业务流程,调用算费系统接口
 *
 * 重构说明:
 * - 支持灰度开关控制,通过 LOAN_TRIAL_REFACTOR_GRAY 控制新旧实现
 * - 灰度内: 使用新架构 (RequestBuilder + ResponseConverter)
 * - 灰度外: 使用旧实现 (保持兼容性)
 * - 遵循 SRP (单一职责原则) 和 DRY (不重复原则)
 *
 * @author limingliang
 * @author limingliang (重构)
 */
@Slf4j
@Service
public class LoanCoreTrialService {

    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private FeeCalculatorTrailService feeCalculatorTrailService;

    @Autowired
    private ModelMapper modelMapper;

    public LeLoanTrialResp trial(LeLoanTrialReq req) {
        LoanTrialReq trialReq = buildLoanTrialReq(req);
        LoanTrialResp resp = doLoanTrial(trialReq);
        return buildLoanTrialResp(resp);
    }

    private LoanTrialReq buildLoanTrialReq(LeLoanTrialReq req) {
        validator.validate(req);

        LoanTrialReq trialReq = assembleReqCommon(req);
        ProductSubCdInfo productSubCdInfo = lendBizCacheProxyService.safetyProductSubCdInfo(null, req.getProductCd(), req.getTotalStage(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE, req.getCycleInterval(), req.getCycleType());
        assembleProductSubCdInfo(trialReq, productSubCdInfo);

        if (LeBizUtils.isDcp(req.getAccountType())) {
            assembleForDcp(trialReq, productSubCdInfo);
        }
        return trialReq;
    }

    private void assembleForDcp(LoanTrialReq trialReq, ProductSubCdInfo productSubCdInfo) {
        TNQBillDayRespFeign tnqBillDayRespFeign = fetchTnqBillDay(trialReq.getUid(), productSubCdInfo.getProductGroupCd());
        trialReq.setAccountConfig(buildAccountConfig(tnqBillDayRespFeign));
        if (BankEnum.FOCUS_LOAN.name().equals(trialReq.getBank())) {
            trialReq.setLendDate(TradeUtils.nvl(trialReq.getLendDate(), new Date()));
        }
    }

    private void assembleProductSubCdInfo(LoanTrialReq trialReq, ProductSubCdInfo productSubCdInfo) {
        trialReq.setProductGroupCd(productSubCdInfo.getProductGroupCd());
        trialReq.setProductCd(productSubCdInfo.getProductCd());
        trialReq.setProductSubCd(productSubCdInfo.getProductSubCd());
    }

    private LoanTrialResp doLoanTrial(LoanTrialReq loanTrialReq) {
        try {
            return loanTrialFeignClient.getLoanTrial(loanTrialReq);
        } catch (Exception e) {
            LELog.warn(log, e, ErrorRspCode.LOAN_TRIAL_EXCEPTION::getMsg);
            throw ExceptionUtils.newClientException(ErrorRspCode.LOAN_TRIAL_EXCEPTION, e);
        }
    }

    private TNQBillDayRespFeign fetchTnqBillDay(String uid, String productGroupCd) {
        return feeCalculatorTrailService.getTNQBillDay(uid, productGroupCd);
    }

    /**
     * 额外费用试算（根据传参cutPoint试算超过切点的部分）
     *
     * @param origTrialResp 原始试算结果
     * @param uid          用户uid
     * @param cutPoint     试算切点 (年化利率,例如: 0.24 表示24%)
     * @return 包含额外费用的新试算结果
     */
    public LeLoanTrialResp extraFeeTrial(LeLoanTrialResp origTrialResp, String uid, BigDecimal cutPoint) {
        // 构建额外费用试算请求
        LoanExtraFeeTrialReq extraFeeTrialReq = buildLoanExtraFeeTrialReq(origTrialResp, uid, cutPoint);

        // 调用额外费用试算接口
        LoanExtraFeeTrialResp extraFeeTrialResp = doLoanExtraFeeTrial(extraFeeTrialReq);

        // 将返回结果转换为 LeLoanTrialResp
        return buildLeLoanTrialRespFromExtraFee(origTrialResp, extraFeeTrialResp);
    }

    /**
     * 构建额外费用试算请求
     *
     * @param origTrialResp 原始试算结果
     * @param uid          用户uid
     * @param cutPoint     试算切点
     * @return 额外费用试算请求对象
     */
    private LoanExtraFeeTrialReq buildLoanExtraFeeTrialReq(LeLoanTrialResp origTrialResp, String uid, BigDecimal cutPoint) {
        LoanExtraFeeTrialReq req = new LoanExtraFeeTrialReq();
        req.setUid(uid);
        req.setCutPoint(cutPoint);

        // 设置原始试算结果（关键参数）
        // 将 LeLoanTrialResp 转换为 LoanTrialResp 作为 origTrialResult
        LoanTrialResp origTrialResult = convertToLoanTrialResp(origTrialResp);
        req.setOrigTrialResult(origTrialResult);

        return req;
    }

    /**
     * 将 LeLoanTrialResp 转换为 LoanTrialResp（用于 origTrialResult 参数）
     *
     * @param leLoanTrialResp 内部试算响应对象
     * @return 算费系统的试算响应对象
     */
    private LoanTrialResp convertToLoanTrialResp(LeLoanTrialResp leLoanTrialResp) {
        LoanTrialResp loanTrialResp = new LoanTrialResp();

        // 基础信息
        modelMapper.map(leLoanTrialResp, loanTrialResp);

        // 分期计划转换
        if (leLoanTrialResp.getTrialStagePlanForTrialRespList() != null) {
            loanTrialResp.setTrialStagePlans(
                convertTrialStagePlans(leLoanTrialResp.getTrialStagePlanForTrialRespList())
            );
        }
        return loanTrialResp;
    }

    /**
     * 转换分期计划列表
     * @param lePlans 原始分期计划列表
     * @return 转换后的分期计划列表
     */
    private List<TrialStagePlan> convertTrialStagePlans(List<TrialStagePlanForTrialResp> lePlans) {
        List<TrialStagePlan> plans = new ArrayList<>();
        for (TrialStagePlanForTrialResp lePlan : lePlans) {
            TrialStagePlan plan = new TrialStagePlan();
            // 使用 modelMapper 进行转换
            modelMapper.map(lePlan, plan);
            plans.add(plan);
        }
        return plans;
    }

    /**
     * 调用额外费用试算接口
     *
     * @param extraFeeTrialReq 额外费用试算请求
     * @return 额外费用试算响应
     */
    private LoanExtraFeeTrialResp doLoanExtraFeeTrial(LoanExtraFeeTrialReq extraFeeTrialReq) {
        try {
            return loanTrialFeignClient.loanExtraFeeTrial(extraFeeTrialReq);
        } catch (Exception e) {
            LELog.error(log, e, () -> "调用额外费用试算接口失败: " + e.getMessage());
            throw ExceptionUtils.newClientException(ErrorRspCode.LOAN_TRIAL_EXCEPTION, e);
        }
    }

    /**
     * 基于额外费用试算结果构建新的 LeLoanTrialResp
     *
     * @param origTrialResp     原始试算结果
     * @param extraFeeTrialResp 额外费用试算结果
     * @return 包含额外费用的新试算结果
     */
    private LeLoanTrialResp buildLeLoanTrialRespFromExtraFee(LeLoanTrialResp origTrialResp, LoanExtraFeeTrialResp extraFeeTrialResp) {
        // 复制原始试算结果
        LeLoanTrialResp newResp = modelMapper.map(origTrialResp, LeLoanTrialResp.class);
        // 费用使用额外费用试算的字段
        newResp.setTotalInterest(extraFeeTrialResp.getTotalInterest());
        newResp.setTotalWarrantyFee(extraFeeTrialResp.getTotalWarrantyFee());
        newResp.setTotalAmount(extraFeeTrialResp.getTotalAmount());
        newResp.setDiscountAmount(extraFeeTrialResp.getDiscountAmount());
        newResp.setTotalExtraFee(extraFeeTrialResp.getTotalExtraFee());

        // 构建新的分期计划列表（包含额外费用）
        List<TrialStagePlanForTrialResp> newStagePlans =
                buildStagePlansWithExtraFee(origTrialResp.getTrialStagePlanForTrialRespList(), extraFeeTrialResp.getTrialStagePlans());
        // 设置新的分期计划列表
        newResp.setTrialStagePlanForTrialRespList(newStagePlans);
        return newResp;
    }

    /**
     * 构建包含额外费用的分期计划列表
     *
     * @param origStagePlans    原始分期计划
     * @param extraFeePlans     额外费用分期计划
     * @return 包含额外费用的新分期计划列表
     */
    private List<TrialStagePlanForTrialResp> buildStagePlansWithExtraFee(List<TrialStagePlanForTrialResp> origStagePlans, List<ExtraTrialPlan> extraFeePlans) {
        if (origStagePlans == null || origStagePlans.isEmpty()) {
            return new ArrayList<>();
        }
        List<TrialStagePlanForTrialResp> newPlans = new ArrayList<>();

        for (int i = 0; i < origStagePlans.size(); i++) {
            ExtraTrialPlan extraTrialPlan = extraFeePlans.get(i);
            TrialStagePlanForTrialResp origPlan = origStagePlans.get(i);
            // 复制分期计划
            TrialStagePlanForTrialResp newPlan = TrialStagePlanForTrialResp.builder()
                    .stageNo(extraTrialPlan.getStageNo())
                    .principal(extraTrialPlan.getPrincipal())
                    .interest(extraTrialPlan.getInterest())
                    .originalInterest(extraTrialPlan.getOriginalInterest())
                    .couponInterest(extraTrialPlan.getCouponInterest())
                    .warrantyFee(extraTrialPlan.getWarrantyFee())
                    .originalWarrantyFee(extraTrialPlan.getOriginalWarrantyFee())
                    .couponWarrantyFee(extraTrialPlan.getCouponWarrantyFee())
                    .totalAmount(extraTrialPlan.getTotalAmount())
                    .extraFee(extraTrialPlan.getExtraFee())
                    .couponExtraFee(extraTrialPlan.getCouponExtraFee())
                    .originalExtraFee(extraTrialPlan.getOriginalExtraFee())
                    .originalTotalAmount(extraTrialPlan.getOriginalTotalAmount())
                    .repaymentDate(origPlan.getRepaymentDate())
                    .build();
            newPlans.add(newPlan);

        }

        return newPlans;
    }

}
