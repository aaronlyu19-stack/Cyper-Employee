package cn.caijiajia.lendengine.service.impl.function;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.bo.GetLoanUseReq;
import cn.caijiajia.bankgateway.common.bo.OrderStatusBo;
import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.common.form.CouponRecoverForm;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.CheckOpenAccountReq;
import cn.caijiajia.lendengine.common.resp.CheckOpenAccountResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.configuration.*;
import cn.caijiajia.lendengine.constant.*;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.lendcommonservice.util.ProductConfigService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.impl.querycard.CardQueryServiceImpl;
import cn.caijiajia.lendengine.service.lend.light.LightRouteConstants;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lightasset.LightAssetCommonService;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryInput;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.service.sequence.LeCusOrderNoService;
import cn.caijiajia.lendengine.service.sequence.LeSequenceService;
import cn.caijiajia.lendengine.service.splitorder.ILendSplitRecordService;
import cn.caijiajia.lendengine.service.splitorder.LendSplitParam;
import cn.caijiajia.lendengine.service.splitorder.LendSplitRecord;
import cn.caijiajia.lendengine.util.*;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loanutil.enums.*;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.Hours;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.constant.MagicClientFaceConstants.SEND_LEND_HOLD_ORDERS;
import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/21 15:18
 * @Description:
 */
@Component
@Slf4j
public class LendengineFunctions {

    static Map<String, Object> routeExtParamsMap = Maps.newHashMap();

    static {
        routeExtParamsMap.put(Var.lendExtChannelRoute, "");
    }

    @Autowired
    protected LendengineProducer lendengineProducer;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanWrapperService loanWrapperService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private BankgatewayRpc bankgatewayRpc;
    @Autowired
    private CardQueryServiceImpl cardQueryService;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private SafetyRpc safetyRpc;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CouponRpc couponRpc;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private ILendSplitRecordService splitRecordService;
    @Autowired
    private DecisionClientService decisionClientService;
    @Autowired
    private BankgatewayConfplusService bankgatewayConfplusService;
    @Autowired
    private LeSequenceService leSequenceService;
    @Autowired
    private LeCusOrderNoService leCusOrderNoService;
    @Autowired
    private LightAssetCommonService lightAssetCommonService;
    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;
    @Autowired
    private LoanCoreTrialService loanCoreTrialService;
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private LcConfigs lcConfigs;
    @Autowired
    private TcInputMySqlSalveService tcInputMySqlService;
    @Autowired
    private NewCacheService newCacheService;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Autowired
    private FundConfigService fundConfigService;

    private AtomicInteger addDays = new AtomicInteger(0);

    public static Date getMockDate(Integer addDay, float ratio, String dateBase) {
        try {
            Date date = new Date();
            Date base = LendengineCommonUtils.toDate(dateBase, "yyyy-MM-dd");
            long mockIncrease = (long) ((date.getTime() - base.getTime()) / ratio);
            Date now = new Date(base.getTime() + mockIncrease);
            if (addDay != null && addDay != 0) {
                now = new DateTime(now).plusDays(addDay).toDate();
            }
            return now;
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public Integer getLimitForBosc(Integer limit) {
        Integer creditTimes = configs.getBankCreditLimit() != null && configs.getBankCreditLimit().containsKey("creditTimes") ?
                configs.getBankCreditLimit().getInteger("creditTimes") : 15;
        int minCreditLimit = configs.getBankCreditLimit() != null && configs.getBankCreditLimit().containsKey("minCreditLimit") ?
                configs.getBankCreditLimit().getInteger("minCreditLimit") : 1000000;
        int maxCreditLimit = configs.getBankCreditLimit() != null && configs.getBankCreditLimit().containsKey("maxCreditLimit") ?
                configs.getBankCreditLimit().getInteger("maxCreditLimit") : 3000000;
        limit = limit * creditTimes / 10;
        return Math.min(Math.max(limit, minCreditLimit), maxCreditLimit);
    }

    public String getLendAssetProductId(String orderNo) {
        if (StringUtils.isEmpty(orderNo)) {
            return null;
        }
        LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
        if (lendApply != null) {
            return lendApply.getAssetProductId();
        }
        return null;
    }

    /**
     * 资方是否正确
     * 从bankMapping中和bankEnum中获取资方正确性
     *
     * @param assetBank
     * @return
     */
    public boolean isErrorBank(String assetBank, String assetProductId) {
        Map<String, String> mappingBank = configs.getMappingBank();
        boolean enumIsExist = false;
        for (BankEnum bankEnum : BankEnum.values()) {
            if (StringUtils.equals(assetBank, bankEnum.name())) {
                enumIsExist = true;
                break;
            }
        }

        return !enumIsExist
                && (!mappingBank.containsKey(assetProductId)
                || !mappingBank.containsValue(assetBank));
    }

    public Date getSysDate() {
        //aws数据库和ec2时间差不多
        if (configs.getMockCutDay() == null || configs.getMockCutDay() != 1) {
            return new Date();
        } else {
            return new DateTime(getMockDate(addDays.get(), 1.0f, "2017-01-10"))
                    .withHourOfDay(configs.getCutDayStartHour())
                    .toDate();
        }
    }

    /**
     * 调用决策路由，判断当前用户是轻资产还是重资产状态
     *
     * @param uid
     * @return
     */
    public UserAccTypeCode getCurrentAccountType(String uid, String businessType) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("uid", uid);
        DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                .routeKey(DecisionRouteKey.CHECK_ASSET_STATUS_ROUTER_KEY)
                .facts(facts)
                .notMatchList(new ArrayList<>())
                .build());
        if (decisionRouteResp == null
                || org.springframework.util.StringUtils.isEmpty(decisionRouteResp.getRouteResult())) {
            return UserAccTypeCode.HEAVY_ASSET;
        }
        return UserAccTypeCode.valueOf(decisionRouteResp.getRouteResult());

    }

    public boolean isTTCredited(String uid) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("uid", uid);

        DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                .routeKey(DecisionRouteKey.CHECK_TT_CREDIT_ROUTER_KEY)
                .facts(facts)
                .notMatchList(new ArrayList<>())
                .build());
        return Boolean.parseBoolean(decisionRouteResp.getRouteResult());
    }

    public List<LendPurpose> getLendPurpose(String assetBank) {
        if (StringUtils.isBlank(assetBank))
            return null;

        if (LEUtils.contains(configs.getLoanPurposeBanks(), assetBank)) {
            GetLoanUseReq getLoanUseReq = GetLoanUseReq.builder()
                    .bank(assetBank)
                    .build();
            return ConvertUtils.convertByMapper(bankGatewayProxyService.getLoanUse(getLoanUseReq), LendPurpose.class, modelMapper);
        }
        return null;
    }

    public Map<String, Object> getFeeRateAndDiscountFromLoan(String uid, BizTypeCode businessType, Integer stage, String assetBank, String assetProductId) {
        Map<String, Object> feeRateAndDiscount = new HashMap<>();
        String accountType = calcActualAccType(uid, businessType.name(), assetBank, assetProductId);
        Account account = safeGetActualAccount(uid, accountType);
        for (FeeRate fr : account.getFeeRateInfoList()) {
            if (fr.getStage().equals(stage)) {
                feeRateAndDiscount.put("feeRate", BigDecimal.valueOf(fr.getFeeRate()));
                feeRateAndDiscount.put("discountRate", BigDecimal.valueOf(fr.getDiscountRate()));
                break;
            }
        }
        feeRateAndDiscount.put("creditLimitUp", account.getLimit().toString());
        feeRateAndDiscount.put("availableLimit", account.getAvailableLimit());
        return feeRateAndDiscount;
    }

    public boolean isAllStageOrderFailed(String orderNo) {
        List<OrderStatusBo> orderStatusBoList = bankgatewayRpc.queryOrderStatus(orderNo);
        if (orderStatusBoList != null && !orderStatusBoList.isEmpty()) {
            for (OrderStatusBo orderStatusBo : orderStatusBoList) {
                if (!"FAILED".equals(orderStatusBo.getHbStatus())) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 是否解绑渠道方进件借记卡
     * 渠道方未授信时返回false
     */
    public boolean isUnbindChannelCard(String uid, BankEnum bank, String assetId, String bizType) {
        if (!isChannelCredited(uid, bank, assetId)) {
            return false;
        }
        boolean isUnbindChannelCard = false;
        CardQueryInput defaultDebitCardInfoQueryBo = CardQueryInput.builder()
                .uid(uid)
                .assetProductId(StringUtils.isEmpty(assetId) ? bank.toString() : assetId)
                .assetBank(bank)
                .bizType(BizTypeCode.valueOf(bizType))
                .build();
        CardDom defaultDebitCardInfo = null;
        try {
            Map<CardType, CardDom> defaultCardMap = cardQueryService.getDefaultCard(defaultDebitCardInfoQueryBo);
            if (null != defaultCardMap) {
                defaultDebitCardInfo = defaultCardMap.get(CardType.DEBIT);
            }
            if (null != defaultDebitCardInfo) {
                CardWrapper cardWrapper;
                if (GrayUtil.inGray(uid)) {
                    cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, defaultDebitCardInfo.getCardId());
                } else {
                    cardWrapper = cardFeignClient.getCard(defaultDebitCardInfo.getCardId());
                }
                if (cardWrapper == null || cardWrapper.getCard() == null || cardWrapper.getCard().getBindStatus() != 1) {
                    isUnbindChannelCard = true;
                }
            }
        } catch (Exception e) {
            log.warn(ParameterThreadLocal.getRequestId() + "获取" + bank.toString() + "渠道方默认还款卡失败", e);
            isUnbindChannelCard = true;
        }
        if (null == defaultDebitCardInfo) {
            isUnbindChannelCard = true;
        }
        return isUnbindChannelCard;
    }

    /**
     * 渠道方是否授信
     */
    public boolean isChannelCredited(String uid, BankEnum channel, String assetId) {
        CreditInfoMsg creditInfoMsg;
        try {
            creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder().uid(uid)
                    .channel(channel.toString())
                    .assetId(null == assetId ? channel.toString() : assetId)
                    .build());
        } catch (Exception e) {
            log.warn(ParameterThreadLocal.getRequestId() + "获取" + channel.toString() + "渠道方授信情况失败", e);
            throw e;
        }
        return null != creditInfoMsg && CreditStatusEnum.SUCCESS.toString().equals(creditInfoMsg.getCreditStatus());
    }

    /**
     * 检查借款金额是否符合要求
     *
     * @param assetbank
     * @param assetProductId
     * @param lendAmount
     */
    public void checkLendAmount(String assetbank, String assetProductId, Integer lendAmount, LendStepEnum lendStepEnum) {
        if (StringUtils.isEmpty(assetbank) && StringUtils.isEmpty(assetProductId) || (lendAmount == null)) {
            return;
        }

        Integer seq_no = null;
        if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_THREE_LEND_AMOUNT_CHECK;
        } else if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_END_LEND_AMOUNT_CHECK;
        }
        LendAmountConfig lendAmountConfig = configs.getLendAmountConfig();

        //走新的资金平台配置
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetbank, assetProductId);
        if (lendConfig != null && configs.getConfSwitch() == 1) {
            bankgatewayConfplusService.amountLimit(lendConfig, lendAmount, seq_no);
        } else {
            if (lendConfig == null) {
                LELogger.getInstance().logWarn("资金配置中心未配置该资方信息：" + LEUtils.nvl(assetbank, assetProductId));
            }
            if (!StringUtils.isEmpty(assetProductId)) {
                if (lendAmountConfig.getRoundBaiList().contains(assetProductId) && (lendAmount % 1000 != 0)) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, lendAmountConfig.getRoundBaiErrorMsg(), seq_no);
                }
                if (lendAmountConfig.getRoundYuanList().contains(assetProductId) && (lendAmount % 100 != 0)) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, lendAmountConfig.getRoundYuanErrorMsg(), seq_no);
                }
            } else if (!StringUtils.isEmpty(assetbank)) {
                if (lendAmountConfig.getRoundBaiList().contains(assetbank) && (lendAmount % 1000 != 0)) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, lendAmountConfig.getRoundBaiErrorMsg(), seq_no);
                }
                if (lendAmountConfig.getRoundYuanList().contains(assetbank) && (lendAmount % 100 != 0)) {
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_AMOUNT_NOT_FOLLOW_RUlE, lendAmountConfig.getRoundYuanErrorMsg(), seq_no);
                }
            }
        }
    }

    /**
     * 对于轻资产会根据风控的额度成分接口判断账户类型
     *
     * @param uid
     * @param bizType
     * @param assetBank
     * @param assetProductId
     * @return
     */
    public Account safeGetActualAccount(String uid, String bizType, String assetBank, String assetProductId) {
        return safeGetActualAccount(uid, calcActualAccType(uid, bizType, assetBank, assetProductId));
    }

    /**
     * 对于轻资产会根据风控的额度成分接口判断账户类型
     *
     * @param uid
     * @param accType
     * @return
     */
    public Account safeGetActualAccount(String uid, String accType) {
        Account account = safetyRpc.getAccount(uid, accType);
        if (account == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ACCOUNT_MISS);
        }
        account.setAvailableLimit(LEUtils.nvl(account.getAvailableLimit(), 0));
        return account;
    }

    /**
     * 获取账户
     *
     * @param uid
     * @param accType
     * @return
     */
    public Account getActualAccount(String uid, String accType) {
        Account account = safetyRpc.getAccount(uid, accType);
        if (account == null) {
            return null;
        }
        account.setAvailableLimit(LEUtils.nvl(account.getAvailableLimit(), 0));
        return account;
    }

    /**
     * 获取账户
     *
     * @param uid
     * @param accTypes
     * @return
     */
    public List<Account> getActualAccounts(String uid, List<String> accTypes) {
        List<Account> accounts = safetyRpc.getAccounts(uid, accTypes);
        if (accounts == null) {
            return null;
        }

        for (Account account : accounts) {
            account.setAvailableLimit(LEUtils.nvl(account.getAvailableLimit(), 0));
        }
        return accounts;
    }

    /**
     * 计算轻资产的真实的账户
     * assetId的应为轻资产，由调用者保证
     * 如果找不到就返回空
     *
     * @param uid
     * @param assetId
     * @return {@code null} || TRAFFIC_TRANSFER || TT_CASH
     */
    private String calcLightAssetActualAccType(String uid, String assetId) {
        return lightAssetCommonService.calcLightAssetActualAccTypeV2(uid, assetId);
    }

    /**
     * 计算真实的账户类型
     *
     * @param uid
     * @param bizType
     * @param assetBank
     * @param assetProductId
     * @return
     */
    public String calcActualAccType(String uid, String bizType, String assetBank, String assetProductId) {
        String accType;
        if (BizTypeCode.isApiLight(bizType)) {
            return BusinessTypeEnum.API_LIGHT.name();
        }
        if (BizTypeCode.ECOM_PAY.name().equals(bizType)) {
            return BusinessTypeEnum.FUN_PAY.name();
        }
        if (isEnjoyPay(bizType)) {
            return BusinessTypeEnum.ENJOY_PAY.name();
        }
        if (BizTypeCode.CREDIT_TRANSACTION.name().equals(bizType)) {
            return BusinessTypeEnum.CREDIT_TRANSACTION.name();
        }
        if (LendUtils.isLightAsset(assetBank, configs)) {
            accType = calcLightAssetActualAccType(uid, assetProductId);
            if (accType == null)
                accType = getAccountBusinessType(bizType, assetBank);
        } else
            accType = bizType;
        if (BizTypeCode.isLargeLoan(accType))
            accType = PayBusinessTypeEnum.CASH.name();

        return accType;
    }

    /**
     * 客户端businessType转成account的businessType
     *
     * @param clientBusinessType
     * @param bank
     * @return
     */
    private String getAccountBusinessType(String clientBusinessType, String bank) {
        if (LendUtils.isLightAsset(bank, configs)) {
            if (BizTypeCode.isBalanceTransfer(clientBusinessType)) {
                return PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
            } else if (BizTypeCode.isCash(clientBusinessType) || BizTypeCode.isLargeLoan(clientBusinessType)) {
                return PayBusinessTypeEnum.TT_CASH.toString();
            }
        }
        return clientBusinessType;
    }

    /**
     * 根据资产账户计算对应的业务类型
     * <p>
     * 该方法不支持DCP，请特别注意
     *
     * @param actualAccType
     * @return BALANCE_TRANSFER || CASH || HUGE_LOAN
     */
    public String calcBizType(String actualAccType) {
        if (PayBusinessTypeEnum.TRAFFIC_TRANSFER.name().equals(actualAccType))
            return BizTypeCode.BALANCE_TRANSFER.name();
        if (PayBusinessTypeEnum.TT_CASH.name().equals(actualAccType))
            return BizTypeCode.CASH.name();
        if (actualAccType.contains(PayBusinessTypeEnum.API_ASSET.name())) {
            return BizTypeCode.API_ASSET.name();
        }
        return BizTypeCode.valueOf(actualAccType).name();
    }

    /**
     * 如果是大额贷 直接返回CASH 类型
     *
     * @param bizType
     * @return
     */
    public String normalizeBizType(String bizType) {
        if (BizTypeCode.isLargeLoan(bizType)) {
            return BizTypeCode.CASH.name();
        }
        if (isEnjoyPay(bizType)) {
            return BizTypeCode.ENJOY_PAY.name();            //对外一致传loan的类型
        }
        return bizType;
    }

    /**
     * 如果是大额贷 直接返回CASH 类型
     *
     * @param bizType
     * @return
     */
    public String revertBizType(String bizType) {
        if (BizTypeCode.isLargeLoan(bizType)) {
            return BizTypeCode.CASH.name();
        }
        return bizType;
    }

    public Integer getGroupId(String accountType, Integer stage) {
        if (configs.getLoanConfigBo() == null ||
                MapUtils.isEmpty(configs.getLoanConfigBo().getGroupIdMapping())) {
            return null;
        }

        Map<Integer, Integer> groupIdMapping = configs.getLoanConfigBo().getGroupIdMapping().get(accountType);
        return MapUtils.isEmpty(groupIdMapping) ? null : groupIdMapping.get(stage);
    }

    public Integer getProductId(String bizType, String accountType, String assetProductId, String assetBank) {
        // 直销业务类型比较特殊，优先判断
        if (!Strings.isNullOrEmpty(accountType) && ProductConfigService.NEW_PRODUCTID_CONFIG.contains(accountType)) {
            Map<String, String> assetIdMapping = configs.getLoanConfigBo().getProductIdConfigs().get(accountType);
            String productId = MapUtils.isEmpty(assetIdMapping) ? null : assetIdMapping.get(LEUtils.nvl(assetProductId, assetBank));
            return StringUtils.isBlank(productId) ? null : Integer.valueOf(productId);
        }

        if (BizTypeCode.isBalanceTransfer(bizType) && !LendUtils.isLightAsset(assetBank, configs)) {
            String productId = configs.getProductIdConfig().get(assetBank);
            return productId == null ? null : Integer.valueOf(productId);
        }
        if (BizTypeCode.isBalanceTransfer(bizType) && StringUtils.equals(BusinessTypeEnum.TRAFFIC_TRANSFER.name(), accountType)) {
            if (configs.getBocConfigs() == null ||
                    MapUtils.isEmpty(configs.getBocConfigs().getProductIdMapping())) {
                return null;
            }
            Map<String, Integer> productIdMapping = configs.getBocConfigs().getProductIdMapping();
            return MapUtils.isEmpty(productIdMapping) ? null : productIdMapping.get(assetProductId);
        } else {
            if (configs.getLoanConfigBo() == null ||
                    MapUtils.isEmpty(configs.getLoanConfigBo().getProductIdConfigs())) {
                return null;
            }

            Map<String, String> assetIdMapping = configs.getLoanConfigBo().getProductIdConfigs().get(calcBizType(accountType));
            String productId = MapUtils.isEmpty(assetIdMapping) ? null : assetIdMapping.get(LEUtils.nvl(assetProductId, assetBank));
            return StringUtils.isBlank(productId) ? null : Integer.valueOf(productId);
        }
    }

    /**
     * 获取用户可用assetId列表
     *
     * @param uid     uid
     * @param bizType bizType
     */
    public List<String> getUserAvailableAssetIdList(String uid, BizTypeCode bizType) {
        return lightAssetCommonService.getUserAvailableAssetIdListV2(uid, bizType);
    }

    /**
     * 计算红包金额
     *
     * @param lendFeeRate
     * @param fee         单位: 分
     * @param customerIRR
     * @return result 单位: 分
     */
    public Integer calcRewardAmount(BigDecimal lendFeeRate, Integer fee, BigDecimal customerIRR) {
        if (lendFeeRate == null || fee == null || customerIRR == null) {
            return null;
        }
        //从配置中获取税率和封顶金额
        CalcLendCashConfig calcLendCashConfig = configs.getCalcRewardAmountConfig();//new CalcLendCashConfig("0.1111",100000);//
        if (calcLendCashConfig != null) {
            String taxRateStr = calcLendCashConfig.getTaxRate();
            Integer topAmount = calcLendCashConfig.getTopAmount();    //单位fen

            if (StringUtils.isBlank(taxRateStr) || topAmount == null) {
                throw ExceptionUtils.innerError("没有配置税率或封顶金额");
            }
            BigDecimal taxRate = new BigDecimal(taxRateStr);
            BigDecimal bigDecimalFee = BigDecimal.valueOf(fee);
            BigDecimal res = lendFeeRate.subtract(customerIRR)
                    .multiply(bigDecimalFee)
                    .divide(customerIRR, 10, BigDecimal.ROUND_HALF_DOWN)
                    .multiply(BigDecimal.valueOf(1 / (1d + taxRate.doubleValue())));
            return Math.min(res.intValue(), topAmount);
        }
        return null;
    }

    public List<CouponVo> getUserAvailableCoupons(String uid, String couponType) {
        if (StringUtils.equals(couponType, LEConstants.COUPON_GROUP_INTEREST)) {
            StringBuilder stringBuilder = new StringBuilder();
            couponType = stringBuilder.append(CouponType.INTEREST.name())
                    .append(",")
                    .append(CouponType.FIXED_FEE_RATE_COUPON.name())
                    .append(",")
                    .append(CouponType.INTEREST_DISCOUNT_COUPON.name())
                    .append(",")
                    .append(CouponType.FIXED_RATE_COUPON.name())
                    .append(",")
                    .append(CouponType.INTEREST_DISCOUNT.name())
                    .append(",")
                    .append(CouponType.INTEREST_RATE_DISCOUNT.name())
                    .toString();
        }
        List<CouponVo> coupons = couponRpc.internalGetUserAvailableCoupons(uid, couponType);
        return coupons;
    }

    public List<CouponVo> getAllUserAvailableCoupons(String uid) {
        StringBuilder stringBuilder = new StringBuilder();
        String couponType = stringBuilder.append(CouponType.INTEREST.name())
                .append(",")
                .append(CouponType.FIXED_FEE_RATE_COUPON.name())
                .append(",")
                .append(CouponType.LEND_CASH_REWARD.name())
                .append(",")
                .append(CouponType.INTEREST_DISCOUNT_COUPON.name())
                .append(",")
                .append(CouponType.FIXED_RATE_COUPON.name())
                .toString();
        List<CouponVo> coupons = couponRpc.internalGetUserAvailableCoupons(uid, couponType);
        return coupons;
    }

    public Boolean isFirstLend(String uid) {
        List<String> status = null;
        if (Objects.equals(1, configs.getFirstLendOptimize())) {
            status = Lists.newArrayList(StageOrderStatus.LENDING.name(),
                    StageOrderStatus.EXCEED.name(),
                    StageOrderStatus.PAY_OFF.name(),
                    StageOrderStatus.THIRD_PAYING.name());
        }
        CommonOrderQueryInput queryReq = CommonOrderQueryInput.builder()
                .uid(uid)
                .lendStatus(status)
                .build();
        long count = safetyRpc.queryOrderCount(queryReq);
        if (count == 0) {
            return true;
        }
        return false;

    }

    public boolean isCanUseHeavyAsset(String uid) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("uid", uid);

        DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                .routeKey(DecisionRouteKey.CHECK_CAN_USE_HEAVY_ASSET_ROUTER_KEY)
                .facts(facts)
                .notMatchList(new ArrayList<String>())
                .build());
        return Boolean.parseBoolean(decisionRouteResp.getRouteResult());
    }

    /**
     * 当前的资方是不是支持储蓄卡
     * true 只有储蓄卡
     * false的 支持信用卡 储蓄卡
     *
     * @param assetProductId
     * @return true 是 ，false （不支持储蓄卡 或 储蓄卡、信用卡都支持）
     */
    public boolean isSupportDebit(String assetBank, String assetProductId, String UseDebitCardType) {
        Boolean supportDebitCard = bankgatewayConfplusService.supportDebitCard(assetBank, assetProductId);
        if (supportDebitCard != null) {
            return supportDebitCard;
        }
        MappingLendDebitCardConfig mapping = configs.getMappingLendDebitCardConfig();
        if (mapping == null) {
            return false;
        }
        return mapping.isUseDebitCard(UseDebitCardType, assetProductId);
    }

    /**
     * 是不是还享花业务   闪付 商城都归于此业务
     *
     * @param bizType
     * @return
     */
    public boolean isEnjoyPay(String bizType) {
        if (BizTypeCode.isEnjoyPay(bizType)
                || BizTypeCode.isFLASH_PAY(bizType)
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(bizType)) {
            return true;
        }
        return false;
    }

    /**
     * 不需要进行计算，直接使用账户额度的业务类型
     *
     * @param bizType
     * @return
     */
    public boolean isQueryAccountBizType(String bizType) {
        List<String> queryAccountBizTypeList = configs.getQueryAccountBizType();
        if (CollectionUtils.isNotEmpty(queryAccountBizTypeList)
                && queryAccountBizTypeList.contains(bizType)) {
            return true;
        }
        return false;
    }

    public String mappingProduct(BizTypeCode bizType) {
        if (BizTypeCode.isHugeLoanOffLine(bizType)) {
            return ProductEnum.HUGE_LOAN_OFFLINE.name();
        } else if (BizTypeCode.isHugeLoan(bizType)) {
            return ProductEnum.HUGE_LOAN.name();
        } else if (BizTypeCode.isBusinessLoan(bizType)) {
            return ProductEnum.BUSINESS_LOAN.name();
        } else if (BizTypeCode.isJxdApi(bizType)) {
            return ProductEnum.JXD_API.name();
        } else if (BizTypeCode.isCreditTranaction(bizType)) {
            return ProductEnum.CT_NET_EASE.name();
        }
        return null;
    }

    public String mappingProduct(String bizTypeTag, BizTypeCode bizType, String product) {
        if (!Strings.isNullOrEmpty(product) && "DS_HUGE_LOAN".equals(product)) {
            return product;
        }

        String prod = mappingProduct(bizType);
        if (StringUtils.isNotBlank(prod)) {
            return prod;
        }

        if (BizTypeCode.isBalanceTransfer(bizType)
                || BizTypeCode.isCash(bizType)) {
            if (BizTypeTag.hasRepayAnyTag(bizTypeTag)) {
                return BizTypeTag.REPAY_ANY;
            }
        }
        return product;
    }

    public ProductEnum revertMappingProduct(String product) {
        if (product == null) {
            return null;
        }
        if (BizTypeTag.REPAY_ANY.equals(product)) {
            return ProductEnum.ANY_REPAY;
        }
        return ProductEnum.valueOf(product);
    }

    /**
     * 该产品是否不支持该资方
     * 传入 product 所支持的bank ，
     * 取不到配置返回false,当作支持不然可能会陷入死循环
     *
     * @param product
     * @param bank
     * @return
     */
    public boolean isProductNotSupportBank(String product, String bank, String productId) {
        Boolean supportLoanAndPay = bankgatewayConfplusService.supportLoanAndPay(bank, productId);
        if (supportLoanAndPay != null) {
            return !supportLoanAndPay;
        }
        Map<String, List<String>> map = configs.getProductSupportBank();
        if (map == null || !map.containsKey(product)) {
            return false;
        }
        List<String> banks = map.get(product);
        if (CollectionUtils.isEmpty(banks)) {
            return false;
        }
        return !banks.contains(bank);
    }

    /**
     * 该产品是否不支持该资方
     * 传入 product 所支持的bank ，
     * 取不到配置返回false,当作支持不然可能会陷入死循环
     *
     * @return
     */
    public boolean isRepayTypeCanSupport(String repayType, String productCd, String bank, String productId) {
        FundConfigLendConfig lendConfig = bankgatewayConfplusService.getLendConfig(bank, productId);
        if (lendConfig == null) {
            return false;
        }
        boolean flag = false;
        if (RepaymentEnum.isRepayAny(repayType)) {
            flag = FundConfigService.supportLoanAndPay(lendConfig);
        }
        if (!flag) {
            List<String> supportProducts = JSON.parseArray(lendConfig.getFundBasicConfigModule().getFinancialProducts()).toJavaList(String.class);
            flag = StringUtils.isNotBlank(productCd) && supportProducts.contains(productCd);
        }
        return flag;
    }

    public SystemNoCode mappingSystemNo(String lendSourceCode) {
        if (LendSourceService.isLanshan(lendSourceCode)) {
            return SystemNoCode.LANSHAN;
        } else {
            return SystemNoCode.HB;
        }
    }

    /**
     * 仅老版本借款路由输入项获取使用
     */
    @Deprecated
    public LoanTrialResp rateCouponLoanTrial(LendRouteInput routeInput) {

        Map.Entry<Boolean, CouponVo> filter = filterRateLoanTrial(routeInput.getCouponId(), routeInput.getCouponType());
        if (!filter.getKey() || filter.getValue() == null) {
            return null;
        }

        CouponVo couponVo = filter.getValue();
        cn.caijiajia.productconfig.common.bo.Coupon couponLoanReq = null;
        if (couponVo != null) {
            couponLoanReq = new cn.caijiajia.productconfig.common.bo.Coupon();
            couponLoanReq.setCouponId(couponVo.getCouponId());
            couponLoanReq.setUseConditions(couponVo.getUseConditions());
            couponLoanReq.setCouponTypeEnum(CouponTypeEnum.valueOf(couponVo.getType()));
            couponLoanReq.setValue(couponVo.getValue());
        }

        String accountType = routeInput.getAccount().getBusinessType();
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        loanTrialReq.setUid(routeInput.getAccount().getUid());
        loanTrialReq.setTotalStage(routeInput.getStage());
        loanTrialReq.setBank(routeInput.getLastPollAssetBank());
        loanTrialReq.setAssetId(routeInput.getLastPollAssetProductId());
        loanTrialReq.setPrincipal(routeInput.getLendAmount());
        loanTrialReq.setBusinessType(BusinessTypeEnum.valueOf(accountType));
        loanTrialReq.setCoupon(couponLoanReq);
        loanTrialReq.setProduct(revertMappingProduct(mappingProduct(routeInput.getBizTypeTag(), BizTypeCode.valueOf(routeInput.getBusinessType()), null)));
        return loanWrapperService.loanTrial(loanTrialReq);
    }

    public LeLoanTrialResp rateCouponLoanTrialV2(LendRouteInput routeInput) {
        if (StringUtils.isBlank(routeInput.getCouponId())) {
            return null;
        }
        Coupon coupon = safetyRpc.safetyCoupon(routeInput.getCouponId());
        if (!functions.needTrialForCoupon(coupon)) {
            return null;
        }
        String uid = routeInput.getAccount().getUid();
        LeLoanTrialReq loanTrialReq = new LeLoanTrialReq();
        loanTrialReq.setUid(uid);
        loanTrialReq.setBizSerial(routeInput.getBizSerial());
        loanTrialReq.setTotalStage(routeInput.getStage());
        loanTrialReq.setPrincipal(routeInput.getLendAmount());
        loanTrialReq.setAccountType(routeInput.getAccount().getBusinessType());
        String productCd = routeInput.getProduct();
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(Date.from(Instant.now()));
        String annualFeeRate = loanCorePricingProxyService.safetyFetchRiskPricing(uid, productCd,
                routeInput.getStage(), routeInput.getLendSource());
        loanTrialReq.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        loanTrialReq.setCoupon(coupon);
        loanTrialReq.setBank(routeInput.getLastPollAssetBank());
        loanTrialReq.setAssetId(routeInput.getLastPollAssetProductId());
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        return loanCoreTrialService.trial(loanTrialReq);
    }

    /**
     * {@link LendengineFunctions#filterRateLoanTrial(java.lang.String, java.lang.String)}
     */
    public boolean needTrialForCoupon(Coupon coupon) {
        if (coupon == null) {
            return false;
        }

        CouponType couponType = coupon.getCouponType();

        return CouponType.INTEREST_DISCOUNT_COUPON == couponType ||
                CouponType.YHQ_FEERATE == couponType;
    }

    public Map.Entry<Boolean, CouponVo> filterRateLoanTrial(String couponId, String couponType) {
        if (StringUtils.isEmpty(couponId)) {
            return new AbstractMap.SimpleEntry<>(false, null);
        }

        if (!StringUtils.isEmpty(couponType)) {
            if (!CouponType.FIXED_RATE_COUPON.name().equals(couponType)
                    && !CouponType.INTEREST_DISCOUNT_COUPON.name().equals(couponType)
                    && !CouponType.INTEREST_RATE_DISCOUNT.name().equals(couponType)
                    && !CouponType.INTEREST_DISCOUNT.name().equals(couponType)
                    && !CouponType.INTEREST_FREE_NEW.name().equals(couponType)
                    && !CouponType.YHQ_FEERATE.name().equals(couponType)) {
                return new AbstractMap.SimpleEntry<>(false, null);
            }
        }

        CouponVo couponVo = couponRpc.getCouponDetails(couponId);
        Boolean needTrial = Optional.ofNullable(couponVo).map(CouponVo::getType)
                .map(s -> (CouponType.FIXED_RATE_COUPON.name().equals(s)
                        || CouponType.INTEREST_DISCOUNT_COUPON.name().equals(s)
                        || CouponType.INTEREST_RATE_DISCOUNT.name().equals(s)
                        || CouponType.INTEREST_DISCOUNT.name().equals(s)
                        || CouponType.INTEREST_FREE_NEW.name().equals(s)
                        || CouponType.YHQ_FEERATE.name().equals(s))
                ).orElse(false);

        return new AbstractMap.SimpleEntry<>(needTrial, couponVo);
    }

    /**
     * 改方法是在试算时候传入product 在老逻辑，BT，CASH是没有product,其他业务类型没有product 部分业务类型试算需要该字段，所以做此特殊处理
     *
     * @param payBo
     * @param loanTrialReq
     */
    private void fixProductEmptyLogic(PayBo payBo, LoanTrialReq loanTrialReq) {
        try {
            if (StringUtils.equals(payBo.getBusinessType(), BizTypeCode.FLASH_PAY.name()) || StringUtils.equals(payBo.getBusinessType(), BizTypeCode.FLASH_PAY_EMPLOYEE.name()) || StringUtils.equals(payBo.getBusinessType(), BizTypeCode.ENJOY_PAY.name())) {
                if (ObjectUtils.isEmpty(loanTrialReq.getProduct())) {
                    log.info("hit product empty logic , uid is {}", payBo.getUid());
                    loanTrialReq.setProduct(StringUtils.equals(payBo.getBusinessType(), BizTypeCode.FLASH_PAY.name()) ? ProductEnum.FLASH_PAY : StringUtils.equals(payBo.getBusinessType(), BizTypeCode.FLASH_PAY_EMPLOYEE.name()) ? ProductEnum.FLASH_PAY_EMPLOYEE : ProductEnum.STORE_PAY);
                }
            } else if (StringUtils.equals(BizTypeCode.API_ASSET.name(), payBo.getBusinessType()) && ObjectUtils.isEmpty(loanTrialReq.getProduct())) {
                loanTrialReq.setProduct(ProductEnum.API_ASSET_SELF);
            }
        } catch (Exception e) {
            log.warn("FLASH_PAY or ENJOY_PAY set product account error ,uid is {}", payBo.getUid(), e);
        }
    }

    public void cancelCouponV2(String bizSerial, String uid, Coupon coupon) {
        if (coupon != null && StringUtils.isNotBlank(coupon.getCouponId())
                && !CouponType.FIXED_FEE_RATE_COUPON.equals(coupon.getCouponType())) {
            CouponRecoverForm form = new CouponRecoverForm();
            form.setMsgId(bizSerial);
            form.setCouponId(coupon.getCouponId());
            form.setCouponType(coupon.getCouponType().name());
            form.setUid(uid);
            try {
                couponRpc.couponRecovery(form);
            } catch (HttpClientException e) {
                if (e.getErrorResponse() != null && e.getErrorResponse().getCode() == 7411) {
                    return;
                }
                throw e;
            }
        }
    }

    /**
     * 过滤出前端拓展字段需要透传给route的参数，不添加facts中已存在的key
     *
     * @param facts
     * @param extField
     */
    public void extFieldParamsToRoute(Map<String, Object> facts, Map<String, Object> extField) {

        if (facts == null) {
            return;
        }

        for (Map.Entry<String, Object> entry : routeExtParamsMap.entrySet()) {
            if (!facts.containsKey(entry.getKey())) {
                if (!org.springframework.util.CollectionUtils.isEmpty(extField)
                        && extField.get(entry.getKey()) != null) {
                    facts.put(entry.getKey(), extField.get(entry.getKey()));
                } else {
                    facts.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }


    /**
     * 判断路由产品是否支持大额贷
     *
     * @param assetBankBo
     * @return
     */
    public boolean isSupportLargeLoan(AssetBankBo assetBankBo) {
        boolean flag = false;
        //没有路由到大额贷
        if (assetBankBo != null && configs.getLargeLoanConfig() != null && configs.getLargeLoanConfig().getBanks() != null) {
            List<LargeLoanConfig.LargeLoanBank> list = configs.getLargeLoanConfig().getBanks();
            //判断路由的产品是否有配置大额贷
            for (LargeLoanConfig.LargeLoanBank largeLoanBank : list) {
                if (largeLoanBank.getBank().equals(assetBankBo.getAssetBank())
                        && largeLoanBank.getAssetId().equals(assetBankBo.getAssetProductId())) {
                    flag = true;
                    break;
                }
            }
        }

        return flag;
    }

    public CheckOpenAccountResp checkOpenAccount(CheckOpenAccountReq req) {
        CheckOpenAccountResp resp = new CheckOpenAccountResp();
        SplitResultBo splitResultBo = getSplitResultBo(req.getToken());
        boolean end = true;
        List<String> needOpenAccountBanks = configs.getNeedOpenAccountBanks();
        for (AssetBankBo assetBankBo : splitResultBo.getAssetBankBos()) {
            //查询bg是否需要开户
            if (CollectionUtils.isNotEmpty(needOpenAccountBanks)
                    && needOpenAccountBanks.contains(assetBankBo.getAssetBank())) {
                String bizType = calcActualAccType(req.getUid(), req.getBizType(), assetBankBo.getAssetBank(), assetBankBo.getAssetProductId());
                String loanLifeToken = assetBankBo.getLoanLifeToken();
                if (StringUtils.isBlank(loanLifeToken)) {
                    loanLifeToken = UUID.randomUUID().toString();
                    assetBankBo.setLoanLifeToken(loanLifeToken);
                }

                OpenAcctReq openAcctReq = OpenAcctReq.builder()
                        .bankEnum(assetBankBo.getAssetBank())
                        .amount(assetBankBo.getCurrentLendAmount())
                        .bizType(bizType)
                        .stage(req.getStage())
                        .uid(req.getUid())
                        .cardId(req.getLendCardId())
                        .mobile(req.getMobile())
                        .token(loanLifeToken)
                        .sessionId(req.getSessionId())
                        .build();

                OpenAcctResp openAcctResp = bankGatewayProxyService.openAcct(openAcctReq);
                if (openAcctResp != null) {
                    if (OpenAcctStatus.SUCCESS == openAcctResp.getOpenAcctStatus()) {
                        String url = openAcctResp.getRedirectUrl();
                        if (StringUtils.isNotBlank(url)) {
                            resp.setOpenAccountUrl(url);
                            end = false;
                            break;
                        }
                    } else {
                        end = false;
                    }
                }
            }
        }
        cacheSave(splitResultBo);
        resp.setEnd(end);
        return resp;
    }

    /**
     * 根据路由结果映射资方
     *
     * @param result
     * @return
     */
    public BankEnum mappingBank(String result) {
        Map<String, String> mappingBank = configs.getMappingBank();
        if (null != mappingBank) {
            String bank = mappingBank.get(result);
            if (StringUtils.isNotBlank(bank)) {
                return BankEnum.valueOf(bank);
            }
        }
        return null;
    }

    /**
     * 从缓存中获取拆单对象
     *
     * @return
     */
    public SplitResultBo getSplitResultBo(String token) {
        if (StringUtils.isNotBlank(token)) {
            String json = cacheService.get(token);
            SplitResultBo splitResultBo = JSON.parseObject(json, SplitResultBo.class);
            if (splitResultBo == null) {
                //缓存没有取到从数据库查询
                LendSplitRecord lendSplitRecord = splitRecordService.queryByToken(token);
                if (lendSplitRecord != null && lendSplitRecord.getSplitResult() != null) {
                    LendSplitParam lendSplitParam = JSON.parseObject(lendSplitRecord.getSplitResult(), LendSplitParam.class);
                    if (lendSplitParam != null && lendSplitParam.getSplitResultBo() != null) {
                        return lendSplitParam.getSplitResultBo();
                    }
                }
                //数据库取不到抛异常
                throw ExceptionUtils.newClientException(ErrorRspCode.HUGE_LOAN_UNSUPPORTED);
            }
            return splitResultBo;
        }
        return null;
    }

    /**
     * 从地址获取Id中的市名
     *
     * @param address
     * @return
     */
    public String getIdentCityByAddress(String address) {
        if (StringUtils.isEmpty(address)) {
            return "";
        }

        int endIdx = address.indexOf("市");
        if (-1 == endIdx) { // 地址中不包含市
            return "";
        }

        int startIdx = address.indexOf("省");
        startIdx = (-1 == startIdx) ? 0 : (startIdx + 1);

        if (startIdx > endIdx) {
            return address.substring(0, endIdx);
        }
        return address.substring(startIdx, endIdx);
    }

    /**
     * 保存拆单方案
     *
     * @param splitResultBo
     */
    public void cacheSave(SplitResultBo splitResultBo) {
        SplitParamsConfig splitParamsConfig = configs.getSplitParamsConfig();
        //本地缓存资方放款方案
        cacheService.set(splitResultBo.getToken(), JSON.toJSONString(splitResultBo), splitParamsConfig.getCacheInterval(), TimeUnit.MINUTES);
    }

    /**
     * cash方式的业务类型
     *
     * @param bizType
     * @return
     */
    public boolean isCashType(String bizType) {
        if (BizTypeCode.isCash(bizType)
                || BizTypeCode.isHugeLoan(bizType)
                || BizTypeCode.isLargeLoan(bizType)
                || BizTypeCode.isBusinessLoan(bizType)
                || BizTypeCode.isHugeLoanOffLine(bizType)
                || BizTypeCode.isHBIMPREST(bizType)) {
            return true;
        }
        return false;
    }

    /**
     * cash方式的业务类型
     *
     * @return
     */
    public List<BankMappingConfig> queryBanksMapping() {
        return configs.getBankMappingConfigs();
    }

    public List<BankMappingConfig> queryBanks() {
        Map<String, String> mappingBank = configs.getMappingBank();
        List<BankMappingConfig> bankMappingConfigLists = Lists.newArrayList();

        mappingBank.forEach((assetId, assetBank) -> bankMappingConfigLists.add(BankMappingConfig.builder()
                .assetBank(assetBank)
                .assetProductId(assetId)
                .bankName(BankEnum.valueOf(assetBank).getBankName().concat("_" + assetId))
                .build()));

        return bankMappingConfigLists;
    }

    /**
     * 统计金额
     * <p>
     * <p>
     * <p>
     * 内部加工逻辑
     * 根据mq统计到数据
     * 筛选条件：StringUtils.isNotBlank(type)&&StringUtils.isNotBlank(assetId)&&StringUtils.isNotBlank(bizSerial)&&type=='HOLD_AMOUNT'
     * 按照assetId分组，bizSerial去重。统计每组的总金额
     * <p>
     * 备注：目前所有场景type是一样的，因此后续使用场景必须保证assertid不影响其他流程
     *
     * @param assetProductId
     * @param key
     * @param currentDate
     * @param amount
     * @param isSend
     * @param batchNumber
     * @param accountType
     */
    public void sendDataToMagic(String assetProductId, String key, Date currentDate,
                                Long amount, boolean isSend, String batchNumber,
                                String accountType) {
        if (isSend) {
            try {
                String cacheKey = assetProductId + key;
                newCacheService.increment(cacheKey, amount);
                cacheKey = assetProductId + SEND_LEND_HOLD_ORDERS;
                newCacheService.increment(cacheKey, amount > 0 ? 1L : -1L);
            } catch (Exception e) {
                log.error("hold账金缓存异常:资方-{}", assetProductId);
            }
        }
    }

    public Date calcReleaseTime(Date date) {
        if (date == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.INNER_ERROR);
        }
        PollingHoldConfig pollingHoldConfig = configs.getPollingHoldConfig();
        return LEUtils.getTargetTime(date, pollingHoldConfig.getIntervalDays(), pollingHoldConfig.getDayOfHours(),
                pollingHoldConfig.getHourOfMinutes(), pollingHoldConfig.getMinuteOfSecond());
    }


    public boolean isOverTime(Date lendCreateTime) {
        return Days.daysBetween(new DateTime(lendCreateTime), new DateTime(new Date())).getDays()
                >= configs.getLendCancelDays();
    }


    public boolean isOverTimeByHours(Date lendCreateTime) {
        return Hours.hoursBetween(new DateTime(lendCreateTime), new DateTime(new Date())).getHours()
                >= configs.getLendEngineConfig().getLendCreditAuditHours();
    }


    /**
     * 获取账户对应期数实际费率
     *
     * @param uid
     * @param accountType
     * @param stage
     * @return
     */
    @Deprecated
    public BigDecimal getAnnualFeeRate(String uid, String accountType, Integer stage) {
        List<String> lightAccountTypes = new ArrayList<>();
        lightAccountTypes.add(PayBusinessTypeEnum.TRAFFIC_TRANSFER.name());
        lightAccountTypes.add(PayBusinessTypeEnum.TT_CASH.name());
        if (lightAccountTypes.contains(accountType)) {
            return new BigDecimal(0);
        }
        AccountQueryReq accountQueryReq = AccountQueryReq.builder()
                .uid(uid)
                .stage(stage)
                .businessTypes(Lists.newArrayList(accountType))
                .build();
        List<AccountQueryResp> accountQueryResps = loanWrapperService.queryAccounts(accountQueryReq);
        if (CollectionUtils.isNotEmpty(accountQueryResps)) {
            List<JSONObject> feeRateInfoList = accountQueryResps.get(0).getFeeRateInfoList();
            return new BigDecimal(feeRateInfoList.get(0).getString("annualFeeRate"));
        }
        return new BigDecimal(0);
    }

    /**
     * 生成订单序列号
     *
     * @param payBusinessType
     * @return
     */
    public String generateOrderNo(String payBusinessType) {
        return leSequenceService.generateOrderNo(payBusinessType);
    }


    /**
     * 生成客户序列号
     *
     * @param uid
     * @return
     */
    public String generateCusOrderNo(String uid) {
        return leCusOrderNoService.generateCusOrderNo(uid);
    }

    /**
     * 生成客户序列号
     */
    public String generateCusOrderNoV2(String uid, String customerNo) {
        return leCusOrderNoService.generateCusOrderNoV2(uid, customerNo);
    }


    /**
     * 灰度版本
     *
     * @param payBusinessType
     * @param uid
     * @return
     */
    public String generateOrderNo(String payBusinessType, String uid) {
        return generateOrderNo(payBusinessType);
    }


    /**
     * 轻资产头寸状态
     *
     * @return
     */
    public Map<String, Integer> lightBankTcStatus() {

        // 获取所有轻资产资方
        Map<String, FundsPartner> fundsPartnerConfig = lcConfigs.getFundsPartnerConfig();
        List<FundsPartner> fundsPartners = fundsPartnerConfig.values().stream()
                .filter(fundsPartner -> AssetAttributeEnum.LIGNT_ASSET.getCode().equals(fundsPartner.getAssetsAttribute()))
                .filter(FundsPartner::isTotalSwitch)
                .filter(fundsPartner -> {
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(fundsPartner.getBankCode(), fundsPartner.getAssetId());
                    return Optional.ofNullable(lendConfig)
                            .map(rule -> LightRouteConstants.LOAN_STATUS.equals(rule.getFundBasicConfigModule().getLoanStatus()))
                            .orElse(false);
                })
                .collect(Collectors.toList());
        Map<String, Integer> fundTcStatus = new HashMap<>(16);
        // 资金配置中心配置的头寸额
        Map<String, String> tcLightAssetMap = Optional.ofNullable(lcConfigs.getTcLightAssetMap()).orElseGet(HashMap::new);

        // 资方当前实时放款额
        Map<String, Map<String, String>> tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(true);
        Map<String, Integer> todayLendTotalAmountByAssetId = new HashMap<>();
        if (tcAssetInfoValue != null && !tcAssetInfoValue.isEmpty()) {
            todayLendTotalAmountByAssetId = tcAssetInfoValue.get(TcInputMySqlSalveService.TOTAL_SUFFIX).entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> Integer.parseInt(entry.getValue()), (v1, v2) -> v2));
        }


        // 遍历当前所有的轻资产资方，比较配置头寸和实时放款额
        Map<String, Integer> finalTodayLendTotalAmountByAssetId = todayLendTotalAmountByAssetId;
        fundsPartners.forEach(fundsPartner -> {
            // 当前放款额
            Integer todayLentAmount = Optional.ofNullable(finalTodayLendTotalAmountByAssetId.get(fundsPartner.getAssetId())).orElse(0);
            String tcAmount = Optional.ofNullable(tcLightAssetMap.get(fundsPartner.getAssetId())).orElse("0");

            Integer status = TC_NOT_ENOUGH;
            if (new BigDecimal(tcAmount).multiply(new BigDecimal(1_00_00)).compareTo(new BigDecimal(todayLentAmount)) > 0) {
                status = TC_ENOUGH;
            }
            fundTcStatus.put(String.join("_", fundsPartner.getAssetId(), TC_STATUS_SUFFIX), status);
        });

        return fundTcStatus;
    }

}
