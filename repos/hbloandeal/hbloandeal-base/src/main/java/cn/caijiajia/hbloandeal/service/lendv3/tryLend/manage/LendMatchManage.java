package cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.configs.MultiAgreementConfig;
import cn.caijiajia.hbloandeal.bo.configs.RebuildPbcAgreementPopConfigs;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.impl.AgreementAppendService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightManageService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 借款撮合管理（路由&风险阻断）
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendMatchManage {

    @Autowired
    private Configs configs;

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private LightManageService lightManageService;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LendCouponMarketManage lendCouponMarketManage;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private AgreementAppendService agreementAppendService;

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private SwitchConfigService switchConfigService;

    private static final String ACCOUNT_TYPE_LIGHT = "light";

    private static final String ACCOUNT_TYPE_HEAVY = "heavy";

    private static final String NO_ACCOUNT = "noAccount";

    private static final String DEFAULT_KEY = "default";

    /**
     * 借款撮合
     *
     * @param req 借款第一步参数
     */
    public void lendMatch(TryLendV2Req req) {
        String uid = ParameterThreadLocal.getUid();
        String accountType = req.getAccountType();
        String lendType = req.getLendType() == null ? "LOAN" : req.getLendType().name();

        // 缓存借款5.0标识
        lendV2CacheService.cacheLendV5Flag(req.getLoanLifeToken(), req.getLendV5Flag());

        // 缓存轻重业务标识
        lendV2CacheService.cacheAccountType(req.getLoanLifeToken(), req.getAccountType());

        // 缓存电销借款标识
        lendV2CacheService.cacheOnLineLendFlag(req.getLoanLifeToken(), req.getScene());

        // 此缓存只提供给轻重分离监控使用，借款第一步被风险阻断时返回值lendInfo没有数据
        lendV2CacheService.tryLendCacheAccountType(req.getUid(), req.getAccountType());

        // 将loanLifeToken记录到流水表中
        lendPrepositionRecordService.loanLifeTokenRecord(req.getLoanLifeToken());

        // 缓存首次借款标识
        lendV2CacheService.cacheFirstEntry(req.getLoanLifeToken(), req.isFirstEntry());

        // 缓存trylend请求参数，为后续连续借款走trylend方法做准备
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType) && switchConfigService.lightContinueLendSwitch()) {
            lendV2CacheService.cacheContinueLendTryLendReq(req);
        }

        // 借款4.0 撮合
        tryLendV4Manage.dealLendMatchV2(lendType, req, uid, req.isFirstEntry(), req.getLoanLifeToken(), accountType);
    }


    /**
     * 构建借款撮合接口入参
     *
     * @param bizType        业务类型
     * @param lendAmount     借款金额
     * @param repaymentWay   还款方式
     * @param stage          分期
     * @param assetBank      资金方
     * @param assetProductId 资金方产品ID
     * @param loanLifeToken  生命周期
     * @param accountType    账户类型
     * @return LendRouteV2Resp 路由结果
     */
    public LendMatchRequest buildLendMatchParam(String bizType, Integer lendAmount, String repaymentWay, Integer stage, String assetBank, String assetProductId, String loanLifeToken, String accountType) {
        String uid = ParameterThreadLocal.getUid();
        LendMatchRequest match = new LendMatchRequest();
        match.setUid(uid);
        match.setBizType(bizType);
        match.setLendSource(tryLendV4Manage.buildLendSource());
        match.setLendAmount(lendAmount);
        match.setRepayType(repaymentWay);
        match.setStage(stage);
        match.setBizSerial(loanLifeToken);
        //处理轻重标识类型
        String assetType = dealAssetType(accountType);
        match.setAssetType(assetType);
        // 轻资产才有必要传这两个参数，重资产一定不能传；
        if (AssetTypeEnum.LIGHT.name().equals(assetType)) {
            match.setBank(assetBank);
            match.setAssetId(assetProductId);
        }
        //轻资产重构需求，区分新老轻资产流程
        if (1 == configs.getLightLendGray() && AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            match.setServiceVersion("v3");
        }
        try {
            Map<String, Object> extInputField = Maps.newHashMap();
            extInputField.put("appVersion", ParameterThreadLocal.getIv());
            extInputField.put("borrowVersion", ParameterThreadLocal.getBorrowVersion());
            extInputField.put("channel", ParameterThreadLocal.getRequestChannel());
            match.setExtInputField(extInputField);
        } catch (Exception e) {
            log.info("借款撮合传递基础参数异常");
        }
        //电销在线借款标识
        if (BooleanUtils.isTrue(lendV2CacheService.queryOnLineLendFlag(loanLifeToken))) {
            match.setBizTypeTag(BizTypeTagCode.CALLBOX.name());
        }
        return match;
    }

    //转化轻重标识
    public String dealAssetType(String accountType) {
        if (ACCOUNT_TYPE_HEAVY.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.HEAVY.name();
        }
        if (ACCOUNT_TYPE_LIGHT.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.LIGHT.name();
        }
        return NO_ACCOUNT;//TODO 此处是否直接拦截
    }

    /**
     * 构建试算页面-分期列表
     */
    public StageInfo buildStageInfo(List<RepayTypeBo> repayTypeList, String bizType, String uid) {
        for (RepayTypeBo repayTypeBo : repayTypeList) {
            if (repayTypeBo.isEnable() && repayTypeBo.isDefaultRepay()) {
                //获取支持的还款方式下面的分期列表
                List<StageBoV2> stageBos = repayTypeBo.getStageBoV2List();
                return lendRouteResolver.buildStageInfoV3(stageBos, bizType, uid);
            }
        }
        return null;
    }

    /**
     * 根据试算方案构建试算借贷信息。
     * 该方法用于根据传入的参数和试算方案，构建一个包含借贷相关信息的TryLendV2Info对象。
     * 这些信息包括但不限于借贷金额、还款方式、分期信息等。
     *
     * @param lendV5Flag      是否使用V5版本的借贷流程。
     * @param loanLifeToken   用户的贷款生命周期令牌，用于标识用户。
     * @param uid             用户ID。
     * @param bizType         业务类型。
     * @param assetBank       资产方银行代码。
     * @param lendType        借贷类型。
     * @param accountType     账户类型，区分轻资产账户和重资产账户。
     * @param lendRouteV2Resp 借贷路由信息响应对象，包含路由相关信息。
     * @param reduceLimit     是否减少限额。
     * @return TryLendV2Info     包含试算借贷信息的对象。
     */
    public TryLendV2Info buildTryLendV2InfoForTrialScheme(Boolean lendV5Flag, String loanLifeToken, String uid, String bizType, String assetBank, String lendType, String accountType, LendRouteV2Resp lendRouteV2Resp, boolean reduceLimit, BigDecimal equityCustomerRate) {

        // 构建客户端试算页面展示所需基础数据
        TryLendV2Info tryLendV2Info = lendRouteResolver.buildLendInfo(lendV5Flag, lendRouteV2Resp, uid, bizType, loanLifeToken, assetBank, lendType, accountType, reduceLimit);

        //组装还款方式；
        RepaymentMethodInfo repaymentMethodInfo = lendRouteResolver.buildRepaymentMethodInfo(lendRouteV2Resp.getRepayTypList(), bizType);
        tryLendV2Info.setRepaymentMethodInfo(repaymentMethodInfo);

        //组装分期 （轻资产取外层，重资产取repayTypeList里层）；
        StageInfo stageInfo = null;
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            stageInfo = lendRouteResolver.buildStageInfo(lendRouteV2Resp.getStageList(), bizType, uid);
        } else if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            stageInfo = buildStageInfo(lendRouteV2Resp.getRepayTypList(), bizType, uid);
        }
        tryLendV2Info.setStageInfo(stageInfo);
        tryLendV2Info.setBizType(bizType);
        tryLendV2Info.setAssetId(lendRouteV2Resp.getAssetProductId());
        tryLendV2Info.setBank(lendRouteV2Resp.getAssetBank());
        tryLendV2Info.setEquityCustomerRate(equityCustomerRate);

        //缓存结果
        lendV2CacheService.cacheTryLendV2Info(loanLifeToken, tryLendV2Info);
        return tryLendV2Info;
    }

    /**
     * 根据不同的账户类型构建尝试借款的V2信息。
     * 此方法用于组装尝试借款的各个参数，包括但不限于借款金额范围、还款方式、分期信息等。
     * 根据账户类型的不同，组装的信息会有所差异，例如轻资产账户和重资产账户的分期信息来源不同。
     *
     * @param lendV5Flag      是否使用V5接口标志
     * @param loanLifeToken   用户令牌
     * @param uid             用户ID
     * @param bizType         业务类型
     * @param assetBank       资产方银行代码
     * @param lendType        借款类型
     * @param accountType     账户类型，区分轻资产和重资产
     * @param lendRouteV2Resp 借款路由信息响应对象
     * @param req             尝试借款的请求对象
     * @return TryLendV2Info     尝试借款的V2信息对象，包含各种组装后的借款参数
     */
    public TryLendV2Info buildTryLendV2InfoForTryLend(Boolean lendV5Flag, String loanLifeToken, String uid, String bizType, String assetBank, String lendType, String accountType, LendRouteV2Resp lendRouteV2Resp, TryLendV2Req req) {
        // 构建客户端参数；
        TryLendV2Info tryLendV2Info = lendRouteResolver.buildLendInfo(lendV5Flag, lendRouteV2Resp, uid, bizType, loanLifeToken, assetBank, lendType, accountType, false);
        //组装分期（轻资产取外层，重资产取repayTypeList里层）；
        StageInfo stageInfo = null;
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            stageInfo = lendRouteResolver.buildStageInfo(lendRouteV2Resp.getStageList(), bizType, uid);
        } else if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            stageInfo = buildStageInfo(lendRouteV2Resp.getRepayTypList(), bizType, uid);
        }
        tryLendV2Info.setStageInfo(stageInfo);
        //组装还款方式
        RepaymentMethodInfo repaymentMethodInfo = lendRouteResolver.buildRepaymentMethodInfo(lendRouteV2Resp.getRepayTypList(), bizType);
        tryLendV2Info.setRepaymentMethodInfo(repaymentMethodInfo);
        tryLendV2Info.setBizType(bizType);
        //组装借款营销优惠券
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            CouponMarket couponMarket = lendCouponMarketManage.resolveTryLendProcess(stageInfo, tryLendV2Info.getAvailableMaxLend(), uid, loanLifeToken);
            tryLendV2Info.setCouponMarket(couponMarket);
        }
        // 当前流程是否支持权益
        tryLendV2Info.setSupportEquity(lendV2CacheService.querySupportEquity(req.getLoanLifeToken()));
        //前置流程记录
        lendPrepositionRecordService.amountAndStageAndRepaymentMethodRecord(lendRouteV2Resp.getMinLend(), lendRouteV2Resp.getMaxLend(), bizType, stageInfo, repaymentMethodInfo, null, loanLifeToken);
        // 会员资方屏蔽需要给客户端返回资金方信息(借款第一步只有轻资产才有资金方)
        tryLendV2Info.setBank(req.getAssetBank());
        tryLendV2Info.setAssetId(req.getAssetProductId());
        tryLendV2Info.setFirstTrialSchemeLowInterest(1 == configs.getFirstTrialSchemeLowInterest());
        tryLendV2Info.setLoanTyingSwitch(configs.getLoanTyingSwitch());
        tryLendV2Info.setVipMemberCallOnTrialSwitch(1 == configs.getVipMemberCallOnTrialSwitch());
        tryLendV2Info.setFirstTrialSchemeVipAutoCoupon(1 == configs.getFirstTrialSchemeVipAutoCoupon());
        //缓存结果
        lendV2CacheService.cacheTryLendV2Info(loanLifeToken, tryLendV2Info);
        return tryLendV2Info;
    }

    /**
     * 构建客户端参数-FOR借款第一步(轻资产);
     */
    public TryLendV2Info buildLightTryLendV2InfoForTryLend(LendMatchBo lendMatchBo, TryLendV2Req req) {
        // 构建客户端参数；
        TryLendV2Info tryLendV2Info = lightManageService.buildLendInfo(lendMatchBo, req);
        //前置流程记录
        lendPrepositionRecordService.amountAndStageAndRepaymentMethodRecord(lendMatchBo.getMinLend(), lendMatchBo.getMaxLend(), req.getBizType(), null, null, lendMatchBo.getLendType(), req.getLoanLifeToken());
        // 会员资方屏蔽需要给客户端返回资金方信息(借款第一步只有轻资产才有资金方)
        tryLendV2Info.setBank(lendMatchBo.getAssetBank());
        tryLendV2Info.setAssetId(lendMatchBo.getAssetProductId());
        // 权益支持结果
        tryLendV2Info.setSupportEquity(lendV2CacheService.querySupportEquity(req.getLoanLifeToken()));
        //缓存结果，试算环节会直接获取此结果
        lendV2CacheService.cacheTryLendV2Info(req.getLoanLifeToken(), tryLendV2Info);
        //缓存lendMatchBo
        lendV2CacheService.cacheLendMatchBo(req.getLoanLifeToken(), lendMatchBo);
        return tryLendV2Info;
    }


    /**
     * 查询资金方特殊的借款协议-借款3.0
     *
     * @return LicenseAgreementResp.CheckBoxInfo
     */
    public AssetLoanAgreementResp buildAssetLoanAgreementLendV3(PbcAgreementPopBo licenseAgreement) {
        List<PbcAgreementPopBo.AgreementBo> agreementBoList = licenseAgreement.getAgreementList();
        List<AssetLoanAgreementResp.AgreementInfo> agreementList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(agreementBoList)) {
            int index = 0;
            for (PbcAgreementPopBo.AgreementBo agreementBo : agreementBoList) {
                AssetLoanAgreementResp.AgreementInfo agreementInfo = AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName(agreementBo.getAgreementName())
                        .agreementUrl(agreementBo.getAgreementUrl())
                        .index(index++)
                        .build();
                agreementList.add(agreementInfo);
            }
        }
        String checkDesc = getNeedCheckBoxIfNullByShowAgreement(licenseAgreement.getNeedCheckBox(), licenseAgreement.getShowAgreement(), licenseAgreement.getCheckPopDesc(), licenseAgreement.getCheckDesc());
        return AssetLoanAgreementResp.builder()
                .defaultCheck(licenseAgreement.getDefaultCheck())
                .checkDesc(checkDesc)
                .tipForUnchecked(licenseAgreement.getTipForUnchecked())
                .agreementList(agreementList)
                .needPop(licenseAgreement.getShowAgreement())
                .needCheckBox(licenseAgreement.getNeedCheckBox())
                .build();
    }

    /**
     * 如果生产配置，对应资方的needCheckBox字段未配置，则取showAgreement字段代替判断
     */
    public String getNeedCheckBoxIfNullByShowAgreement(Boolean needCheckBox, Boolean showAgreement, String checkPopDesc, String checkDescConfig) {
        String checkDesc = "";
        //如果生产配置，对应资方的needCheckBox字段未配置，则取showAgreement字段代替判断
        if (null == needCheckBox) {
            if (showAgreement) {
                checkDesc = checkPopDesc;
            } else {
                checkDesc = checkDescConfig;
            }
        } else if (needCheckBox) {
            checkDesc = checkDescConfig;
        } else {
            checkDesc = checkPopDesc;
        }
        return checkDesc;
    }

    /**
     * 构建返回对象by协议优化2
     *
     * @return
     */
    public AssetLoanAgreementResp buildAssetLoanAgreementByAgreementV2(String assetBank, String loanLifeToken, String lendType) {
        MultiAgreementConfig.PbcAgreementPopBoV2 pbcAgreementV2;
        // 非预借款场景，无资方直接返回
        if (StringUtils.isBlank(assetBank) && BooleanUtils.isNotTrue(LendTypeEnum.isHeavyPreLoan(lendType))) {
            return AssetLoanAgreementResp.builder().build();
        }
        if (LendTypeEnum.isHeavyPreLoan(lendType)) {
            pbcAgreementV2 = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement().get(LendTypeEnum.PRELOAN.name());
        } else {
            // 先从配置中取 再去default
            pbcAgreementV2 = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement().get(assetBank);
        }
        if (Objects.isNull(pbcAgreementV2)) {
            pbcAgreementV2 = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement().get(DEFAULT_KEY);
        }

        MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreementBo = pbcAgreementV2.getStaticAgreement();
        // 构建新h5链接
        MultiAgreementConfig.NewH5Agreement newH5Agreement = lendSchemeConfigs.getMultiAgreementConfig().getNewH5Agreement();
        AssetLoanAgreementResp.AgreementInfo agreementInfo = AssetLoanAgreementResp.AgreementInfo.builder()
                .agreementName(newH5Agreement.getAgreementName())
                .agreementUrl(newH5Agreement.getAgreementUrl())
                .index(0)
                .build();

        return AssetLoanAgreementResp.builder()
                .checkDesc(staticAgreementBo.getCheckDesc())
                .agreementList(Lists.newArrayList(agreementInfo))
                .showAgreement(showStaticAgreement(lendType, assetBank, loanLifeToken))
                .build();
    }


    /**
     * 检查撮合超时返回
     *
     * @param req 包含贷款生命周期令牌的请求对象，用于查询撮合结果。
     * @throws cn.caijiajia.mvc.exceptions.CjjClientException 如果查询到第一次进入匹配但没有相应的撮合结果，抛出此异常。
     */
    public void checkMatchTimeOut(TryLendV2Req req) {
        // 根据贷款生命周期令牌查询撮合结果
        LendMatchV2Resp lendMatchV2Resp = lendV2CacheService.queryLendMatchV2(req.getLoanLifeToken());
        // 判断是否第一次进入匹配且查询不到撮合结果，若是，则抛出超时异常
        if (BooleanUtils.isTrue(lendV2CacheService.queryFirstEntry(req.getLoanLifeToken())) && Objects.isNull(lendMatchV2Resp)) {
            throw new cn.caijiajia.mvc.exceptions.CjjClientException(ErrorResponseConstants.LEND_MATCH_TIME_OUT_ERROR_CODE, ErrorResponseConstants.LEND_MATCH_TIME_OUT_ERROR_MSG);
        }
    }

    /**
     * 是否在试算页面展示静态协议
     *
     * @param lendType      借款类型
     * @param assetBank     资方code
     * @param loanLifeToken 借款生命周期
     * @return
     */
    private boolean showStaticAgreement(String lendType, String assetBank, String loanLifeToken) {
        if (LendTypeEnum.isHeavyPreLoan(lendType)) {
            return showAgreementByZhxAndPeople(loanLifeToken);
        }
        return agreementAppendService.showStatic(loanLifeToken, assetBank, lendV2CacheService.getAccountType(loanLifeToken));
    }

    /**
     * 展示协议by中禾信和重庆人行
     *
     * @param loanLifeToken
     * @return
     */
    public boolean showAgreementByZhxAndPeople(String loanLifeToken) {
        RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = configs.getRebuildPbcAgreementPopConfigs();
        boolean needSignPeopleCredit = faceIdentifyService.queryNeedPeopleCreditByTrialScheme(loanLifeToken, rebuildPbcAgreementPopConfigs);
        Boolean needZhx = rebuildPbcAgreementPopConfigs.getNeedZhx();
        // 不需要强制阅读,则需要在试算页展示静态协议
        if (!needZhx && !needSignPeopleCredit) {
            return true;
        }
        return false;
    }
}
