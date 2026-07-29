package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.sunline.cls.base.service.api.tfb.TFBSynPayReq;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.enums.Indicator;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.gateway.common.req.CipherRequest;
import cn.sunline.gateway.common.resp.LendResp;
import cn.sunline.gateway.proxy.FocusLoanCoreGatewayProxyService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
public class LoanService {

    private static final Integer ONE_STAGE = 1;
    private static final Integer THREE_STAGE = 3;
    @Autowired
    private LoanCoreService loanCoreService;
    @Autowired
    private LoanWrapperService loanWrapperService;
    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private ProductMappingService productMappingService;
    @Autowired
    private LendengineFunctions lendengineFunctions;
    @Autowired
    private SafetyRpc safetyRpc;
    @Autowired
    private LoanCoreTrialService loanCoreTrialService;
    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Autowired
    private FocusLoanCoreGatewayProxyService focusLoanCoreGatewayProxyService;
    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;
    private Logger logger = LoggerFactory.getLogger(LoanService.class);
    private LeLoanTrialReq loanTrialReq;

    public static boolean validateContract(TNQContractRespFeign tnqContractResp) {
        if (Objects.nonNull(tnqContractResp) &&
                CollectionUtils.isNotEmpty(tnqContractResp.getContrList()) &&
                StringUtils.isNotBlank(tnqContractResp.getContrList().get(0).getContrNo()) &&
                Indicator.Y.equals(tnqContractResp.getContrList().get(0).getIsValid())) {
            return true;
        }
        return false;
    }

    /**
     * 发送小贷账
     */
    public void sendFocusLoanProxy(TFBSynPayReq tfbSynPayReq) {
        CipherRequest cipherRequest = new CipherRequest();
        cipherRequest.setContext(JSON.toJSONString(tfbSynPayReq));
        cipherRequest.setVersion("1.0");
        cipherRequest.setBizCode("LEND");
        LendResp lendResp = focusLoanCoreGatewayProxyService.lend(cipherRequest);
        if (lendResp == null || !lendResp.getSuccessInd().equals("Y")) {
            LELog.warn(log, null, () -> LogPayLoad.of("小贷入账异常", lendResp));
            throw new CjjServerException(500, "小贷入账异常");
        }

    }

    /**
     * 查询用户可以交易的分期数
     */
    public Integer queryEnjoyPayCanUseStage(LendInput input) {
        if (BizTypeCode.isFLASH_PAY(input.getBizType()) || BizTypeCode.isFLASH_PAY_EMPLOYEE(input.getBizType())) {
            return queryEnjoyPayCanUseStageV2(input);
        }
        String accountType = input.getAccountType();
        if (Strings.isNullOrEmpty(accountType)) {
            accountType = lendengineFunctions.calcActualAccType(input.getUid(), input.getBizType().name(), input.getAssetBank(), input.getAssetProductId());
        }
        Integer defaultStage = queryEnjoyPayDefaultStage(input.getUid());
        if (defaultStage == null || defaultStage < THREE_STAGE) {
            return ONE_STAGE;
        }
        LendInput req = new LendInput();
        req.setAccountType(accountType);
        req.setStage(defaultStage);
        Integer lendAmount = getLendAmountAfterTrail(input, req);
        boolean flag = validStageAndAmt(accountType, input.getProduct(), lendAmount, defaultStage);
        return flag ? defaultStage : ONE_STAGE;
    }

    /**
     * 查询用户可以交易的分期数
     */
    public Integer queryEnjoyPayCanUseStageV2(LendInput input) {
        String accountType = BusinessTypeEnum.ENJOY_PAY.name();
        String productCd = BizTypeCode.isFLASH_PAY(input.getBizType()) ? ProductEnum.FLASH_PAY.name() : ProductEnum.FLASH_PAY_EMPLOYEE.name();

        Integer defaultStage = queryEnjoyPayDefaultStage(input.getUid());

        if (defaultStage == null || defaultStage < THREE_STAGE) {
            return ONE_STAGE;
        }
        LendInput req = new LendInput();
        req.setAccountType(accountType);
        req.setStage(defaultStage);
        ProductSubCdInfo productSubCdInfo = lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(), productCd, req.getStage(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE, input.getCycleInterval(), input.getCycleType());

        Integer lendAmount = getLendAmountAfterTrailV2(input, req, productCd);
        return lendAmount >= productSubCdInfo.getMinAmt() ? defaultStage : ONE_STAGE;
    }

    /**
     * 还享花入口重置分期
     *
     * @deprecated 试算入参太复杂，已重写
     */
    @Deprecated
    private Integer getLendAmountAfterTrail(LendInput lendInput, LendInput req) {
        Integer lendAmount = lendInput.getLendAmount();
        try {
            if (StringUtils.isNotEmpty(lendInput.getCouponId())) {
                cn.caijiajia.lendengine.bo.Coupon leCoupon = safetyRpc.getCoupon(lendInput.getCouponId());
                if (StringUtils.equals(CouponType.TRADE_FULL_MINUS.name(), Optional.ofNullable(leCoupon).map(c -> c.getCouponType().name()).orElse(null))) {
                    cn.caijiajia.loan.common.req.loantrial.LoanTrialReq loanTrialReq = new cn.caijiajia.loan.common.req.loantrial.LoanTrialReq();
                    loanTrialReq.setUid(lendInput.getUid());
                    loanTrialReq.setTotalStage(req.getStage());
                    loanTrialReq.setBank(lendInput.getAssetBank());
                    loanTrialReq.setPrincipal(lendInput.getLendAmount());
                    loanTrialReq.setAssetId(lendInput.getAssetProductId());
                    loanTrialReq.setBusinessType(BusinessTypeEnum.valueOf(req.getAccountType()));
                    cn.caijiajia.productconfig.common.bo.Coupon coupon = new cn.caijiajia.productconfig.common.bo.Coupon();
                    if (leCoupon != null) {
                        coupon.setCouponId(leCoupon.getCouponId());
                        coupon.setUseConditions(leCoupon.getUseConditions());
                        coupon.setCouponTypeEnum(cn.caijiajia.productconfig.common.constant.CouponTypeEnum.valueOf(leCoupon.getCouponType().name()));
                        coupon.setValue(leCoupon.getValue());
                    }
                    loanTrialReq.setCoupon(coupon);

                    ProductEnum product;
                    if (StringUtils.isEmpty(lendInput.getProduct())) {
                        product = lendengineFunctions.revertMappingProduct(lendengineFunctions.mappingProduct(lendInput.getBizTypeTag(), lendInput.getBizType(), null));
                    } else {
                        product = ProductEnum.valueOf(lendInput.getProduct());
                    }
                    loanTrialReq.setProduct(product);
                    cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp resp = loanWrapperService.lendTrialV2(loanTrialReq);
                    lendAmount = resp.getPrincipal();
                }
            }

        } catch (Exception e) {
            logger.warn("getLendAmountAfterTrail account exception", e);
            return lendAmount;
        }

        return lendAmount;
    }

    /**
     * 还享花入口重置分期
     */
    private Integer getLendAmountAfterTrailV2(LendInput lendInput, LendInput req, String productCd) {
        Integer lendAmount = lendInput.getLendAmount();

        if (StringUtils.isBlank(lendInput.getCouponId())) {
            return lendAmount;
        }
        cn.caijiajia.lendengine.bo.Coupon leCoupon = safetyRpc.safetyCoupon(lendInput.getCouponId());
        if (CouponType.TRADE_FULL_MINUS != leCoupon.getCouponType()) {
            return lendAmount;
        }
        LeLoanTrialReq loanTrialReq = new LeLoanTrialReq();
        loanTrialReq.setUid(lendInput.getUid());
        loanTrialReq.setBizSerial(lendInput.getBizSerial());
        loanTrialReq.setTotalStage(req.getStage());
        loanTrialReq.setPrincipal(lendInput.getLendAmount());
        loanTrialReq.setAccountType(req.getAccountType());
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(Date.from(Instant.now()));

        String annualFeeRate = loanCorePricingProxyService.safetyFetchRiskPricing(lendInput.getUid(), productCd,
                req.getStage(), lendInput.getLendSource());
        loanTrialReq.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        loanTrialReq.setCoupon(leCoupon);

        loanTrialReq.setBank(lendInput.getAssetBank());
        loanTrialReq.setAssetId(lendInput.getAssetProductId());
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        loanTrialReq.setCycleInterval(lendInput.getCycleInterval());
        loanTrialReq.setCycleType(lendInput.getCycleType());

        LeLoanTrialResp resp;
        try {
            resp = loanCoreTrialService.trial(loanTrialReq);
        } catch (Exception e) {
            logger.warn("getLendAmountAfterTrailV2 account exception", e);
            return lendAmount;
        }
        lendAmount = resp.getPrincipal();
        return lendAmount;
    }

    /**
     * 查询产品工厂配置
     *
     * @param accountType
     * @param product
     * @param stage
     * @return
     */
    private TNQProductRespFeign queryProductFactory(String accountType, String product, Integer stage) {
        ProductGroupMapping productGroupMapping = getProductGroupMappingByAccountType(accountType);
        ProductMapping productMapping = getProductMapping(productGroupMapping, accountType, product);

        TNQProductReqFeign productReq = new TNQProductReqFeign();
        productReq.setRange("S");
        productReq.setProductCd(productMapping.getProductCd());
        productReq.setLoanTerm(stage);
        TNQProductRespFeign productResp = loanCoreService.queryProductInfo(productReq);
        if (productResp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_FACTORY_CONFIG_ERROR);
        }

        return productResp;
    }

    /**
     * 判断用户传入的分期、金额是否满足产品工厂配置的最小额
     *
     * @param lendAmount
     * @param stage
     * @return
     */
    public boolean validStageAndAmt(String accountType, String product, Integer lendAmount, Integer stage) {
        Boolean flag = Boolean.FALSE;

        // 查询产品工厂
        TNQProductRespFeign productResp = queryProductFactory(accountType, product, stage);

        if (productResp != null && CollectionUtils.isNotEmpty(productResp.getProductSubList())) {
            flag = productResp.getProductSubList().stream()
                    .filter(tnqProductRespSubProduct -> stage.equals(tnqProductRespSubProduct.getCycleCnt()))
                    .findFirst()
                    .map(tnqProductRespSubProduct ->
                            lendAmount.compareTo(tnqProductRespSubProduct.getMinAmt()) > -1
                                    ? Boolean.TRUE : Boolean.FALSE)
                    .orElse(Boolean.FALSE);
        }

        return flag.booleanValue();
    }

    /**
     * 根据资方是否是轻资产
     *
     * @param assetBank
     * @return
     */
    public boolean isLightAsset(String assetBank) {
        return AssetAttributeEnum.LIGNT_ASSET.equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(assetBank));
    }

    private ProductGroupMapping getProductGroupMappingByAccountType(String accountType) {
        ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(BusinessTypeEnum.valueOf(accountType));
        if (productGroupMapping == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_GROUP_NOT_EXIST);
        }

        return productGroupMapping;
    }

    private ProductMapping getProductMapping(ProductGroupMapping productGroupMapping, String accountType, String product) {
        ProductMapping productMapping = productMappingService.mapByProductOrBusinessType(productGroupMapping, BusinessTypeEnum.valueOf(accountType), product);
        if (productMapping == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_NOT_EXIST);
        }

        return productMapping;
    }


    /**
     * 查询用户默认分期
     *
     * @param uid
     * @return
     */
    private Integer queryEnjoyPayDefaultStage(String uid) {
        TNQDefaultLoanTermReqFeign req = new TNQDefaultLoanTermReqFeign();
        req.setUid(uid);
        req.setProductGroupType(ProductGroupType.Z);
        TNQDefaultLoanTermRespFeign loanTermResp = loanCoreService.queryTradeStage(req);
        if (loanTermResp != null && !Strings.isNullOrEmpty(loanTermResp.getDefaultLoanTerm())) {
            return Integer.parseInt(loanTermResp.getDefaultLoanTerm());
        }
        return null;
    }

}
