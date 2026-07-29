package cn.caijiajia.hbloandeal.service.lendv3.trialScheme;

import cn.caijiajia.bankgateway.common.req.GetLightAssetLimitReq;
import cn.caijiajia.bankgateway.common.req.GetLightAssetRateReq;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetLimitResp;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetRateResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.CouponLevelInfoConfig;
import cn.caijiajia.hbloandeal.bo.LightPersonalInformationBo;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.lendv2.ObtainDataInfo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.ButtonBo;
import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.*;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.constants.SwitchConstant;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LendV5SupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.UserProfessionConfigService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendPurposeService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.RepaymentWayNewService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.*;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.bo.StageBo;
import cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightManageService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.ACADEMIC;

@Slf4j
@Service
public class LightTrialSchemeService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendV2ObtainDataProcessor lendV2ObtainDataProcessor;

    @Autowired
    private LendV2RepaymentService lendV2RepaymentService;

    @Autowired
    private TrialSchemeV2Service trialSchemeV2Service;

    @Autowired
    private RepaymentWayNewService repaymentWayNewService;

    @Autowired
    private LendPurposeService lendPurposeService;

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private UserProfessionConfigService userProfessionConfigService;

    @Autowired
    private LendV2InsureService insureService;

    @Autowired
    private UnionLoanService unionLoanService;

    @Autowired
    private LightTrialSchemeService lightTrialSchemeService;

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private LightManageService lightManageService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PersonalInformationService personalInformationService;

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private LoanAmountService loanAmountService;

    @Autowired
    private LendLocationService lendLocationService;

    @Autowired
    private LendSchemeConfigs schemeConfigs;

    @Autowired
    private LendV5SupportService lendV5SupportService;

    @Autowired
    private SwitchConfigService switchConfigService;

    private static final String VALUE_LOW_RATE = "lowRate";

    private static final String FORMAT_KEY = "-%s元";

    public TrialSchemeV2RespForClient trialScheme(TrialSchemeV2Req req) {
        log.info("轻资产重构-试算流程开始:{}", req.getUid());
        String loanLifeToken = req.getLoanLifeToken();
        String assetBank = getAssetBank(req.getLightOfBankAndAssetId());
        String assetId = getAssetId(req.getLightOfBankAndAssetId());
        // 缓存金额，期数(后续发动码会用)
        cacheService.cacheLendAmount(req.getLoanLifeToken(), req.getLendAmount());
        cacheService.cacheStage(req.getLoanLifeToken(), req.getStage());
        //缓存资金包-每次重新试算都更新该缓存
        cacheService.cacheAssetIdAndBank(loanLifeToken, assetId, assetBank);
        //记录-轻资产重构相关流水信息
        recordService.storageLightLendRecordForTrialSchemeV2(assetBank, loanLifeToken);
        //使用缓存的tryLend的路由结果；
        TryLendV2Info tryLendV2Info = cacheService.getTryLendV2Info(loanLifeToken);
        //轻资产资金方添加固定话术提示(例：本次借款由bank提供...)
        if (BooleanUtils.isNotTrue(req.getLendV5Flag())){
            buildLightFixedTip(tryLendV2Info);
        }
        log.info("轻资产重构-试算接口，使用缓存中的上次路由数据,uid:{}，data：{}", ParameterThreadLocal.getUid(), JSON.toJSONString(tryLendV2Info));
        ObtainDataInfo obtainDataInfo = lendV2ObtainDataProcessor.obtainDataProcess(req);
        //获取试算结果
        LendSchemeTrailResp lendSchemeTrailResp = obtainDataInfo.getLendSchemeTrailResp();
        List<AssetBank> assetBankList = lendSchemeTrailResp.getAssetBanks();
        //根据用户选择，重新设置最大可借金额
        washAgainMaxAmount(tryLendV2Info,req);
        //根据用户选择，会员资方屏蔽需求，需要更新tryLendV2Info返回值里的资金包
        washAgainVipBank(tryLendV2Info, assetBank, assetId);
        //根据用户选择，重新设置默认资方卡
        washAgainDefaultBank(tryLendV2Info, req.getLightOfBankAndAssetId());
        //根据用户选择，重新设置默认分期
        washAgainDefaultStage(tryLendV2Info, req.getLightOfBankAndAssetId(), req.getStage());
        String uid = req.getUid();
        String bizType = cacheService.getBizType(loanLifeToken);
        String lendType = req.getLendType();
        Integer stage = req.getStage();
        Integer lendAmount = req.getLendAmount();

        //轻资产试算营销位提额降息(营销位CouponMarket你包含在tryLendV2Info中的)
        UsersDiscountInfo usersDiscountInfo = null;
        RaiseWithReductionBo raiseWithReductionBo = null;
        if (1 == configs.getLightLendCouponMarketSwitchConfig() && (!LendTypeEnum.LIGHT_PRELOAN.name().equals(tryLendV2Info.getLendType()))) {
            //提额降息信息
            raiseWithReductionBo = raiseWithReduction(uid, assetBank);
            usersDiscountInfo = lightTrialRaiseOrRate(uid, assetBank, lendAmount, tryLendV2Info, lendSchemeTrailResp, raiseWithReductionBo);
        }

        //轻资产还款计划
        RepayPlanLightInfo repayPlanLightInfo = buildRepayPlanLightInfo(lendSchemeTrailResp, req, tryLendV2Info, raiseWithReductionBo);

        // 卡信息；
        LendV2CardService.LendAndRepayCardDto lendAndRepayCardDto = obtainDataInfo.getLendAndRepayCardDto();

        // 借款用途；
        LendPurposeDto lendPurposeDto = lendPurposeService.obtainLendPurposeDto(assetBankList, bizType, lendType, assetBank, uid,loanLifeToken);

        // 借款协议；
        AssetLoanAgreementResp assetLoanAgreementResp = faceIdentifyService.obtainAssetLoanAgreement(lendType,uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendAndRepayCardDto.getLendCardId(), lendAndRepayCardDto.getRepayCardId(), assetId);

        String defaultLendPurposeContent = trialSchemeV2Service.buildDefaultPurpose(lendPurposeDto,false,bizType,loanLifeToken);

        //职业信息；
        UserProfessionBo userProfessionBo = userProfessionConfigService.obtainUserOccupationBo(uid, assetBank, bizType, loanLifeToken);
        recordService.storageUserOccupationRecord(userProfessionBo, loanLifeToken);

        InsureDto insureDto = null;
        Object tyingBo = null;
        try { // 保险搭售异常不影响试算主流程
            // 调用保险接口；
            InsureQueryResp insureResp = obtainDataInfo.getInsureQueryResp();
            // 保险信息；
            insureDto = insureService.obtainInsureInfo(insureResp, bizType, assetBank, lendAmount, stage, lendAndRepayCardDto.getLendCardId(), lendAndRepayCardDto.getRepayCardId());
            // 搭售信息；
            tyingBo = insureService.obtainTyingInfo(insureResp);
        } catch (Exception e) {
            log.error("轻资产借款3.0-试算接口-保险搭售信息异常", e);
        }

        // 联合贷款新增展示内容
        String unionLendDesc = null;
        ButtonBo lendButton = null;
        UnionLoanReq unionLoanReq = UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(lendAmount).bank(assetBank).stage(stage).build();
        if (configs.getUnionLendV2Switch() == 1 && unionLoanService.checkUnion(unionLoanReq)) {
            Map<String, UnionLoanBo> unionLoanAssetMap = configs.getUnionLoanConfig();
            UnionLoanBo unionLoanBo = unionLoanAssetMap.get(assetBank);
            unionLendDesc = unionLoanBo.getLendDesc();
            lendButton = ButtonBo.builder().text(unionLoanBo.getButtonText()).url(unionLoanBo.getButtonUrl()).build();
            log.info("轻资产借款3.0-试算接口-联合贷款展示内容,unionLendDesc:{},lendButton:{}", unionLendDesc, JSON.toJSONString(lendButton));
        }

        //借款协议里利率展示
        RateInfo rateInfo = trialSchemeV2Service.signRateInfo(null, raiseWithReductionBo, assetBank, stage, lendSchemeTrailResp);

        //H5支持轻资产-分期列表
        buildLightH5StageInfo(tryLendV2Info.getBankBorrowInfo());

        //H5支持轻资产-还款方式
        buildLightH5RepaymentMethodInfo(req, tryLendV2Info.getBankBorrowInfo(), lendSchemeTrailResp);

        //H5支持轻资产-还款信息；
        RepaymentInfoDto trialSchemeRepaymentInfo = configs.getH5LendGraySwitchConfig() == 1 ? repayPlanLightInfo.getRepayDetailBo() : null;

        //轻资产借款所在地(原生客户端lendType为空)
        LendLocationDto lendLocationDto = lendLocationService.obtainLendLocation(loanLifeToken,lendAmount, stage, req.getRepaymentWayType(), bizType, assetBank, LendTypeEnum.LOAN.name(),assetId);
        log.info("借款2.0-试算接口-借款所在地：{}", JSON.toJSONString(lendLocationDto));

        //婚姻、收入、公司
        LightPersonalInformationBo lightPersonalInformationBo = lightPersonalInformation(uid, assetBank,loanLifeToken);


        // 返回数据；
        TrialSchemeV2Resp resp = TrialSchemeV2Resp.builder()
                .tryLendV2Info(tryLendV2Info)
                .repayPlanLightInfo(repayPlanLightInfo)
                .lendInsureBo(insureDto)
                .tyingBo(tyingBo)
                .lendCardInfoResp(lendAndRepayCardDto.getLendCardDto())
                .repayCardInfoResp(lendAndRepayCardDto.getRepayCardDto())
                .lendUseTypeBo(lendPurposeDto)
                .assetLoanAgreement(assetLoanAgreementResp)
                .userProfessionBo(userProfessionBo)
                .unionLendDesc(unionLendDesc)
                .lendButton(lendButton)
                .defaultLendPurposeContent(defaultLendPurposeContent)
                .fixedBottom(configs.getLendFixedBottomSwitch() != null && configs.getLendFixedBottomSwitch() == 1 && AppVersionConfig.supported(AppVersionEnum.LEND_OPTIMIZE, configs))
                .rateInfo(rateInfo)
                .isLightProcess(true)
                .usersDiscountInfo(usersDiscountInfo)
                .repayDetailBo(trialSchemeRepaymentInfo)
                .lendLocationDto(lendLocationDto)
                .income(lightPersonalInformationBo.getIncomeInfo())
                .marriage(lightPersonalInformationBo.getMarriageInfo())
                .company(lightPersonalInformationBo.getCompanyInfo())
                .build();

        //H5提交底部按钮文案
        trialSchemeV2Service.agreementSubmitButton(resp, req.getLoanLifeToken(), req.getLendV5Flag());
        //记录流水-成功试算
        recordService.storageSuccessSchemeRecord(req.getLoanLifeToken(),null);
        return new TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer().transfer(resp);
    }

    /**
     * 试算提额降息
     *
     * @param uid
     * @param assetBank
     * @param lendAmount
     * @param tryLendV2Info
     * @param lendSchemeTrailResp
     * @param raiseWithReductionBo
     */
    private UsersDiscountInfo lightTrialRaiseOrRate(String uid, String assetBank, Integer lendAmount, TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp, RaiseWithReductionBo raiseWithReductionBo) {
        //轻资产营销位组装
        CouponMarket couponMarket = buildLightLendMarket(uid, lendAmount, assetBank, tryLendV2Info, raiseWithReductionBo, lendSchemeTrailResp);
        tryLendV2Info.setCouponMarket(couponMarket);

        //轻资产优惠合计组装
        return buildLendLowerInterestRate(uid, raiseWithReductionBo, lendSchemeTrailResp,assetBank);
    }


    /**
     * 构建借款降息信息
     * @return UsersDiscountInfo 返回借款降息信息
     */
    public UsersDiscountInfo buildLendLowerInterestRate(String uid, RaiseWithReductionBo raiseWithReductionBo, LendSchemeTrailResp lendSchemeTrailResp,String assetBank) {
        //优质可以专项逻辑下线，预留方法 如后续需要增加逻辑，可直接改这个方法
        return null;
    }

    /**
     * 轻资产营销位组装
     *
     * @param uid
     * @param lendAmount
     * @param assetBank
     * @param tryLendV2Info
     * @param raiseWithReductionBo
     * @param lendSchemeTrailResp
     * @return
     */
    public CouponMarket buildLightLendMarket(String uid, Integer lendAmount, String assetBank, TryLendV2Info tryLendV2Info, RaiseWithReductionBo raiseWithReductionBo, LendSchemeTrailResp lendSchemeTrailResp) {
        //根据标签灰度过滤
        if (lightManageService.needShowLightLendCouponMarket(uid)) {
            return null;
        }

        BankLightBorrowInfo bankBorrowInfo = tryLendV2Info.getBankBorrowInfo();
        List<BankLightBorrowInfo.BankInfo> banksInfo = bankBorrowInfo.getBanksInfo();
        BankLightBorrowInfo.BankInfo lightBank = banksInfo.stream().filter(bankInfo -> assetBank.equals(bankInfo.getBank())).findFirst().orElse(null);

        //当用户输入的借款金额为最大可借金额，营销位不做推荐展示
        if (lightBank == null || lendAmount.equals(lightBank.getMaxAmount())) {
            return null;
        }

        //提额降息营销位处理
        CouponLevelInfoConfig lightLendMarketingConfigs = configs.getLightLendMarketingConfigs();
        //getRaiseLimitDifference会有默认值0
        Integer raiseLimitDifference = MoneyUtil.fen2Yuan(raiseWithReductionBo.getRaiseLimitDifference());
        String message;
        Integer availableAmount;
        Integer stage;
        String buttonText;
        List<CouponLevelInfoConfig.CouponLevelInfo> scene1 = lightLendMarketingConfigs.getScene1();
        if (raiseLimitDifference >= configs.getLightRaiseRateTangentConfigs().getAssetLimit()) {
            CouponLevelInfoConfig.CouponLevelInfo couponLevelInfo1 = scene1.stream().filter(couponLevelInfo -> couponLevelInfo.getLevel().equals(1)).findFirst().orElse(new CouponLevelInfoConfig.CouponLevelInfo());
            message = String.format(couponLevelInfo1.getMessage(), raiseLimitDifference);

            availableAmount = lightBank.getAvailableAmount();
            StageInfo.StageDetail stageDetail = Optional.ofNullable(lightBank.getStageInfo()).map(StageInfo::getStageList).orElse(new ArrayList<>()).stream()
                    .filter(x -> BooleanUtils.isTrue(x.isEnable()))
                    .sorted(Comparator.comparing(StageInfo.StageDetail::getKey).reversed())
                    .collect(Collectors.toList()).get(0);
            stage = stageDetail.getKey();
            buttonText = couponLevelInfo1.getButtonName();
        } else if (raiseWithReductionBo.getRateDifference() >= configs.getLightRaiseRateTangentConfigs().getAssetRate()) {
            List<CouponLevelInfoConfig.CouponLevelInfo> scene2 = lightLendMarketingConfigs.getScene2();
            CouponLevelInfoConfig.CouponLevelInfo couponLevelInfo2 = scene2.stream().filter(couponLevelInfo -> couponLevelInfo.getLevel().equals(1)).findFirst().orElse(new CouponLevelInfoConfig.CouponLevelInfo());
            message = String.format(couponLevelInfo2.getMessage(), MoneyUtil.fen2Yuan(lightBank.getAvailableAmount()), MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getTotalCutInterestAmount()));

            availableAmount = lightBank.getAvailableAmount();

            StageInfo.StageDetail stageDetail = Optional.ofNullable(lightBank.getStageInfo()).map(StageInfo::getStageList).orElse(new ArrayList<>()).stream()
                    .filter(x -> BooleanUtils.isTrue(x.isEnable()))
                    .sorted(Comparator.comparing(StageInfo.StageDetail::getKey).reversed())
                    .collect(Collectors.toList()).get(0);
            stage = stageDetail.getKey();
            buttonText = couponLevelInfo2.getButtonName();
        } else {
            return null;
        }
        return CouponMarket.builder().lendAmount(LendAmountUtils.floorBai(availableAmount)).stage(stage).message(message).buttonText(buttonText).build();
    }

    public RaiseWithReductionBo raiseWithReduction(String uid, String assetBank) {
        GetLightAssetRateResp lightAssetRate = null;
        GetLightAssetLimitResp lightAssetLimit = null;
        try{
            lightAssetRate = bankGatewayProxyService.getLightAssetRate(assetBank, GetLightAssetRateReq.builder().uid(uid).bank(assetBank).build());
            lightAssetLimit = bankGatewayProxyService.getLightAssetLimit(assetBank, GetLightAssetLimitReq.builder().uid(uid).bank(assetBank).build());
        }catch (Exception e){
            log.warn("轻资产试算流程-构建提额降息栏位-调用fundcore异常:assetBank-{}",assetBank,e);
        }

        BigDecimal rateDifference = new BigDecimal("0");
        BigDecimal previousRate = new BigDecimal("0");
        Integer raiseLimitDifference = 0;

        if (lightAssetRate != null) {
            BigDecimal currentRate = new BigDecimal(lightAssetRate.getCurrentRate());
            previousRate = new BigDecimal(lightAssetRate.getPreviousRate());

            rateDifference = previousRate.subtract(currentRate);
        }
        if (lightAssetLimit != null) {
            raiseLimitDifference = Integer.valueOf(lightAssetLimit.getChangeLimit());
        }
        log.info("提额降息,lightAssetRate:{},lightAssetLimit:{},previousRate:{},rateDifference:{},uid:{}", JSON.toJSON(lightAssetRate), JSON.toJSON(lightAssetLimit), previousRate, rateDifference, uid);
        return RaiseWithReductionBo.builder().previousRate(previousRate.floatValue()).rateDifference(rateDifference.floatValue()).raiseLimitDifference(raiseLimitDifference).build();
    }


    public RepayPlanLightInfo buildRepayPlanLightInfo(LendSchemeTrailResp lendSchemeTrailResp, TrialSchemeV2Req req, TryLendV2Info tryLendV2Info, RaiseWithReductionBo raiseWithReductionBo) {
        //获取资金包
        String lightOfBankAndAssetId = req.getLightOfBankAndAssetId();
        String assetBank = getAssetBank(lightOfBankAndAssetId);
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate();
        BigDecimal nameAnnualFeeRate = lendSchemeTrailResp.getNameAnnualFeeRate();
        BigDecimal customerIRR = LoandealUtils.nvl(lendSchemeTrailResp.getCustomerIRRPreposition(), BigDecimal.ZERO);
        String bizType = cacheService.getBizType(req.getLoanLifeToken());
        String uid = req.getUid();
        Integer stageNo = req.getStage();
        Date firstRepayDate = lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate();
        String feeRate = lendSchemeTrailResp.getFeeRate();
        TrailAnnualRateTipNewBo annualRateTipBo = configs.getTrailAnnualRateTipNewBo();
        Map<String, String> lightLendPageConfig = configs.getLightLendPageConfig();
        //从tryLend的缓存中获取当前试算资方对应的还款计划
        List<RepayPlanLightInfo> tryLendRepayPlanLights = Lists.newArrayList();
        List<BankLightBorrowInfo.BankInfo> banksInfo = Optional.ofNullable(tryLendV2Info)
                .map(TryLendV2Info::getBankBorrowInfo)
                .map(BankLightBorrowInfo::getBanksInfo).orElse(Lists.newArrayList());
        banksInfo.forEach(x -> {
            if (lightOfBankAndAssetId.equals(x.getLightOfBankAndAssetId())) {
                tryLendRepayPlanLights.add(x.getRepayPlanLightInfo());
            }
        });
        RepayPlanLightInfo tryLendRepayPlanLight = tryLendRepayPlanLights.get(0);
        Optional.ofNullable(tryLendRepayPlanLight.getRepaymentMethodLightList()).orElse(Lists.newArrayList()).forEach(x -> {
            String repaymentWayTip = trialSchemeV2Service.getRepaymentWayTip(nameAnnualFeeRate, realAnnualFeeRate, customerIRR, feeRate, firstRepayDate, annualRateTipBo, bizType, stageNo, assetBank, uid, x.getRepaymentWayType(), lendSchemeTrailResp.getLendRateIRRPreposition());
            RepaymentWayBo repaymentWayBo = repaymentWayNewService.buildRepaymentWayInfo(repaymentWayTip);
            x.setTips(repaymentWayBo.getTips());

        });
        // 还款计划信息；
        RepaymentInfoDto trialSchemeRepaymentInfo = lendV2RepaymentService.obtainRepayDetailInfo(AccountType.ACCOUNT_TYPE_LIGHT, lendSchemeTrailResp, req, raiseWithReductionBo, null);
        //替换首期还款信息
        String firstMonthRepayInfo = String.format(lightLendPageConfig.get("firstMonthContent"), MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(0).getRepayAmount()).toString());
        trialSchemeRepaymentInfo.setFirstMonthRepayInfo(firstMonthRepayInfo);
        tryLendRepayPlanLight.setRepayDetailBo(trialSchemeRepaymentInfo);
        return tryLendRepayPlanLight;
    }

    public String getAssetBank(String lightOfBankAndAssetId) {
        if (StringUtil.isNotEmpty(lightOfBankAndAssetId)) {
            List<String> banks = Arrays.asList(lightOfBankAndAssetId.split("#"));
            return banks.get(0);
        }
        return null;
    }

    public String getAssetId(String lightOfBankAndAssetId) {
        if (StringUtil.isNotEmpty(lightOfBankAndAssetId)) {
            List<String> banks = Arrays.asList(lightOfBankAndAssetId.split("#"));
            return banks.get(1);
        }
        return null;
    }

    public void washAgainDefaultBank(TryLendV2Info tryLendV2Info, String lightOfBankAndAssetId) {
        if (CollectionUtils.isEmpty(tryLendV2Info.getBankBorrowInfo().getBanksInfo())) {
            return;
        }

        List<BankLightBorrowInfo.BankInfo> collect;
        //轻资产预借款会返回假的置灰卡片没有资方，不参与根据用户选择重新设置默认资方卡
        if (LendTypeEnum.LIGHT_PRELOAN.name().equals(tryLendV2Info.getLendType())) {
            collect = tryLendV2Info.getBankBorrowInfo().getBanksInfo().stream().filter(bankInfo -> bankInfo.getBank() != null).collect(Collectors.toList());
        } else {
            collect = tryLendV2Info.getBankBorrowInfo().getBanksInfo();
        }

        String customerChoiceBank = lightTrialSchemeService.getAssetBank(lightOfBankAndAssetId);
        collect.forEach(x -> {
            if (x.getBank().equals(customerChoiceBank)) {
                x.setDefaultBank(true);
            } else {
                x.setDefaultBank(false);
            }
        });
    }

    public void washAgainDefaultStage(TryLendV2Info tryLendV2Info, String lightOfBankAndAssetId, Integer stage) {
        if (CollectionUtils.isEmpty(tryLendV2Info.getBankBorrowInfo().getBanksInfo())) {
            return;
        }

        List<BankLightBorrowInfo.BankInfo> collect;
        //轻资产预借款会返回假的置灰卡片没有资方，不参与根据用户选择重新设置默认分期
        if (LendTypeEnum.LIGHT_PRELOAN.name().equals(tryLendV2Info.getLendType())) {
            collect = tryLendV2Info.getBankBorrowInfo().getBanksInfo().stream().filter(bankInfo -> bankInfo.getBank() != null).collect(Collectors.toList());
        } else {
            collect = tryLendV2Info.getBankBorrowInfo().getBanksInfo();
        }

        String customerChoiceBank = lightTrialSchemeService.getAssetBank(lightOfBankAndAssetId);
        collect.forEach(x -> {
            if (x.getBank().equals(customerChoiceBank)) {
                x.getStageInfo().getStageList().forEach(y -> {
                    if (null != stage && stage.equals(y.getKey())) {
                        y.setDefaultFlag(true);
                    } else {
                        y.setDefaultFlag(false);
                    }
                });
            }
        });
    }

    public void washAgainVipBank(TryLendV2Info tryLendV2Info, String bank, String assetId) {
        tryLendV2Info.setBank(bank);
        tryLendV2Info.setAssetId(assetId);
    }


    public void buildLightH5StageInfo(BankLightBorrowInfo bankBorrowInfo) {
        if (0 == configs.getH5LendGraySwitchConfig()) {
            return;
        }
        if (CollectionUtils.isEmpty(bankBorrowInfo.getBanksInfo())) {
            return;
        }
        bankBorrowInfo.getBanksInfo().forEach(bankInfo -> {
            StageInfo stageInfo = bankInfo.getStageInfo();
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            if (null != stageInfo) {
                List<H5StageInfo.StageDetail> stageDetails = org.assertj.core.util.Lists.newArrayList();
                for (StageInfo.StageDetail stageDetail : stageInfo.getStageList()) {
                    H5StageInfo.StageDetail stageDetail1 = modelMapper.map(stageDetail, H5StageInfo.StageDetail.class);
                    stageDetails.add(stageDetail1);
                }
                H5LendPageConfig.H5Stage h5Stage = h5LendConfig.getH5Stage();
                H5StageInfo h5StageInfo = new H5StageInfo();
                h5StageInfo.setStageKey(h5Stage.getKey());
                //借多久下面的文案
                h5StageInfo.setRateDesc(h5Stage.getSubtitle());
                h5StageInfo.setStageList(stageDetails);
                h5StageInfo.setDisclaimers(h5Stage.getDisclaimers());
                h5StageInfo.setStageNotice(stageInfo.getStageNotice());
                // 借款竞品计划
                h5StageInfo.setDropDownBoxTag(1 == schemeConfigs.getLendAlignmentCompetingStageGray());
                bankInfo.setH5LightStageInfo(h5StageInfo);
            }
        });
    }


    public void buildLightH5RepaymentMethodInfo(TrialSchemeV2Req req, BankLightBorrowInfo bankBorrowInfo, LendSchemeTrailResp lendSchemeTrailResp) {
        if (0 == configs.getH5LendGraySwitchConfig()) {
            return;
        }
        if (CollectionUtils.isEmpty(bankBorrowInfo.getBanksInfo())) {
            return;
        }
        bankBorrowInfo.getBanksInfo().forEach(bankInfo -> {
            RepayPlanLightInfo repayPlanLightInfo = bankInfo.getRepayPlanLightInfo();
            //获取还款方式列表
            List<RepayPlanLightInfo.RepaymentMethodLightInfo> repaymentMethodLightList = repayPlanLightInfo.getRepaymentMethodLightList();
            //获取配置
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            H5LendPageConfig.H5Repayment h5Repayment = h5LendConfig.getH5Repayment();
            // 借款5.0样式替换
            lendV5SupportService.setShowDescForLendV5(h5Repayment, req.getLendV5Flag());
            //构建H5还款方式
            H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
            methodInfo.setShowKey(h5Repayment.getTitleKey());
            methodInfo.setShowValue(h5Repayment.getTitleValue());
            String firstRepayAmount = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(0).getRepayAmount()).toString();
            String firstRepayDate = DateUtil.convert2Str(lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate(), DateUtil.MD);
            methodInfo.setShowDesc(String.format(h5Repayment.getRepayPlanRichText(), firstRepayDate, firstRepayAmount));
            List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = org.assertj.core.util.Lists.newArrayList();
            for (RepayPlanLightInfo.RepaymentMethodLightInfo repaymentMethodLightInfo : repaymentMethodLightList) {
                H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
                repayWayInfo.setRePayWayTitle(repaymentMethodLightInfo.getTitle());
                repayWayInfo.setRePayWayCode(repaymentMethodLightInfo.getRepaymentWayType());
                repayWayInfo.setDisabled(false);
                repayWayInfo.setRePayWayDesc(repaymentMethodLightInfo.getTips());
                repayWayInfo.setSelected(repaymentMethodLightInfo.isDefaultSelected());
                repayWayInfoList.add(repayWayInfo);
                //确定支持随借随还,赋值tag
                if (RepaymentWay.isRepayAny(repaymentMethodLightInfo.getRepaymentWayType()) && 1 == configs.getAnyRepayH5LendGraySwitch()) {
                    methodInfo.setTag(h5LendConfig.getH5Repayment().getTag());
                }
            }
            methodInfo.setRepayWayInfoList(repayWayInfoList);
            bankInfo.setH5LightRepaymentMethodInfo(methodInfo);
        });
    }


    /**
     * 婚姻、收入、公司
     *
     * @param uid       用户id
     * @param assetBank 资方
     * @return 个人信息栏位补充
     */
    public LightPersonalInformationBo lightPersonalInformation(String uid, String assetBank, String loanLifeToken) {
        LightPersonalInformationBo lightPersonalInformationBo = new LightPersonalInformationBo();
        Integer dataCollectSwitch = switchContext.getSwitch(SwitchConstant.LIGHT_PERSONAL_INFORMATION, Integer.class, SwitchConstant.OFF);
        if (dataCollectSwitch == 1) {
            try {
                Map<String, Object> personalInfo = personalInformationService.implementPersonalSupplementaryInformation(uid, assetBank,loanLifeToken);
                if (MapUtils.isNotEmpty(personalInfo)) {
                    if (!ObjectUtils.isEmpty(personalInfo.get(LendV3Constants.INCOME))) {
                        IncomeInfo incomeInfo = (IncomeInfo) personalInfo.get(LendV3Constants.INCOME);
                        lightPersonalInformationBo.setIncomeInfo(incomeInfo);
                    }
                    if (!ObjectUtils.isEmpty(personalInfo.get(LendV3Constants.MARRIAGE))) {
                        MarriageInfo marriageInfo = (MarriageInfo) personalInfo.get(LendV3Constants.MARRIAGE);
                        lightPersonalInformationBo.setMarriageInfo(marriageInfo);
                    }
                    if (!ObjectUtils.isEmpty(personalInfo.get(LendV3Constants.COMPANY))) {
                        CompanyInfo companyInfo = (CompanyInfo) personalInfo.get(LendV3Constants.COMPANY);
                        lightPersonalInformationBo.setCompanyInfo(companyInfo);
                    }
                    if (Objects.nonNull(personalInfo.get(ACADEMIC))){
                        lightPersonalInformationBo.setAcademicInfo((AcademicInfo) personalInfo.get(ACADEMIC));
                    }
                }
            } catch (Exception e) {
                log.error("轻资产借款试算接口-婚姻、收入、公司补资料异常", e);
            }
        }
        return lightPersonalInformationBo;
    }

    /**
     * 轻资产资金方添加固定话术提示
     *
     * @param tryLendV2Info 借款第一步处理返回
     *                      例：本次借款由bank提供...
     */
    public void buildLightFixedTip(TryLendV2Info tryLendV2Info) {
        if (StringUtils.isBlank(tryLendV2Info.getFixedTipMarkdown())) {
            BankLightBorrowInfo bankBorrowInfo = tryLendV2Info.getBankBorrowInfo();
            bankBorrowInfo.getBanksInfo().forEach(x -> {
                String assetId = lightTrialSchemeService.getAssetId(x.getLightOfBankAndAssetId());
                String fixedTipMarkdown = lendRouteResolver.getLightAssetFixedTip(x.getBank(), true, assetId,null);
                x.setFixedTipMarkdown(fixedTipMarkdown);
            });
            tryLendV2Info.setBankBorrowInfo(bankBorrowInfo);
        }
    }

    /**
     * 根据用户选择，重新设置最大可借金额
     * @param req 试算参数
     * @param tryLendV2Info 第一步结果
     */
    public void washAgainMaxAmount(TryLendV2Info tryLendV2Info,TrialSchemeV2Req req){
        try {
            LendMatchBo lendMatchBo = cacheService.queryLendMatchBo(req.getLoanLifeToken());
            if (null == lendMatchBo){
                return;
            }
            List<BankInfoBo> banksInfo = lendMatchBo.getBanksInfo();
            if (CollectionUtils.isEmpty(banksInfo)){
                return;
            }
            String customerChoiceBank = lightTrialSchemeService.getAssetBank(req.getLightOfBankAndAssetId());
            BankInfoBo customerChoiceBankInfoBo = banksInfo.stream().filter(x -> x.getBank().equals(customerChoiceBank)).findFirst().orElse(null);
            if (null == customerChoiceBankInfoBo){
                return;
            }
            StageBo customerChoiceStageBo = customerChoiceBankInfoBo.getStageBos().stream().filter(x-> x.getStage().equals(req.getStage())).findFirst().orElse(null);
            if (null == customerChoiceStageBo){
                return;
            }
            //从借款第一步LendMatchBo中结合用户选择的资方卡片以及分期获取最大可借金额
            Integer maxLend = customerChoiceStageBo.getMax();

            //更新轻资产资方列表中的最大可借金额
            BankLightBorrowInfo bankBorrowInfo = tryLendV2Info.getBankBorrowInfo();
            BankLightBorrowInfo.BankInfo customerChoiceBankInfo = bankBorrowInfo.getBanksInfo().stream().filter(x -> x.getBank().equals(customerChoiceBank)).findFirst().orElse(null);
            if (null == customerChoiceBankInfo){
                return;
            }
            String bizType = cacheService.getBizType(req.getLoanLifeToken());
            Integer minAmountUnit = loanAmountService.buildAmountUnit(req.getLoanLifeToken(),bizType);
            Integer maxAmount = (maxLend / minAmountUnit) * minAmountUnit;
            customerChoiceBankInfo.setMaxAmount(LendAmountUtils.floorBai(maxAmount));
        }catch (Exception e){
            log.error("轻资产试算-根据用户选择更新最大可借金额异常",e);
        }
    }
}
