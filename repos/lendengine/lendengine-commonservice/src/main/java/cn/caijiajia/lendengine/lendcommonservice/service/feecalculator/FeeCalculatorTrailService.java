package cn.caijiajia.lendengine.lendcommonservice.service.feecalculator;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.lendengine.client.delegator.LoanRpc;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LELoanProxyMethodSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.loantrial.LendTrialReq;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.loantrial.LendTrialResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loan.feignclient.bo.BankCategoryConfig;
import cn.caijiajia.loan.feignclient.bo.LendingTrialProxyBaseInfo;
import cn.caijiajia.loan.feignclient.bo.StageFeeRate;
import cn.caijiajia.loan.feignclient.service.BillDateProxyService;
import cn.caijiajia.loan.feignclient.util.CjjClientPreconditions;
import cn.caijiajia.loan.utils.NumberArithmeticUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.feignclient.BillDayClient;
import cn.sunline.feignclient.model.tnq.TNQBillDayReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillDayRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.productconfig.feignclient.constants.ProductConstants.REPAYMETHOD_CALCULATIONMETHODENUM;

/**
 * @author zengxiaojie
 */
@Component
public class FeeCalculatorTrailService {

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private ProductMappingService productMappingService;

    @Autowired
    private LoanWrapperService loanWrapperService;

    @Autowired
    private BillDayClient billDayClient;

    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;

    private static final String LIGHT_FLAG = "light";

    private static final String HEAVY_FLAG = "heavy";

    @Autowired
    private LoanRpc loanRpc;


    /**
     * 1. 老版本借款路由输入项获取使用
     * 2 单独的「获取优惠券」接口使用
     *
     * @deprecated 已弃用 - 请使用 LoanCoreTrialService.trial() 替代
     * @see cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService#trial
     */
    @Deprecated
    public LoanTrialResp loanTrial(LoanTrialReq loanTrialReq) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.FEE_CALCULATORTRAIL_SWITCH, loanTrialReq.getUid(), lcConfigs.getLoanServiceProxySwitch())) {
            validate(loanTrialReq);
            LendTrialReq lendTrialReq = buildLendTrialReq(loanTrialReq);
            LendTrialResp lendTrialResp = lendTrial(lendTrialReq);
            return buildLoanTrialResp(lendTrialResp);
        }
        return loanRpc.loanTrial(loanTrialReq);
    }


    /**
     * 1. 老版本借款路由输入项获取使用
     * 2 单独的「获取优惠券」接口使用
     *
     * @deprecated 已弃用
     */
    @Deprecated
    public LendTrialResp lendTrial(LendTrialReq lendTrialReq) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.FEE_CALCULATORTRAIL_SWITCH, lendTrialReq.getUid(), lcConfigs.getLoanServiceProxySwitch())) {
            validate(lendTrialReq);
            // 是否包含轻资产
            boolean containLightAsset = isContainLightAsset(lendTrialReq);
            // 试算
            return lendTrialNew(lendTrialReq, containLightAsset);
        }
        return loanRpc.lendTrial(lendTrialReq);
    }

    /**
     * 1. 老流程借款确认满减券专用
     * 2. 老流程还享花入口重置分期
     *
     * @deprecated 已弃用
     */
    @Deprecated
    public cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp lendTrialV2(LoanTrialReq loanTrialReq){
        LendTrialReq lendTrialReq = buildLendTrialReq(loanTrialReq);
        validate(lendTrialReq);
        return lendTrialNew(lendTrialReq);
    }



    /**************************** loan试算请求 ***********************/

    private void validate(LoanTrialReq loanTrialReq) {
        if (loanTrialReq.getBusinessType() == BusinessTypeEnum.ENJOY_PAY) {
            CjjClientPreconditions.notNull(loanTrialReq.getProduct(), "产品不能为空");
        }
        if (loanTrialReq.getCoupon() != null) {
            Coupon coupon = loanTrialReq.getCoupon();
            CjjClientPreconditions.notNull(coupon.getCouponTypeEnum(), "优惠券类型不能为空");
        }
    }

    /**
     * 构造loanTrialReq请求对象
     * @param loanTrialReq
     * @return
     */
    private LendTrialReq buildLendTrialReq(LoanTrialReq loanTrialReq) {
        LendTrialReq lendTrialReq = new LendTrialReq();
        lendTrialReq.setUid(loanTrialReq.getUid());
        lendTrialReq.setTotalStage(loanTrialReq.getTotalStage());
        lendTrialReq.setProduct(loanTrialReq.getProduct());
        lendTrialReq.setCoupon(loanTrialReq.getCoupon());
        lendTrialReq.setBusinessType(loanTrialReq.getBusinessType());

        LendTrialReq.LendDetail lendDetail = new LendTrialReq.LendDetail();
        lendDetail.setBank(loanTrialReq.getBank());
        lendDetail.setAssetId(loanTrialReq.getAssetId());
        lendDetail.setPrincipal(loanTrialReq.getPrincipal());
        lendTrialReq.setLendDetail(Lists.newArrayList(lendDetail));
        lendTrialReq.setLendDate(loanTrialReq.getLendDate());
        return lendTrialReq;
    }

    /**
     * 封装试算返回
     * @param lendTrialResp
     * @return
     */
    private LoanTrialResp buildLoanTrialResp(LendTrialResp lendTrialResp) {
        LoanTrialResp loanTrialResp = new LoanTrialResp();
        LendTrialResp.LendBank lendBank = lendTrialResp.getLendBanks().get(0);
        loanTrialResp.setFeeRate(lendBank.getFeeRate());
        loanTrialResp.setOriginFeeRate(lendBank.getOriginFeeRate());
        loanTrialResp.setCalculationMethod(lendBank.getCalcMethod());
        loanTrialResp.setCalculationIRR(lendTrialResp.getCalculationIRR());
        loanTrialResp.setMonthFeeRate(lendTrialResp.getMonthFeeRate());
        loanTrialResp.setCustomerIRR(lendTrialResp.getAnnualFeeRate());
        loanTrialResp.setDiscountAmount(lendTrialResp.getDiscountAmount());
        loanTrialResp.setTotalCutInterestRates(lendTrialResp.getTotalCutInterestRates());

        List<cn.caijiajia.productconfig.common.resp.LendTrialResp> trialPlans = getLendTrialResp(lendTrialResp);
        loanTrialResp.setTrialPlans(trialPlans);

        if (lendTrialResp.getBillDateResp() != null) {
            LoanTrialResp.BillDateResp billDateResp = new LoanTrialResp.BillDateResp();
            billDateResp.setOutAccountDate(lendTrialResp.getBillDateResp().getOutAccountDate());
            billDateResp.setRepaymentDate(lendTrialResp.getBillDateResp().getRepaymentDate());
            loanTrialResp.setBillDateResp(billDateResp);
        }
        return loanTrialResp;
    }

    /**
     * 封装试算分期计划
     * @param lendTrialResp
     * @return
     */
    private List<cn.caijiajia.productconfig.common.resp.LendTrialResp> getLendTrialResp(LendTrialResp lendTrialResp) {
        List<cn.caijiajia.productconfig.common.resp.LendTrialResp> trialPlans = Lists.newArrayList();

        lendTrialResp.getTrialPlans().forEach(trial -> {
            cn.caijiajia.productconfig.common.resp.LendTrialResp resp = new cn.caijiajia.productconfig.common.resp.LendTrialResp();
            resp.setPrincipal(trial.getPrincipal());
            resp.setInterest(trial.getFee());
            resp.setTotalAmt(trial.getTotalAmount());
            resp.setStage(trial.getStageNo());
            resp.setRepayDate(new DateTime(trial.getRepaymentDate()).toString("yyyy-MM-dd"));
            resp.setRepayDay(trial.getRepaymentDate());
            resp.setOriginalFee(trial.getOriginalFee());
            resp.setOriginalWarrantyFee(trial.getOriginalWarrantyFee());
            resp.setWarrantyFee(trial.getWarrantyFee());
            resp.setFee(trial.getFee());
            resp.setOriginalPrincipal(trial.getOriginalPrincipal());
            resp.setDeductAmount(
                    ObjectUtils.defaultIfNull(trial.getOriginalFee(), 0) -
                            ObjectUtils.defaultIfNull(trial.getFee(), 0) +
                            ObjectUtils.defaultIfNull(trial.getOriginalWarrantyFee(), 0) -
                            ObjectUtils.defaultIfNull(trial.getWarrantyFee(), 0));
            resp.setCutInterestRates(trial.getCutInterestRates());
            trialPlans.add(resp);
        });
        return trialPlans;
    }

    /**************************** lend试算请求 ***********************/

    /**
     * 1、前置校验
     *
     * @param lendTrialReq
     */
    private void validate(LendTrialReq lendTrialReq) {
        if (lendTrialReq.getBusinessType() == BusinessTypeEnum.ENJOY_PAY) {
            CjjClientPreconditions.notNull(lendTrialReq.getProduct(), "产品不能为空");
        }
        // 拆分放款，不支持优惠券
        if (splitLend(lendTrialReq)) {
            CjjClientPreconditions.isNull(lendTrialReq.getCoupon(), "拆分放款不支持优惠券！");
        }
    }

    /**
     * 判断是否拆分放款：传进来的资方List判断
     *
     * @param lendTrialReq
     * @return
     */
    private boolean splitLend(LendTrialReq lendTrialReq) {
        List<LendTrialReq.LendDetail> lendDetail = lendTrialReq.getLendDetail();
        if (CollectionUtils.isNotEmpty(lendDetail)) {
            return lendDetail.size() > 1;
        }
        return false;
    }

    /**
     * 2、判断是否包含轻资产
     *
     * @param lendTrialReq
     * @return
     */
    private boolean isContainLightAsset(LendTrialReq lendTrialReq) {
        boolean containLightAsset = containsAsset(lendTrialReq.getLendDetail(), LIGHT_FLAG);
        boolean containHeavyAsset = containsAsset(lendTrialReq.getLendDetail(), HEAVY_FLAG);
        if (containHeavyAsset && containLightAsset) {
            throw new CjjClientException(ErrorRspCode.LOAN_TRIAL_ERROR.getCode(),
                    ErrorRspCode.LOAN_TRIAL_ERROR.getMsg() + "uid: " + lendTrialReq.getUid());
        }
        return containLightAsset;
    }

    private boolean containsAsset(List<LendTrialReq.LendDetail> lendDetailList, String bankFlag) {
        BankCategoryConfig bankCategoryConfig = lcConfigs.getBankCategoryConfig();
        if (bankCategoryConfig == null) {
            return false;
        }
        List<String> configAssetBanks = HEAVY_FLAG.equals(bankFlag) ? bankCategoryConfig.getHeavyAssetBanks() : bankCategoryConfig.getLightAssetBanks();
        return lendDetailList.stream().anyMatch(lendDetail -> configAssetBanks.contains(lendDetail.getBank()));
    }


    /**
     * 1. 老版本借款路由输入项获取使用
     * 2 单独的「获取优惠券」接口使用
     *
     * @deprecated 已弃用
     */
    @Deprecated
    public LendTrialResp lendTrialNew(LendTrialReq lendTrialReq, boolean containLightAsset) {
        // 将放款明细构造一个map结构，key:bank value:LendingTrialProxyBaseInfo
        Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos = getStringLendingTrialBaseInfoMapNew(lendTrialReq);
        // 构造试算请求
        cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq = getLoanTrialReq(lendTrialReq, lendingTrialBaseInfos);
        // 调用试算
        cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp loanTrialResp = callFeeCalculatorLoanTrailNew(loanTrialReq);
        // 将试算结构封装返回
        LendTrialResp lendTrialResp = convertLendTrialResp(loanTrialResp, lendTrialReq, lendingTrialBaseInfos, loanTrialReq, containLightAsset);
        return lendTrialResp;
    }

    /**
     * 1. 老流程还享花入口重置分期
     *
     * @deprecated 已弃用
     */
    @Deprecated
    public cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp lendTrialNew(LendTrialReq lendTrialReq){
        // 将放款明细构造一个map结构，key:bank value:LendingTrialProxyBaseInfo
        Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos = getStringLendingTrialBaseInfoMapNew(lendTrialReq);
        // 构造试算请求
        cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq = getLoanTrialReq(lendTrialReq, lendingTrialBaseInfos);
        return callFeeCalculatorLoanTrailNew(loanTrialReq);
    }



    /**
     * 封装为Map结构，key:bank  value:LendingTrialProxyBaseInfo试算请求类型
     *
     * @param lendTrialReq
     * @return
     */
    private Map<String, LendingTrialProxyBaseInfo> getStringLendingTrialBaseInfoMapNew(LendTrialReq lendTrialReq) {
        Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos = Maps.newHashMap();
        for (LendTrialReq.LendDetail lendDetail : lendTrialReq.getLendDetail()) {
            LendingTrialProxyBaseInfo lendingTrialBaseInfo = initLendingTrialBaseInfoNew(lendTrialReq);
            lendingTrialBaseInfos.put(lendDetail.getBank(), lendingTrialBaseInfo);
        }
        return lendingTrialBaseInfos;
    }

    /**
     * 4、构造试算请求
     *
     * @param lendTrialReq
     * @param lendingTrialBaseInfos
     * @return
     */
    private cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq getLoanTrialReq(LendTrialReq lendTrialReq, Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos) {
        LendingTrialProxyBaseInfo lendingTrialBaseInfo = lendingTrialBaseInfos.get(lendTrialReq.getLendDetail().get(0).getBank());
        cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq = new cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq();
        loanTrialReq.setUid(lendTrialReq.getUid());
        loanTrialReq.setPrincipal(lendTrialReq.getLendDetail().get(0).getPrincipal());
        loanTrialReq.setBusinessType(lendTrialReq.getBusinessType().name());
        getProductInfo(loanTrialReq, lendTrialReq.getBusinessType(), Optional.ofNullable(lendTrialReq.getProduct()).map(ProductEnum::name).orElse(null), lendTrialReq.getTotalStage());
        loanTrialReq.setLendDate(lendTrialReq.getLendDate() == null ? new Date() : lendTrialReq.getLendDate());
        loanTrialReq.setAnnualFeeRate(lendingTrialBaseInfo.getAnnualFeeRate() == null ? null : NumberArithmeticUtils.divide100(lendingTrialBaseInfo.getAnnualFeeRate()));
        loanTrialReq.setBank(lendTrialReq.getLendDetail().get(0).getBank());
        loanTrialReq.setAssetId(lendTrialReq.getLendDetail().get(0).getAssetId());
        loanTrialReq.setTotalStage(lendTrialReq.getTotalStage());
        loanTrialReq.setCoupon(lendTrialReq.getCoupon());
        buildTNQBillDay(loanTrialReq, lendTrialReq.getUid(), loanTrialReq.getProductGroupCd());
        return loanTrialReq;
    }

    private LendingTrialProxyBaseInfo initLendingTrialBaseInfoNew(LendTrialReq lendTrialReq) {
        LendingTrialProxyBaseInfo lendingTrialBaseInfo = new LendingTrialProxyBaseInfo();
        ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(lendTrialReq.getBusinessType());
        if (productGroupMapping == null) {
            throw new CjjClientException(cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getCode(), cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getMsg());
        }
        ProductMapping productMapping = productMappingService.mapByProductOrBusinessType(productGroupMapping, lendTrialReq.getBusinessType(), Optional.ofNullable(lendTrialReq.getProduct()).map(ProductEnum::name).orElse(null));
        if (productMapping == null && org.apache.commons.collections.CollectionUtils.isEmpty(productMapping.getSubMappings())) {
            throw new CjjClientException(cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_NOT_EXIST.getCode(), cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_NOT_EXIST.getMsg());
        }
        ProductSubMapping productSubMapping = productMappingService.mapByStage(productMapping, lendTrialReq.getTotalStage());
        lendingTrialBaseInfo.setProductId(StringUtils.isBlank(productMapping.getProductId()) ? null : Integer.valueOf(productMapping.getProductId()));
        lendingTrialBaseInfo.setGroupId(StringUtils.isBlank(productSubMapping.getGroupId()) ? null : Integer.valueOf(productSubMapping.getGroupId()));

        StageFeeRate stageFeeRate = this.initFeeRate(lendingTrialBaseInfo.getProductId(), lendingTrialBaseInfo.getGroupId(),
                lendTrialReq.getUid(), Optional.ofNullable(lendTrialReq.getBusinessType()).map(BusinessTypeEnum::name).orElse(null),
                Optional.ofNullable(lendTrialReq.getProduct()).map(ProductEnum::name).orElse(null), lendTrialReq.getTotalStage());
        BigDecimal multiple = this.getMultipleFrom(stageFeeRate);
        BigDecimal feeRate = stageFeeRate.getFeeRate();
        BigDecimal annualFeeRate = stageFeeRate.getAnnualFeeRate();
        CalculationMethodEnum calculationMethod = getCalculationMethodEnum(productMapping.getProductCd(), productSubMapping.getProductSubCd());
        lendingTrialBaseInfo.setCalculationMethod(calculationMethod == null ? null : calculationMethod.toString());
        lendingTrialBaseInfo.setMultiple(multiple);
        lendingTrialBaseInfo.setFeeRate(feeRate);
        lendingTrialBaseInfo.setAnnualFeeRate(annualFeeRate);

        return lendingTrialBaseInfo;
    }

    /**
     * 查询用户费率
     *
     * @return
     */
    public StageFeeRate initFeeRate(Integer productId, Integer groupId, String uid, String businessType, String product, Integer stage) {
        List<AccountQueryResp> accountQueryResp = loanWrapperService.queryAccounts(AccountQueryReq.builder()
                .uid(uid).businessTypes(Arrays.asList(businessType))
                .product(product).stage(stage).build());
        CjjClientPreconditions.checkArgument(CollectionUtils.isNotEmpty(accountQueryResp), "无对应费率");
        List<JSONObject> feeRateInfoList;
        if (CollectionUtils.isNotEmpty(accountQueryResp.get(0).getFeeRateInfoList())
                && accountQueryResp.get(0).getFeeRateInfoList().size() == 1) {
            feeRateInfoList = accountQueryResp.get(0).getFeeRateInfoList();
        } else {
            feeRateInfoList = accountQueryResp.get(0).getFeeRateInfoList().stream().filter(item ->
                    productId.equals(item.getInteger("productId")) && groupId.equals(item.getIntValue("groupId"))).collect(Collectors.toList());
        }
        CjjClientPreconditions.checkArgument(CollectionUtils.isNotEmpty(feeRateInfoList), "无对应费率");
        StageFeeRate stageFeeRate = JSON.parseObject(feeRateInfoList.get(0).toJSONString(), new TypeReference<StageFeeRate>() {
        }, new Feature[0]);
        stageFeeRate.afterAnnualFeeRateSet();
        return stageFeeRate;
    }

    public void buildTNQBillDay(cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq, String uid, String productGroupCd) {
        // 判断账单制还是分期制
        boolean isBill = LoanWrapperService.isBillOrder(loanTrialReq.getBusinessType());
        if (isBill) {
            TNQBillDayRespFeign tnqBillDayResp = getTNQBillDay(uid, productGroupCd);
            AccountConfig accountConfig = AccountConfig.builder().outAccountDay(tnqBillDayResp.getStmtDay()).repayDay(tnqBillDayResp.getPmtDay()).build();
            loanTrialReq.setAccountConfig(accountConfig);
        }
    }

    /**************************** 试算请求 ***********************/

    /**
     * 试算接口调用
     * <p>
     * 老版本当前活跃的主流程
     *
     * @deprecated 已弃用
     */
    @Deprecated
    public cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp callFeeCalculatorLoanTrailNew(cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq) {
        try {
            loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL.name());
            return loanTrialFeignClient.getLoanTrial(loanTrialReq);
        } catch (Exception e) {
            throw new CjjClientException(cn.caijiajia.loan.feignclient.constant.ErrorRspCode.ERR_CALL_LEND_TRIAL.getCode(),
                    cn.caijiajia.loan.feignclient.constant.ErrorRspCode.ERR_CALL_LEND_TRIAL.getMsg(), e);
        }
    }

    /**
     * 将试算返回封装返回
     *
     * @param loanTrialResp
     * @param lendTrialReq
     * @param lendingTrialBaseInfos1
     * @param loanTrialReq
     * @param containLightAsset
     * @return
     */
    private LendTrialResp convertLendTrialResp(cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp loanTrialResp, LendTrialReq lendTrialReq, Map<String,
            LendingTrialProxyBaseInfo> lendingTrialBaseInfos1,
                                               cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq, boolean containLightAsset) {
        LendTrialResp lendTrialResp = LendTrialResp.builder()
                .annualFeeRate(loanTrialResp.getAnnualFeeRate())
                .discountAmount(loanTrialResp.getDiscountAmount())
                .calculationIRR(NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED))
                .monthFeeRate(NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED))
                .repaymentTot(NumberArithmeticUtils.safeAdd(loanTrialResp.getTotalAmount(), loanTrialResp.getAdjustAmount()))
                .principal(loanTrialResp.getPrincipal()).fee(loanTrialResp.getTotalInterest())
                .totalCutInterestRates(loanTrialResp.getTotalCutInterestRates())
                .build();

        // 分期计划
        List<LendTrialResp.LendPlanTrial> lendPlanTrials = getLendPlanTrialsNew(loanTrialResp);
        lendTrialResp.setTrialPlans(lendPlanTrials);

        // 试算其他参数
        buildResultNew(lendTrialResp, lendTrialReq.getLendDetail(), lendingTrialBaseInfos1, loanTrialReq);

        // 试算资方信息
        List<LendTrialResp.LendBank> lendBanks = getLendBanks(lendTrialReq, lendingTrialBaseInfos1, loanTrialResp);
        lendTrialResp.setLendBanks(lendBanks);

        // 轻资产返回月手续费率特殊处理：拆分不返回，不拆分原样返回
        buildLightAssetTrialRespNew(lendTrialReq, containLightAsset, lendTrialResp);
        return lendTrialResp;
    }

    /**
     * 封装分期计划
     *
     * @param loanTrialResp
     * @return
     */
    private List<LendTrialResp.LendPlanTrial> getLendPlanTrialsNew(cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp loanTrialResp) {
        List<LendTrialResp.LendPlanTrial> trialPlans = Lists.newArrayList();
        loanTrialResp.getTrialStagePlans().forEach(trialPlan -> {
            LendTrialResp.LendPlanTrial lendPlanTrial = new LendTrialResp.LendPlanTrial();
            lendPlanTrial.setPrincipal(NumberArithmeticUtils.safeAdd(trialPlan.getAdjustPrincipal(), trialPlan.getPrincipal()));
            lendPlanTrial.setOriginalPrincipal(trialPlan.getOriginalPrincipal());
            lendPlanTrial.setFee(NumberArithmeticUtils.safeAdd(trialPlan.getAdjustInterest(), trialPlan.getInterest()));
            lendPlanTrial.setOriginalFee(trialPlan.getOriginalInterest());
            lendPlanTrial.setWarrantyFee(NumberArithmeticUtils.safeAdd(trialPlan.getWarrantyFee(), trialPlan.getAdjustWarrantyFee()));
            lendPlanTrial.setOriginalWarrantyFee(trialPlan.getOriginalWarrantyFee());
            lendPlanTrial.setTotalAmount(NumberArithmeticUtils.safeAdd(lendPlanTrial.getPrincipal(), lendPlanTrial.getFee(), lendPlanTrial.getWarrantyFee()));
            lendPlanTrial.setStageNo(trialPlan.getStageNo());
            lendPlanTrial.setRepaymentDate(trialPlan.getRepaymentDate());
            lendPlanTrial.setDeductAmount(NumberArithmeticUtils.safeAdd(trialPlan.getCouponPrincipal(), trialPlan.getCouponWarrantyFee(), trialPlan.getCouponInterest()));
            lendPlanTrial.setCutInterestRates(trialPlan.getCutInterestRates());
            trialPlans.add(lendPlanTrial);
        });
        return trialPlans;
    }

    /**
     * 封装试算其他参数
     *
     * @param lendTrialResp
     * @param lendDetails
     * @param lendingTrialBaseInfos1
     * @param loanTrialReq
     */
    private void buildResultNew(LendTrialResp lendTrialResp, List<LendTrialReq.LendDetail> lendDetails, Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos1,
                                cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq) {
        LendingTrialProxyBaseInfo lendingTrialBaseInfo = lendingTrialBaseInfos1.get(lendDetails.get(0).getBank());
        lendTrialResp.setAnnualFeeRate(lendingTrialBaseInfo.getAnnualFeeRate());
        if (lendTrialResp.getCalculationIRR() == null) {
            lendTrialResp.setCalculationIRR(lendingTrialBaseInfo.getAnnualFeeRate());
        }
        boolean isBill = LoanWrapperService.isBillOrder(loanTrialReq.getBusinessType());
        if (isBill) {
            DateTime initInterestDate = new DateTime(new Date()).withTimeAtStartOfDay();
            DateTime outAccountDateTime = BillDateProxyService.getNextDateWithDay(initInterestDate, loanTrialReq.getAccountConfig().getOutAccountDay());
            LendTrialResp.BillDateResp billDate = new LendTrialResp.BillDateResp();
            billDate.setOutAccountDate(outAccountDateTime.toDate());
            billDate.setRepaymentDate(lendTrialResp.getTrialPlans().get(0).getRepaymentDate());
            lendTrialResp.setBillDateResp(billDate);

        }
    }

    private List<LendTrialResp.LendBank> getLendBanks(LendTrialReq lendTrialReq, Map<String, LendingTrialProxyBaseInfo> lendingTrialBaseInfos1,
                                                      cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp loanTrialResp) {
        List<LendTrialResp.LendBank> lendBanks = Lists.newArrayList();
        for (LendTrialReq.LendDetail lendDetail : lendTrialReq.getLendDetail()) {
            LendingTrialProxyBaseInfo lendingTrialBaseInfo1 = lendingTrialBaseInfos1.get(lendDetail.getBank());
            lendBanks.add(buildLendBankInfo(lendDetail, lendingTrialBaseInfo1, loanTrialResp));
        }
        return lendBanks;
    }

    private LendTrialResp.LendBank buildLendBankInfo(LendTrialReq.LendDetail lendDetail, LendingTrialProxyBaseInfo lendingTrialBaseInfo1,
                                                     cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp loanTrialResp) {
        return LendTrialResp.LendBank.builder()
                .assetId(lendDetail.getAssetId())
                .bank(lendDetail.getBank())
                .calcMethod(StringUtils.isBlank(lendingTrialBaseInfo1.getCalculationMethod()) ? null : CalculationMethodEnum.valueOf(lendingTrialBaseInfo1.getCalculationMethod()))
                .originFeeRate(loanTrialResp.getActualFeeRate())
                .feeRate(loanTrialResp.getActualFeeRate())
                .build();
    }


    private void buildLightAssetTrialRespNew(LendTrialReq lendTrialReq, boolean containLightAsset, LendTrialResp lendTrialResp) {
        if (containLightAsset && !splitLend(lendTrialReq)) {
            List<LendTrialReq.LendDetail> lendDetail = lendTrialReq.getLendDetail();
            LendTrialResp.LendBank lendBank = new LendTrialResp.LendBank();
            lendBank.setLightAssetFeeRateStr(null);
            lendBank.setBank(lendDetail.get(0).getBank());
            lendBank.setAssetId(lendDetail.get(0).getAssetId());
            lendTrialResp.setLendBanks(Lists.newArrayList(lendBank));
        }
    }

    public BigDecimal getMultipleFrom(StageFeeRate stageFeeRate) {
        // default value 取不到 1.0
        return ObjectUtils.defaultIfNull(stageFeeRate.getMultiple(), BigDecimal.ONE);
    }

    private CalculationMethodEnum getCalculationMethodEnum(String productCd, String productSubCd) {
        Map<String, Map<String, String>> enumMappings = lcConfigs.getCalculationMethodEnumMappings();
        ProductSub productSub = productMappingService.mapProductSubByCode(productCd + "|" + productSubCd);
        RepayMethod repayMethod = productSub.repayMethod;
        Map<String, String> enumMap = enumMappings.get(REPAYMETHOD_CALCULATIONMETHODENUM);
        if (repayMethod != null && MapUtils.isNotEmpty(enumMap) && StringUtils.isNotBlank(enumMap.get(repayMethod.name()))) {
            return CalculationMethodEnum.valueOf(enumMap.get(repayMethod.name()));
        }
        return null;
    }


    public void getProductInfo(cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq loanTrialReq, BusinessTypeEnum businessType, String product, Integer totalStage) {
        ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(BusinessTypeEnum.valueOf(businessType.name()));
        if (productGroupMapping == null) {
            throw new CjjClientException(cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getCode(), cn.caijiajia.loan.feignclient.constant.ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getMsg());
        }
        loanTrialReq.setProductGroupCd(productGroupMapping.getProductGroup());
        ProductMapping productMapping = productMappingService.mapByProductOrBusinessType(productGroupMapping, businessType, product);
        if (productMapping != null && org.apache.commons.collections.CollectionUtils.isNotEmpty(productMapping.getSubMappings())) {
            ProductSubMapping productSubMapping = productMappingService.mapByStage(productMapping, totalStage);
            loanTrialReq.setProductCd(productMapping.getProductCd());
            loanTrialReq.setProductSubCd(productSubMapping.getProductSubCd());
        }
    }


    public TNQBillDayRespFeign getTNQBillDay(String uid, String productGroupCd) {
        TNQBillDayReqFeign tnqBillDayReq = new TNQBillDayReqFeign();
        tnqBillDayReq.setUid(uid);
        tnqBillDayReq.setProductGroupCd(productGroupCd);
        TNQBillDayRespFeign tnqBillDayResp = billDayClient.tfmBillDayQueryGroup(tnqBillDayReq);

        if (tnqBillDayResp == null) {
            throw new CjjClientException(cn.caijiajia.loan.feignclient.constant.ErrorRspCode.TNQ_Bill_Day_ERROR.getCode(), cn.caijiajia.loan.feignclient.constant.ErrorRspCode.TNQ_Bill_Day_ERROR.getMsg());
        }
        return tnqBillDayResp;
    }

}
