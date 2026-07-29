package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.bo.configs.MoreThanRateConfig;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.lendv2.LendCacheInfo;
import cn.caijiajia.hbloandeal.bo.lendv2.ObtainDataInfo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.RepaymentMethodEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipNewBo;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.AssetOpenAccountAgreement;
import cn.caijiajia.hbloandeal.lend.resp.BankRateInfo;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.UserProfessionConfigService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.impl.AgreementAppendService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendPurposeService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.RepaymentWayNewService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LendRateDiscountService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.RepayMethodService;
import cn.caijiajia.hbloandeal.service.lendv4.OnlineLendService;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRateManage;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TrialSchemeV2Service
 *
 * @author: huang_jiangling
 * @date: 2019/11/6
 **/
@Slf4j
@Service
public class TrialSchemeV2Service {

    @Autowired
    private LendV2RepaymentService repaymentService;

    @Autowired
    private LendV2InsureService insureService;

    @Autowired
    private LendV2CouponService couponService;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private LendPurposeService lendPurposeService;

    @Autowired
    private UserProfessionConfigService userProfessionConfigService;

    @Autowired
    private Configs configs;

    @Autowired
    private RepaymentWayNewService repaymentWayNewService;

    @Autowired
    private LendV2ObtainDataProcessor lendV2ObtainDataProcessor;

    @Autowired
    private UnionLoanService unionLoanService;


    @Autowired
    private PersonalInformationService personalInformationService;

    @Autowired
    private LightTrialSchemeService lightTrialSchemeService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private LendRateDiscountService lendRateDiscountService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LendH5Manage lendH5Manage;

    @Autowired
    private LendLocationService lendLocationService;

    @Autowired
    private LendCouponMarketManage lendCouponMarketManage;

    @Autowired
    private LendRouteManage lendRouteManage;

    @Autowired
    private OnlineLendService onlineLendService;

    @Autowired
    private LendRateManage lendRateManage;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private AgreementAppendService agreementAppendService;

    @Autowired
    private RepayMethodService repayMethodService;

    @Autowired
    private TrialSchemeV2Service proxy;

    @Autowired
    private SwitchConfigService switchConfigService;

    private static final BigDecimal MAX_FEE_RATE = new BigDecimal("0.3599");

    private static final String DEFAULT_REPAY_STAGE_TIPS = "每期固定金额,提前还款须结清剩余费用";

    private static final DecimalFormat ANNUAL_DF = new DecimalFormat("0.00%");

    private static final DecimalFormat DAY_DF = new DecimalFormat("0.000%");

    private static final String DEFAULT_KEY = "default";

    private static final String EQUITY_KEY = "equity";

    private static final String DEFAULT_KEY_TIP = "提前还款正常计息，分期月费率%s";

    /**
     * 试算接口；
     */
    public TrialSchemeV2RespForClient trialScheme(TrialSchemeV2Req req) {
        //电销借款
        onlineLendService.dealOnlineLendScheme(req);
        //记录流水-进入试算流程
        recordService.storageSchemeRecord(req.getLoanLifeToken());
        //记录流水-金额，还款方式，期数
        recordService.storageAmountRecord(req);
        //轻资产重构
        if (cacheService.isLightAssetBankLend(req.getLoanLifeToken())) {
            return lightTrialSchemeService.trialScheme(req);
        }
        // 请求中台路由接口；
        TryLendV2Info tryLendV2Info = requestRouteInterface(req);

        //重转轻流程
        TryLendV2Info heavyToLightTryLendV2Info = lendRouteManage.heavyToLightRoute(tryLendV2Info);
        if (null != heavyToLightTryLendV2Info) {
            TrialSchemeV2Resp trialSchemeV2Resp = TrialSchemeV2Resp.builder().tryLendV2Info(tryLendV2Info).build();
            return new TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer().transfer(trialSchemeV2Resp);
        }

        // 获取响应信息；
        TrialSchemeV2Resp trialSchemeV2Resp = obtainResp(req, tryLendV2Info);

        //记录流水-成功试算
        recordService.storageSuccessSchemeRecord(req.getLoanLifeToken(),null);

        //H5提交底部按钮文案
        agreementSubmitButton(trialSchemeV2Resp, req.getLoanLifeToken(), req.getLendV5Flag());

        // 数据转换；
        return new TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer().transfer(trialSchemeV2Resp);
    }


    /**
     * 调用中台路由接口；
     * 1，当用户从轻资产入口，进入借款流程，调用tryLend时带有资方，此时不必再调用路由接口获取资方；
     * 2，用户更改优惠券，卡列表，此时也不需要重新调用路由接口；
     * 3，其他情况，需要再次调用路由接口，以获取资方；
     */
    private TryLendV2Info requestRouteInterface(TrialSchemeV2Req req) {
        String loanLifeToken = req.getLoanLifeToken();
        String uid = req.getUid();
        Integer lendAmount = req.getLendAmount();
        String repaymentMethod = req.getRepaymentWayType();
        Integer stage = req.getStage();
        String cachedBizType = cacheService.getBizType(loanLifeToken);
        String cachedAssetBank = cacheService.getAssetBank(loanLifeToken);
        String cachedAssetProductId = cacheService.getAssetProductId(loanLifeToken);
        String accountType = cacheService.getAccountType(loanLifeToken);
        Boolean lendV3Switch = cacheService.getTryLendV2Req(loanLifeToken).getLendV3Switch();
        String productCd = cacheService.getTryLendV2Req(loanLifeToken).getProductCd();
        String className = req.getClass().getName();

        //特殊资方：此次针对大地保险
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        // 需要重新调用路由的情况；
        TryLendV2Info tryLendV2Info;
        if (req.isDisableInsure() || needReReRoute(loanLifeToken, lendAmount, stage, repaymentMethod, req.getCouponId())) {
            List<CouponInfoVo> couponInfoVos = proxy.routeCouponId(req, cachedAssetBank, cachedAssetProductId, cacheService.getTryLendV2Info(loanLifeToken), cachedBizType);
            LendRouteParam lendRouteParam = lendRouteManage.buildLendRouteParam(req, accountType, specialBanks, className, cachedBizType,
                    cachedAssetBank, cachedAssetProductId, couponInfoVos, productCd, lendV3Switch, false);
            tryLendV2Info = lendRouteManage.lendRoute(lendRouteParam);
            //重转轻流程
            TryLendV2Info heavyToLightTryLendV2Info = lendRouteManage.heavyToLightRoute(tryLendV2Info);
            if (null != heavyToLightTryLendV2Info) {
                return heavyToLightTryLendV2Info;
            }
        }
        // 其他情况
        else {
            //使用缓存的tryLend的路由结果；
            tryLendV2Info = cacheService.getTryLendV2Info(loanLifeToken);
            tryLendV2Info.setProductCd(productCd);
            //轻资产资金方添加固定话术提示(轻资产进件没有传资方时，通过 tryLend 调用路由接口获取到的资方，去获取 轻资产提示话术，并设置值)
            if (StringUtils.isBlank(tryLendV2Info.getFixedTipMarkdown())) {
                String assetType = lendRouteResolver.getCurrentAssetType(accountType, uid, cachedBizType);
                boolean isLightAsset = AssetTypeEnum.LIGHT.name().equals(assetType);
                String fixedTipMarkdown = lendRouteResolver.getLightAssetFixedTip(cachedAssetBank, isLightAsset, cachedAssetProductId, null);
                tryLendV2Info.setFixedTipMarkdown(fixedTipMarkdown);
            }
            log.info("无需重新调用路由接口，使用缓存中的上次路由数据,uid:{}，data：{}", ParameterThreadLocal.getUid(), JSON.toJSONString(tryLendV2Info));
        }

        // 操作分期；
        Optional<List<StageInfo.StageDetail>> stageDetails = Optional.ofNullable(tryLendV2Info).map(TryLendV2Info::getStageInfo).map(StageInfo::getStageList);
        if (stageDetails.isPresent()) {
            // 用户所选分期不可用，直接使用路由返回的默认值，将用户勾选的分期替换掉；
            List<StageInfo.StageDetail> list = stageDetails.get();
            //借款2.0走到这里已经是剔除了不可用分期，借款3.0走到这里需要剔除不可用分期，再做默认分期的设置
            List<Integer> stageKeyList = list.stream().filter(x -> BooleanUtils.isTrue(x.isEnable())).map(StageInfo.StageDetail::getKey).collect(Collectors.toList());
            if (!stageKeyList.contains(stage)) {
                for (StageInfo.StageDetail each : list) {
                    if (each.isDefaultFlag()) {
                        stage = each.getKey();
                        req.setStage(stage);
                        break;
                    }
                }
            }

            // 勾选分期（用户在试算界面更改分期，此时需要更改选中的分期；）
            for (StageInfo.StageDetail each : list) {
                each.setDefaultFlag(stage.equals(each.getKey()));
            }
        }

        //H5分期
        if (1 == configs.getH5LendGraySwitchConfig()) {
            tryLendV2Info.setH5StageInfo(lendH5Manage.buildH5StageInfo(tryLendV2Info));
        }

        return tryLendV2Info;
    }


    public void updateAssetBank(String loanLifeToken, String lastAssetProductId, String lastAssetBank, Integer lendAmount, Integer stage, String repaymentMethod) {
        //优先使用新流程缓存
        if (1 == configs.getCacheAssetIdBankSwitch()) {
            cacheService.cacheAssetIdAndBank(loanLifeToken, lastAssetProductId, lastAssetBank);
        } else {
            cacheService.updateCache(loanLifeToken, LendCacheInfo.ASSET_BANK, lastAssetBank);
            cacheService.updateCache(loanLifeToken, LendCacheInfo.ASSET_PRODUCT_ID, lastAssetProductId);
        }

        // 将本次调用路由的借款金额，期数，还款方式缓存起来，下次未更改这些参数而触发的试算，不必调用路由接口；
        cacheService.cacheLendAmount(loanLifeToken, lendAmount);
        cacheService.cacheStage(loanLifeToken, stage);
        cacheService.cacheRepaymentMethod(loanLifeToken, repaymentMethod);
    }


    /**
     * 是否需要重新路由；
     * 1，轻资产入口进入不需要重新路由；
     * 2，只更改卡列表，而触发了试算，不需要调用路由接口；
     *
     * @param loanLifeToken   loanLifeToken；
     * @param lendAmount      借款金额；
     * @param stage           借款期数；
     * @param repaymentMethod 还款方式；
     * @return 返回是否重新调用路由；
     */
    private boolean needReReRoute(String loanLifeToken, Integer lendAmount, Integer stage, String repaymentMethod, String couponId) {

        // 轻资产入口借款；
        boolean lightAssetBankLend = cacheService.isLightAssetBankLend(loanLifeToken);
        if (lightAssetBankLend) {
            return false;
        }

        // 只更改卡列表，而触发了试算;
        Integer cacheLendAmount = cacheService.getLendAmount(loanLifeToken);
        Integer cacheStage = cacheService.getStage(loanLifeToken);
        String cacheRepaymentMethod = cacheService.getRepaymentMethod(loanLifeToken);
        String cacheCouponId = cacheService.getCouponId(loanLifeToken);
        //如果透传优惠券id灰度开启且缓存的优惠券和请求的优惠券不一致的情况下重新触发路由
        if (!StringUtils.equals(couponId, cacheCouponId)) {
            log.info("需要重新路由，loanLifeToken：{},couponId({}:{})", loanLifeToken, couponId, cacheCouponId);
            return true;
        }
        boolean result = !(StringUtils.equals(cacheRepaymentMethod, repaymentMethod)
                && Objects.nonNull(stage) && stage.equals(cacheStage)
                && Objects.nonNull(lendAmount) && lendAmount.equals(cacheLendAmount));
        log.info("是否需要重新路由({})，loanLifeToken：{},lendAmount({}:{}),stage({}:{}),repaymentMethod({}:{})",
                result, loanLifeToken, lendAmount, cacheLendAmount, stage, cacheStage, repaymentMethod, cacheRepaymentMethod);
        return result;
    }


    /**
     * 组装客户端参数；
     *
     * @param trialSchemeV2Req 客户端请求参数；
     * @param tryLendV2Info    路由接口响应信息；
     * @return 返回组装的数据；
     */
    private TrialSchemeV2Resp obtainResp(TrialSchemeV2Req trialSchemeV2Req, TryLendV2Info tryLendV2Info) {
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String bizType = cacheService.getBizType(loanLifeToken);
        String assetBank = cacheService.getAssetBank(loanLifeToken);
        String assetProductId = cacheService.getAssetProductId(loanLifeToken);

        // 优惠券列表
        CouponBuildInfo couponBuildInfo = couponService.obtainCouponDetailBoV2(trialSchemeV2Req, bizType, assetBank, assetProductId, tryLendV2Info);
        CouponDto couponDto = couponBuildInfo != null ? couponBuildInfo.getCouponDto() : null;
        //记录是否带优惠券触发试算
        recordService.storageCouponSchemeRecord(trialSchemeV2Req.getCouponId(), trialSchemeV2Req.getUseCoupon(), couponDto, loanLifeToken);
        log.info("借款2.0-试算接口-优惠券列表：{}", JSON.toJSONString(couponDto));

        //当用户选择的优惠券不可用的时候，置为空
        couponService.dealUserCouponId(trialSchemeV2Req, couponDto);

        String uid = trialSchemeV2Req.getUid();
        Integer stage = trialSchemeV2Req.getStage();
        Integer lendAmount = trialSchemeV2Req.getLendAmount();
        String lendType = trialSchemeV2Req.getLendType();

        ObtainDataInfo obtainDataInfo = lendV2ObtainDataProcessor.obtainDataProcess(trialSchemeV2Req);
        LendSchemeTrailResp lendSchemeTrailResp = obtainDataInfo.getLendSchemeTrailResp();
        List<AssetBank> assetBankList = lendSchemeTrailResp.getAssetBanks();

        // 金额，期数，还款方式；
        obtainTryLendV2Info(tryLendV2Info, lendSchemeTrailResp, uid, bizType, assetBank, stage);

        // 还款信息；
        RepaymentInfoDto trialSchemeRepaymentInfo = repaymentService.obtainRepayDetailInfo(AccountType.ACCOUNT_TYPE_HEAVY, lendSchemeTrailResp, trialSchemeV2Req, null, tryLendV2Info);

        // 卡信息；
        LendV2CardService.LendAndRepayCardDto lendAndRepayCardDto = obtainDataInfo.getLendAndRepayCardDto();
        log.info("借款2.0-试算接口-卡信息：{}", JSON.toJSONString(lendAndRepayCardDto));

        // 借款用途；
        LendPurposeDto lendPurposeDto = lendPurposeService.obtainLendPurposeDto(assetBankList, bizType, lendType, assetBank, uid, loanLifeToken);
        log.info("借款2.0-试算接口-借款用途：{}", JSON.toJSONString(lendPurposeDto));

        //借款所在地(原生客户端lendType为空)
        LendLocationDto lendLocationDto = lendLocationService.obtainLendLocation(loanLifeToken, lendAmount, stage, trialSchemeV2Req.getRepaymentWayType(), bizType, assetBank, LendTypeEnum.LOAN.name(), assetProductId);
        log.info("借款2.0-试算接口-借款所在地：{}", JSON.toJSONString(lendLocationDto));

        InsureDto insureDto = null;
        Object tyingBo = null;

        // 借款协议；
        AssetLoanAgreementResp assetLoanAgreementResp = faceIdentifyService.obtainAssetLoanAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendAndRepayCardDto.getLendCardId(), lendAndRepayCardDto.getRepayCardId(), assetProductId);

        String defaultLendPurposeContent = buildDefaultPurpose(lendPurposeDto, false, bizType, loanLifeToken);
        //废弃
        RecommendStageInfoItem recommendStageInfoItem = buildRecommendStageItem(trialSchemeV2Req.getStage(), tryLendV2Info.getStageInfo());
        //大地保险介绍
        AssetOpenAccountAgreement openAccountAgreement = faceIdentifyService.obtainAssetOpenAccountAgreement(assetBank);

        // 上海银行职业；
        UserProfessionBo userProfessionBo = userProfessionConfigService.obtainUserOccupationBo(uid, assetBank, bizType, loanLifeToken);
        recordService.storageUserOccupationRecord(userProfessionBo, loanLifeToken);

        //借款降息优惠
        UsersDiscountInfo usersDiscountInfo = lendRateDiscountService.showLendLowerInterestRate(lendSchemeTrailResp, trialSchemeV2Req.getLendV5Flag(), assetBank);
        log.info("借款3.0-试算接口-借款降息优惠:{}", JSON.toJSONString(usersDiscountInfo));

        //婚姻、收入、公司
        IncomeInfo incomeInfo = null;
        MarriageInfo marriageInfo = null;
        CompanyInfo companyInfo = null;
        if (1 == configs.getLendPersonalInfoGrayConfig()) {
            try {
                Map<String, Object> personalInfo = personalInformationService.implementPersonalSupplementaryInformation(uid, assetBank, loanLifeToken);
                if (MapUtils.isNotEmpty(personalInfo)) {
                    if (!ObjectUtils.isEmpty(personalInfo.get("income"))) {
                        incomeInfo = (IncomeInfo) personalInfo.get("income");
                    }
                    if (!ObjectUtils.isEmpty(personalInfo.get("marriage"))) {
                        marriageInfo = (MarriageInfo) personalInfo.get("marriage");
                    }
                    if (!ObjectUtils.isEmpty(personalInfo.get("company"))) {
                        companyInfo = (CompanyInfo) personalInfo.get("company");
                    }
                }
            } catch (Exception e) {
                log.error("借款3.0-试算接口-婚姻、收入、公司补资料异常", e);
            }
        }
        //记录收入、婚姻、公司、借款降息相关
        recordService.storageIncomeAndMoreRecord(usersDiscountInfo, incomeInfo, marriageInfo, companyInfo, loanLifeToken);

        //营销优惠券
        List<CouponInfoVo> couponInfoVos = null == couponBuildInfo ? null : couponBuildInfo.getCouponInfoVos();
        LendCouponMarketStrategy couponMarketStrategy = lendCouponMarketManage.buildCouponMarketParam(tryLendV2Info, couponInfoVos, trialSchemeRepaymentInfo.getPlans(), uid, stage, lendAmount, assetBank, assetProductId, bizType, trialSchemeV2Req.getRepaymentWayType(), loanLifeToken);
        couponMarketStrategy.setLoanLifeToken(loanLifeToken);
        couponMarketStrategy.setHasSelectedEquity(trialSchemeV2Req.getHasSelectedEquity());
        CouponMarket couponMarket = lendCouponMarketManage.resolveTrialSchemeProcess(couponMarketStrategy);
        tryLendV2Info.setCouponMarket(couponMarket);
        log.info("借款3.0-试算接口-营销优惠券:{}", JSON.toJSONString(couponMarket));


        // 联合贷款新增展示内容
        String unionLendDesc = null;
        ButtonBo lendButton = null;
        UnionLoanReq unionLoanReq = UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(lendAmount).bank(assetBank).stage(stage).build();
        if (configs.getUnionLendV2Switch() == 1 && unionLoanService.checkUnion(unionLoanReq)) {
            Map<String, UnionLoanBo> unionLoanAssetMap = configs.getUnionLoanConfig();
            UnionLoanBo unionLoanBo = unionLoanAssetMap.get(assetBank);
            unionLendDesc = unionLoanBo.getLendDesc();
            lendButton = ButtonBo.builder().text(unionLoanBo.getButtonText()).url(unionLoanBo.getButtonUrl()).build();
            log.info("借款2.0-试算接口-联合贷款展示内容,unionLendDesc:{},lendButton:{}", unionLendDesc, JSON.toJSONString(lendButton));
        }

        //H5还款方式
        H5RepaymentMethodInfo h5RepaymentMethodInfo = repayMethodService.buildRepayMethod(tryLendV2Info, lendSchemeTrailResp, trialSchemeV2Req);

        //如果需要协议复选框
        /**借款3.0*/
        if (configs.getLendV3Gray() == 1) {
            //借款协议里利率展示
            LendRateManageResp lendRateManageResp = lendRateManage.lendRateManage(trialSchemeV2Req.getLendV5Flag(), tryLendV2Info, null, assetBank, assetProductId, stage, lendSchemeTrailResp, couponBuildInfo, trialSchemeV2Req);

            //借款资方利率战术
            BankRateInfo bankRateInfo = signBankRateInfo(assetBank, lendSchemeTrailResp.getCapitalIRRPreposition());
            return TrialSchemeV2Resp.builder()
                    .tryLendV2Info(tryLendV2Info)
                    .repayDetailBo(trialSchemeRepaymentInfo)
                    .lendInsureBo(insureDto)
                    .tyingBo(tyingBo)
                    .lendCardInfoResp(lendAndRepayCardDto.getLendCardDto())
                    .repayCardInfoResp(lendAndRepayCardDto.getRepayCardDto())
                    .lendUseTypeBo(lendPurposeDto)
                    .lendLocationDto(lendLocationDto)
                    .couponDetailBo(couponDto)
                    .assetLoanAgreement(assetLoanAgreementResp)
                    .assetOpenAccountAgreement(openAccountAgreement)
                    .userProfessionBo(userProfessionBo)
                    .unionLendDesc(unionLendDesc)
                    .lendButton(lendButton)
                    .defaultLendPurposeContent(defaultLendPurposeContent)
                    .fixedBottom(configs.getLendFixedBottomSwitch() != null && configs.getLendFixedBottomSwitch() == 1 && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs))
                    .recommendStageInfoItem(recommendStageInfoItem)
                    .rateInfo(lendRateManageResp.getRateInfo())//借款3.0新增字段
                    .usersDiscountInfo(usersDiscountInfo)//借款3.0以上版本新增字段
                    .income(incomeInfo)
                    .marriage(marriageInfo)
                    .company(companyInfo)
                    .h5RepaymentMethodInfo(h5RepaymentMethodInfo)//h5借款新增字段
                    .bankRateInfo(bankRateInfo)//2022-03-22 新增资方协议利率展示
                    .lendRateResp(lendRateManageResp.getLendRateResp())//通用优惠券优化需求
                    .build();
        }

        // 返回数据；
        return TrialSchemeV2Resp.builder()
                .tryLendV2Info(tryLendV2Info)
                .repayDetailBo(trialSchemeRepaymentInfo)
                .lendInsureBo(insureDto)
                .tyingBo(tyingBo)
                .lendCardInfoResp(lendAndRepayCardDto.getLendCardDto())
                .repayCardInfoResp(lendAndRepayCardDto.getRepayCardDto())
                .lendUseTypeBo(lendPurposeDto)
                .couponDetailBo(couponDto)
                .lendLocationDto(lendLocationDto)
                .assetLoanAgreement(assetLoanAgreementResp)
                .assetOpenAccountAgreement(openAccountAgreement)
                .userProfessionBo(userProfessionBo)
                .unionLendDesc(unionLendDesc)
                .lendButton(lendButton)
                .defaultLendPurposeContent(defaultLendPurposeContent)
                .fixedBottom(configs.getLendFixedBottomSwitch() != null && configs.getLendFixedBottomSwitch() == 1 && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs))
                .recommendStageInfoItem(recommendStageInfoItem)
                .build();
    }

    public RateInfo signRateInfo(TryLendV2Info tryLendV2Info, RaiseWithReductionBo raiseWithReductionBo, String assetBank, Integer stageNo, LendSchemeTrailResp lendSchemeTrailResp) {
        MoreThanRateConfig moreThanRateConfig = configs.getMoreThanRateConfig();
        //轻资产
        if (StringUtils.isNotEmpty(assetBank) && assetBankConfigService.isLightAssetBank(assetBank)) {
            return buildLightRateInfo(moreThanRateConfig, assetBank, stageNo, raiseWithReductionBo, lendSchemeTrailResp, tryLendV2Info.getLoanLifeToken());
        }
        //重资产
        return buildHeavyRateInfo(tryLendV2Info, moreThanRateConfig, assetBank, stageNo, lendSchemeTrailResp);
    }

    /**
     * 获取-金额，期数，还款方式；
     * <p>
     * 这些数据已经由tryLend接口计算出来，但是有些数据需要试算的结果进行填充；
     */
    public void obtainTryLendV2Info(TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp, String uid, String bizType, String assetBank, Integer stageNo) {
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate();
        BigDecimal nameAnnualFeeRate = lendSchemeTrailResp.getNameAnnualFeeRate();
        BigDecimal customerIRR = LoandealUtils.nvl(lendSchemeTrailResp.getCustomerIRR(), BigDecimal.ZERO);
        Date firstRepayDate = lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate();
        String feeRate = lendSchemeTrailResp.getFeeRate();
        TrailAnnualRateTipNewBo annualRateTipBo = configs.getTrailAnnualRateTipNewBo();
        log.info("uid:{},annualRateTipBo:{}", uid, JSONObject.toJSONString(annualRateTipBo));

        // 替换还款方式中的tip；
        Optional<List<RepaymentMethodInfo.RepaymentMethodDetail>> methodDetails =
                Optional.ofNullable(tryLendV2Info).map(TryLendV2Info::getRepaymentMethodInfo).map(RepaymentMethodInfo::getRepaymentMethodList);
        methodDetails.ifPresent(repaymentMethodDetails -> repaymentMethodDetails.forEach(each -> {
            String repaymentWayTip = getRepaymentWayTip(nameAnnualFeeRate, realAnnualFeeRate, customerIRR, feeRate, firstRepayDate, annualRateTipBo, bizType, stageNo, assetBank, uid, each.getRepaymentWayType(), lendSchemeTrailResp.getLendRateIRR());
            RepaymentWayBo repaymentWayBo = repaymentWayNewService.buildRepaymentWayInfo(repaymentWayTip);
            each.setTipsDisplayLocation(annualRateTipBo.getDisplayStyle());
            each.setTips(repaymentWayBo.getTips());
            each.setInterestRateDesc(repaymentWayBo.getInterestRateDesc());
            each.setInterestRateTitle(repaymentWayBo.getInterestRateTitle());
        }));
    }

    /**
     * 替换还款方式中的tip中的占位符参数；
     */
    public String getRepaymentWayTip(BigDecimal nominalAnnualFeeRate, BigDecimal realAnnualFeeRate, BigDecimal customerIRR, String feeRate, Date firstRepayDate, TrailAnnualRateTipNewBo annualRateTipBo, String businessType, Integer stageNo, String assetBank, String uid, String repaymentWayType, BigDecimal lendRateIRR) {
        String repaymentWayTips;
        if (BizTypeCode.isHbImpRest(businessType)) {
            return "";
        }
        if (RepaymentMethodEnum.isRepayAny(repaymentWayType)) {
            repaymentWayTips = repaymentWayNewService.getRepayAnyTips(annualRateTipBo, assetBank, customerIRR, lendRateIRR);
        } else {
            repaymentWayTips = repaymentWayNewService.getRepayStageTips(nominalAnnualFeeRate, realAnnualFeeRate, customerIRR, feeRate, firstRepayDate, annualRateTipBo, businessType, stageNo, assetBank, uid);
        }
        return repaymentWayTips;
    }

    /**
     * 随机默认勾选-借款用途
     *
     * @param lendPurposeDto 借款用途信息
     */
    private void randomLendUse(LendPurposeDto lendPurposeDto) {
        Random random = new Random();
        lendPurposeDto.getLendUseTypeBoList().get(random.nextInt(lendPurposeDto.getLendUseTypeBoList().size()) % (lendPurposeDto.getLendUseTypeBoList().size() + 1)).setSelected(true);
    }

    /**
     * 默认勾选-借款用途
     *
     * @param lendPurposeDto 借款用途信息
     * @param isPreLoan      是否是预借款
     * @param bizType        业务类型
     * @param loanLifeToken  借款生命周期
     */
    private void defaultSelectLendUse(LendPurposeDto lendPurposeDto, boolean isPreLoan, String bizType, String loanLifeToken) {
        //1220默认勾选逻辑升级
        boolean isHb = cacheService.queryLendUseChannel(loanLifeToken);
        //随机勾选逻辑
        if (BooleanUtils.isTrue(isPreLoan)) {
            dealDefaultSelectLendUse(lendPurposeDto, bizType);
        } else if (BooleanUtils.isNotTrue(isHb)) {
            randomLendUse(lendPurposeDto);
        } else {
            dealDefaultSelectLendUse(lendPurposeDto, bizType);
        }
    }

    private void dealDefaultSelectLendUse(LendPurposeDto lendPurposeDto, String bizType) {
        //by 业务类型勾选
        if (BizTypeCode.isBalanceTransfer(bizType) || BizTypeCode.isCash(bizType) || BizTypeCode.isHugeLoan(bizType) || BizTypeCode.isBusinessLoan(bizType)) {
            LendUseInfoBo lendUseInfoBo = configs.getDefaultLendUseInfo();
            Map<String, String> defaultLendUseDesc = lendUseInfoBo.getLendUseDefaultDesc();
            String lendUseDesc = StringUtil.isNotEmptyToString(defaultLendUseDesc.get(bizType));
            LendUseTypeBo lendUseTypeBo = lendPurposeDto.getLendUseTypeBoList().stream().filter(x -> lendUseDesc.equals(x.getLabel())).findFirst().orElse(null);
            if (null != lendUseTypeBo) {
                lendUseTypeBo.setSelected(true);
            } else {
                randomLendUse(lendPurposeDto);
            }
        } else {
            randomLendUse(lendPurposeDto);
        }
    }

    /**
     * 组装借款用途信息
     *
     * @param lendPurposeDto
     * @return
     */
    public String buildDefaultPurpose(LendPurposeDto lendPurposeDto, boolean isPreLoan, String bizType, String loanLifeToken) {
        if (lendPurposeDto != null && CollectionUtils.isNotEmpty(lendPurposeDto.getLendUseTypeBoList()) && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs)) {
            if (lendPurposeDto.getLendUseTypeBoList().stream().noneMatch(LendUseTypeBo::isSelected)) {
                try {
                    defaultSelectLendUse(lendPurposeDto, isPreLoan, bizType, loanLifeToken);
                } catch (Exception e) {
                    log.info("组装默认勾选借款用途异常");
                    randomLendUse(lendPurposeDto);
                }
            }
            Map<String, String> lendOptimizeConfig = configs.getLendOptimizeConfig();
            if (MapUtils.isNotEmpty(lendOptimizeConfig)) {
                /**借款3.0*/
                if (configs.getLendV3Gray() == 1) {
                    return lendOptimizeConfig.get(CommonConstants.LEND_V3_DEFAULT_LEND_PURPOSE_CONTENT);
                }
                return lendOptimizeConfig.get(CommonConstants.DEFAULT_LEND_PURPOSE_CONTENT);
            }
        }
        return null;
    }

    /**
     * 组装推荐分期信息
     *
     * @param stage
     * @param stageInfo
     * @return
     */
    public RecommendStageInfoItem buildRecommendStageItem(Integer stage, StageInfo stageInfo) {
        if (stageInfo != null && CollectionUtils.isNotEmpty(stageInfo.getStageList()) && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs)) {
            if (stageInfo.getStageList().stream().anyMatch(stageBo -> stage.equals(stageBo.getKey()) && StringUtils.isNotEmpty(stageBo.getTagText()))) {
                return null;
            } else {
                StageInfo.StageDetail defaultStageBo = stageInfo.getStageList().stream().filter(stageDetail -> StringUtils.isNotEmpty(stageDetail.getTagText())).findFirst().orElse(null);
                if (defaultStageBo != null) {
                    Map<String, String> lendOptimizeConfig = configs.getLendOptimizeConfig();
                    if (MapUtils.isNotEmpty(lendOptimizeConfig)
                            && StringUtils.isNotEmpty(lendOptimizeConfig.get(CommonConstants.RECOMMEND_STAGE_BUTTON_DESC))
                            && StringUtils.isNotEmpty(lendOptimizeConfig.get(CommonConstants.RECOMMEND_STAGE_CONTENT))) {
                        return RecommendStageInfoItem.builder()
                                .recommendStageButtonDesc(lendOptimizeConfig.get(CommonConstants.RECOMMEND_STAGE_BUTTON_DESC))
                                .recommendStageContent(String.format(lendOptimizeConfig.get(CommonConstants.RECOMMEND_STAGE_CONTENT), defaultStageBo.getKey())).build();
                    }
                }
            }
        }
        return null;
    }

    //重资产
    public RateInfo buildHeavyRateInfo(TryLendV2Info tryLendV2Info, MoreThanRateConfig moreThanRateConfig, String assetBank, Integer stageNo, LendSchemeTrailResp lendSchemeTrailResp) {
        BigDecimal nominalAnnualFeeRate = lendSchemeTrailResp.getNameAnnualFeeRate();
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate();
        String feeRate = lendSchemeTrailResp.getFeeRate();
        BigDecimal lendRateIRR = lendSchemeTrailResp.getLendRateIRRPreposition();
        BigDecimal irrByDay = lendSchemeTrailResp.getIrrByDay();
        Map<String, RateInfo> signRateInfoConfig = configs.getSignRateInfoConfig();
        if (MapUtils.isEmpty(signRateInfoConfig)) {
            return null;
        }
        RateInfo rateInfo = signRateInfoConfig.get(assetBank);
        String rate = "";
        if (null == rateInfo) {
            rateInfo = signRateInfoConfig.get(DEFAULT_KEY);
            rate = signRateInfoConfig.get(DEFAULT_KEY).getRate();
        } else {
            rate = rateInfo.getRate();
        }
        //获取配置中的利率类型
        boolean showNominalRate = rate.contains("#nominalAnnualRate") || rate.contains("#nominalDayRate") || rate.contains("#nominalMonthRate");
        boolean showRealRate = rate.contains("#realAnnualRate") || rate.contains("#realDayRate") || rate.contains("#nominalMonthRate");

        //重资产特殊资方处理：取lendRateIRR
        MoreThanRateConfig.HeavyRateConfig heavy = moreThanRateConfig.getHeavy();
        if (null != heavy && CollectionUtils.isNotEmpty(heavy.getBankList()) && heavy.getBankList().stream().anyMatch(x -> x.equals(assetBank))) {
            nominalAnnualFeeRate = lendRateIRR;
            realAnnualFeeRate = lendRateIRR;
        } else if (lendH5Manage.freeRepayV2DefaultGray(tryLendV2Info)) {
            //灵活二期需求，判断是否属于灵活还款产品
            nominalAnnualFeeRate = irrByDay;
            realAnnualFeeRate = irrByDay;
        }
        //计算年化失败
        boolean calcuAnnualFail = false;
        //超过最大年化35.99%
        boolean moreThanMaxFeeRate = false;
        if (showNominalRate) {
            calcuAnnualFail = nominalAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = nominalAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        } else if (showRealRate) {
            calcuAnnualFail = realAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = realAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        }
        rate = buildRateOld(rate, calcuAnnualFail, moreThanMaxFeeRate, feeRate, assetBank, nominalAnnualFeeRate, realAnnualFeeRate, stageNo);
        //灵活还款dialog处理
        return RateInfo.builder().dialog(rateInfo.getDialog()).rate(rate).rule(rateInfo.getRule()).build();
    }

    /**
     * 构建轻资产利率信息
     *
     * @param moreThanRateConfig   利率配置信息
     * @param assetBank            资方
     * @param stageNo              期数
     * @param raiseWithReductionBo 降额信息
     * @param lendSchemeTrailResp  借款试算信息
     * @return 轻资产利率信息
     */
    public RateInfo buildLightRateInfo(MoreThanRateConfig moreThanRateConfig, String assetBank, Integer stageNo, RaiseWithReductionBo raiseWithReductionBo, LendSchemeTrailResp lendSchemeTrailResp, String loanLifeToken) {
        // 判断当前用户是否支持权益
        boolean canUseEquity = cacheService.queryCanUseEquity(loanLifeToken);
        if (BooleanUtils.isTrue(canUseEquity)) {
            // 权益场景试算利率信息
            return getEquityRateInfo(lendSchemeTrailResp);
        } else {
            // 正常试算利率信息
            return getNormalRateInfo(moreThanRateConfig, assetBank, stageNo, raiseWithReductionBo, lendSchemeTrailResp);
        }
    }

    /**
     * 获取支持权益场景下，费率信息
     *
     * @param lendSchemeTrailResp 借款试算返回信息
     * @return 费率信息
     */
    private RateInfo getEquityRateInfo(LendSchemeTrailResp lendSchemeTrailResp) {
        Map<String, RateInfo> signRateInfoConfig = configs.getSignRateInfoConfig();
        RateInfo rateInfo = signRateInfoConfig.get(EQUITY_KEY);
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate();
        BigDecimal customerIRR = lendSchemeTrailResp.getCustomerIRRPreposition();
        customerIRR = LoandealUtils.nvl(customerIRR, BigDecimal.ZERO);
        if (customerIRR.compareTo(BigDecimal.ZERO) != 0) {
            realAnnualFeeRate = customerIRR;
        }
        return RateInfo.builder().dialog(rateInfo.getDialog())
                .rate(rateInfo.getRate())
                .rule(rateInfo.getRule())
                .equityRate(ANNUAL_DF.format(realAnnualFeeRate))
                .build();
    }

    /**
     * 获取正常试算利率信息
     *
     * @param moreThanRateConfig   利率配置信息
     * @param assetBank            资方
     * @param stageNo              期数
     * @param raiseWithReductionBo 降额信息
     * @param lendSchemeTrailResp  借款试算信息
     * @return 正常试算利率信息
     */
    @Nullable
    private RateInfo getNormalRateInfo(MoreThanRateConfig moreThanRateConfig, String assetBank, Integer stageNo, RaiseWithReductionBo raiseWithReductionBo, LendSchemeTrailResp lendSchemeTrailResp) {
        BigDecimal nominalAnnualFeeRate = lendSchemeTrailResp.getNameAnnualFeeRate();
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate();
        String feeRate = lendSchemeTrailResp.getFeeRate();
        BigDecimal customerIRR = lendSchemeTrailResp.getCustomerIRRPreposition();
        customerIRR = LoandealUtils.nvl(customerIRR, BigDecimal.ZERO);
        if (customerIRR.compareTo(BigDecimal.ZERO) != 0) {
            nominalAnnualFeeRate = customerIRR;
            realAnnualFeeRate = customerIRR;
        }
        Map<String, RateInfo> signRateInfoConfig = configs.getSignRateInfoConfig();
        if (MapUtils.isEmpty(signRateInfoConfig)) {
            return null;
        }
        RateInfo rateInfo = signRateInfoConfig.get(assetBank);
        String rate = "";
        if (null == rateInfo) {
            rateInfo = signRateInfoConfig.get(DEFAULT_KEY);
            rate = signRateInfoConfig.get(DEFAULT_KEY).getRate();
        } else {
            rate = rateInfo.getRate();
        }
        //获取配置中的利率类型
        boolean showNominalRate = rate.contains("#nominalAnnualRate") || rate.contains("#nominalDayRate") || rate.contains("#nominalMonthRate");
        boolean showRealRate = rate.contains("#realAnnualRate") || rate.contains("#realDayRate") || rate.contains("#nominalMonthRate");

        //轻资产配置里-写死利率特殊处理
        if (!showNominalRate && !showRealRate) {
            return RateInfo.builder().dialog(rateInfo.getDialog()).rate(rate).rule(rateInfo.getRule()).build();
        }

        //计算年化失败
        boolean calcuAnnualFail;
        //超过最大年化35.99%
        boolean moreThanMaxFeeRate;
        if (showNominalRate) {
            calcuAnnualFail = nominalAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = nominalAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        } else {
            calcuAnnualFail = realAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = realAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        }

        MoreThanRateConfig.LightRateConfig light = moreThanRateConfig.getLight();
        if (null != light && CollectionUtils.isNotEmpty(light.getBankList()) && light.getBankList().stream().anyMatch(x -> x.equals(assetBank))) {
            rate = buildRateForLight(rate, stageNo, calcuAnnualFail, showNominalRate, showRealRate, light, nominalAnnualFeeRate, realAnnualFeeRate, rateInfo, raiseWithReductionBo);
        } else {
            rate = buildRateOld(rate, calcuAnnualFail, moreThanMaxFeeRate, feeRate, assetBank, nominalAnnualFeeRate, realAnnualFeeRate, stageNo);
        }
        return setRateOf24TrialGray(lendSchemeTrailResp, rateInfo, rate);
    }

    /**
     * 基于36->24灰度，设置年化利率，主要由划线利率和真实券后利率两个组成
     *
     * @param lendSchemeTrailResp 算费结果
     * @param rateInfo            算费利率信息
     * @param rate                真实综合年化费率
     * @return 费率信息
     */
    private static RateInfo setRateOf24TrialGray(LendSchemeTrailResp lendSchemeTrailResp, RateInfo rateInfo, String rate) {
        if (BooleanUtils.isTrue(lendSchemeTrailResp.getTwentyFourTrialGray())
                && StringUtils.isNotBlank(rateInfo.getDeletedRate())
                && rateInfo.getDeletedRate().equals(rateInfo.getRealRate())) {
            // 不展示36利率灰度打开情况下，如果存在划线利率与借款利率一致的情况下，则不返回划线利率
            return RateInfo.builder().dialog(rateInfo.getDialog()).rate(rate).rule(rateInfo.getRule()).realRate(rateInfo.getRealRate()).build();
        } else {
            return RateInfo.builder().dialog(rateInfo.getDialog()).rate(rate).rule(rateInfo.getRule()).deletedRate(rateInfo.getDeletedRate()).realRate(rateInfo.getRealRate()).build();
        }
    }

    private String buildRateForLight(String rate, Integer stageNo, boolean annualFail, boolean showNominalRate, boolean showRealRate, MoreThanRateConfig.LightRateConfig light, BigDecimal nominalAnnualFeeRate, BigDecimal realAnnualFeeRate, RateInfo rateInfo, RaiseWithReductionBo raiseWithReductionBo) {
        if (annualFail) {
            return DEFAULT_REPAY_STAGE_TIPS;
        }

        //根据配置中获取对应的利率
        BigDecimal sourceRate = null;
        if (showNominalRate) {
            sourceRate = nominalAnnualFeeRate;
        } else if (showRealRate) {
            sourceRate = realAnnualFeeRate;
        }
        //是否超过配置对应利率,多场景覆盖LE返回的利率
        BigDecimal resultRate = null;
        BigDecimal lowerRate = new BigDecimal(light.getLowerRate());
        BigDecimal upperRate = new BigDecimal(light.getUpperRate());
        int compareLower = sourceRate.compareTo(lowerRate);
        int compareUpper = sourceRate.compareTo(upperRate);
        if (compareLower < 0) {
            resultRate = sourceRate;
        } else if (compareUpper < 0) {
            resultRate = lowerRate;
        } else {
            throw new CjjClientException(ErrorResponseConstants.CANT_FIND_LEND_PRODUCT_CODE, ErrorResponseConstants.CANT_FIND_LEND_PRODUCT_MSG, CjjException.ErrorLevel.FATAL);
        }
        //构建最后显示结果
        //计算月利率与日利率
        String annualRate = ANNUAL_DF.format(resultRate);
        String dayRate = DAY_DF.format(resultRate.divide(new BigDecimal(360), 5, BigDecimal.ROUND_HALF_UP));
        String monthRate = DAY_DF.format(resultRate.divide(new BigDecimal(12), 5, BigDecimal.ROUND_HALF_UP));
        //新增期费率
        String stageRate = "";
        if (null != stageNo) {
            stageRate = ANNUAL_DF.format(resultRate.divide(new BigDecimal(stageNo), 5, BigDecimal.ROUND_HALF_UP));
        }

        //对于轻资产XXX版本后要有新的展示
        if (raiseWithReductionBo != null && raiseWithReductionBo.getRateDifference() >= configs.getLightRaiseRateTangentConfigs().getAssetRate() && ParameterThreadLocal.getIv() > configs.getLightSignRateInfoConfig()) {
            rateInfo.setDeletedRate(ANNUAL_DF.format(raiseWithReductionBo.getPreviousRate()));
            rateInfo.setRealRate(annualRate);
            rate = rate.replace("#realAnnualRate", "");
        }

        rate = rate.replace("#nominalAnnualRate", annualRate)
                .replace("#nominalMonthRate", monthRate)
                .replace("#nominalDayRate", dayRate)
                .replace("#realAnnualRate", annualRate)
                .replace("#realMonthRate", monthRate)
                .replace("#realDayRate", dayRate)
                .replace("#stageRate", stageRate);
        return rate;
    }


    private String buildRateOld(String rate, boolean annualFail, boolean moreThanMaxFeeRate, String feeRate, String assetBank, BigDecimal nominalAnnualFeeRate, BigDecimal realAnnualFeeRate, Integer stageNo) {
        if (annualFail) {
            rate = DEFAULT_REPAY_STAGE_TIPS;
        } else if (moreThanMaxFeeRate) {
            Map<String, String> repaymentWayTipConfig = configs.getRepaymentWayTipConfig();
            if (MapUtils.isNotEmpty(repaymentWayTipConfig) && StringUtils.isNotEmpty(feeRate)) {
                //超过默认费率，展示期费率
                String monthFeeRate = ANNUAL_DF.format(new BigDecimal(feeRate));
                rate = StringUtils.isNotEmpty(repaymentWayTipConfig.get(assetBank)) ? repaymentWayTipConfig.get(assetBank) : DEFAULT_KEY_TIP;
                rate = String.format(rate, monthFeeRate);
            } else {
                rate = DEFAULT_REPAY_STAGE_TIPS;
            }
        } else {
            //计算月利率与日利率
            String nominalAnnualRate = ANNUAL_DF.format(nominalAnnualFeeRate);
            String nominalDayRate = DAY_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(360), 5, BigDecimal.ROUND_HALF_UP));
            String nominalMonthRate = DAY_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(12), 5, BigDecimal.ROUND_HALF_UP));
            String realAnnualRate = ANNUAL_DF.format(realAnnualFeeRate);
            String realDayRate = DAY_DF.format(realAnnualFeeRate.divide(new BigDecimal(360), 5, BigDecimal.ROUND_HALF_UP));
            String realMonthRate = DAY_DF.format(realAnnualFeeRate.divide(new BigDecimal(12), 5, BigDecimal.ROUND_HALF_UP));
            //新增期费率
            String stageRate = "";
            if (null != stageNo) {
                stageRate = ANNUAL_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(stageNo), 5, BigDecimal.ROUND_HALF_UP));
            }
            rate = rate.replace("#nominalAnnualRate", nominalAnnualRate)
                    .replace("#nominalMonthRate", nominalMonthRate)
                    .replace("#nominalDayRate", nominalDayRate)
                    .replace("#realAnnualRate", realAnnualRate)
                    .replace("#realMonthRate", realMonthRate)
                    .replace("#realDayRate", realDayRate)
                    .replace("#stageRate", stageRate);
        }
        return rate;
    }


    /**
     * 调路由前，筛选最优的一张优惠券
     *
     * @param req
     * @param assetBank
     * @param assetProductId
     * @param tryLendV2Info
     * @param bizType
     * @return
     */
    @CostTimeAopSlice
    public List<CouponInfoVo> routeCouponId(TrialSchemeV2Req req, String assetBank, String assetProductId, TryLendV2Info tryLendV2Info, String bizType) {
        // 下线开关
        if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_TS_ROUTE_COUPON)) {
            return new ArrayList<>();
        }
        //记录调用耗时
        long start = System.currentTimeMillis();
        List<CouponInfoVo> couponInfoVos = couponService.requestCouponFrontList(req.getUid(), bizType, assetBank, assetProductId, req.getStage(), req.getLendAmount(), tryLendV2Info.getAvailableMaxLend(), tryLendV2Info.getProductCd(), req.getRepaymentWayType(), req.getLoanLifeToken(), req.getHasSelectedEquity());
        long end = System.currentTimeMillis();
        cacheService.cacheLendSchemeCouponTimeConsuming(ParameterThreadLocal.getRequestId(), end - start);
        if (CollectionUtils.isEmpty(couponInfoVos)) {
            return new ArrayList<>();
        }
        return couponInfoVos;
    }

    public void agreementSubmitButton(TrialSchemeV2Resp trialSchemeV2Resp, String loanLifeToken, Boolean lendV5Flag) {
        if (0 == configs.getH5LendGraySwitchConfig()) {
            return;
        }
        String defaultButtonText = getAgreementSubmitButton(loanLifeToken, lendV5Flag);
        trialSchemeV2Resp.setSubmitButtonText(defaultButtonText);
    }

    public String getAgreementSubmitButton(String loanLifeToken, Boolean lendV5Flag) {
        String defaultButtonText = "提交借款";
        try {
            String assetBank = cacheService.getAssetBank(loanLifeToken);
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            String accountType = cacheService.getAccountType(loanLifeToken);
            if (BooleanUtils.isTrue(lendV5Flag) && lendSchemeConfigs.getMultiAgreementConfig().isAgreementOptimizeSwitch()) {
                if (!agreementAppendService.showStatic(loanLifeToken, assetBank, accountType)) {
                    //需要强制阅读
                    defaultButtonText = h5LendConfig.getReadAgreementButtonText() == null ? defaultButtonText : h5LendConfig.getReadAgreementButtonText();
                } else {
                    defaultButtonText = h5LendConfig.getNoneReadAgreementButtonText() == null ? defaultButtonText : h5LendConfig.getNoneReadAgreementButtonText();
                }
            } else {
                PbcAgreementPopBo licenseAgreement;
                if (switchConfigService.getAgreementConfBetterSwitch(assetBank)) {
                    licenseAgreement = cacheService.getLicenseAgreement(loanLifeToken);
                } else {
                    licenseAgreement = faceIdentifyService.queryAgreementConfig(assetBank, loanLifeToken);
                }
                if (licenseAgreement != null && licenseAgreement.getShowAgreement()) {
                    //需要强制阅读
                    defaultButtonText = h5LendConfig.getReadAgreementButtonText() == null ? defaultButtonText : h5LendConfig.getReadAgreementButtonText();
                } else {
                    defaultButtonText = h5LendConfig.getNoneReadAgreementButtonText() == null ? defaultButtonText : h5LendConfig.getNoneReadAgreementButtonText();
                }
            }
        } catch (Exception e) {
            log.info("agreementSubmitButton异常:{}", e.getMessage());
        }
        return defaultButtonText;
    }


    public BankRateInfo signBankRateInfo(String assetBank, BigDecimal capitalIRRPreposition) {
        //轻资产
        if (StringUtils.isNotEmpty(assetBank) && assetBankConfigService.isLightAssetBank(assetBank)) {
            return null;
        }
        //重资产
        Map<String, BankRateInfo> signBankRateInfoConfig = configs.getSignBankRateInfoConfig();
        if (MapUtils.isEmpty(signBankRateInfoConfig)) {
            return null;
        }
        BankRateInfo bankRateInfo = signBankRateInfoConfig.get(assetBank);
        if (null == bankRateInfo) {
            return null;
        }
        String rate = bankRateInfo.getRate();
        if (StringUtils.isEmpty(rate)) {
            return null;
        }

        if (null == capitalIRRPreposition) {
            return null;
        }

        BigDecimal minBigDecimal = new BigDecimal(signBankRateInfoConfig.get("min").getRate());
        BigDecimal maxBigDecimal = new BigDecimal(signBankRateInfoConfig.get("max").getRate());

        if (capitalIRRPreposition.compareTo(minBigDecimal) <= 0) {
            return null;
        }
        if (capitalIRRPreposition.compareTo(maxBigDecimal) > 0) {
            return null;
        }
        bankRateInfo.setRate(String.format(rate, ANNUAL_DF.format(capitalIRRPreposition)));
        return bankRateInfo;

    }
}
