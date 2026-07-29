package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.HeavyRepayPlanDetailsBo;
import cn.caijiajia.hbloandeal.common.bo.OtherFeeDetailsBo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constant.RepaymentConstant;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.configuration.SchemeContentConfig;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.hbloandeal.lend.v3.RaiseWithReductionBo;
import cn.caijiajia.hbloandeal.lend.v3.UsersDiscountInfo;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.CouponService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LendRateDiscountService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.bo.preloan.constant.PreLoanConstant.ANNUAL_DF;

/**
 * LendV2RepaymentService - 借款2.0-还款相关信息服务类；
 *
 * @author: huang_jiangling
 * @date: 2019/11/14
 **/
@Slf4j
@Service
public class LendV2RepaymentService {

    private static final String FIRST_LEND_SCHEME = "firstLendScheme";

    @Autowired
    private Configs configs;

    @Autowired
    private LendSchemeUtils lendSchemeUtils;

    @Autowired
    private CouponService couponService;

    @Autowired
    private UnionLoanService unionLoanService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendRateDiscountService lendRateDiscountService;

    @Autowired
    private TrialSchemeV2Service trialSchemeV2Service;

    @Autowired
    private LendH5Manage lendH5Manage;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    private static final String EXT_FEE_AMT_TAG = "${totalExtraFee}";

    private static final String EXT_COUPON_FEE_TAG = "${totalCouponExtraFee}";

    public static final String LIGHT_REPAY_AMC_SHOW_CONTROL_KEY = "light_repay_amc_show_conf";

    /**
     * 还款详情；
     */
    public RepaymentInfoDto obtainRepayDetailInfo(String accountType, LendSchemeTrailResp lendSchemeTrailResp, TrialSchemeV2Req trialSchemeV2Req, RaiseWithReductionBo raiseWithReductionBo, TryLendV2Info tryLendV2Info) {

        // 试算结果加工
        lendSchemeTrailRespProcess(trialSchemeV2Req, lendSchemeTrailResp);

        // 构建返回值；
        String bizType = lendV2CacheService.getBizType(trialSchemeV2Req.getLoanLifeToken());

        // 构建-还款计划信息；
        List<RepayDetailBo.RepayPlanInfo> plans = buildRepayPlanInfo(lendSchemeTrailResp, bizType, raiseWithReductionBo, trialSchemeV2Req);

        // 构建-其他费项计划信息
        RepayDetailBo.OtherRepayInfo otherRepayInfo = buildOtherRepayInfo(accountType, lendSchemeTrailResp);

        // 构建-还款信息列表；
        List<RepayDetailBo.RepaymentInfo> repaymentInfoList = buildRepaymentInfo(accountType, lendSchemeTrailResp, trialSchemeV2Req, raiseWithReductionBo, tryLendV2Info);

        String firstMonthRepayInfo = getFirstRepayInfo(lendSchemeTrailResp.getRepayPlans(), bizType);

        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());

        // 轻重公用，借款5.0改造
        String repayDetailKey;
        String repayDetailNotice;
        if (BooleanUtils.isTrue(trialSchemeV2Req.getLendV5Flag())) {
            Map<String, String> v5RepayPlanConfig = upgradeConfigs.getLendV5RepayPlanConfig();
            repayDetailKey = Optional.ofNullable(v5RepayPlanConfig.get("repayDetailKey")).orElse(lendV2PageBo.getRepayDetailKey());
            repayDetailNotice = Optional.ofNullable(v5RepayPlanConfig.get("repayDetailNotice")).orElse(lendV2PageBo.getRepayDetailNotice());
        } else {
            repayDetailKey = lendV2PageBo.getRepayDetailKey();
            repayDetailNotice = lendV2PageBo.getRepayDetailNotice();
        }
        Integer totalEquityReliefFee = Objects.nonNull(lendSchemeTrailResp.getTotalCutEquityInterestRates()) && lendSchemeTrailResp.getTotalCutEquityInterestRates() > 0 ? lendSchemeTrailResp.getTotalCutEquityInterestRates() : null;
        // 缓存当前流程的权益息费减免金额，供后续展会页展示获取使用
        if (Objects.nonNull(totalEquityReliefFee)) {
            lendV2CacheService.cacheTotalEquityReliefFee(trialSchemeV2Req.getLoanLifeToken(), totalEquityReliefFee);
        }
        // 当前次借款的年华利率，使用券则取反算，未使用券取正算
        BigDecimal currentAnnualFeeRate = StringUtils.isNotBlank(trialSchemeV2Req.getCouponId()) ? lendSchemeTrailResp.getRealAnnualFeeRate() : lendSchemeTrailResp.getActualAnnualFeeRate();

        // 原始实际综合年化成本 使用券则取反算，未使用券取正算
        BigDecimal originalAnnualFeeRate = null;
        if (Objects.nonNull(lendSchemeTrailResp.getOriginalActualAnnualFeeRate()) && Objects.nonNull(lendSchemeTrailResp.getOriginalRealAnnualFeeRate())) {
            originalAnnualFeeRate = StringUtils.isNotBlank(trialSchemeV2Req.getCouponId()) ? lendSchemeTrailResp.getOriginalRealAnnualFeeRate() : lendSchemeTrailResp.getOriginalActualAnnualFeeRate();
        }
        OtherFeeDetailsBo otherFeeDetailsBo = configs.getOtherFeeDetailsBo();
        return RepaymentInfoDto.builder()
                .totalEquityReliefFee(totalEquityReliefFee)
                .repayDetailKey(repayDetailKey)
                .repayDetailNotice(repayDetailNotice)
                .originalFirstStageRepayAmt(lendSchemeTrailResp.getOriginalFirstStageRepayAmt())
                .originalAnnualFeeRate(Objects.nonNull(originalAnnualFeeRate) ? ANNUAL_DF.format(originalAnnualFeeRate) : "").currentAnnualFeeRate(Objects.nonNull(currentAnnualFeeRate) ? ANNUAL_DF.format(currentAnnualFeeRate) : "")
                .plans(plans).repaymentInfoList(repaymentInfoList).firstMonthRepayInfo(firstMonthRepayInfo).otherRepayInfo(otherRepayInfo).otherFeeTabName(otherFeeDetailsBo.getOtherFeeTabName()).mainTabName(otherFeeDetailsBo.getMainTabName()).build();
    }

    /**
     * 其他费项还款计划信息
     *
     * @param resp        借款试算返回
     * @param accountType 账户类型
     * @return 其他费项还款计划信息
     */
    private RepayDetailBo.OtherRepayInfo buildOtherRepayInfo(String accountType, LendSchemeTrailResp resp) {

        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType) && (BooleanUtils.isNotTrue(resp.getTwentyFourTrialGray()) || 1 != configs.getOtherFeeShowStyle())) {
            return null;
        }
        // 判断当前是否存在其他费项，如果不存在则无需处理
        boolean existOtherFee = resp.getRepayPlans().stream().anyMatch(each -> Objects.nonNull(each.getOriginalExtraFee()) && each.getOriginalExtraFee() > 0);
        if (!existOtherFee) {
            return null;
        }
        OtherFeeDetailsBo otherFeeDetailsBo = configs.getOtherFeeDetailsBo();

        // 构建还款计算
        List<RepayDetailBo.OtherRepayPlanInfo> otherRepayPlanInfoList = resp.getRepayPlans().stream().map(each -> buildOtherRepayPlanInfo(each, otherFeeDetailsBo)).collect(Collectors.toList());

        // 还款计划排序：按分期升序
        List<RepayDetailBo.OtherRepayPlanInfo> otherPlans = otherRepayPlanInfoList.stream().sorted(Comparator.comparingInt(RepayDetailBo.OtherRepayPlanInfo::getStage)).collect(Collectors.toList());

        // 构建其他费用详情描述信息
        String otherFeeDetails = buildOtherFeeDetails(resp, otherFeeDetailsBo);

        return RepayDetailBo.OtherRepayInfo.builder().totalAmt(String.format(otherFeeDetailsBo.getOtherFeeTotal(), MoneyUtil.fenInteger2YuanBigDecimal(resp.getTotalExtraFee()))).tips(otherFeeDetailsBo.getOtherFeeTips()).otherFeeDetails(otherFeeDetails).otherRepayInfoExplain(StringUtils.isBlank(otherFeeDetails) ? null : otherFeeDetailsBo.getOtherRepayInfoExplain()).otherPlans(otherPlans).build();
    }

    /**
     * 构建其他费用详情信息
     *
     * @param resp              试算返回信息
     * @param otherFeeDetailsBo 配置的描述信息
     * @return 其他费用详情信息
     */
    private String buildOtherFeeDetails(LendSchemeTrailResp resp, OtherFeeDetailsBo otherFeeDetailsBo) {

        // 如果不存在其他费用减免则不用组装
        int totalCouponExtraFee = resp.getRepayPlans().stream().mapToInt(bo -> LoandealUtils.nvl(bo.getCouponExtraFee(), 0)).sum();
        if (totalCouponExtraFee <= 0) {
            return null;
        }

        // 原总其他服务费
        int totalAmt = resp.getRepayPlans().stream().mapToInt(RepayPlanBo::getOriginalExtraFee).sum();

        String otherFeeDetails = otherFeeDetailsBo.getOtherFeeDetails();
        if (otherFeeDetails.contains(EXT_FEE_AMT_TAG)) {
            otherFeeDetails = otherFeeDetails.replace(EXT_FEE_AMT_TAG, MoneyUtil.fenInteger2YuanBigDecimal(totalAmt).toString());
        }
        if (otherFeeDetails.contains(EXT_COUPON_FEE_TAG)) {
            otherFeeDetails = otherFeeDetails.replace(EXT_COUPON_FEE_TAG, MoneyUtil.fenInteger2YuanBigDecimal(totalCouponExtraFee).toString());
        }
        return otherFeeDetails;
    }

    /**
     * 处理试算响应信息的方法
     * 该方法用于加工响应对象
     *
     * @param lendSchemeTrailResp 贷款方案跟踪响应对象，包含贷款方案跟踪的相关信息
     */
    private void lendSchemeTrailRespProcess(TrialSchemeV2Req trialSchemeV2Req, LendSchemeTrailResp lendSchemeTrailResp) {
        String assetBank = lendV2CacheService.getAssetBank(trialSchemeV2Req.getLoanLifeToken());
        // 配置为0 并且是轻资产 则将amc费用映射为额外费用
        if (1 == configs.getCommonSwitchConf().get(LIGHT_REPAY_AMC_SHOW_CONTROL_KEY)
                && configs.getLightRepayPlanDetailsConfig().get(assetBank) != null) {
            // 轻资产 amc 展示控制
            handleAmcFeeMapping(lendSchemeTrailResp);
        }
    }


    /**
     * AMC费用映射处理：直接将AMC费用映射为额外费用
     *
     * @param loanTrialResp 试算返回结果
     */
    private void handleAmcFeeMapping(LendSchemeTrailResp loanTrialResp) {
        // 设置总额外费用
        loanTrialResp.setTotalExtraFee(loanTrialResp.getTotalAmcFee());

        // 将每期的AMC费用映射为额外费用
        loanTrialResp.getRepayPlans().forEach(plan -> {
            // 将AMC费用赋值给其他费用
            plan.setExtraFee(plan.getAmcFee());
            plan.setCouponExtraFee(plan.getCouponAmcFee());
            plan.setOriginalExtraFee(plan.getOriginalAmcFee());
            // AMC费用置为0
            plan.setAmcFee(0);
            plan.setCouponAmcFee(0);
            plan.setOriginalAmcFee(0);
        });
        loanTrialResp.setTotalAmcFee(0);
    }

    /**
     * 构建其他服务费还款计划列表
     *
     * @param each              单期的还款信息
     * @param otherFeeDetailsBo 费项配置信息
     * @return 其他服务费还款计划列表
     */
    private RepayDetailBo.OtherRepayPlanInfo buildOtherRepayPlanInfo(RepayPlanBo each, OtherFeeDetailsBo otherFeeDetailsBo) {
        Integer extraFee = Objects.isNull(each.getExtraFee()) ? 0 : each.getExtraFee();
        String discountAmt = Objects.nonNull(each.getCouponExtraFee()) && each.getCouponExtraFee() > 0 ? String.format(otherFeeDetailsBo.getOtherFeeDiscountDetails(), MoneyUtil.fenInteger2YuanBigDecimal(each.getCouponExtraFee())) : "";
        return RepayDetailBo.OtherRepayPlanInfo.builder().amount("￥" + MoneyUtil.fenInteger2YuanBigDecimal(extraFee).toString()).discountAmt(discountAmt).repaymentDate(DateUtil.convert2Str(each.getRepayDate(), DateUtil.NYR)).stage(each.getStageIdx()).build();
    }

    /**
     * 还款计划信息
     * 1，类型转换：List<RepayPlanBo> -> List<RepayDetailBo.RepayPlanInfo>;
     */
    private List<RepayDetailBo.RepayPlanInfo> buildRepayPlanInfo(LendSchemeTrailResp lendSchemeTrailResp, String bizType, RaiseWithReductionBo raiseWithReductionBo, TrialSchemeV2Req trialSchemeV2Req) {
        List<RepayPlanBo> repayPlanBoList = lendSchemeTrailResp.getRepayPlans();
        // 缓存当前分期对应的保费
//        cacheStageWarrantyFee(repayPlanBoList, trialSchemeV2Req.getLoanLifeToken());
        Map<String, String> lightRepayPlanDetailsConfig = configs.getLightRepayPlanDetailsConfig();
        String assetBank = lendV2CacheService.getAssetBank(trialSchemeV2Req.getLoanLifeToken());
        String assetId = lendV2CacheService.getAssetProductId(trialSchemeV2Req.getLoanLifeToken());
        //试算选择优惠券但是减免金额和为0
        preferentialLog(repayPlanBoList, trialSchemeV2Req);

        return repayPlanBoList.stream().map(each -> {

            // 基础属性设置
            RepayDetailBo.RepayPlanInfo repayPlanInfo = repayPlanInfoBuild(each, BooleanUtils.isTrue(lendSchemeTrailResp.getTwentyFourTrialGray()));

            // 还款详情组装
            List<String> itemDetails = Lists.newArrayList();
            StringBuilder itemDetailSb = new StringBuilder();
            itemDetailsV4(itemDetailSb, bizType, repayPlanInfo, each, lightRepayPlanDetailsConfig, assetBank, BooleanUtils.isTrue(lendSchemeTrailResp.getTwentyFourTrialGray()), assetId);
            itemDetails.add(itemDetailSb.toString());

            // 优惠金额初始为0，针对没有优惠券的用户；
            repayPlanInfo.setPreferentialInt(0);
            // 借款降息需求改造
            lowerRateDiscount(each, itemDetails, repayPlanInfo, raiseWithReductionBo, trialSchemeV2Req, assetBank);
            // 设值还款信息客户端展示话术；
            repayPlanInfo.setItemDetails(itemDetails);

            return repayPlanInfo;
        }).collect(Collectors.toList());
    }


    private void preferentialLog(List<RepayPlanBo> repayPlanBoList, TrialSchemeV2Req trialSchemeV2Req) {
        double sum = 0;
        for (RepayPlanBo repayPlanBo : repayPlanBoList) {
            int preferential = repayPlanBo.getPreferential() == null ? 0 : repayPlanBo.getPreferential();
            sum += preferential;
        }

        if (StringUtil.isNotEmpty(trialSchemeV2Req.getCouponId()) && sum == 0) {
            log.info("试算选择优惠券但是减免金额和为0");
        }
    }

    /**
     * 还款计划信息转换
     *
     * @param repayPlanBo 下游返回的还款计划信息
     * @return 转换后的还款计划
     */
    public RepayDetailBo.RepayPlanInfo repayPlanInfoBuild(RepayPlanBo repayPlanBo, boolean twentyFourTrialGray) {
        RepayDetailBo.RepayPlanInfo repayPlanInfo = new RepayDetailBo.RepayPlanInfo();
        repayPlanInfo.setPrincipal(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getLendAmount()).toString());
        // 获取需要展示的还款金额
        int amount = lendH5Manage.getRepayAmountToShow(repayPlanBo, twentyFourTrialGray);
        repayPlanInfo.setAmount("￥" + MoneyUtil.fenInteger2YuanBigDecimal(amount).toString());
        repayPlanInfo.setAmountInt(amount);
        if (!twentyFourTrialGray) {
            // 24利率试算灰度外，设置AMC费用优惠金额
            if (repayPlanBo.getAmcFee() != null && repayPlanBo.getAmcFee() > 0) {
                repayPlanInfo.setAmcFee(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getAmcFee()).toString());
            }
        }
        repayPlanInfo.setFee(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getFee()).toString());
        repayPlanInfo.setRepaymentDate(DateUtil.convert2Str(repayPlanBo.getRepayDate(), DateUtil.NYR));
        repayPlanInfo.setRepaymentDateTimestamp(repayPlanBo.getRepayDate());
        repayPlanInfo.setWarrantyFee(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getWarrantyFee()).toString());
        if (repayPlanBo.getMerchantFee() != null && repayPlanBo.getMerchantFee() > 0) {
            repayPlanInfo.setMerchantFee(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getMerchantFee()).toString());
        }
        return repayPlanInfo;
    }

    /**
     * 设置还款信息
     */
    private List<RepayDetailBo.RepaymentInfo> buildRepaymentInfo(String accountType, LendSchemeTrailResp lendSchemeTrailResp, TrialSchemeV2Req trialSchemeV2Req, RaiseWithReductionBo raiseWithReductionBo, TryLendV2Info tryLendV2Info) {
        String uid = trialSchemeV2Req.getUid();
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
        String assetProductId = lendV2CacheService.getAssetProductId(loanLifeToken);
        String bizType = lendV2CacheService.getBizType(trialSchemeV2Req.getLoanLifeToken());

        Coupon coupon = couponService.getCouponByCouponId(trialSchemeV2Req.getCouponId());
        List<RepayDetailBo.RepaymentInfo> result = Lists.newArrayList();
        SchemeContentConfig.SchemeInfo firstLendScheme = getSchemeConfig();

        if (firstLendScheme != null) {
            // 利息
            RepayDetailBo.RepaymentInfo feeValue = new RepayDetailBo.RepaymentInfo();
            Integer totalPreferential = 0;
            for (RepayPlanBo bo : lendSchemeTrailResp.getRepayPlans()) {
                totalPreferential += LoandealUtils.nvl(bo.getPreferential(), 0);
            }
            // 判断是否存在其他费用优惠，如果有，则总优惠需要减去其他费用优惠，其他费用优惠展示在其他费用还款计划
            if (1 == configs.getOtherFeeShowStyle()) {
                totalPreferential -= lendSchemeTrailResp.getRepayPlans().stream().mapToInt(bo -> LoandealUtils.nvl(bo.getCouponExtraFee(), 0)).sum();
            }
            feeValue.setTitle(lendSchemeUtils.calcFeeTitle(assetProductId));
            feeValue.setKey(firstLendScheme.getFeeKey());
            feeValue.setTips(configs.getOtherFeeDetailsBo().getMainTips());
            feeValue.setShowInDetail(true);
            RepayDetailBo.RepaymentInfo.RepayValue repayValue = new RepayDetailBo.RepaymentInfo.RepayValue();
            String feeAmount = getTotalFeeStr(lendSchemeTrailResp, accountType);
            //原金额（总手续费+总担保费+总优惠券优惠金额）后面会针对性是否+借款降息优惠金额
            Integer originalTotalAmount = lendSchemeTrailResp.getTotalFee() + lendSchemeTrailResp.getTotalWarrantyFee() + totalPreferential + LoandealUtils.nvl(lendSchemeTrailResp.getTotalAmcFee(), 0);
            String originalTotalInterest = MoneyUtil.fenInteger2YuanBigDecimal(originalTotalAmount).toString();

            boolean msFlag = false;
            //马上联合贷特殊展示
            Map<String, UnionLoanBo> unionLoanBoMap = configs.getUnionLoanConfig();
            UnionLoanReq unionLoanReq = UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(trialSchemeV2Req.getLendAmount()).bank(assetBank).stage(trialSchemeV2Req.getStage()).build();
            if (configs.getUnionLendV2Switch() == 1) {
                if (CollectionUtils.isNotEmpty(configs.getUnionLoanBanks())) {
                    msFlag = configs.getUnionLoanBanks().contains(unionLoanReq.getBank());
                } else {
                    msFlag = unionLoanService.checkUnion(unionLoanReq);
                }
            }

            /** 借款降息需求改造 用来构建每月还款页面最上方的提示*/
            buildFeeRateDspAndAmountForLowerRate(accountType, repayValue, lendSchemeTrailResp, coupon, totalPreferential, msFlag, feeAmount, assetBank, unionLoanBoMap, originalTotalInterest, originalTotalAmount, raiseWithReductionBo, trialSchemeV2Req);
            if (BizTypeCode.isHbImpRest(bizType)) {
                repayValue.setAmount(String.format(firstLendScheme.getImpReduceContent(), feeAmount, MoneyUtil.fenInteger2YuanBigDecimal(totalPreferential).toString()));
                repayValue.setFeeRateDsp("");
            }
            //灵活还款新增利率
            if (1 == configs.getLendRepayPlanFreeRepayRateGray()) {
                if (lendH5Manage.freeRepayGrayManage(tryLendV2Info)) {
                    RateInfo rateInfo = trialSchemeV2Service.signRateInfo(tryLendV2Info, null, assetBank, trialSchemeV2Req.getStage(), lendSchemeTrailResp);
                    feeValue.setRepayDetailRate(rateInfo.getRate());
                }
            }
            feeValue.setValue(repayValue);

            String firstAmount = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(0).getRepayAmount()).toString();
            String otherAmount;
            if (lendSchemeTrailResp.getRepayPlans().size() < 2) {
                otherAmount = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(0).getRepayAmount()).toString();
            } else {
                otherAmount = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(1).getRepayAmount()).toString();
            }

            // 每月还款
            RepayDetailBo.RepaymentInfo repaymentInfoMonth = new RepayDetailBo.RepaymentInfo();
            repaymentInfoMonth.setKey(firstLendScheme.getMonthKey());
            repaymentInfoMonth.setTitle(firstLendScheme.getMonthTitle());
            RepayDetailBo.RepaymentInfo.RepayValue monthValue = new RepayDetailBo.RepaymentInfo.RepayValue();
            String monthInfoAmount = firstAmount;
            if (!amountEquals(firstAmount, otherAmount)) {
                monthInfoAmount = String.format(firstLendScheme.getMonthContent(), firstAmount, otherAmount);
                if (!AppVersionConfig.supported(AppVersionEnum.LEND_SCHEME, configs)) {
                    monthInfoAmount = firstLendScheme.getDefaultMonthContent() + firstAmount;
                }
            }
            monthValue.setAmount(monthInfoAmount);

            repaymentInfoMonth.setValue(monthValue);

            result.add(repaymentInfoMonth);
            result.add(feeValue);
            return result;
        }
        return Lists.newArrayList();
    }


    /**
     * 借款降息需求改造 用来构建每月还款页面最上方的提示
     */
    private void buildFeeRateDspAndAmountForLowerRate(String accountType, RepayDetailBo.RepaymentInfo.RepayValue repayValue, LendSchemeTrailResp lendSchemeTrailResp, Coupon coupon, Integer totalPreferential, boolean msFlag, String feeAmount, String assetBank, Map<String, UnionLoanBo> unionLoanBoMap, String originalTotalInterest, Integer originalTotalAmount, RaiseWithReductionBo raiseWithReductionBo, TrialSchemeV2Req trialSchemeV2Req) {
        //年化费率话术
        String detailFeeRateDesp;
        if (msFlag) {
            detailFeeRateDesp = unionLoanBoMap.get(assetBank).getRepayFeeDesc();
        } else {
            /** 借款降息需求改造 */
            repayValue.setAmount(buildFeeAmount(trialSchemeV2Req.getLendV5Flag(), feeAmount));
            // 借款5.0改造
            detailFeeRateDesp = buildFeeRate(accountType, trialSchemeV2Req.getLendV5Flag(), lendSchemeTrailResp, coupon, originalTotalAmount, totalPreferential, originalTotalInterest, assetBank);
        }
        repayValue.setFeeRateDsp(detailFeeRateDesp);

        if (null != coupon && couponService.showSaleInfo(coupon.getCouponTypeEnum().name(), totalPreferential)) {
            repayValue.setCouponTipInfo(configs.getRepayPlanCouponTipConfig());
        }
    }


    private boolean amountEquals(String amountFirst, String amountOther) {
        return StringUtils.equals(amountFirst, amountOther);
    }

    /**
     * 获取试算页面配置
     */
    public SchemeContentConfig.SchemeInfo getSchemeConfig() {
        SchemeContentConfig schemeContentConfig = configs.getSchemeContentConfig();
        if (schemeContentConfig != null) {
            Map<String, SchemeContentConfig.SchemeInfo> map = schemeContentConfig.getContent();
            if (map != null) {
                return map.get(FIRST_LEND_SCHEME);
            }
        }
        return null;
    }

    public String getFirstRepayInfo(List<RepayPlanBo> repayPlanBoList, String bizType) {
        SchemeContentConfig.SchemeInfo firstLendScheme = getSchemeConfig();
        String[] date = DateUtil.convert2Str(repayPlanBoList.get(0).getRepayDate(), DateUtil.NYR).split("\\.");
        String firstMonthRepayInfo = null;
        if (firstLendScheme != null && StringUtils.isNotEmpty(firstLendScheme.getFirstMonthContent())) {
            firstMonthRepayInfo = firstLendScheme.getFirstMonthContent().replace("{amount}", MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBoList.get(0).getRepayAmount()).toString()).replace("{repayMonth}", date[1]).replace("{repayDay}", date[2]);
        }
        if (BizTypeCode.isHbImpRest(bizType)) {
            if (firstLendScheme != null && StringUtils.isNotEmpty(firstLendScheme.getImpFirstMonthContent())) {
                int originAmount = repayPlanBoList.get(0).getLendAmount() + repayPlanBoList.get(0).getPreferential();
                int amount = repayPlanBoList.stream().mapToInt(RepayPlanBo::getRepayAmount).sum();
                firstMonthRepayInfo = firstLendScheme.getImpFirstMonthContent().replace("{amount}", MoneyUtil.fenInteger2YuanBigDecimal(amount).toString()).replace("{originAmount}", MoneyUtil.fenInteger2YuanBigDecimal(originAmount).toString()).replace("{repayMonth}", date[1]).replace("{repayDay}", date[2]);
            }
        }
        return firstMonthRepayInfo;
    }

    private String buildFeeRateResp(Boolean lendV5Flag, LendSchemeTrailResp lendSchemeTrailResp, Coupon coupon, Integer originalTotalAmount, Integer totalPreferential, String originalTotalInterest, String assetBank) {
        //借款降息共优惠金额
        Integer lowerRateAmount = lendRateDiscountService.exhibitionInPlan(lendSchemeTrailResp, assetBank);
        String lowerRateAmountStr = MoneyUtil.fenInteger2YuanBigDecimal(lowerRateAmount).toString();
        //是否显示优惠券金额
        boolean isExhibitionCoupon = null != coupon && couponService.showSaleInfo(coupon.getCouponTypeEnum().name(), totalPreferential);
        UsersDiscountInfo lowerLendRateConfig;
        if (BooleanUtils.isTrue(lendV5Flag)) {
            lowerLendRateConfig = upgradeConfigs.getLowerLendV5RateConfig();
        } else {
            lowerLendRateConfig = configs.getLowerLendRateConfig();
        }
        //降息 && 优惠券
        if (lowerRateAmount > 0 && isExhibitionCoupon) {
            originalTotalInterest = MoneyUtil.fenInteger2YuanBigDecimal(originalTotalAmount + lowerRateAmount).toString();
            return String.format(lowerLendRateConfig.getRichTextAll(), originalTotalInterest, lowerRateAmountStr, MoneyUtil.fenInteger2YuanBigDecimal(totalPreferential).toString());
        } else if (lowerRateAmount > 0) {
            originalTotalInterest = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getTotalFee() + lendSchemeTrailResp.getTotalWarrantyFee() + lowerRateAmount).toString();
            return String.format(lowerLendRateConfig.getRichTextLowerRate(), originalTotalInterest, lowerRateAmountStr);
        } else if (isExhibitionCoupon) {
            return String.format(lowerLendRateConfig.getRichTextCoupon(), originalTotalInterest, MoneyUtil.fenInteger2YuanBigDecimal(totalPreferential).toString());
        } else {
            return "";
        }
    }

    /**
     * 降息优惠组装
     *
     * @param each                 还款计划
     * @param itemDetails          类目详情
     * @param repayPlanInfo        还款计划信息
     * @param raiseWithReductionBo 轻资产提额降息信息
     * @param trialSchemeV2Req     借款试算请求参数
     * @param assetBank            试算资方
     */
    private void lowerRateDiscount(RepayPlanBo each, List<String> itemDetails, RepayDetailBo.RepayPlanInfo repayPlanInfo, RaiseWithReductionBo raiseWithReductionBo, TrialSchemeV2Req trialSchemeV2Req, String assetBank) {
        int preferential = each.getPreferential() == null ? 0 : each.getPreferential();
        int cutInterestAmount = each.getCutInterestAmount() == null ? 0 : each.getCutInterestAmount();
        int couponExtraFee = each.getCouponExtraFee() == null ? 0 : each.getCouponExtraFee();
        int totalAmount;
        // 重资产提额降息
        if (BooleanUtils.isTrue(switchConfigService.userDiscountGraySwitch(assetBank))) {
            totalAmount = preferential + cutInterestAmount;
        } else {
            totalAmount = preferential;
        }
        if (1 == configs.getOtherFeeShowStyle()) {
            totalAmount -= couponExtraFee;
        }

        if (totalAmount > 0) {
            if (judgePreferential(raiseWithReductionBo, trialSchemeV2Req)) {
                itemDetails.add(StringUtil.colorfulTextBuild("优惠节省 ¥" + MoneyUtil.fenInteger2YuanBigDecimal(totalAmount).toString(), "12", "FF673F", false));
            }
            repayPlanInfo.setPreferentialInt(1 == configs.getOtherFeeShowStyle() ? preferential - couponExtraFee : preferential);
        }
    }

    /**
     * 重资产或轻资产降息率大于等于1%时展示优惠信息
     *
     * @param raiseWithReductionBo
     * @param trialSchemeV2Req
     * @return
     */
    private boolean judgePreferential(RaiseWithReductionBo raiseWithReductionBo, TrialSchemeV2Req trialSchemeV2Req) {
        return (!lendV2CacheService.isLightAssetBankLend(trialSchemeV2Req.getLoanLifeToken())) || (raiseWithReductionBo != null && raiseWithReductionBo.getRateDifference() >= configs.getLightRaiseRateTangentConfigs().getAssetRate());
    }



    /**
     * 计算所有还款计划的服务费总和
     *
     * @param repayPlans 还款计划列表，每个计划可能包含服务费
     * @return 服务费总和，如果无服务费则为0
     */
    private BigDecimal getTotalMerchantFee(List<RepayPlanBo> repayPlans) {
        BigDecimal merchantFee = BigDecimal.ZERO;
        for (RepayPlanBo repayPlanBo : repayPlans) {
            if (repayPlanBo.getMerchantFee() != null && repayPlanBo.getMerchantFee() > 0) {
                merchantFee = merchantFee.add(MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getMerchantFee()));
            }
        }
        return merchantFee;
    }

    /**
     * 计算总费用
     *
     * @param lendSchemeTrailResp 包含贷款方案详情的响应对象。
     * @param accountType         账户类型，用于区分不同的费用计算方式。
     * @return 总费用的字符串表示，以元为单位。
     */
    private String getTotalFeeStr(LendSchemeTrailResp lendSchemeTrailResp, String accountType) {
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            BigDecimal feeAndWarranty = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getTotalFee() + lendSchemeTrailResp.getTotalWarrantyFee());
            return feeAndWarranty.add(getTotalMerchantFee(lendSchemeTrailResp.getRepayPlans())).toString();
        }
        Integer totalFee = lendSchemeTrailResp.getTotalFee();
        if (Objects.nonNull(lendSchemeTrailResp.getTotalWarrantyFee())) {
            totalFee += lendSchemeTrailResp.getTotalWarrantyFee();
        }
        if (BooleanUtils.isNotTrue(lendSchemeTrailResp.getTwentyFourTrialGray()) && Objects.nonNull(lendSchemeTrailResp.getTotalAmcFee())) {
            totalFee += lendSchemeTrailResp.getTotalAmcFee();
        }
        return MoneyUtil.fenInteger2YuanBigDecimal(totalFee).toString();
    }

    /**
     * 根据账户类型、是否为借款5.0版本、借款方案追踪响应、优惠券、原始总金额、总优惠额和原始总利息构建费用率响应。
     * 如果账户类型为轻资产且借款版本为5.0，则不返回任何信息。
     *
     * @param accountType           账户类型，用于判断是否适用特定的费用率计算逻辑。
     * @param lendV5Flag            标志位，表示是否为借款5.0版本，用于区分不同的费用计算规则。
     * @param lendSchemeTrailResp   借款方案追踪响应对象，包含借款方案的相关信息。
     * @param coupon                优惠券对象，用于计算优惠后的费用率。
     * @param originalTotalAmount   原始总金额，用于计算利息和费用。
     * @param totalPreferential     总优惠额，用于计算优惠后的费用率。
     * @param originalTotalInterest 原始总利息，用于计算费用率。
     * @return 返回构建的费用率响应字符串，如果账户类型为轻资产且借款版本为5.0，则返回null。
     */
    private String buildFeeRate(String accountType, Boolean lendV5Flag, LendSchemeTrailResp lendSchemeTrailResp, Coupon coupon, Integer originalTotalAmount, Integer totalPreferential, String originalTotalInterest, String assetBank) {
        // 轻资产只显示息费总计
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            return null;
        }
        // 构建费用率响应
        return buildFeeRateResp(lendV5Flag, lendSchemeTrailResp, coupon, originalTotalAmount, totalPreferential, originalTotalInterest, assetBank);
    }

    /**
     * 根据是否使用V5版本的借出策略，构建费用金额字符串。
     * 如果不使用V5版本的策略，则直接返回费用金额字符串；
     * 如果使用V5版本的策略，则根据配置信息格式化费用金额字符串。
     *
     * @param lendV5Flag 指示是否使用V5版本借出策略的标志位。
     * @param feeAmount  费用金额字符串。
     * @return 格式化后的费用金额字符串，如果不使用V5版本策略，则返回原费用金额字符串。
     */
    private String buildFeeAmount(Boolean lendV5Flag, String feeAmount) {
        // 如果不使用V5版本的借出策略，直接返回费用金额
        if (BooleanUtils.isNotTrue(lendV5Flag)) {
            return feeAmount + "元";
        }
        // 获取V5版本借出策略的页面配置信息
        LendV5SchemePageConfigInfo v5SchemePageConfig = upgradeConfigs.getLendV5SchemePageConfig();
        // 使用配置信息中的格式化字符串格式化费用金额
        return String.format(v5SchemePageConfig.getFeeAmount(), feeAmount);
    }

    /**
     * 根据不同的业务类型和配置，构建并添加还款详情项到字符串构建器中。
     * 此方法主要用于展示还款计划的详细信息，根据业务类型和配置的不同，展示的格式和内容会有所变化。
     *
     * @param itemDetailSb                用于累计还款详情项的字符串构建器。
     * @param bizType                     业务类型码，用于确定还款详情的展示逻辑。
     * @param repayPlanInfo               还款计划信息，包含本次还款的本金、利息、费用等详细信息。
     * @param each                        每期还款详细信息，包含本期的还款金额、利息等。
     * @param lightRepayPlanDetailsConfig 轻量级还款计划详情配置，用于配置展示格式。
     * @param assetBank                   资产银行码，用于根据不同的资产银行配置展示信息。
     */
    private void itemDetailsV5(StringBuilder itemDetailSb, String bizType, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, Map<String, String> lightRepayPlanDetailsConfig, String assetBank) {
        LendV5SchemePageConfigInfo v5SchemePageConfig = upgradeConfigs.getLendV5SchemePageConfig();
        String principalText = v5SchemePageConfig.getPrincipalText();
        String principal = "本金" + String.format(principalText, repayPlanInfo.getPrincipal());
        String preferential = "利息" + String.format(principalText, MoneyUtil.fenInteger2YuanBigDecimal(each.getPreferential()).toString());
        String fee = "利息" + String.format(principalText, repayPlanInfo.getFee());
        String warrantyFee = "担保费" + String.format(principalText, repayPlanInfo.getWarrantyFee());
        if (BizTypeCode.isHbImpRest(bizType)) {
            itemDetailSb.append(principal).append("+ ").append(preferential);
        } else if (lightRepayPlanDetailsConfig.get(assetBank) != null) {
            String result = lightRepayPlanDetailsConfig.get(assetBank).replace(RepaymentConstant.PRINCIPAL_V5, String.format(principalText, repayPlanInfo.getPrincipal())).replace(RepaymentConstant.FEE_V5, String.format(principalText, repayPlanInfo.getFee())).replace(RepaymentConstant.WARRANTY_FEE_V5, buildLightWarrantyFee(principalText, repayPlanInfo)).replace(RepaymentConstant.MERCHANT_FEE_V5, buildLightMerchantFee(principalText, repayPlanInfo));
            itemDetailSb.append(result);
        } else {
            itemDetailSb.append(principal).append("+ ").append(fee);
            if (each.getWarrantyFee() != null && each.getWarrantyFee() > 0) {
                itemDetailSb.append("+ ").append(warrantyFee);
            }
        }
    }

    /**
     * 根据还款计划信息构建商户费用的简化表示。
     * 该方法主要用于格式化商户费用的展示文本，根据是否提供了具体的商户费用，决定是否进行格式化替换。
     *
     * @param principalText 商户费用的展示模板文本，包含一个占位符用于替换为实际的商户费用。
     * @param repayPlanInfo 还款计划信息，其中可能包含商户费用的具体数值。
     * @return 格式化后的商户费用简化表示，如果商户费用未提供，则保持模板文本不变。
     */
    public static String buildLightMerchantFee(String principalText, RepayDetailBo.RepayPlanInfo repayPlanInfo) {
        // 初始化商户费用的简化表示，使用0替换占位符，作为默认值。
        String merchantFeeLight = String.format(principalText, "0");
        // 如果还款计划信息中提供了商户费用，则使用实际的商户费用替换模板中的占位符。
        if (repayPlanInfo.getMerchantFee() != null) {
            merchantFeeLight = String.format(principalText, repayPlanInfo.getMerchantFee());
        }
        // 返回格式化后的商户费用简化表示。
        return merchantFeeLight;
    }


    /**
     * 根据保证服务费信息构建保证服务费的展示文本。
     * 该方法主要用于格式化保证服务费的展示文本，根据保证服务费的实际情况插入具体的费用到预定义的文本模板中。
     * 如果保证服务费为null，则默认展示为0。
     *
     * @param principalText 文本模板，用于展示保证服务费的文本格式。
     * @param repayPlanInfo 还款计划信息，包含保证服务费的具体数值。
     * @return 格式化后的保证服务费展示文本。
     */
    public static String buildLightWarrantyFee(String principalText, RepayDetailBo.RepayPlanInfo repayPlanInfo) {
        // 默认保证服务费为0，使用文本模板格式化后赋值给warrantyFeeLight
        String warrantyFeeLight = String.format(principalText, "0");
        // 如果保证服务费不为null，则使用实际的保证服务费替换之前的默认值
        if (repayPlanInfo.getWarrantyFee() != null) {
            warrantyFeeLight = String.format(principalText, repayPlanInfo.getWarrantyFee());
        }
        // 返回格式化后的保证服务费展示文本
        return warrantyFeeLight;
    }


    /**
     * 根据业务类型和配置，构建还款详情的展示字符串。
     * 此方法用于根据不同的业务类型和配置，生成关于还款细节的描述，包括本金、利息和其他费用。
     * 对于不同类型的业务，可能需要不同的展示格式，因此此方法提供了灵活性来处理各种情况。
     *
     * @param itemDetailSb                用于累积还款详情字符串的StringBuilder对象。
     * @param bizType                     业务类型代码，用于确定还款详情的展示逻辑。
     * @param repayPlanInfo               还款计划信息，包含本金、利息等还款相关数据。
     * @param each                        每期还款的详细信息，包含利息、担保费等。
     * @param lightRepayPlanDetailsConfig 配置映射表，用于特定银行的还款详情展示格式配置。
     * @param assetBank                   资方
     * @param assetId                     资金包
     */
    private void itemDetailsV4(StringBuilder itemDetailSb, String bizType, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, Map<String, String> lightRepayPlanDetailsConfig, String assetBank, boolean twentyFourTrialGray, String assetId) {
        if (BizTypeCode.isHbImpRest(bizType)) {
            // 备用金处理
            itemDetailSb.append("本金￥").append(repayPlanInfo.getPrincipal()).append("+ 利息￥").append(MoneyUtil.fenInteger2YuanBigDecimal(each.getPreferential()).toString());
        } else if (lightRepayPlanDetailsConfig.get(assetBank) != null) {
            // 轻资产处理
            itemDetailSb.append(lightRepayPlanDetailsConfig.get(assetBank).replace(RepaymentConstant.PRINCIPAL, repayPlanInfo.getPrincipal()).replace(RepaymentConstant.FEE, repayPlanInfo.getFee()).replace(RepaymentConstant.WARRANTY_FEE, repayPlanInfo.getWarrantyFee() != null ? repayPlanInfo.getWarrantyFee() : "0").replace(RepaymentConstant.MERCHANT_FEE, repayPlanInfo.getMerchantFee() != null ? repayPlanInfo.getMerchantFee() : "0"));
        } else {
            // 重资产还款计划处理
            Map<String, HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig = configs.getHeavyRepayPlanDetailsConfig();
            if (Objects.nonNull(heavyRepayPlanDetailsConfig) && assetBankConfigService.heavyAssetBank(assetBank)) {
                newBuildHeavyRepayPlansByConf(itemDetailSb, repayPlanInfo, each, assetBank, twentyFourTrialGray, heavyRepayPlanDetailsConfig, assetId);
            } else {
                oldBuildHeavyRepayPlans(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray);
            }
        }
    }

    /**
     * 根据配置内容构建重资产还款计划展示信息（新版本）
     * <p>
     * 该方法基于配置化的方式构建还款计划的详细信息字符串，支持不同资方的个性化展示需求。
     * 相比老版本（oldBuildHeavyRepayPlans），本方法通过外部配置控制展示格式，提升了灵活性和可维护性，
     * 遵循<b>开放封闭原则（OCP）</b>：新增资方配置无需修改代码，仅需添加配置即可。
     * </p>
     *
     * <p><b>主要逻辑：</b></p>
     * <ol>
     *   <li>根据资金包ID（assetId）优先匹配配置，无匹配则根据资方银行代码（assetBank）查找配置</li>
     *   <li>如果资方和资金包都没有专属配置，则使用默认配置（HbloandealConstants.DEFAULT）</li>
     *   <li>根据配置标志（heavyRepayPlanFeeMerge）决定费项展示模式：
     *       <ul>
     *         <li>费项合并展示：本金 + 总息费（利息+担保费+AMC费）- 适用于24定价超标用户</li>
     *         <li>费项分开展示：本金 + 利息 + 担保费 + AMC费 - 默认展示模式</li>
     *       </ul>
     *   </li>
     *   <li>发生任何异常时，自动降级到老版本逻辑（oldBuildHeavyRepayPlans）保证服务兜底</li>
     * </ol>
     *
     * <p><b>配置匹配优先级：</b></p>
     * <pre>
     * 资金包ID（assetId） > 资方代码（assetBank） > 默认配置（DEFAULT）
     * </pre>
     *
     * <p><b>配置示例：</b></p>
     * <pre>
     * // 费项分开展示配置
     * {
     *   "DEFAULT": {
     *     "principal": "本金￥#principal",
     *     "fee": "+ 利息￥#fee",
     *     "warrantyFee": "+ 担保费￥#warrantyFee",
     *     "amcFee": "+ 资产咨询顾问服务费￥#amcFee"
     *   }
     * }
     *
     * // 费项合并展示配置
     * {
     *   "ZSYH": {
     *     "principal": "本金￥#principal",
     *     "totalFee": "+ 息费￥#totalFee"
     *   }
     * }
     * </pre>
     *
     * @param itemDetailSb                还款计划详情字符串构建器，用于累积拼接各费项的展示文本
     * @param repayPlanInfo               还款计划信息，包含本金、利息、担保费、AMC费等已格式化的金额（以元为单位）
     * @param each                        单期还款详细信息（下游返回的原始数据），用于判断各费项金额是否大于0
     * @param assetBank                   资方银行代码，用于查找对应的展示配置（如"ZSYH"/"BJYH"等）
     * @param twentyFourTrialGray         24利率试算灰度标志，为true时不展示AMC费（24利率产品不包含AMC费）
     * @param heavyRepayPlanDetailsConfig 重资产还款计划展示配置Map，key为资方代码或资金包ID，value为对应的展示配置对象
     * @param assetId                     资金包ID，用于精确匹配特定资金包的展示配置
     * @see #feeMergeShow(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean, HeavyRepayPlanDetailsBo) 费项合并展示
     * @see #feeSeparateShow(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean, HeavyRepayPlanDetailsBo) 费项分开展示
     * @see #oldBuildHeavyRepayPlans(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean) 老版本硬编码逻辑（兜底）
     * @see HeavyRepayPlanDetailsBo 还款计划展示配置对象
     * @see RepaymentConstant 费项占位符常量定义
     */
    private void newBuildHeavyRepayPlansByConf(StringBuilder itemDetailSb, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, String assetBank, boolean twentyFourTrialGray, Map<String, HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig, String assetId) {
        try {
            // 1. 根据资方代码获取展示配置，优先使用资金包匹配，如果没有再根据资方匹配，还没有则取兜底
            HeavyRepayPlanDetailsBo repayDetail = heavyRepayPlanDetailsConfig.get(assetId);
            if (Objects.isNull(repayDetail)) {
                repayDetail = heavyRepayPlanDetailsConfig.get(assetBank);
            }
            if (Objects.isNull(repayDetail)) {
                // 2. 如果资方没有专属配置，降级使用默认配置
                repayDetail = heavyRepayPlanDetailsConfig.get(HbloandealConstants.DEFAULT);
            }

            // 3. 根据配置判断费项展示模式：合并展示 or 分开展示
            // 判断依据：totalFee 配置是否为空
            //   - totalFee 不为空：费项合并展示（调用 feeMergeShow）
            //   - totalFee 为空：费项分开展示（调用 feeSeparateShow）
            // 注意：不再使用 heavyRepayPlanFeeMerge 标志位判断，改为通过配置内容本身决定展示模式
            if (CollectionUtils.isNotEmpty(repayDetail.getTotalFee())) {
                // 费项合并展示：根据 totalFee 配置，将多个费项灵活组合展示
                feeMergeShow(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray, repayDetail);
            } else {
                // 费项分开展示：按照 fee、warrantyFee、amcFee 配置，分别独立展示各费项
                feeSeparateShow(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray, repayDetail);
            }
        } catch (Exception e) {
            // 4. 异常兜底：任何异常都降级到老版本硬编码逻辑，保证服务可用性
            log.error("重资产构建还款计划展示信息异常", e);
            oldBuildHeavyRepayPlans(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray);
        }
    }

    /**
     * 重资产还款计划费项合并展示（新版本 - 支持灵活配置）
     * <p>
     * 本方法将还款计划中的多个费项按照配置灵活组合展示，支持将利息、担保费、AMC费等任意组合为一个或多个展示项。
     * 主要应用于<b>24利率定价超标用户</b>场景，通过配置化方式灵活控制费项的组合与展示，避免向用户透露敏感的费项明细。
     * 此设计遵循<b>开放封闭原则（OCP）</b>和<b>单一职责原则（SRP）</b>：通过配置扩展新的展示方式，无需修改代码。
     * </p>
     *
     * <p><b>展示格式示例：</b></p>
     * <pre>
     * 本金￥2000.00 + 总息费￥260.00
     * 本金￥2000.00 + 利息￥180.00 + 其他费用￥80.00
     * </pre>
     * 展示内容完全由配置决定，支持多种组合方式
     *
     * <p><b>核心逻辑：</b></p>
     * <ol>
     *   <li>校验配置完整性：检查 principal 配置项是否存在，缺失时降级到老版本逻辑</li>
     *   <li>处理本金：替换 #principal 占位符，拼接本金展示文本</li>
     *   <li>处理费项列表：遍历 totalFee 配置列表，每个 FeeDetails 定义一个展示项</li>
     *   <li>对每个展示项调用 appendFeeItem 方法，根据 feeList 配置累加对应费项金额</li>
     *   <li>仅当累加金额 > 0 时才拼接该展示项的描述文本和金额</li>
     * </ol>
     *
     * <p><b>配置示例：</b></p>
     * <pre>
     * {
     *   "ZSYH": {
     *     "principal": "本金￥#principal",
     *     "totalFee": [
     *       {
     *         "feeDescription": "+ 总息费￥",
     *         "feeList": ["#fee", "#warrantyFee", "#amcFee"]  // 三项合并为总息费
     *       }
     *     ]
     *   },
     *   "BJYH": {
     *     "principal": "本金￥#principal",
     *     "totalFee": [
     *       {
     *         "feeDescription": "+ 利息￥",
     *         "feeList": ["#fee"]  // 单独展示利息
     *       },
     *       {
     *         "feeDescription": "+ 其他费用￥",
     *         "feeList": ["#warrantyFee", "#amcFee"]  // 担保费和AMC费合并
     *       }
     *     ]
     *   }
     * }
     * </pre>
     *
     * <p><b>新旧版本对比：</b></p>
     * <ul>
     *   <li><b>旧版本：</b>固定将所有费项（利息+担保费+AMC费）合并为一个"总息费"展示</li>
     *   <li><b>新版本：</b>支持通过 totalFee 数组配置任意数量的展示项，每个展示项可包含任意费项组合</li>
     *   <li><b>优势：</b>更灵活，可根据不同资方需求配置不同的费项组合展示方式，无需修改代码</li>
     * </ul>
     *
     * <p><b>适用场景：</b></p>
     * <ul>
     *   <li>24利率定价超标用户：通过配置隐藏费项明细，降低监管风险</li>
     *   <li>不同资方的差异化展示需求：如某些资方要求分组展示，某些要求全部合并</li>
     *   <li>灵活的费项组合策略：支持"利息+担保费"、"全部费项"、"单独展示"等多种组合</li>
     * </ul>
     *
     * <p><b>降级策略：</b></p>
     * <ul>
     *   <li>当 principal 配置缺失时，降级到 oldBuildHeavyRepayPlans（老版本硬编码逻辑）</li>
     *   <li>当 totalFee 配置为空时，也降级到 oldBuildHeavyRepayPlans，确保服务可用性</li>
     * </ul>
     *
     * @param itemDetailSb        还款计划详情字符串构建器，用于累积拼接各费项的展示文本
     * @param repayPlanInfo       还款计划信息，包含本金、利息、担保费、AMC费等已格式化的金额（以元为单位）
     * @param each                单期还款详细信息（下游返回的原始数据），包含各费项的原始金额（单位：分）
     * @param twentyFourTrialGray 24利率试算灰度标志，为 true 时不将 AMC费计入任何费项（24利率产品不包含AMC费）
     * @param repayDetail         配置的还款信息，包含 principal（本金模板）和 totalFee（费项展示配置列表）
     * @see #appendFeeItem(StringBuilder, HeavyRepayPlanDetailsBo.FeeDetails, RepayPlanBo, boolean) 费项累加与拼接方法
     * @see #oldBuildHeavyRepayPlans(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean) 降级兜底方法
     * @see RepaymentConstant#PRINCIPAL 本金占位符常量
     * @see RepaymentConstant#FEE 利息费项标识
     * @see RepaymentConstant#WARRANTY_FEE 担保费费项标识
     * @see RepaymentConstant#AMC_FEE AMC费费项标识
     * @see HeavyRepayPlanDetailsBo.FeeDetails 费项展示配置详情（包含描述和费项列表）
     */
    private void feeMergeShow(StringBuilder itemDetailSb, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, boolean twentyFourTrialGray, HeavyRepayPlanDetailsBo repayDetail) {
        // 1. 校验配置完整性：本金配置为必填项，缺失时降级到老版本硬编码逻辑
        if (Objects.isNull(repayDetail) || StringUtils.isBlank(repayDetail.getPrincipal())) {
            oldBuildHeavyRepayPlans(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray);
        } else {
            // 2. 处理本金：替换 #principal 占位符为实际本金金额，拼接到结果字符串
            String principal = repayDetail.getPrincipal().replace(RepaymentConstant.PRINCIPAL, repayPlanInfo.getPrincipal());
            itemDetailSb.append(principal);

            // 3. 处理费项列表：获取 totalFee 配置，遍历每个展示项
            // totalFee 是一个列表，每个元素 FeeDetails 定义一个展示项（如"总息费"、"其他费用"等）
            // 如果 totalFee 为空，说明配置异常，降级到老版本逻辑
            List<HeavyRepayPlanDetailsBo.FeeDetails> feeDetails = repayDetail.getTotalFee();
            if (CollectionUtils.isEmpty(feeDetails)) {
                oldBuildHeavyRepayPlans(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray);
            }
            // 4. 遍历费项展示配置列表，对每个展示项调用 appendFeeItem 进行累加和拼接
            // appendFeeItem 会根据 FeeDetails.feeList 配置，累加相应的费项金额并拼接展示文本
            feeDetails.forEach(feeDetail -> appendFeeItem(itemDetailSb, feeDetail, each, twentyFourTrialGray));
        }
    }

    /**
     * 追加单个费项展示信息（费项累加与拼接）
     * <p>
     * 本方法根据配置的费项列表（feeList），从还款计划原始数据中累加对应的费项金额，
     * 并按照配置的描述文本（feeDescription）拼接展示字符串。
     * 此方法被 feeMergeShow 调用，是费项合并展示的核心工具方法。
     * 遵循<b>单一职责原则（SRP）</b>：专注于单个展示项的金额累加与文本拼接。
     * </p>
     *
     * <p><b>核心逻辑：</b></p>
     * <ol>
     *   <li>获取配置的费项列表（feeList），确定需要累加哪些费项</li>
     *   <li>遍历费项列表，根据费项标识（#fee、#warrantyFee、#amcFee）累加对应金额：
     *       <ul>
     *         <li>利息（#fee）：无条件累加 each.getFee()</li>
     *         <li>担保费（#warrantyFee）：无条件累加 each.getWarrantyFee()</li>
     *         <li>AMC费（#amcFee）：仅当 twentyFourTrialGray 为 false 时累加 each.getAmcFee()</li>
     *       </ul>
     *   </li>
     *   <li>如果累加结果 > 0，则拼接展示文本：描述 + 金额（分转元）</li>
     *   <li>如果累加结果 = 0，则不拼接任何内容（避免展示"费用￥0.00"）</li>
     * </ol>
     *
     * <p><b>配置示例与处理过程：</b></p>
     * <pre>
     * 配置示例1 - 三项合并：
     * {
     *   "feeDescription": "+ 总息费￥",
     *   "feeList": ["#fee", "#warrantyFee", "#amcFee"]
     * }
     * 处理：累加 利息(180分) + 担保费(50分) + AMC费(30分) = 260分 → 拼接 "+ 总息费￥2.60"
     *
     * 配置示例2 - 单独展示利息：
     * {
     *   "feeDescription": "+ 利息￥",
     *   "feeList": ["#fee"]
     * }
     * 处理：仅累加 利息(180分) = 180分 → 拼接 "+ 利息￥1.80"
     *
     * 配置示例3 - 担保费+AMC费组合：
     * {
     *   "feeDescription": "+ 其他费用￥",
     *   "feeList": ["#warrantyFee", "#amcFee"]
     * }
     * 处理：累加 担保费(50分) + AMC费(30分) = 80分 → 拼接 "+ 其他费用￥0.80"
     * </pre>
     *
     * <p><b>24灰度特殊处理：</b></p>
     * 当 twentyFourTrialGray = true 时，即使 feeList 包含 #amcFee，也不会累加 AMC费金额。
     * 原因：24利率产品不包含AMC费，需要从展示中完全隐藏。
     *
     * <p><b>金额为0的处理：</b></p>
     * 如果某个费项在原始数据中为 0 或 null，则不计入累加。
     * 如果所有费项累加后总和为 0，则本方法不拼接任何内容到 itemDetailSb，避免显示无意义的"￥0.00"。
     *
     * @param itemDetailSb        还款计划详情字符串构建器，用于累积拼接展示文本（入参和出参）
     * @param feeDetail           费项展示配置详情，包含：
     *                            - feeDescription：展示描述文本（如"+ 总息费￥"）
     *                            - feeList：需要累加的费项标识列表（如 ["#fee", "#warrantyFee"]）
     * @param each                单期还款详细信息（下游返回的原始数据），包含各费项的原始金额（单位：分）：
     *                            - fee：利息金额（分）
     *                            - warrantyFee：担保费金额（分）
     *                            - amcFee：AMC费金额（分）
     * @param twentyFourTrialGray 24利率试算灰度标志，为 true 时忽略 AMC费（即使 feeList 包含 #amcFee）
     * @see RepaymentConstant#FEE 利息费项标识常量
     * @see RepaymentConstant#WARRANTY_FEE 担保费费项标识常量
     * @see RepaymentConstant#AMC_FEE AMC费费项标识常量
     * @see HeavyRepayPlanDetailsBo.FeeDetails 费项展示配置详情对象
     * @see MoneyUtil#fenInteger2YuanBigDecimal(Integer) 金额单位转换工具（分→元）
     */
    private void appendFeeItem(StringBuilder itemDetailSb, HeavyRepayPlanDetailsBo.FeeDetails feeDetail, RepayPlanBo each, boolean twentyFourTrialGray) {
        List<String> feeList = feeDetail.getFeeList();
        int itemTotalFee = 0;
        // 利息处理
        if (feeList.contains(RepaymentConstant.FEE)) {
            itemTotalFee += LPUtils.nvl(each.getFee(), 0);
        }
        // 担保费处理
        if (feeList.contains(RepaymentConstant.WARRANTY_FEE)) {
            itemTotalFee += LPUtils.nvl(each.getWarrantyFee(), 0);
        }
        // amc费用处理
        if (feeList.contains(RepaymentConstant.AMC_FEE) && BooleanUtils.isNotTrue(twentyFourTrialGray)) {
            itemTotalFee += LPUtils.nvl(each.getAmcFee(), 0);
        }
        if (itemTotalFee > 0) {
            itemDetailSb.append(feeDetail.getFeeDescription()).append(MoneyUtil.fenInteger2YuanBigDecimal(itemTotalFee).toString());
        }
    }

    /**
     * 重资产还款计划费项分开展示
     * <p>
     * 本方法按照<b>透明化原则</b>，将还款计划中的各个费项（本金、利息、担保费、AMC费）分别独立展示，
     * 让用户清晰了解每期还款的具体构成。这是重资产还款计划的<b>默认展示模式</b>。
     * 此设计遵循<b>单一职责原则（SRP）</b>：专注处理费项分开展示的单一职责。
     * </p>
     *
     * <p><b>展示格式：</b></p>
     * <pre>
     * 本金￥XXX + 利息￥YYY [+ 担保费￥ZZZ] [+ 资产咨询顾问服务费￥AAA]
     * </pre>
     * 其中，方括号内为可选项，根据费用金额和灰度标志决定是否展示。
     *
     * <p><b>核心逻辑：</b></p>
     * <ol>
     *   <li>校验配置完整性：检查 principal 和 fee 配置项是否存在（必填项）</li>
     *   <li>配置缺失时，降级使用老版本硬编码逻辑（oldBuildHeavyRepayPlans）</li>
     *   <li>按顺序处理各费项：
     *     <ul>
     *       <li><b>本金（必选）：</b>替换 #principal 占位符，拼接到结果字符串</li>
     *       <li><b>利息（必选）：</b>替换 #fee 占位符，拼接到结果字符串</li>
     *       <li><b>担保费（可选）：</b>仅当 warrantyFee > 0 且配置存在时，替换 #warrantyFee 占位符并拼接</li>
     *       <li><b>AMC费（可选）：</b>需同时满足以下条件才展示：
     *         <ol>
     *           <li>非24利率试算灰度用户（twentyFourTrialGray = false）</li>
     *           <li>AMC费金额 > 0</li>
     *           <li>配置项存在</li>
     *         </ol>
     *       </li>
     *     </ul>
     *   </li>
     * </ol>
     *
     * <p><b>配置示例：</b></p>
     * <pre>
     * {
     *   "DEFAULT": {
     *     "principal": "本金￥#principal",
     *     "fee": "+ 利息￥#fee",
     *     "warrantyFee": "+ 担保费￥#warrantyFee",
     *     "amcFee": "+ 资产咨询顾问服务费￥#amcFee"
     *   }
     * }
     *
     * <p><b>降级策略：</b></p>
     * 当配置缺失（principal 或 fee 为空）时，自动降级到 oldBuildHeavyRepayPlans 方法，
     * 使用硬编码格式保证服务可用性，体现<b>健壮性设计原则</b>。
     *
     * <p><b>24利率试算灰度说明：</b></p>
     * 24利率产品已将所有费用统一折算为综合年化利率，因此不再单独收取AMC费。
     * 当 twentyFourTrialGray = true 时，即使 amcFee > 0，也不展示该费项。
     *
     * @param itemDetailSb        还款计划详情字符串构建器，用于累积拼接各费项的展示文本
     * @param repayPlanInfo       还款计划信息，包含本金、利息、担保费、AMC费等已格式化的金额（以元为单位）
     * @param each                单期还款详细信息（下游返回的原始数据），包含各费项的原始金额（单位：分），用于判断费项是否大于0
     * @param twentyFourTrialGray 24利率试算灰度标志，为 true 时不展示 AMC费（24利率产品已统一折算利率，不单独收取AMC费）
     * @param repayDetail         配置的还款信息，包含 principal、fee、warrantyFee、amcFee 等配置项
     * @see #oldBuildHeavyRepayPlans(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean) 降级方法
     * @see RepaymentConstant#PRINCIPAL 本金占位符常量
     * @see RepaymentConstant#FEE 利息占位符常量
     * @see RepaymentConstant#WARRANTY_FEE 担保费占位符常量
     * @see RepaymentConstant#AMC_FEE AMC费占位符常量
     */
    private void feeSeparateShow(StringBuilder itemDetailSb, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, boolean twentyFourTrialGray, HeavyRepayPlanDetailsBo repayDetail) {

        // 1. 校验配置完整性：本金和利息配置为必填项，缺失时降级到老版本硬编码逻辑
        if (Objects.isNull(repayDetail) || StringUtils.isBlank(repayDetail.getPrincipal()) || StringUtils.isBlank(repayDetail.getFee())) {
            oldBuildHeavyRepayPlans(itemDetailSb, repayPlanInfo, each, twentyFourTrialGray);
        } else {
            // 2. 处理本金：替换配置模板中的"#principal"占位符，拼接到结果字符串
            String principal = repayDetail.getPrincipal().replace(RepaymentConstant.PRINCIPAL, repayPlanInfo.getPrincipal());
            itemDetailSb.append(principal);

            // 3. 处理利息：替换配置模板中的"#fee"占位符，拼接到结果字符串
            String fee = repayDetail.getFee().replace(RepaymentConstant.FEE, repayPlanInfo.getFee());
            itemDetailSb.append(fee);

            // 4. 处理担保费（可选项）：仅当担保费金额大于0时才展示
            int warrantyFee = Objects.nonNull(each.getWarrantyFee()) ? each.getWarrantyFee() : 0;
            if (warrantyFee > 0 && StringUtils.isNotBlank(repayDetail.getWarrantyFee())) {
                String warrantyFeeText = repayDetail.getWarrantyFee().replace(RepaymentConstant.WARRANTY_FEE, repayPlanInfo.getWarrantyFee());
                itemDetailSb.append(warrantyFeeText);
            }

            // 5. 处理AMC费（资产咨询顾问服务费）：
            //    ① 24利率试算灰度用户不展示AMC费（twentyFourTrialGray=true时排除）
            //    ② AMC费金额必须大于0才展示
            int amcFee = Objects.nonNull(each.getAmcFee()) ? each.getAmcFee() : 0;
            if (BooleanUtils.isNotTrue(twentyFourTrialGray) && amcFee > 0 && StringUtils.isNotBlank(repayDetail.getAmcFee())) {
                String amcFeeText = repayDetail.getAmcFee().replace(RepaymentConstant.AMC_FEE, repayPlanInfo.getAmcFee());
                itemDetailSb.append(amcFeeText);
            }
        }
    }

    /**
     * 构建重资产还款计划展示信息（老版本 - 硬编码逻辑）
     * <p>
     * 本方法是重资产还款计划的<b>兜底逻辑</b>，使用硬编码的展示格式构建还款详情字符串。
     * 当配置化方案（newBuildHeavyRepayPlansByConf 及其子方法）因配置缺失或异常而失败时，
     * 系统会降级调用此方法，确保服务始终可用，体现<b>高可用设计原则</b>。
     * </p>
     * <p><b>调用场景：</b></p>
     * <table border="1">
     *   <tr><th>调用来源</th><th>触发条件</th><th>原因</th></tr>
     *   <tr>
     *     <td>newBuildHeavyRepayPlansByConf</td>
     *     <td>配置读取异常</td>
     *     <td>配置服务异常或配置内容损坏，自动降级保证服务可用</td>
     *   </tr>
     *   <tr>
     *     <td>feeSeparateShow</td>
     *     <td>必填配置项缺失（principal 或 fee 为空）</td>
     *     <td>配置不完整，无法使用配置化逻辑，降级到硬编码格式</td>
     *   </tr>
     *   <tr>
     *     <td>itemDetailsV4</td>
     *     <td>heavyRepayPlanDetailsConfig 配置为空</td>
     *     <td>未启用配置化功能，直接使用老版本逻辑</td>
     *   </tr>
     * </table>
     *
     * <p><b>24利率试算灰度说明：</b></p>
     * 当 twentyFourTrialGray = true 时，即使 amcFee > 0，也不展示该费项。
     *
     * @param itemDetailSb        还款计划详情字符串构建器，用于累积拼接各费项的展示文本
     * @param repayPlanInfo       还款计划信息，包含本金、利息、担保费、AMC费等已格式化的金额（以元为单位）
     * @param each                单期还款详细信息（下游返回的原始数据），包含各费项的原始金额（单位：分），用于判断费项是否大于0
     * @param twentyFourTrialGray 24利率试算灰度标志，为 true 时不展示 AMC费（24利率产品已统一折算利率，不单独收取AMC费）
     * @see #newBuildHeavyRepayPlansByConf(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, String, boolean, Map, String) 新版本配置化逻辑（主要入口）
     * @see #feeSeparateShow(StringBuilder, RepayDetailBo.RepayPlanInfo, RepayPlanBo, boolean, HeavyRepayPlanDetailsBo) 降级调用者
     */
    private void oldBuildHeavyRepayPlans(StringBuilder itemDetailSb, RepayDetailBo.RepayPlanInfo repayPlanInfo, RepayPlanBo each, boolean twentyFourTrialGray) {
        // 重资产处理
        itemDetailSb.append("本金￥").append(repayPlanInfo.getPrincipal()).append("+ 利息￥").append(repayPlanInfo.getFee());
        if (each.getWarrantyFee() != null && each.getWarrantyFee() > 0) {
            itemDetailSb.append("+ 担保费￥").append(repayPlanInfo.getWarrantyFee());
        }
        if (BooleanUtils.isNotTrue(twentyFourTrialGray) && each.getAmcFee() != null && each.getAmcFee() > 0) {
            // 如果当前只能展示24，则不展示资产咨询顾问服务费
            itemDetailSb.append("+ 资产咨询顾问服务费￥").append(repayPlanInfo.getAmcFee());
        }
    }

}
