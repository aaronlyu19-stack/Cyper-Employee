package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.lendengine.bo.ProductInfo;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * @author 黄昊
 * @date 2024/6/18 2:55 PM
 */
@Service
@Slf4j
public class AccountService {

    @Autowired
    private CouponFeignClient couponFeignClient;

    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;

    @Autowired
    private AssetAccountClient assetAccountClient;

    @Autowired
    private PricingFeignClient pricingFeignClient;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;


    /**
     * 调用试算接口，获取优惠信息。
     * 此方法封装了调用试算服务的逻辑，根据优惠券信息和筛选条件计算借款的优惠金额。
     *
     * @param couponInfoBo    优惠券信息
     * @param couponFilterReq 优惠券筛选请求对象
     * @return 返回贷款试算响应对象，其中包含计算出的折扣金额等信息。
     */
    public LoanTrialResp loanTrial(CouponInfoBo couponInfoBo, CouponFilterReq couponFilterReq) {
        // 构建贷款试算请求对象
        LoanTrialReq loanTrialReq = buildLoanTrialReq(couponInfoBo, couponFilterReq);
        // 调用试算服务接口，发送试算请求，并返回试算结果
        return loanTrialFeignClient.getLoanTrial(loanTrialReq);
    }

    /**
     * 构建试算请求对象。
     * <p>
     * 此方法用于根据优惠信息和过滤条件构建一个贷款试算请求参数
     *
     * @param couponInfoBo    优惠券信息
     * @param couponFilterReq 优惠过滤请求对象，包含用户选择的贷款产品和其他相关参数。
     * @return 返回一个LoanTrialReq对象，该对象封装了进行贷款试算所需的所有参数。
     */
    private LoanTrialReq buildLoanTrialReq(CouponInfoBo couponInfoBo, CouponFilterReq couponFilterReq) {
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        ProductInfo productInfo = getProductInfo(couponFilterReq);
        loanTrialReq.setProductGroupCd(productInfo.getProductGroupCd());
        loanTrialReq.setProductCd(productInfo.getProductCd());
        loanTrialReq.setProductSubCd(productInfo.getProductSubCd());
        loanTrialReq.setLendDate(new Date());
        Double annualFeeRate;
        if (BooleanUtils.isTrue(couponFilterReq.getHasUsedEquity())) {
            annualFeeRate = getEquityRate(couponFilterReq);
        } else {
            annualFeeRate = getAnnualFeeRate(couponFilterReq);
        }

        //loanTrialReq需要小数的AnnualFeeRate，不能大于1，例：0.359900000000000
        BigDecimal bigDecimal = BigDecimal.valueOf(annualFeeRate);
        BigDecimal bigDecimalDivisor = new BigDecimal("100");
        BigDecimal loanAnnualFeeRate = bigDecimal.divide(bigDecimalDivisor, 15, BigDecimal.ROUND_HALF_UP);
        loanTrialReq.setAnnualFeeRate(loanAnnualFeeRate);
        loanTrialReq.setUid(couponFilterReq.getUid());
        loanTrialReq.setPrincipal(couponFilterReq.getTransAmount());
        loanTrialReq.setBusinessType(couponFilterReq.getBusinessType());
        loanTrialReq.setBank(couponFilterReq.getAssetBank());
        loanTrialReq.setAssetId(couponFilterReq.getAssetProductId());
        loanTrialReq.setTotalStage(couponFilterReq.getTransStage());
        loanTrialReq.setCoupon(getCouponLoanReq(couponInfoBo));
        loanTrialReq.setReqSerial(couponFilterReq.getLoanLifeToken());
        log.info("loanTrialReq请求:{},用户uid:{}", JSON.toJSONString(loanTrialReq), couponFilterReq.getUid());
        return loanTrialReq;
    }

    /**
     * 获取权益利率
     *
     * @param couponFilterReq 券过滤参数
     * @return 权益利率
     */
    private Double getEquityRate(CouponFilterReq couponFilterReq) {
        try {
            String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(couponFilterReq.getUid(), couponFilterReq.getProductCd(),
                    couponFilterReq.getTransStage(), LendSourceCode.HB.name(), true, FEE_PACKAGE_PRODUCT_CLASS,
                    couponFilterReq.getAssetBank(), couponFilterReq.getAssetProductId());
            if(StringUtils.isBlank(annualFeeRate)){
                return null;
            }
            return Double.valueOf(annualFeeRate);
        } catch (Exception e) {
            log.error("优惠券过滤获取权益利率异常，{}", JSON.toJSONString(couponFilterReq), e);
            return null;
        }
    }

    /**
     * 根据输入信息获取年化费用率。
     *
     * @param input 输入参数，包含用户ID和产品代码等信息。
     * @return 年化费用率，如果无法获取则返回null。
     */
    public Double getAnnualFeeRate(CouponFilterReq input) {
        Double annualFeeRate = null;
        UserPricingGetReq userPricingGetReq;
        if (StringUtils.isNotEmpty(input.getProductCd())) {
            userPricingGetReq = UserPricingGetReq.builder()
                    .uid(input.getUid())
                    .productCd(input.getProductCd())
                    .channel(ParameterThreadLocal.getRequestChannel())
                    .build();
        } else {
            ProductInfo productInfo = getProductInfo(input);
            userPricingGetReq = UserPricingGetReq.builder()
                    .uid(input.getUid())
                    .productCd(productInfo.getProductCd())
                    .channel(ParameterThreadLocal.getRequestChannel())
                    .build();
        }
        List<UserLevelPricingBo> userLevelPricingBos = pricingFeignClient.queryUserLevelPricing(userPricingGetReq);
        if (userLevelPricingBos.isEmpty()) {
            return null;
        }
        UserLevelPricingBo userLevelPricingBo = userLevelPricingBos.get(0);
        if (userLevelPricingBo == null) {
            return null;
        }
        List<StagePricingBo> stagePricingBoList = userLevelPricingBo.getStagePricingBoList();
        if (!CollectionUtils.isEmpty(stagePricingBoList)) {
            List<StagePricingBo> annualFeeRate1 = stagePricingBoList.stream().filter(stagePricingBo -> "annualFeeRate".equals(stagePricingBo
                    .getFeeType())).toList();
            for (StagePricingBo stagePricingBo : annualFeeRate1) {
                if (Objects.equals(Integer.valueOf(stagePricingBo.getStageNo()), input.getTransStage())) {
                    annualFeeRate = stagePricingBo.getFeeValue();
                    break;
                }
            }
            if (annualFeeRate == null) {
                annualFeeRate = annualFeeRate1.get(0).getFeeValue();
            }
        }
        //为了保持loan和pricing系统的单位统一
        if (annualFeeRate != null) {
            annualFeeRate = LEUtils.multiply(String.valueOf(annualFeeRate), String.valueOf(100));
        }
        return annualFeeRate;
    }

    /**
     * 获取对应产品信息
     *
     * @param couponFilterReq 优惠券入参请求
     * @return 产品信息
     */
    public ProductInfo getProductInfo(CouponFilterReq couponFilterReq) {
        ProductInfo productInfo = new ProductInfo();
        PFProductGroupItem pfProductGroupItem = assetAccountClient.queryProductGroupCd(couponFilterReq.getBusinessType());
        if (pfProductGroupItem == null) {
            throw new CjjClientException(ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getCode(), ErrorRspCode.PRODUCT_GROUP_NOT_EXIST.getMsg());
        }
        return getProductInfoNew(couponFilterReq, productInfo, pfProductGroupItem);
    }

    /**
     * 获取对应产品信息- BY产品工厂
     *
     * @param couponFilterReq 优惠券入参请求
     * @return 产品信息
     */
    private ProductInfo getProductInfoNew(CouponFilterReq couponFilterReq, ProductInfo productInfo, PFProductGroupItem pfProductGroupItem) {
        try {
            String productCd = null;
            //处理productCd
            if (StringUtils.isNotEmpty(couponFilterReq.getProductCd())) {
                productCd = couponFilterReq.getProductCd();
            } else if (couponFilterReq.getRepaymentWayType().equals(LendengineConstants.REPAYMENT_WAY_TYPE)) {
                List<PFProductItem> pfProductItems = assetAccountClient.queryProductCd(couponFilterReq.getBusinessType());
                for (PFProductItem pfProductItem : pfProductItems) {
                    productCd = pfProductItem.getProductCd();
                }
            } else {
                productCd = couponFilterReq.getBusinessType();
            }
            //处理productSubCd
            PFProductSubItem pfProductSubItem = assetAccountClient.querySubProduct(productCd, couponFilterReq.getTransStage(), null, null);
            log.info("获取对应产品信息:productCd-{},productSubCd-{},productGroupCd-{}", productCd, pfProductSubItem.getProductSubCd(), pfProductGroupItem.getProductGroupCd());
            productInfo.setProductCd(productCd);
            productInfo.setProductSubCd(pfProductSubItem.getProductSubCd());
            productInfo.setProductGroupCd(pfProductGroupItem.getProductGroupCd());
            return productInfo;
        } catch (Exception e) {
            log.warn("通过产品工厂方案获取对应产品信息异常");
            return productInfo;
        }
    }

    private Coupon getCouponLoanReq(CouponInfoBo couponInfoBo) {
        Coupon couponLoanReq = null;
        if (StringUtils.isNotBlank(couponInfoBo.getCouponId())) {
            CouponVo couponVo = couponFeignClient.getCouponDetails(couponInfoBo.getCouponId());
            if (couponVo != null) {
                couponLoanReq = new Coupon();
                couponLoanReq.setCouponId(couponVo.getCouponId());
                couponLoanReq.setUseConditions(couponVo.getUseConditions());
                couponLoanReq.setCouponTypeEnum(CouponTypeEnum.valueOf(couponVo.getType()));
                couponLoanReq.setValue(couponVo.getValue());
            }
        }
        return couponLoanReq;
    }

    /**
     * 是否是轻资产
     *
     * @param assetBank
     * @return
     */
    public boolean isLightAsset(String assetBank) {
        if (StringUtils.isBlank(assetBank)) {
            return false;
        }
        boolean flag = AssetAttributeEnum.LIGNT_ASSET.equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(assetBank));
        log.info("lendengine util jude light from fund config result is {} by bank {}", flag, assetBank);
        return flag;
    }


}
