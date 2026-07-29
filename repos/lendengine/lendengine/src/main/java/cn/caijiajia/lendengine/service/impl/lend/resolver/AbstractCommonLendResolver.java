package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.bankgateway.common.bo.FirstLoanQuestion;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.req.GetFirstLoanQuestionReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.client.delegator.CouponDelegator;
import cn.caijiajia.lendengine.common.bo.LendQuestion;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.constant.VcodeTemplate;
import cn.caijiajia.lendengine.configuration.CashShowContractConfig;
import cn.caijiajia.lendengine.configuration.GrayLevelSwitchConfig;
import cn.caijiajia.lendengine.configuration.MaxLendAmountConfig;
import cn.caijiajia.lendengine.configuration.MinLendAmountConfig;
import cn.caijiajia.lendengine.constant.*;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.AccountIntegrationAdaptService;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FunctionService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.availablelimit.*;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.LendBizBlockService;
import cn.caijiajia.lendengine.service.networkproxy.NetworkProxyService;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryInput;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.service.stage.StageInput;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.lendengine.util.*;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 11:44
 * @Description:
 */
@Slf4j
public abstract class AbstractCommonLendResolver extends LendResolverBase {

    @Autowired
    private CouponDelegator couponRpc;

    @Autowired
    private IAvailableLimitService availableLimitService;

    @Autowired
    private BankgatewayConfplusService bankgatewayConfplusService;

    @Autowired
    private FunctionService functionService;

    @Autowired
    private AccountIntegrationAdaptService accountIntegrationAdaptService;

    @Autowired
    private NetworkProxyService networkProxyService;

    @Autowired
    private ProductConfigProvider productConfigProvider;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    @Autowired
    private LendBizBlockService lendBizBlockService;

    @Autowired
    private LoanMapService loanMapService;

    /**
     * 大额贷重资产不支持轻资产类型的资金方
     *
     * @param bizType
     */
    private static void checkHugeLoanUnsupported(BizTypeCode bizType) {
        if (BizTypeCode.HUGE_LOAN == bizType) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.HUGE_LOAN_UNSUPPORTED, BlockedSenceConstants.LOAN_STEP_ONE_HEAVY_HUGE_LOAN_NOT_SUPPORT_LIGHT_ASSET);
        }
    }

    private static void checkMaxAndMin(Integer raw, Integer max, Integer min) {
        if (raw != null) {
            if (max != null) {
                if (max < raw) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.STAGE_AND_LIMIT_INVALID_FOR_COUPON_ERROR, BlockedSenceConstants.LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT);
                }
            }
            if (min != null) {
                if (min > raw) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.STAGE_AND_LIMIT_INVALID_FOR_COUPON_ERROR, BlockedSenceConstants.LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT);
                }
            }
        }
    }

    private static LendRouteInput buildLendRouteInput(LendApplyInput lendInput) {
        return LendRouteInput.builder()
                .account(lendInput.getAccount())
                .businessType(lendInput.getBizType().toString())
                .lendCard(lendInput.getLendCard())
                .lendAmount(lendInput.getLendAmount())
                .repayCardId(lendInput.getRepayCardId())
                .userInfo(lendInput.getUserInfo())
                .stage(lendInput.getStage())
                .lendSource(lendInput.getLendSource())
                .couponType(lendInput.getCoupon() == null ? null : lendInput.getCoupon().getCouponType().name())
                .couponId(lendInput.getCouponId())
                .bizTypeTag(lendInput.getBizTypeTag())
                .extField(lendInput.getExtField())
                .bizSerial(lendInput.getBizSerial())
                .build();
    }

    protected abstract BizTypeCode getBizType(String bizType);

    @Override
    public UserLendData getUserLendData(UserLendDataInput input) {
        UserLendData userLendData = new UserLendData();

        if (userLendDataCheck(input, userLendData)) {
            return userLendData;
        }

        // 获取标签平台中的product值
        userLendData.setProduct(functionService.getProductFormTagPlatform(input.getUid(), input.getBizType().name()));
        // 无缝路由获取资金方
        long start = System.currentTimeMillis();
        SeamlessRouteInput seamlessRouteInput = SeamlessRouteInput.builder()
                .uid(input.getUid())
                .lendSource(LendSourceService.transferToAlias(input.getLendSource()))
                .bizType(input.getBizType())
                .firstLend(input.getFirstLend())
                .extField(input.getExtField())
                .build();
        seamlessRouteInput.setRouteFacts(input.getRouteFacts());
        seamlessRouteInput.setBizSerial(input.getBizSerial());
        seamlessRouteInput.setProduct(userLendData.getProduct());

        AssetBankBo assetBankBo = routeService.seamlessRoute(seamlessRouteInput);
        LELogger.getInstance().logInfo("前置路由耗时(ms):" + (System.currentTimeMillis() - start));

        if (assetBankBo != null) {
            if (assetBankBo.isBlocked()) {
                throw MonitorExceptionUtil.newClientException(9100, configs.getPromptMsg(), BlockedSenceConstants.LOAN_STEP_ONE_CREDIT_CHANNEL);
            }
            userLendData.setAssetBank(assetBankBo.getAssetBank());
            userLendData.setAssetProductId(assetBankBo.getAssetProductId());
        } else {//seamless=为空 意味需要放重资产，因此需要检查重资产账户是否存在
            checkHeavyAccount(input.getUid(), input.getBizType());
        }
        //路由产品不支持大额贷，抛出异常
        if (BizTypeCode.isLargeLoan(input.getBizType()) && !lendengineFunctions.isSupportLargeLoan(assetBankBo)) {
            throw MonitorExceptionUtil.newClientException(LEND_LARGE_LOAN_ERROR, BlockedSenceConstants.LOAN_STEP_ONE_HEAVY_HUGE_LOAN_NOT_SUPPORT_LIGHT_ASSET);
        }

        String actualAccType = functions.calcActualAccType(input.getUid(), input.getBizType().name(), userLendData.getAssetBank(), userLendData.getAssetProductId());
        userLendData.setAccountType(actualAccType);

        boolean isLightAsset = LendUtils.isLightAsset(userLendData.getAssetBank(), configs);
        // 两步路由,以无缝路由结果为准
        if (isLightAsset) {// 轻资产
            checkHugeLoanUnsupported(input.getBizType());
            LendUtils.checkAccountConfusion(input, actualAccType);
            userLendData.setLendAccType(LendAccountTypeCode.TT_CREDITED);
            userLendData.setUnionLoanAssetIdList(buildUnionLoanAssetIdList(assetBankBo.getAssetBank()));
        } else {// 重资
            userLendData.setLendAccType(LendAccountTypeCode.BT);
        }

        //是否受管制
        List<String> blockedCodes = getBlockedCodes(input, userLendData.getAccountType());
        if (!blockedCodes.isEmpty()) {
            userLendData.setBlocked(true);
            userLendData.setBlockedCodes(blockedCodes);

            return userLendData;
        }

        //设额度
        AvailableLimitInput availableLimitInput = buildAvailableInput(input, assetBankBo, userLendData.getLendAccType(), userLendData.getAccountType());
        AvailableLimitOutput availableLimitOutput = availableLimitService.
                calcAvailableLimit(availableLimitInput);
        userLendData.setAvailableLimit(availableLimitOutput.getAvailableLimit());

        String blockedMsg = checkAvailableAmount(input.getUid(), availableLimitOutput.getAvailableLimit(), assetBankBo == null ? null : assetBankBo.getAssetBank(), assetBankBo == null ? null : assetBankBo.getAssetProductId());
        if (blockedMsg != null) {
            userLendData.setBlocked(true);
            userLendData.setBlockedMsg(blockedMsg);
            return userLendData;
        }

        userLendData.setAssetAvailableLimit(availableLimitOutput.getAssetAvailableLimit());

        // 获取借款用途
        userLendData.setLendPurpose(functions.getLendPurpose(userLendData.getAssetBank()));

        //设分期数
        setStageList(userLendData, input, null);

        setAssetBankExtraInfo(userLendData, input);

        userLendData.setUseDebitCardLend(isUseDebitCardSpecial(userLendData.getAssetBank(), userLendData.getAssetProductId(), getBizType(input.getBizType().name())));

        return userLendData;
    }

    /**
     * 目前只有马上联合贷特殊，需要把联合贷assetId放到list
     *
     * @return
     */
    private List<String> buildUnionLoanAssetIdList(String bank) {
        if (!Strings.isNullOrEmpty(bank)) {
            Map<String, List<String>> unionLoanAssetIds = configs.getUnionLoanAssetIds();
            return Optional.ofNullable(unionLoanAssetIds).map(map -> map.get(bank)).orElse(null);
        }

        return null;
    }

    @Override
    public UserCardData getUserCardData(UserCardDataInput lendInput) {
        UserCardData userCardData = new UserCardData();
        CardQueryInput cardQueryInput = new CardQueryInput();
        cardQueryInput.setUid(lendInput.getUid());
        cardQueryInput.setBizType(lendInput.getBizType());
        cardQueryInput.setLendSource(lendInput.getLendSource());
        if (StringUtils.isNotBlank(lendInput.getAssetBank())) {
            cardQueryInput.setAssetBank(BankEnum.valueOf(lendInput.getAssetBank()));
            cardQueryInput.setAssetProductId(lendInput.getAssetProductId());
        }
        CardQueryOutput cardQueryOutput = cardQueryService.getBTCardList(cardQueryInput);

        if (cardQueryOutput != null) {
            userCardData.setCreditCardList(LEUtils.nvl(cardQueryOutput.getCreditCards(), new ArrayList<>()));
            userCardData.setDebitCardList(LEUtils.nvl(cardQueryOutput.getDebitCards(), new ArrayList<>()));
        } else {
            userCardData.setCreditCardList(new ArrayList<>());
            userCardData.setDebitCardList(new ArrayList<>());
        }

        return userCardData;
    }

    @Override
    public LendApplyResult submitLendApply(LendApplyInput lendInput) {
        LendApplyResult lr = new LendApplyResult();
        assembleSubmitLendApply(lendInput);
        checkForSubmitLendApply(lendInput);
        if (StringUtils.isBlank(lendInput.getAssetBank())) {
            refreshAssetBank(lendInput);
        }
        lr.setVcodeTemplate(VcodeTemplate.LEND);
        lr.setAssetBank(lendInput.getAssetBank());
        lr.setAssetProductId(lendInput.getAssetProductId());
        lr.setVcodeMobile(lendInput.getUserInfo().getMobile());

        // 最小借款金额校验
        loanMapService.lendSubmitCheck(lendInput.getUid(), lendInput.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_FUND_CONFIG.getCode());
        Integer minLendAmount = getMinLendAmountByAssetBank(lendInput.getAssetBank(), lendInput.getAssetProductId(), lendInput.getStage());
        if (lendInput.getLendAmount() < minLendAmount) {
            throw MonitorExceptionUtil.newClientExceptionWithMsg(MIN_LEND_AMOUNT_ERROR, BlockedSenceConstants.LOAN_STEP_THREE_LEND_AMOUNT_CHECK, "抱歉，由于合作方限制您该笔交易不能低于" + LEUtils.toYuan(minLendAmount) + "元");
        }
        functions.checkLendAmount(lendInput.getAssetBank(), lendInput.getAssetProductId(), lendInput.getLendAmount(), LendStepEnum.loan_step_three);

//        checkAccountBlocked(lendInput.getUid(), lendInput.getAccountType(), lendInput.getLendSource().name());

        // 基于产品工厂校验
        loanMapService.lendSubmitCheck(lendInput.getUid(), lendInput.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_PRODUCT_CONFIG.getCode());
        checkForProductConfig(lendInput);
        loanMapService.lendSubmitCheck(lendInput.getUid(), lendInput.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_PASS.getCode());


        lendInput.setRepayCard(getRepayCard(lendInput.getUid(), lendInput.getAssetBank(), lendInput.getAssetProductId(), lendInput.getRepayCardId(), lendInput.getLendSource(), lendInput.getLendCard(), lendInput.getBizType()));

        lr.setUserInfo(lendInput.getUserInfo());
        lr.setLendCard(LendUtils.buildCardDom(lendInput.getLendCard()));
        lr.setAccountType(lendInput.getAccountType());

        // 网络代理
        NetworkProxyCodeResp networkProxyCodeResp = networkProxyService.fetchProxyCode(NetworkProxyCodeReq.ofLendSubmitReq(lendInput));
        lr.setNetworkProxy(networkProxyCodeResp);

        // 后置阻断 + 补件
        LendRiskBlockOutputForLendSubmit lendBlockOutputForSubmit = lendBizBlockService.bizBlockForLendSubmit(lendInput);
        // 后置补件
        lr.setLendRiskBlockOutput(lendBlockOutputForSubmit);
        loanMapService.bizBlockForLendSubmit(lendInput.getUid(), lendInput.getBizSerial(), lendBlockOutputForSubmit.getRiskBlockType().name(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_BLOCK_MERGE.getCode());
        return lr;
    }

    private void checkForProductConfig(LendApplyInput lendInput) {
        doCheckForProductConfig(lendInput);
    }

    private void doCheckForProductConfig(LendApplyInput lendInput) {
        UserAccTypeCode userAccTypeCode = facadeFundConfigClient.userAccTypeCode(lendInput.getAssetBank());
        lendInput.setUserAccTypeCode(userAccTypeCode);
        if (userAccTypeCode == UserAccTypeCode.LIGHT_ASSET) {
            return;
        }

        String productCd = BizTypeToProductCdConverter.calcProductCd(lendInput.getProductCd(), lendInput.getBizType(), null, lendInput.getBizTypeTag(), LendSourceService.transferToAlias(lendInput.getLendSource()));
        Optional<PFProductSubItem> pfProductSubItemOptional = productConfigProvider.pfProductSubItem(productCd, lendInput.getStage(), lendInput.getCycleInterval(), lendInput.getCycleType());
        if (!pfProductSubItemOptional.isPresent()) {
            LELog.warn(log, null, () -> LogPayLoad.of("lendSubmit根据产品工厂校验未通过 : 未找到子产品或子产品已禁用", productCd, lendInput.getStage()));
            throw ExceptionUtils.newClientException(LEND_SUBMIT_CHECK_BY_PRODUCT_ERROR);
        }
        PFProductSubItem pfProductSubItem = pfProductSubItemOptional.get();
        if (lendInput.getLendAmount() < pfProductSubItem.getMinAmt() || lendInput.getLendAmount() > pfProductSubItem.getMaxAmt()) {
            LELog.warn(log, null, () -> LogPayLoad.of("lendSubmit根据产品工厂校验未通过 : 借款金额不在允许范围内",
                    lendInput.getLendAmount(), pfProductSubItem.getMinAmt() + " - " + pfProductSubItem.getMaxAmt()));
            throw ExceptionUtils.newClientException(LEND_SUBMIT_CHECK_BY_PRODUCT_ERROR);
        }
    }

    private Integer getMinLendAmountByAssetBank(String assetBank, String assetProductId, Integer stage) {
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetProductId);
        if (lendConfig == null || configs.getConfSwitch() == 0) {
            if (StringUtils.isNotEmpty(assetBank) && StringUtils.isNotEmpty(assetProductId) && lendConfig == null) {
                LELogger.getInstance().logWarn("资金配置中心未配置该资方信息：" + assetBank);
            }
            MinLendAmountConfig minLendAmountConfig = configs.getMinLendAmountConfig();
            Integer minLendAmount = minLendAmountConfig.getMinLendAmount(assetBank);
            return minLendAmount;
        } else {
            return bankgatewayConfplusService.getMinLendAmount(lendConfig, stage);
        }

    }

    /**
     * 提交申请检查逻辑
     * 子类可重写，但需要先调父类的实现
     *
     * @param input
     */
    protected void checkForSubmitLendApply(LendApplyInput input) {
        try {
            Args.notNull(input.getUid(), "uid");
            Args.notNull(input.getLendAmount(), "lendAmount");
            Args.notNull(input.getStage(), "stage");
        } catch (CjjClientException e) {
            throw MonitorExceptionUtil.newClientException(e.getCode(), e.getMessage(), BlockedSenceConstants.LOAN_STEP_THREE_LEND_DATA_ERR);
        }
        loanMapService.lendSubmitCheck(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_PRE_CARD.getCode());
        checkPreCardId(input.getLendCardId(), input.getRepayCardId());
        //checkUserAuditStatus(input.getUserInfo(),input.getLendSource(),LendStepEnum.loan_step_three);
        loanMapService.lendSubmitCheck(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_ACCOUNT.getCode());
        if (input.getAccount() == null && !LendTypeCode.isLightPreLoan(input.getLendType())) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.ACCOUNT_NOT_EXISTS, BlockedSenceConstants.LOAN_STEP_THREE_LEND_DATA_ERR, "uid:" + input.getUid());
        }
        loanMapService.lendSubmitCheck(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_LIMIT.getCode());
        if (!LendTypeCode.isLightPreLoan(input.getLendType())) {
            checkLimit(input.getLendAmount(), input.getAvailableLimit(), LendStepEnum.loan_step_three, input.getCustomerAvailableLimit(), input.getLimitLessGrayFlag());
        }
        loanMapService.lendSubmitCheck(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_STAGE.getCode());
        checkStageAndLimit(input.getUid(), input.getStage(), input.getAssetBank(), input.getAssetProductId(), input.getLendAmount(), input.getBizType(), false, LendStepEnum.loan_step_three);
        loanMapService.lendSubmitCheck(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.LEND_SUBMIT_CHECK_COUPON.getCode());
        checkStageAndLimitForCoupon(input.getCouponId(), input.getStage(), input.getLendAmount());
    }

    /**
     * 校验借款金额和分期是否满足优惠券的规定
     *
     * @param couponId
     * @param stage
     * @param lendAmount
     */
    private void checkStageAndLimitForCoupon(String couponId, Integer stage, Integer lendAmount) {
        if (StringUtils.isBlank(couponId)) {
            return;
        }
        CouponVo couponVo = couponRpc.getCouponDetails(couponId);
        if (couponVo == null) {
            return;
        }
        String useConditions = couponVo.getUseConditions();
        if (StringUtils.isEmpty(useConditions)) {
            return;
        }
        JSONArray jsonArray = JSON.parseArray(useConditions);
        for (Object json : jsonArray) {
            Map<String, Object> item = JSON.parseObject(json.toString());
            Integer maxLoan = (Integer) item.get("maxLoan");
            if (maxLoan != null) {
                maxLoan = maxLoan * 100;
            }
            Integer minLoan = (Integer) item.get("minLoan");
            if (minLoan != null) {
                minLoan = minLoan * 100;
            }
            Integer maxStages = (Integer) item.get("maxStages");
            Integer minStages = (Integer) item.get("minStages");

            checkMaxAndMin(lendAmount, maxLoan, minLoan);
            checkMaxAndMin(stage, maxStages, minStages);
        }
    }

    /**
     * 组装数据
     * 子类可重写，但需要先调父类的实现
     *
     * @param input
     */
    protected void assembleSubmitLendApply(LendApplyInput input) {
        loanMapService.submitDataAssemble(input.getUid(), input.getBizSerial());
        //真实账户类型 accountype
        refreshBizSerial(input);
        String accountType = lendengineFunctions.calcActualAccType(input.getUid(), input.getBizType().name(), input.getAssetBank(), input.getAssetProductId());
        input.setAccountType(accountType);
        input.setCalcBizType(lendengineFunctions.calcBizType(accountType));
        UserInfo user = safetyRpc.getUserFromUserLoan(input.getUid(), LendStepEnum.loan_step_three);
        user.setOsType(input.getOsType());
        input.setUserInfo(user);

        input.setCoupon(safetyRpc.getCoupon(input.getCouponId()));

        CardBo lendCard = safetyRpc.getCardByCardId(input.getLendCardId());
        input.setLendCard(lendCard);


        Account account;
        if (BizTypeCode.isApiAsset(input.getAccountType())) {
            UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                    .uid(input.getUid())
                    .userAccType(UserAccTypeCode.HEAVY_ASSET)
                    .accountType(input.getAccountType())
                    .bizSerial(input.getBizSerial())
                    .lendSource(input.getLendSource())
                    .productCd(ProductEnum.API_ASSET_SELF.name())
                    .build();
            account = accountIntegrationAdaptService.fetchRemoteWithoutCache(req);
        } else {
            account = safetyRpc.getAccount(input.getUid(), input.getAccountType());
        }
        if (account != null) {
            input.setTotalLimit(account.getLimit());
            input.setAccount(account);

            if (!LendTypeCode.isLightPreLoan(input.getLendType()) && !LendTypeCode.isPreLoan(input.getLendType())) {
                AvailableLimitInputV2 availableLimitInputV2 = new AvailableLimitInputV2();
                availableLimitInputV2.inject(input);
                availableLimitInputV2.setSubmitApply(true);
                AvailableLimitOutputV2 availableLimitOutputV2 = newAvailableLimitService.calcAvailableLimit(availableLimitInputV2);
                input.setAvailableLimit(availableLimitOutputV2.getAvailableLimit());
                input.setCustomerAvailableLimit(availableLimitOutputV2.getCustomerAvailableLimit());
            }
        }

    }

    private void refreshBizSerial(LendApplyInput input) {
        if (input.getBizSerial() == null) {
            String bizSerial = IDUtils.genId();
            LELog.warn(log, null, () -> LogPayLoad.of("「/lend_submit」未传入bizSerial，主动重置", bizSerial));
            input.setBizSerial(bizSerial);
        }
    }

    private void refreshAssetBank(LendApplyInput lendInput) {

        String key = routeService.lendRoute(buildLendRouteInput(lendInput));
        BankSelectedResult result = configFunctions.resolveBankSelectedResultForBankRoute(key, lendInput.getUid());
        String assetBank = result.getBank();
        String assetProductId = result.getAssetId();
        if (StringUtils.isBlank(assetBank)
                || StringUtils.isBlank(assetProductId)
                || functions.isErrorBank(assetBank, assetProductId)) {
            throw ExceptionUtils.newClientException(POLL_ASSET_BANK_ERROR_V2);
        }

        lendInput.setAssetBank(assetBank);
        lendInput.setAssetProductId(assetProductId);
    }

    private void checkStageAndLimit(String uid, Integer stage, String assetBank, String assetProductId, Integer principle, BizTypeCode bizType, boolean isFocusFlow, LendStepEnum lendStepEnum) {
        StageInput stageInput = new StageInput();
        stageInput.setUid(uid);
        stageInput.setBizType(getBizType(bizType.name()));
        stageInput.setLendType(LendTypeCode.LOAN);
        stageInput.setLendAmount(principle);
        stageInput.setAssetBank(assetBank);
        stageInput.setAssetProductId(assetProductId);
        stageInput.setFocusFlow(isFocusFlow);

        StageOutput stageOutput = stageService.calcStageList(stageInput);
        StageDom currStageDom = stageOutput.getByStage(stage);

        Integer seq_no = null;
        if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_END_STAGE_AMOUNT_LIMIT;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT;
        }
        if (currStageDom == null) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.REQUEST_ERROR, seq_no, "当前分期不支持，当前分期为:" + stage);
        } else {
            if (LEUtils.nvl(currStageDom.getMin(), 0) > principle || principle > LEUtils.nvl(currStageDom.getMax(), 0)) {
                log.warn("借款限制,借款本金:{}, {}期借款限制:min:{},max:{}", principle, stage,
                        currStageDom.getMin(), currStageDom.getMax());
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.OVER_SINGLE_LOAN_LIMIT, seq_no);
            }
        }

        if (!LendUtils.isLightAsset(assetBank, configs)) {
            Integer maxAmount = 3000000;
            String overTips = ErrorRspCode.OVER_SINGLE_LOAN_LIMIT.getMsg();
            String businessType = bizType.name();
            MaxLendAmountConfig maxLendAmountConfig = configs.getMaxLendAmountConfig();
            if (maxLendAmountConfig != null) {
                maxAmount = LEUtils.nvl(maxLendAmountConfig.getMaxLendAmount(businessType), maxAmount);
                overTips = LEUtils.nvl(maxLendAmountConfig.getOverTips(businessType), overTips);
            }
            if (principle > maxAmount) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.OVER_SINGLE_LOAN_LIMIT.getCode(), overTips, seq_no);
            }
        }
    }

    private List<String> getBlockedCodes(UserLendDataInput input, String accountType) {
        return getBlockedCodes(input.getLendSource(), input.getUid(), accountType);
    }

    private List<String> getBlockedCodes(String lendSource, String uid, String accountType) {
        ChannelBlockCodeResp channelBlockCodeResp = riskBizCoreService.getChannelBlockCodeResp(ChannelBlockCodeReq.builder()
                .accountType(accountType)
                .channel(LendSourceService.getChannel(LendSourceService.forName(lendSource)))
                .uid(uid)
                .build());
        if (channelBlockCodeResp != null && CollectionUtils.isNotEmpty(channelBlockCodeResp.getCodeList())) {
            return channelBlockCodeResp.getCodeList();
        }
        return Lists.newArrayList();
    }

    /**
     * 借款金额小于1000配置
     */
    private String checkAvailableAmount(String uid, Integer availableLimit, String assetBank, String assetBankProductId) {
        if (availableLimit == null) {
            availableLimit = 0;
        }
        Integer minLendAmount = 0;
        String lendingTips = "抱歉，您的账户可支用额度不足，请还款恢复后再试";
        String defaultTips = "因合作机构原因，暂时无法为您提供借款服务。还呗将持续努力，请保持关注";
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetBankProductId);
        if (lendConfig == null || configs.getConfSwitch() == 0) {
            if (StringUtils.isNotEmpty(assetBank) && StringUtils.isNotEmpty(assetBankProductId) && lendConfig == null) {
                LELogger.getInstance().logWarn("资金配置中心未配置该资方信息：" + assetBank);
            }
            lendingTips = "当前额度不足，无法借款";
            defaultTips = "当前额度不足，无法借款";
            MinLendAmountConfig minLendAmountConfig = configs.getMinLendAmountConfig();
            if (minLendAmountConfig != null) {
                lendingTips = LEUtils.nvl(minLendAmountConfig.getLendingTips(), lendingTips);
                defaultTips = LEUtils.nvl(minLendAmountConfig.getDefaultTips(), defaultTips);
                minLendAmount = minLendAmountConfig.getMinLendAmount(assetBank);
            }
        } else {
            minLendAmount = bankgatewayConfplusService.getMinLendAmount(lendConfig, 0);
        }

        if (availableLimit < minLendAmount || availableLimit <= 0) {
            List<OrdersInfo> orders = safetyRpc.getOrders(uid, Arrays.asList(PayBusinessTypeEnum.BALANCE_TRANSFER.name(), PayBusinessTypeEnum.CASH.name(), PayBusinessTypeEnum.HUGE_LOAN.name()), false);
            List<String> status = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(orders)) {
                for (OrdersInfo stageOrder : orders) {
                    status.add(stageOrder.getLendStatus());
                }
            }
            //借款成功未还清
            if (status.contains(StageOrderStatus.EXCEED.toString()) || status.contains(StageOrderStatus.LENDING.toString())) {
                return lendingTips;
            } else {
                return defaultTips;
            }
        }
        return null;
    }

    private void setAssetBankExtraInfo(UserLendData userLendData, UserLendDataInput input) {
        if (userLendData.getAssetBank() == null) {
            return;
        }
        if (LendUtils.isLightAsset(userLendData.getAssetBank(), configs) ||
                LEUtils.contains(configs.getLoanQuestionsBanks(), userLendData.getAssetProductId())) {
            List<FirstLoanQuestion> firstLoanQuestionList = bankGatewayProxyService.getFirstLoanQuestions(GetFirstLoanQuestionReq.builder()
                    .uid(input.getUid())
                    .assetId(userLendData.getAssetProductId())
                    .bank(userLendData.getAssetBank())
                    .build());

            if (CollectionUtils.isNotEmpty(firstLoanQuestionList)) {
                userLendData.setLoanQuestions(ConvertUtils.convertByMapper(firstLoanQuestionList, LendQuestion.class, modelMapper));
                if (LEUtils.containsKey(configs.getQuestionPageAnnouncement(), userLendData.getAssetBank())) {
                    userLendData.setAnnouncement(configs.getQuestionPageAnnouncement().get(userLendData.getAssetBank()));
                }
            }
        }

        if (LendUtils.isLightAsset(userLendData.getAssetBank(), configs)) {
            CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(CreditAccountReq.builder()
                    .assetId(userLendData.getAssetProductId())
                    .bank(userLendData.getAssetBank())
                    .uid(input.getUid())
                    .build());
            if (creditAccountResp != null && StringUtils.isNotBlank(creditAccountResp.getExtraInfo())) {
                userLendData.setBankLoanPageText(creditAccountResp.getExtraInfo());
            }
        }
    }


    private StageOutput setStageList(UserLendData userLendData, UserLendDataInput input, SplitResultBo splitResultBo) {
        StageInput stageInput = new StageInput();
        stageInput.setUid(input.getUid());
        stageInput.setBizType(input.getBizType());
        stageInput.setLendAmount(userLendData.getAvailableLimit());
        stageInput.setAssetProductId(userLendData.getAssetProductId());
        stageInput.setAssetBank(userLendData.getAssetBank());
        stageInput.setLendType(LendTypeCode.LOAN);
        stageInput.setSplitResultBo(splitResultBo);

        StageOutput stageOutput = stageService.calcStageList(stageInput);
        userLendData.setStageList(stageOutput.getStageList());
        return stageOutput;
    }

    /**
     * 是否使用储蓄卡判断特殊逻辑
     * 1.BT业务储蓄卡信用卡均展示，为了防止后置轮询出支持信用卡放款的资方放款失败
     *
     * @param assetProductId
     * @param bizType
     * @return
     */
    private boolean isUseDebitCardSpecial(String assetBank, String assetProductId, BizTypeCode bizType) {
        if (functions.isCashType(bizType.name())) {
            return true;
        } else {
            if (GrayLevelSwitchConfig.isOn(LendEngineGraySwitchFuncName.FILTER_BANKGATEWAY_SUPPORT_CARDS_V2_SWITCH, configs)
                    && BizTypeCode.isBalanceTransfer(bizType)) {
                // 新逻辑，bt所有资方信用卡储蓄卡均展示
                return false;
            }
            return lendengineFunctions.isSupportDebit(assetBank, assetProductId, UseDebitCardScene.APPLY.name());
        }
    }

    private void checkHeavyAccount(String uid, BizTypeCode bizType) {
        Account account = safetyRpc.getAccount(uid, functions.normalizeBizType(bizType.name()));
        if (account == null) {
            String msg = configs.getBocConfigs().getLendNoChannelMsg();
            throw MonitorExceptionUtil.newClientException(LEND_NO_CHANNEL_ERROR, msg, BlockedSenceConstants.LOAN_STEP_ONE_NO_LIGHT_NOT_HAVE_HEAVY);
        }
    }


    protected void setContract(LendApplyResult lendApplyResult, String assetBank, String assetProductId) {
        lendApplyResult.setNeedSelectContract(true);
        lendApplyResult.setNeedShowAssetBank(true);
        Map<String, CashShowContractConfig> cashShowContractConfigMap = configs.getCashShowContractConfigMap();
        if (MapUtils.isNotEmpty(cashShowContractConfigMap)) {
            if (cashShowContractConfigMap.containsKey(assetProductId)) {
                lendApplyResult.setNeedSelectContract(cashShowContractConfigMap.get(assetProductId).isNeedSelectContract());
                lendApplyResult.setNeedShowAssetBank(cashShowContractConfigMap.get(assetProductId).isNeedShowBank());
            } else if (cashShowContractConfigMap.containsKey(assetBank)) {
                lendApplyResult.setNeedSelectContract(cashShowContractConfigMap.get(assetBank).isNeedSelectContract());
                lendApplyResult.setNeedShowAssetBank(cashShowContractConfigMap.get(assetBank).isNeedShowBank());
            }
        }
    }

    private void checkPreCardId(String lendCardId, String repayCardId) {
        if (LEUtils.isPreCard(lendCardId)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_CARD_ID_WITH_PRE, lendCardId);
        }
        if (LEUtils.isPreCard(repayCardId)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REPAY_CARD_ID_WITH_PRE, repayCardId);
        }

    }
}
