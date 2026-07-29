package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.OrderInfo;
import cn.caijiajia.hbloandeal.bo.configs.RepayResultConfig;
import cn.caijiajia.hbloandeal.bo.configs.ResultButtonInfoConfig;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlyDeductAmountInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultDetail;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultInfo;
import cn.caijiajia.hbloandeal.common.constant.*;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.PendingRepayConstants;
import cn.caijiajia.hbloandeal.common.constants.RepayCouponTypeConstant;
import cn.caijiajia.hbloandeal.common.enums.StagePlanStatus;
import cn.caijiajia.hbloandeal.common.enums.*;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.RepaymentSceneCode;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.msg.HbloandealCollectionDataMsg;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.card.impl.CardService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.correlation.CorrelationService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayRepayPrepareService;
import cn.caijiajia.hbloandeal.service.enjoypay.bill.EnjoyPayBillRepayService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.memoization.loan.QueryStagePlanListMemoizationService;
import cn.caijiajia.hbloandeal.service.memoization.tradeorder.QueryLendingStagePlanMemoizationService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.loanproduct.common.constant.CardType;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.TransStatusType;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.req.WeChatPayParamsReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.trade.ExecutableTradeDom;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.LoanTermItemFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.STAGE_PLAN_NOT_CHECK_CODE;

/**
 * @ClassName RepayConfirmService
 * @Author wangzhenbin
 * @Date 2019/7/9 2:48 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class RepayConfirmService {

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private TradeOrderFeignClient tradeOrderDelegator;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CardService cardService;

    @Autowired
    private CommonCheckService commonCheckService;

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private WeChatRepayService weChatRepayService;

    @Autowired
    private CacheService cacheService;

    private DecimalFormat df = new DecimalFormat(",##0.00");

    @Autowired
    private Configs configs;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private CommonService commonService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private EnjoyPayBillRepayService enjoyPayBillRepayService;

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private RepayResultStatusService repayResultStatusService;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private AccountLimitsService accountLimitsService;

    @Autowired
    private EnjoyPayRepayPrepareService enjoyPayRepayPrepareService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private UserDelegator userDelegator;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private CorrelationService correlationService;

    @Autowired
    private QueryLendingStagePlanMemoizationService queryLendingStagePlanMemoizationService;

    @Autowired
    private QueryStagePlanListMemoizationService queryStagePlanListMemoizationService;

    @Autowired
    private RepayengineFeignClient repayengineFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayDictService repayDictService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static final String SYSTEM = "hbloandeal";

    private static final String REPAY_KEY = "hbloandeal-repay:";

    private static final String REPAY_LOCK_KEY = "hbloandeal-repay-lock:";

    private static final Integer MAX_TRANS_LOG_BIZ_TYPE_LEN = 32;

    public static final String RANG_B = "B";

    private static final String DEFAULT = "DEFAULT";

    private static final String DETAILS = "DETAILS";

    private static final String WECHAT_PARAMS = "weChatParams";

    private static final String EXTEND = "extend";

    /**
     * 还款确认
     */
    @BizAopSlice(scenario = BizScenario.BANK_CARD_REPAY_SUBMIT)
    public RepaymentResult confirmRepayment(RepaymentConfirmReq req, String scene) {

        cacheService.set(ParameterThreadLocal.getUid() + PendingRepayConstants.REPAY_DETAIL_BO, JSON.toJSONString(req), 5, TimeUnit.MINUTES);
        checkMultiSubmit(req.getUid());

        String uid = req.getUid();
        String debitCardId = req.getDebitCardId();
        String repayMethod = req.getRepayMethod();
        String repayLevel = req.getRepayLevel().name();
        boolean isPackRepayment = req.isPackRepayment();

        // 0、验动码（银行卡或者组合支付）
        if (RepayMethodEnum.DEBIT.name().equals(repayMethod) || RepayMethodEnum.COMBINED.name().equals(repayMethod)) {
            verifyVcode(req);
        }

        String weChatResult;
        RepayResultDetail repayResultDetail;
        List<String> repayList = Lists.newArrayList();
        List<TradeSubmitResp> resultRespList = Lists.newArrayList();
        List<RepayApplySubmitResp> reResultRespList = Lists.newArrayList();
        List<TradeSubmitResp> wechatResultRespList = Lists.newArrayList();
        List<RepayApplySubmitResp> reWechatResultRespList = Lists.newArrayList();
        Sets.SetView<String> collectBanks = null;
        String repaySerial = null;
        String parentLogId = "";
        if (BizTypeCode.isEnjoyPay(req.getProductType())) {
            enjoyPayBillRepayService.repaymentIntercept(req.getUid());
            EnjoyPaySubmitBo enjoyPaySubmitBo = buildEnjoyPaySubmitBo(req);
            enjoyPayRepayPrepareService.buildTrialSubmitBo(req.getUid(), enjoyPaySubmitBo);
            //返回结果页相关信息
            repayResultDetail = buildEnjoyPayEarlySettleDetail(enjoyPaySubmitBo);

            weChatResult = enjoyPayRepay(req, enjoyPaySubmitBo, reResultRespList);

            HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                    .behaviorId(req.getBehaviorId())
                    .correlationId(req.getCorrelationId())
                    .event(req.getEvent())
                    .traceId(req.getTraceId()).build();
            correlationService.sendTradeCorrelationData(req.getUid(), hbloandealCollectionDataMsg, null, req.getBillCycleList().get(0), null, null);
        } else {
            // 1、获取不同支付方式的分期列表
            List<String> debitRepayList = getRepayList(req.getRepayToken(), RepayChannel.BANK.name());
            List<String> weChatRepayList = getRepayList(req.getRepayToken(), RepayChannel.WECHAT.name());

            // 2、获取总分期/订单列表，用于还款校验
            repayList.addAll(debitRepayList);
            repayList.addAll(weChatRepayList);

            // 只有借还详情的时候会传分期列表
            if (CollectionUtils.isNotEmpty(req.getStagePlanNoList())) {
                repayList.addAll(req.getStagePlanNoList());
            }

            // 3、针对待还的分期/订单，进行还款校验，组合支付、微信还款校验还款黑暗期
            checkRepay(repayList, uid, repayLevel, scene);
            if (RepayMethodEnum.WECHAT.name().equals(repayMethod) || RepayMethodEnum.COMBINED.name().equals(repayMethod)) {
                weChatRepayService.checkWeChatPayDarkPeriod();
            }

            // 4、当还款方式为储蓄卡时，将所有待还的分期/订单，放到储蓄卡列表中
            if (RepayMethodEnum.DEBIT.name().equals(repayMethod)) {
                debitRepayList.clear();
                debitRepayList.addAll(repayList);
                weChatRepayList.clear();
            }

            // 5、当还款方式为微信时，将所有待还的分期/订单，放到微信列表中
            if (RepayMethodEnum.WECHAT.name().equals(repayMethod)) {
                weChatRepayList.clear();
                weChatRepayList.addAll(repayList);
                debitRepayList.clear();
            }
            // 6.构造储蓄卡还款提交对象
            PreRepaySubmitBo debitSubmitBo = buildPreRepaySubmitBo(debitRepayList, uid, repayLevel, scene);
            debitSubmitBo.setPayInstrumentNo(debitCardId);
            // 7.构造微信还款提交对象
            PreRepaySubmitBo weChatSubmitBo = buildPreRepaySubmitBo(weChatRepayList, uid, repayLevel, scene);

            //还款结果资方集合
            collectBanks = collectBanks(debitSubmitBo, weChatSubmitBo);

            // 8.试算结果
            resetRepayOrderInfo(uid, debitSubmitBo);
            resetRepayOrderInfo(uid, weChatSubmitBo);

            if (isPackRepayment) {
                parentLogId = insertParentLog(uid, debitSubmitBo, weChatSubmitBo, req);
            }

            // 9.提交储蓄卡还款

            reResultRespList = submitDebitToReRepay(uid, debitSubmitBo, parentLogId, req.getBehaviorId());


            // 10.提交微信还款
            weChatResult = submitWeChatRepay(uid, isPackRepayment, weChatSubmitBo, req.getClientIp(), parentLogId, req.getBehaviorId(), reWechatResultRespList, reResultRespList);

            // 11. 返回结果页相关信息
            repayResultDetail = buildEarlySettleDetail(req, weChatSubmitBo, debitSubmitBo, repayList);

            HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                    .behaviorId(req.getBehaviorId())
                    .correlationId(req.getCorrelationId())
                    .event(req.getEvent())
                    .traceId(req.getTraceId()).build();
            if (CollectionUtils.isNotEmpty(debitSubmitBo.getRepayOrderInfoList())) {
                debitSubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> correlationService.sendTradeCorrelationData(req.getUid(), hbloandealCollectionDataMsg, null, null, null, repayOrderInfo.getOrderNo()));
            }

            if (CollectionUtils.isNotEmpty(weChatSubmitBo.getRepayOrderInfoList())) {
                weChatSubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> correlationService.sendTradeCorrelationData(req.getUid(), hbloandealCollectionDataMsg, null, null, null, repayOrderInfo.getOrderNo()));
            }
        }

        return buildRepaymentResult(resultRespList, weChatResult, req, repayResultDetail, repayList, repaySerial, wechatResultRespList, parentLogId, collectBanks, reResultRespList, reWechatResultRespList);
    }

    public void checkMultiSubmit(String uid) {
        try {
            distributedLock.lock(REPAY_LOCK_KEY + uid);
            if (cacheService.get(REPAY_KEY + uid) == null) {
                int timeout = configs.getRepayConfirmCacheTimeout() == null ? 10 : configs.getRepayConfirmCacheTimeout();
                cacheService.set(REPAY_KEY + uid, uid, timeout, TimeUnit.SECONDS);
            } else {
                throw new CjjClientException(ErrorResponseConstants.REPAY_CONFIRM_EXIST_CODE, ErrorResponseConstants.REPAY_CONFIRM_EXIST_MSG);
            }
        } catch (Exception e) {
            if (e instanceof CjjClientException) {
                throw e;
            } else {
                throw new CjjClientException();
            }
        } finally {
            distributedLock.unlock(REPAY_LOCK_KEY + uid);
        }
    }

    /**
     * 校验动码，新动码校验不过，校验老动码，两个都不过奖新动码的异常信息抛给用户
     *
     * @param req
     */
    private void verifyVcode(RepaymentConfirmReq req) {
        if (VCodeSceneCode.SEND_VCODE.name().equals(req.getScene())) {
            String mobile = userDelegator.getUserInfo(req.getUid()).getMobile();
            lpFunctions.verifyVcode(mobile, req.getSeqNo(), req.getVCode());
            return;
        }

        try {
            VcodeVerifyReq vcodeVerifyReq = VcodeVerifyReq.builder()
                    .vcode(req.getVCode())
                    .seqNo(req.getSeqNo())
                    .banks(req.getBank())
                    .build();
            cardService.signCardVCodeVerify(vcodeVerifyReq);
        } catch (Exception e) {
            if (configs.getVerifyOldVcodeSwitch() != null && configs.getVerifyOldVcodeSwitch() == 1) {
                boolean verifyResult = verifyOldVcode(req);
                if (verifyResult) {
                    return;
                }
            }
            throw e;
        }
    }

    /**
     * 校验老动码
     *
     * @param req
     * @return
     */
    private boolean verifyOldVcode(RepaymentConfirmReq req) {
        boolean verifyResult = true;
        try {
            String uid = ParameterThreadLocal.getUid();
            UserRealInfo userRealInfo = vCodeService.getVerifyUserInfo(uid);
            // 客户中心sdk迁移
            CardVo card = customerSdk.getCard(uid, req.getDebitCardId()).getCard();
            // 客户中心sdk迁移
            CardBinVo cardBinVo = customerSdk.getCardBin(card.getCardNo(), cn.caijiajia.card.common.constant.CardType.DEBIT, null);
            ValidVCodeReq validVCodeReq = ValidVCodeReq.builder()
                    .vCode(req.getVCode())
                    .vCodeMobile(card.getMobile())
                    .assetId(req.getAssetId())
                    .bank(req.getBank())
                    .cardBank(cardBinVo.getBankName())
                    .cardId(card.getCardId())
                    .cardMobile(card.getMobile())
                    .cardNo(card.getCardNo())
                    .cardType(CardType.DEBIT.name())
                    .idNo(userRealInfo.getCertificateNo())
                    .uName(userRealInfo.getUname())
                    .token(req.getSeqNo())
                    .uid(ParameterThreadLocal.getUid())
                    .scene(SignCardSceneEnum.REPAY)
                    .build();
            vCodeService.verifyVCode(validVCodeReq);
        } catch (Exception e) {
            log.warn("老协议支付验证失败");
            verifyResult = false;
        }
        return verifyResult;
    }

    /**
     * 父流水插入
     *
     * @param uid
     * @param debitSubmitBo
     * @param weChatSubmitBo
     * @param req
     * @return
     */
    private String insertParentLog(String uid, PreRepaySubmitBo debitSubmitBo, PreRepaySubmitBo weChatSubmitBo, RepaymentConfirmReq req) {
        String parentLogId = UUID.randomUUID().toString();
        List<String> businessTypeList = weChatSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getBusinessType).collect(Collectors.toList());
        businessTypeList.addAll(debitSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getBusinessType).collect(Collectors.toList()));

        List<String> orderRepayList = weChatSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getOrderNo).collect(Collectors.toList());
        orderRepayList.addAll(debitSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getOrderNo).collect(Collectors.toList()));

        Joiner joiner = Joiner.on(",").skipNulls();
        String orderStr = CollectionUtils.isNotEmpty(orderRepayList) ? joiner.join(orderRepayList) : null;

        Set<String> businessTypeSet = Sets.newHashSet(businessTypeList);
        String businessTypeStr = CollectionUtils.isNotEmpty(businessTypeSet) ? joiner.join(businessTypeSet) : null;

        Integer repayAmount = LPUtils.nvl(weChatSubmitBo.getActualRepayAmount(), 0) + LPUtils.nvl(debitSubmitBo.getActualRepayAmount(), 0);

        RepayLog repayLog = new RepayLog();
        repayLog.setUid(uid);
        repayLog.setRepayLogId(parentLogId);
        repayLog.setBusinessType(businessTypeStr);
        repayLog.setOrderNo(orderStr);
        repayLog.setRepayAmount(repayAmount);
        repayLog.setIsPack(true);
        repayLog.setRepayChannel(req.getRepayMethod());
        repayLog.setRepayCardId(req.getDebitCardId());
        repayLog.setStatus(TransStatusEnum.REPAYMENT_UNKNOWN.name());

        repayLogService.insertRepayLog(repayLog);

        if (StringUtils.isNotEmpty(businessTypeStr) && businessTypeStr.length() > MAX_TRANS_LOG_BIZ_TYPE_LEN) {
            businessTypeStr = null; // 此处置空, 避免因数据库表长度限制插入失败, 此字段并不会被用做任何逻辑计算, 如以后需要子订单的business type, 则可以查询子流水
        }

        TransLog transLog = new TransLog();
        transLog.setUid(uid);
        transLog.setTransLogId(parentLogId);
        transLog.setOrderNo(orderStr);
        transLog.setTransTime(new Date());
        transLog.setTransType(TransType.USER_PAY.name());
        transLog.setDeductType(DeductType.MANUAL_REPAY.name());
        transLog.setBusinessType(businessTypeStr);
        transLog.setAmount(repayAmount);
        transLog.setIsPack(true);
        transLog.setRepayChannel(req.getRepayMethod());
        transLog.setStatus(TransStatusEnum.REPAYMENT_UNKNOWN.name());
        transLog.setOrderDescrible(SYSTEM);
        pushTransLogToLP(parentLogId, req.getDebitCardId(), businessTypeStr, transLog);
        return parentLogId;
    }

    /**
     * 还享花
     * 过滤出来微信还款的，进行微信还款提交
     */
    private String enjoyPayRepay(RepaymentConfirmReq req, EnjoyPaySubmitBo enjoyPaySubmitBo, List<RepayApplySubmitResp> reResultRespList) {
        String weChatResult = "";
        RepayApplySubmitReq.PayItem weChatPayItem = enjoyPaySubmitBo.getPayItemList().stream().filter(payItem -> PayType.WECHAT_PAY.equals(payItem.getPayType())).findFirst().orElse(null);
        if (weChatPayItem != null) {
            PrePayReq prePayReq = PrePayReq.builder()
                    .uid(req.getUid())
                    .sessionId(ParameterThreadLocal.getSessionId())
                    .clientIp(req.getClientIp())
                    .thirdPayType(ThirdPayType.WeChat_EnjoyPay.name())
                    .repayAmount(weChatPayItem.getPayAmount())
                    .businessType(req.getProductType())
                    .behaviorId(req.getBehaviorId())
                    .isPackPay(true)
                    .build();
            weChatResult = weChatRepayService.confirmRepayment(prePayReq);
            weChatPayItem.setPayInstrumentNo(JSON.parseObject(weChatResult).getString("bizSerial"));
            enjoyPaySubmitBo.setPayInstrumentNo(weChatPayItem.getPayInstrumentNo());
            // 关闭微信支付迁移到re开关,才会loandeal自己获取请求的参数,微信还款以及提交记录。直接返回

            if (1 == configs.getEnjoyPackSwitch()) {
                weChatPayItem.setWeChatParams(JSON.parseObject(weChatResult, RepayApplySubmitReq.PayItem.WeChatPayParams.class));
            } else {
                log.info("微信支付参数变动 enjoyPayRepay");
                Map<String, String> extInfoMap = new HashMap<>();
                extInfoMap.put("weChatParams", weChatResult);
                weChatPayItem.setExtInfoMap(extInfoMap);
            }
            JSONObject wechatRes = enjoyRepaySubmitToRe(req, reResultRespList, enjoyPaySubmitBo);
            return null != wechatRes ? wechatRes.toJSONString() : null;

        }
        enjoyRepaySubmitToRe(req, reResultRespList, enjoyPaySubmitBo);
        return weChatResult;
    }


    /**
     * 构建还款结果响应参数
     *
     * @param
     * @param collectBanks
     * @return
     */
    private RepaymentResult buildRepaymentResult(List<TradeSubmitResp> tradeSubmitRespList, String weChatResult, RepaymentConfirmReq req,
                                                 RepayResultDetail repayResultDetail, List<String> repayList, String repaySerial, List<TradeSubmitResp> wechatResultRespList,
                                                 String parentLogId, Sets.SetView<String> collectBanks, List<RepayApplySubmitResp> reTradeSubmitRespList, List<RepayApplySubmitResp> reWechatResultRespList) {
        RepaymentResult result = RepaymentResult.builder().build();

        log.info("构建还款结果响应参数,tradeSubmitRespList:{},weChatResult:{},wechatResultRespList:{},parentLogId:{},repaySerial:{},uid:{},r_i:{}, reTradeSubmitRespList:{}, reWechatResultRespList:{}"
                , JSON.toJSONString(tradeSubmitRespList), weChatResult, JSON.toJSONString(wechatResultRespList), parentLogId,
                repaySerial, ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestId(),
                JSON.toJSONString(reTradeSubmitRespList), JSON.toJSONString(reWechatResultRespList));

        String uid = req.getUid();
        String businessType = req.getBusinessType();

        List<String> limitRecovers = Lists.newArrayList();

        Map<String, String> tradeStatusMap = Maps.newHashMap();

        if (CollectionUtils.isNotEmpty(tradeSubmitRespList)) {
            boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(uid, repayList, req.getRepaymentType());
            tradeSubmitRespList.forEach(tradeSubmitResp -> tradeStatusMap.put(tradeSubmitResp.getSubmitTradeNo(), tradeSubmitResp.getHandleStatus().toString()));

            if (!BizTypeCode.isEnjoyPay(req.getProductType()) && repayResultDetail != null && !repayResultDetail.isRepayAny()
                    && earlySettleDisplay && RepayMethodEnum.DEBIT.name().equals(req.getRepayMethod())) {
                repayResultStatusService.process(tradeSubmitRespList, tradeStatusMap);
            }
        }

        //提交到Re的结果处理
        if (CollectionUtils.isNotEmpty(reTradeSubmitRespList)) {
            reTradeSubmitRespList.forEach(tradeSubmitResp -> {
                        if (null != tradeSubmitResp) {
                            tradeStatusMap.put(tradeSubmitResp.getBizSeries(), tradeSubmitResp.getStatus().toString());
                        }
                    }
            );
        }

        List<String> tradeStatusList = Lists.newArrayList(tradeStatusMap.values());

        // 还款提交FAILURE结果处理开关
        if (configs.getRepayLogStatusSwitch() == 1) {
            log.info("tradeStatusList:{},r_i:{}", JSON.toJSONString(tradeStatusList), ParameterThreadLocal.getRequestId());
            boolean failedFlag = CollectionUtils.isEmpty(tradeStatusList)
                    || tradeStatusList.stream().allMatch(input -> Lists.newArrayList(TradeStatus.FAILURE.name(), TradeStatus.FAILURE_ABORT.name(), TradeStatus.INIT_ABORT.name()).contains(input));
            log.info("还款结果响应:{},r_i:{}", failedFlag, ParameterThreadLocal.getRequestId());
            if (failedFlag) {
                // 1.更新还款父流水&lp的transLog
                handleRepayParentLog(parentLogId);

                // 2. 结果信息
                result.setStatus(RepaymentResultType.REPAY_FAILED);
                limitRecovers.add("还款失败");
                result.setMessage("还款失败，请稍后重试");
                if (BizTypeCode.isEnjoyPay(req.getProductType()) && CollectionUtils.isNotEmpty(tradeSubmitRespList) && TradeStatus.INIT_ABORT.equals(tradeSubmitRespList.get(0).getHandleStatus())) {
                    result.setMessage(StringUtils.substringAfter(tradeSubmitRespList.get(0).getHandleDesc(), "原因："));
                }
                if (BizTypeCode.isEnjoyPay(req.getProductType()) && CollectionUtils.isNotEmpty(reTradeSubmitRespList) && RepayStatus.INIT_ABORT.equals(reTradeSubmitRespList.get(0).getStatus())) {
                    result.setMessage(StringUtils.substringAfter(reTradeSubmitRespList.get(0).getDesc(), "原因："));
                }
                //3. 还款失败弹窗提示用户
                String message = result.getMessage();
                if (RepayMethodEnum.WECHAT.name().equals(req.getRepayMethod()) || RepayMethodEnum.COMBINED.name().equals(req.getRepayMethod())) {
                    message = configs.getWechatPayFailMessage();
                }
                throw new CjjClientException(ErrorResponseConstants.MANUAL_REPAY_FAILED_CODE, message);
            } else {
                result.setStatus(RepaymentResultType.REPAY_PAYING);
                //还款搭售序列号
                if (StringUtils.isNotEmpty(repaySerial)) {
                    result.setTyingSerial(repaySerial);
                }

                //还款结果页提示话术支持by资方配置
                String repayPrompt = byAssetIdReturnRepayPrompt(collectBanks);
                limitRecovers.add(repayPrompt);
            }
        } else {
            boolean failedFlag = CollectionUtils.isEmpty(tradeStatusList) || tradeStatusList.stream().allMatch(input -> Lists.newArrayList(TradeStatus.FAILURE_ABORT.name(), TradeStatus.INIT_ABORT.name()).contains(input));

            if (failedFlag) {
                result.setStatus(RepaymentResultType.REPAY_FAILED);
                limitRecovers.add("还款失败");
                result.setMessage("还款失败，请稍后重试");
                if (BizTypeCode.isEnjoyPay(req.getProductType()) && CollectionUtils.isNotEmpty(tradeSubmitRespList) && TradeStatus.INIT_ABORT.equals(tradeSubmitRespList.get(0).getHandleStatus())) {
                    result.setMessage(StringUtils.substringAfter(tradeSubmitRespList.get(0).getHandleDesc(), "原因："));
                }
                //还款失败弹窗提示用户
                //throw new CjjClientException(ErrorResponseConstants.MANUAL_REPAY_FAILED_CODE, result.getMessage());
            } else {
                result.setStatus(RepaymentResultType.REPAY_PAYING);
                //还款搭售序列号
                if (StringUtils.isNotEmpty(repaySerial)) {
                    result.setTyingSerial(repaySerial);
                }

                //还款结果页提示话术支持by资方配置
                String repayPrompt = byAssetIdReturnRepayPrompt(collectBanks);
                limitRecovers.add(repayPrompt);

                if (RepayMethodEnum.WECHAT.name().equals(req.getRepayMethod()) || RepayMethodEnum.COMBINED.name().equals(req.getRepayMethod())) {
                    boolean weChatFailedFlag = CollectionUtils.isNotEmpty(wechatResultRespList)
                            && wechatResultRespList.stream().allMatch(tradeSubmitResp -> Lists.newArrayList(TradeStatus.FAILURE.name(), TradeStatus.FAILURE_ABORT.name(), TradeStatus.INIT_ABORT.name()).contains(tradeSubmitResp.getHandleStatus().name()));
                    boolean reWeChatFailedFlag = CollectionUtils.isNotEmpty(reWechatResultRespList)
                            && reWechatResultRespList.stream().allMatch(repayApplySubmitResp -> Lists.newArrayList(RepayStatus.FAILURE.name(), RepayStatus.INIT_ABORT.name()).contains(repayApplySubmitResp.getStatus().name()));

                    if (reWeChatFailedFlag || weChatFailedFlag) {
                        throw new CjjClientException(ErrorResponseConstants.MANUAL_REPAY_FAILED_CODE, configs.getWechatPayFailMessage());
                    }
                }
            }
        }

        if (!req.isPackRepayment()) {
            LimitDetailResp limitDetailResp = accountLimitsService.calcLimitDetail(uid, null);
            if (StringUtils.isNotEmpty(businessType)) {
                Map<String, BizTypeLimit> limitMap = limitDetailResp.getBizTypeLimitMap();
                if (null == limitMap) {
                    limitMap = Maps.newHashMap();
                }
                BizTypeLimit bizTypeLimit = limitMap.get(req.getBusinessType());
                if (null != bizTypeLimit) {
                    Integer limit = bizTypeLimit.getTotalLimit().getAvailableLimit();
                    String availableLimit = df.format((limit) / 100.0);
                    if (BusinessTypeEnum.BALANCE_TRANSFER.toString().equals(businessType) && limit > configs.getLendBtnAmount()) {
                        result.setHasEnoughCredit(true);
                    }
                    Map<String, String> limitRecoverConfig = configs.getLimitRecoverConfig();
                    if (MapUtils.isNotEmpty(limitRecoverConfig) && StringUtils.isNotEmpty(limitRecoverConfig.get(businessType))) {
                        limitRecovers.add(String.format(limitRecoverConfig.get(businessType), availableLimit));
                    }
                }
            }
        }
        result.setLimitRecover(limitRecovers);
        result.setPayParam(JSON.parseObject(weChatResult));
        result.setDescribe(Joiner.on("<br/>").join(limitRecovers));
        //结果按钮展示
        ResultButtonInfoConfig resultButtonInfoConfig = configs.getResultButtonInfoConfig();
        if (resultButtonInfoConfig != null) {
            result.setButtonInfo(resultButtonInfoConfig.getButtonInfo());
        }

        if (repayResultDetail != null) {
            result.setPrimaryTitleMarkDown(repayResultDetail.getPrimaryTitleMarkDown());
            result.setSecondaryTitleMarkDown(repayResultDetail.getSecondaryTitleMarkDown());
            result.setSuccessDeductInfo(repayResultDetail.getSuccessDeductInfo());
            result.setProcessingDeductInfo(repayResultDetail.getProcessingDeductInfo());
            result.setRepayResultInfo(repayResultDetail.getRepayResultInfo());
            result.setWeChatShowTip(repayResultDetail.isWeChatShowTip());
            if (tradeStatusList.stream().anyMatch(tradeStatus -> TradeStatus.PART_SUCCESS.name().equals(tradeStatus) || TradeStatus.SUCCESS.name().equals(tradeStatus))) {
                result.setStatus(RepaymentResultType.REPAY_SUCCESS);
                result.setDescribe("");
            }
        }
        return result;
    }

    /**
     * 更新还款父流水&lp的transLog
     *
     * @param parentLogId
     */
    private void handleRepayParentLog(String parentLogId) {
        RepayLog parentRepayLog = repayLogService.queryByRepayLogId(parentLogId);
        if (parentRepayLog != null) {
            // 1.更新还款父流水
            parentRepayLog.setStatus(TransStatusEnum.PAY_FAILED.name());
            repayLogService.updateRepayLogStatus(parentRepayLog);
            // 2.更新loanproduct的trans_log数据
            transLogService.updateLpTransLog(parentRepayLog);
        }
    }

    private EnjoyPaySubmitBo buildEnjoyPaySubmitBo(RepaymentConfirmReq req) {
        EnjoyPaySubmitBo wechatSubmitBo = EnjoyPaySubmitBo.builder()
                .billCycleList(req.getBillCycleList())
                .payInstrumentNo(req.getDebitCardId())
                .totalRepayAmount(req.getRepayAmount())
                .actualRepayAmount(req.getRepayAmount())
                .build();
        Integer otherRepayAmount = req.getRepayAmount();
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        if (StringUtils.isNotEmpty(req.getCouponId()) && !"0".equals(req.getCouponId()) && req.getCouponValue() != null && req.getCouponValue() > 0) {
            PayType couponPayType = null;
            if (RepayCouponTypeConstant.REPAY_INTEREST.equals(req.getCouponType())) {
                couponPayType = PayType.COUPON_PAY;
            } else if (RepayCouponTypeConstant.REPAY_INTEREST_DISCOUNT.equals(req.getCouponType())) {
                couponPayType = PayType.DEDUCT_PAY;
            }
            payItemList.addAll(getPayItem(PreRepaySubmitBo.builder()
                    .totalRepayAmount(req.getCouponValue()).payInstrumentNo(req.getCouponId()).build(), couponPayType));
            otherRepayAmount = otherRepayAmount - req.getCouponValue();
        }

        if (otherRepayAmount > 0) {
            if (!req.isOverpaymentSelected() || otherRepayAmount > req.getOverpaymentAmount()) {
                if (req.isOverpaymentSelected()) {
                    otherRepayAmount -= LoandealUtils.nvl(req.getOverpaymentAmount(), 0);
                }
                if (RepayMethodEnum.DEBIT.name().equals(req.getRepayMethod())) {
                    wechatSubmitBo.setRepayMethod(RepayMethodEnum.DEBIT.name());
                    payItemList.addAll(getPayItem(PreRepaySubmitBo.builder()
                            .totalRepayAmount(otherRepayAmount)
                            .payInstrumentNo(req.getDebitCardId())
                            .productType(req.getProductType())
                            .build(), PayType.DEBIT_CARD));
                }
                if (RepayMethodEnum.WECHAT.name().equals(req.getRepayMethod())) {
                    wechatSubmitBo.setRepayMethod(RepayChannel.WECHAT.name());
                    wechatSubmitBo.setProductType(req.getProductType());
                    payItemList.add(RepayApplySubmitReq.PayItem.builder()
                            .payAmount(otherRepayAmount)
                            .payType(PayType.WECHAT_PAY)
                            .build());
                }
            } else {
                wechatSubmitBo.setRepayMethod(RepayChannel.OVERPAY.name());
            }

            if (req.isOverpaymentSelected() && req.getOverpaymentAmount() > 0) {
                GetBalanceResp getBalanceResp = getAccountBalanceInfo(req.getUid());
                payItemList.addAll(getPayItem(PreRepaySubmitBo.builder()
                        .totalRepayAmount(otherRepayAmount > req.getOverpaymentAmount() ? req.getOverpaymentAmount() : otherRepayAmount)
                        .payInstrumentNo(getBalanceResp.getAccountNo())
                        .build(), PayType.OVER_PAY));
            }
            wechatSubmitBo.setPayItemList(payItemList);
        }
        return wechatSubmitBo;
    }

    /**
     * 构建提前结清详情信息
     *
     * @param enjoyPaySubmitBo
     * @return
     */
    public RepayResultDetail buildEnjoyPayEarlySettleDetail(EnjoyPaySubmitBo enjoyPaySubmitBo) {
        boolean showRepayDetail = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_EARLY_SETTLE, configs);
        if (!showRepayDetail || CollectionUtils.isEmpty(enjoyPaySubmitBo.getBillCycleList())) {
            return null;
        }

        Integer totalAmount = LPUtils.nvl(enjoyPaySubmitBo.getTotalRepayAmount(), 0);
        Integer actualAmount = LPUtils.nvl(enjoyPaySubmitBo.getActualRepayAmount(), 0);
        int deductAmount = totalAmount - actualAmount;
        EarlyDeductAmountInfo earlyDeductAmountInfo = EarlyDeductAmountInfo.builder()
                .totalAmount(totalAmount)
                .deductAmount(deductAmount)
                .actualAmount(actualAmount)
                .build();
        RepayResultConfig repayResultConfig = configs.getRepayResultConfig();
        RepayResultDetail repayResultDetail = new RepayResultDetail();
        boolean useDebitCardPay = RepayMethodEnum.DEBIT.name().equals(enjoyPaySubmitBo.getRepayMethod());
        List<ItemVo> repayOrderItemList = buildEnjoyPayCardItem(enjoyPaySubmitBo.getPayInstrumentNo(), enjoyPaySubmitBo.getRepayMethod(), repayResultConfig, useDebitCardPay);
        List<ItemVo> repayAmountItemList = Lists.newArrayList();
        List<ItemVo> repayAmountDetailItemList = Lists.newArrayList();
        String totalAmountStr = LoandealUtils.fenInteger2YuanBigDecimal(totalAmount).toString();
        //有减免金额
        if (deductAmount > 0) {
            if (RepayMethodEnum.WECHAT.name().equals(enjoyPaySubmitBo.getRepayMethod())) {
                repayResultDetail.setPrimaryTitleMarkDown(repayResultConfig.getPrimaryTitle().getItemKey());
                repayResultDetail.setWeChatShowTip(true);
                repayResultDetail.setSecondaryTitleMarkDown(repayResultConfig.getSecondaryTitle().getItemKey());
            }
            repayAmountDetailItemList = buildRepayAmountDetail(repayResultConfig, earlyDeductAmountInfo);
            repayResultDetail.setSuccessDeductInfo(repayResultConfig.getSuccessDeductResult().getSuccessBannerInfo());

            //还款金额
            ItemVo processingRepayAmountItem = repayResultConfig.getProcessingDeductResult().getProcessingRepayAmountItem();
            ItemVo processingRepayAmountItemVo = ItemVo.builder().itemKey(processingRepayAmountItem.getItemKey()).itemContent(String.format(processingRepayAmountItem.getItemContent(), totalAmountStr)).build();
            repayAmountItemList.add(processingRepayAmountItemVo);

            //文案说明
            ItemVo processingAmountDefaultItem = repayResultConfig.getProcessingDeductResult().getProcessingAmountDefaultItem();
            ItemVo processingAmountDefaultItemVo = ItemVo.builder().itemKey(processingAmountDefaultItem.getItemKey()).itemContent(processingAmountDefaultItem.getItemContent()).build();
            repayAmountItemList.add(processingAmountDefaultItemVo);

            //设置banner
            EarlySettleResultBanner processingBannerInfo = repayResultConfig.getProcessingDeductResult().getProcessingBannerInfo();
            repayResultDetail.setProcessingDeductInfo(processingBannerInfo);
        } else {
            //DCP分期交易，非最后一期都不属于提前结清，无减免金额展示正常结果页
            ItemVo repayAmountItemVo = ItemVo.builder().itemKey(repayResultConfig.getRepayAmountItem().getItemKey()).itemContent(String.format(repayResultConfig.getRepayAmountItem().getItemContent(), totalAmountStr)).build();
            repayAmountItemList.add(repayAmountItemVo);
            repayAmountDetailItemList.add(repayAmountItemVo);
            if (isLastTerm(enjoyPaySubmitBo.getStagePlanItemList())) {
                //展示返现信息，无论成功失败展示金额信息一致
                if (repayResultConfig.getCashBackResult() != null) {
                    ItemVo cashBackAmountDefaultItem = repayResultConfig.getCashBackResult().getCashBackAmountDefaultItem();

                    ItemVo cashBackAmountDefaultItemVo = ItemVo.builder().itemKey(cashBackAmountDefaultItem.getItemKey()).itemContent(cashBackAmountDefaultItem.getItemContent()).build();
                    repayAmountItemList.add(cashBackAmountDefaultItemVo);
                    repayAmountDetailItemList.add(cashBackAmountDefaultItemVo);

                    EarlySettleResultBanner cashBackBannerInfo = repayResultConfig.getCashBackResult().getCashBackBannerInfo();
                    repayResultDetail.setSuccessDeductInfo(cashBackBannerInfo);
                    repayResultDetail.setProcessingDeductInfo(cashBackBannerInfo);
                }
            }
        }
        RepayResultInfo repayResultInfo = new RepayResultInfo();
        repayResultInfo.setRepayAmountDetailItemList(repayAmountDetailItemList);
        repayResultInfo.setRepayAmountItemList(repayAmountItemList);
        repayResultInfo.setRepayOrderInfoList(repayOrderItemList);
        repayResultDetail.setRepayResultInfo(repayResultInfo);
        return repayResultDetail;
    }

    //判断当前是否为最后一期
    private boolean isLastTerm(List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList) {
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            //调用合同详情
            TNQContractReqFeign req = new TNQContractReqFeign();
            req.setUid(ParameterThreadLocal.getUid());
            req.setBillNos(Lists.newArrayList(stagePlanItemList.get(0).getStageOrderNo()));
            req.setRange(RANG_B);
            TNQContractRespFeign contractResp = loanCoreService.queryContractInfo(req);
            List<ContractInfoFeign> contrList = contractResp.getContrList();
            if (CollectionUtils.isNotEmpty(contrList) && CollectionUtils.isNotEmpty(contrList.get(0).getLoanList())) {
                List<LoanTermItemFeign> loanTermItems = contrList.get(0).getLoanList().get(0).getTermList();
                if (stagePlanItemList.get(0).getStageNo() == loanTermItems.size()) {
                    return true;
                }
            }
        }
        return false;
    }


    private RepayResultDetail buildEarlySettleDetail(RepaymentConfirmReq req, PreRepaySubmitBo weChatSubmitBo, PreRepaySubmitBo debitSubmitBo, List<String> repayList) {
        boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(req.getUid(), repayList, req.getRepaymentType());
        if (earlySettleDisplay) {
            RepayResultConfig repayResultConfig = configs.getRepayResultConfig();
            EarlyDeductAmountInfo earlyDeductAmountInfo = EarlyDeductAmountInfo.builder()
                    .totalAmount(0)
                    .deductAmount(0)
                    .actualAmount(0)
                    .build();

            //有结清就展示减免金额
            List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList = Lists.newArrayList();

            int orderCount = getOrderCount(weChatSubmitBo, earlyDeductAmountInfo, repayOrderInfoList);
            orderCount += getOrderCount(debitSubmitBo, earlyDeductAmountInfo, repayOrderInfoList);

            earlyDeductAmountInfo.setDeductAmount(earlyDeductAmountInfo.getTotalAmount() - earlyDeductAmountInfo.getActualAmount());

            boolean isEarlySettle = repayOrderInfoList.stream().anyMatch(PreRepaySubmitBo.RepayOrderInfo::isClear);
            RepayResultDetail repayResultDetail = new RepayResultDetail();

            List<ItemVo> repayOrderItemList = buildOrderItem(req.getDebitCardId(), debitSubmitBo, repayResultConfig, orderCount);

            List<ItemVo> repayAmountItemList = Lists.newArrayList();
            List<ItemVo> repayAmountDetailItemList = Lists.newArrayList();

            boolean repayAny = repayOrderInfoList.stream().allMatch(repayOrderInfo -> ProductEnum.ANY_REPAY.name().equals(repayOrderInfo.getProduct()));
            boolean showActualAmountSwitch = configs.getShowActualAmountSwitch() != null && configs.getShowActualAmountSwitch() == 1;
            //如果结清
            if (isEarlySettle && earlyDeductAmountInfo.getDeductAmount() > 0) {
                if (RepayMethodEnum.WECHAT.name().equals(req.getRepayMethod())
                        || RepayMethodEnum.COMBINED.name().equals(req.getRepayMethod())) {
                    repayResultDetail.setPrimaryTitleMarkDown(repayResultConfig.getPrimaryTitle().getItemKey());
                    repayResultDetail.setWeChatShowTip(repayOrderInfoList.stream().anyMatch(repayOrderInfo -> repayOrderInfo.isClear() && !ProductEnum.ANY_REPAY.name().equals(repayOrderInfo.getProduct())));
                    repayResultDetail.setSecondaryTitleMarkDown(repayResultConfig.getSecondaryTitle().getItemKey());
                }
                repayAmountDetailItemList = buildRepayAmountDetail(repayResultConfig, earlyDeductAmountInfo);

                if (showActualAmountSwitch) {
                    //还款金额
                    repayAmountItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getProcessingDeductResult().getProcessingRepayAmountItem().getItemKey())
                            .itemContent(String.format(repayResultConfig.getProcessingDeductResult().getProcessingRepayAmountItem().getItemContent(),
                                    LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getActualAmount()))).build());
                    //文案说明
                    repayAmountItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getProcessingDeductResult().getProcessingActualAmountItem().getItemKey())
                            .itemContent(repayResultConfig.getProcessingDeductResult().getProcessingActualAmountItem().getItemContent()).build());
                } else {
                    //还款金额
                    repayAmountItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getProcessingDeductResult().getProcessingRepayAmountItem().getItemKey())
                            .itemContent(String.format(repayResultConfig.getProcessingDeductResult().getProcessingRepayAmountItem().getItemContent(),
                                    LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getTotalAmount()))).build());
                    //文案说明
                    repayAmountItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getProcessingDeductResult().getProcessingAmountDefaultItem().getItemKey())
                            .itemContent(repayResultConfig.getProcessingDeductResult().getProcessingAmountDefaultItem().getItemContent()).build());
                    //设置banner
                    repayResultDetail.setSuccessDeductInfo(repayResultConfig.getSuccessDeductResult().getSuccessBannerInfo());
                    repayResultDetail.setProcessingDeductInfo(repayResultConfig.getProcessingDeductResult().getProcessingBannerInfo());
                }

            } else {
                repayAmountItemList.add(ItemVo.builder()
                        .itemKey(repayResultConfig.getRepayAmountItem().getItemKey())
                        .itemContent(String.format(repayResultConfig.getRepayAmountItem().getItemContent(),
                                LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getTotalAmount()))).build());
                repayAmountDetailItemList.add(ItemVo.builder()
                        .itemKey(repayResultConfig.getRepayAmountItem().getItemKey())
                        .itemContent(String.format(repayResultConfig.getRepayAmountItem().getItemContent(),
                                LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getTotalAmount()))).build());
                //展示返现信息，无论成功失败展示金额信息一致
                if (isEarlySettle && repayResultConfig.getCashBackResult() != null && !repayAny) {
                    repayAmountItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getCashBackResult().getCashBackAmountDefaultItem().getItemKey())
                            .itemContent(repayResultConfig.getCashBackResult().getCashBackAmountDefaultItem().getItemContent()).build());
                    repayAmountDetailItemList.add(ItemVo.builder()
                            .itemKey(repayResultConfig.getCashBackResult().getCashBackAmountDefaultItem().getItemKey())
                            .itemContent(repayResultConfig.getCashBackResult().getCashBackAmountDefaultItem().getItemContent()).build());
                    repayResultDetail.setSuccessDeductInfo(repayResultConfig.getCashBackResult().getCashBackBannerInfo());
                    repayResultDetail.setProcessingDeductInfo(repayResultConfig.getCashBackResult().getCashBackBannerInfo());
                }
            }

            RepayResultInfo repayResultInfo = new RepayResultInfo();
            repayResultInfo.setRepayAmountDetailItemList(repayAmountDetailItemList);
            repayResultInfo.setRepayAmountItemList(repayAmountItemList);
            repayResultInfo.setRepayOrderInfoList(repayOrderItemList);
            repayResultDetail.setRepayResultInfo(repayResultInfo);

            repayResultDetail.setRepayAny(repayAny);
            return repayResultDetail;
        }
        return null;
    }

    /**
     * 构建还款订单信息
     *
     * @param debitCardId
     * @param debitSubmitBo
     * @param repayResultConfig
     * @param orderCount
     * @return
     */
    private List<ItemVo> buildOrderItem(String debitCardId, PreRepaySubmitBo debitSubmitBo, RepayResultConfig repayResultConfig, int orderCount) {
        List<ItemVo> repayOrderItemList = Lists.newArrayList();
        repayOrderItemList.add(ItemVo.builder()
                .itemKey(repayResultConfig.getOrderCount().getItemKey())
                .itemContent(String.format(repayResultConfig.getOrderCount().getItemContent(), orderCount)).build());

        if (debitSubmitBo != null && CollectionUtils.isNotEmpty(debitSubmitBo.getRepayOrderInfoList())) {
            //卡信息
            CardBo cardBo = cardDelegator.getCardsByCardId(debitCardId);
            if (cardBo != null) {
                ItemVo cardConf = repayResultConfig.getRepayCard();
                Map<String, Map<String, String>> bankPicUrl = configs.getBankPictureUrls();
                String bankName = cardBo.getBankName();
                String bankIcon = bankPicUrl.containsKey(bankName) ? bankPicUrl.get(bankName).get(cardBo.getCardType()) : cardBo.getBankPicUrl();
                repayOrderItemList.add(ItemVo.builder()
                        .itemKey(cardConf.getItemKey())
                        .itemContent(String.format(cardConf.getItemContent(), bankIcon, bankName, LoandealUtils.getCardTailNumber(cardBo.getCardNo(), 4)))
                        .imageIcon(bankIcon)
                        .build());
            }
        }
        return repayOrderItemList;
    }


    /**
     * 构建还享花还款卡信息
     *
     * @param debitCardId
     * @param repayMethod
     * @param repayResultConfig
     * @return repayOrderItemList
     */
    private List<ItemVo> buildEnjoyPayCardItem(String debitCardId, String repayMethod, RepayResultConfig repayResultConfig, boolean useDebitCardPay) {
        List<ItemVo> repayOrderItemList = Lists.newArrayList();
        if (RepayMethodEnum.WECHAT.name().equals(repayMethod) || !useDebitCardPay) {
            return repayOrderItemList;
        }
        if (StringUtils.isEmpty(debitCardId)) {
            return repayOrderItemList;
        }
        CardBo cardBo = cardDelegator.getCardsByCardId(debitCardId);
        if (cardBo == null || StringUtils.isEmpty(cardBo.getCardNo())) {
            return repayOrderItemList;
        }
        ItemVo cardConf = repayResultConfig.getRepayCard();
        Map<String, Map<String, String>> bankPicUrl = configs.getBankPictureUrls();
        String bankName = cardBo.getBankName();
        String bankIcon = bankPicUrl.containsKey(bankName) ? bankPicUrl.get(bankName).get(cardBo.getCardType()) : cardBo.getBankPicUrl();
        repayOrderItemList.add(ItemVo.builder()
                .itemKey(cardConf.getItemKey())
                .itemContent(String.format(cardConf.getItemContent(), bankIcon, bankName, LoandealUtils.getCardTailNumber(cardBo.getCardNo(), 4)))
                .imageIcon(bankIcon)
                .build());
        return repayOrderItemList;
    }

    /**
     * 获取订单数，组装减免信息
     *
     * @param preRepaySubmitBo
     * @param earlyDeductAmountInfo
     * @param repayOrderInfoList
     * @return
     */
    private int getOrderCount(PreRepaySubmitBo preRepaySubmitBo, EarlyDeductAmountInfo earlyDeductAmountInfo, List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList) {
        int orderCount = 0;
        if (preRepaySubmitBo != null && CollectionUtils.isNotEmpty(preRepaySubmitBo.getRepayOrderInfoList())) {
            repayOrderInfoList.addAll(preRepaySubmitBo.getRepayOrderInfoList());
            orderCount += preRepaySubmitBo.getRepayOrderInfoList().size();
            earlyDeductAmountInfo.setTotalAmount(earlyDeductAmountInfo.getTotalAmount()
                    + preRepaySubmitBo.getRepayOrderInfoList().stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getTotalAmount).sum());
            earlyDeductAmountInfo.setActualAmount(earlyDeductAmountInfo.getActualAmount()
                    + preRepaySubmitBo.getRepayOrderInfoList().stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getRepayAmount).sum());
        }
        return orderCount;
    }

    /**
     * 构建减免费用明细
     *
     * @param repayResultConfig
     * @param earlyDeductAmountInfo
     * @return
     */
    public List<ItemVo> buildRepayAmountDetail(RepayResultConfig repayResultConfig, EarlyDeductAmountInfo earlyDeductAmountInfo) {
        List<ItemVo> repayAmountDetailItemList = Lists.newArrayList();

        RepayResultConfig.SuccessDeductResult successDeductResult = repayResultConfig.getSuccessDeductResult();
        //还款总额
        repayAmountDetailItemList.add(ItemVo.builder()
                .itemKey(successDeductResult.getSuccessRepayAmountItem().getItemKey())
                .itemContent(String.format(successDeductResult.getSuccessRepayAmountItem().getItemContent(),
                        LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getTotalAmount()))).build());

        //减免金额
        repayAmountDetailItemList.add(ItemVo.builder()
                .itemKey(successDeductResult.getSuccessDeductAmountItem().getItemKey())
                .itemContent(String.format(successDeductResult.getSuccessDeductAmountItem().getItemContent(),
                        LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getDeductAmount()))).build());

        //实际金额
        repayAmountDetailItemList.add(ItemVo.builder()
                .itemKey(successDeductResult.getSuccessActualAmountItem().getItemKey())
                .itemContent(String.format(successDeductResult.getSuccessActualAmountItem().getItemContent(),
                        LoandealUtils.fenInteger2YuanBigDecimal(earlyDeductAmountInfo.getActualAmount()))).build());

        return repayAmountDetailItemList;
    }

    public String getRepayLogStatus(TradeStatus handleStatus) {
        String repayLogStatus = null;
        switch (handleStatus) {
            case SUCCESS:
                repayLogStatus = TransStatusEnum.PAY_SUCCESS.name();
                break;
            case PART_SUCCESS:
                repayLogStatus = TransStatusEnum.PAY_PART_SUCCESS.name();
                break;
            case INIT:
            case PROCESSING:
                repayLogStatus = TransStatusEnum.REPAYMENT_UNKNOWN.name();
                break;
            case FAILURE:
                if (configs.getRepayLogStatusSwitch() == 1) {
                    repayLogStatus = TransStatusEnum.PAY_FAILED.name();
                } else {
                    repayLogStatus = TransStatusEnum.REPAYMENT_UNKNOWN.name();
                }
                break;
            case FAILURE_ABORT:
            case INIT_ABORT:
                repayLogStatus = TransStatusEnum.PAY_FAILED.name();
                break;
            default:
                break;
        }

        return repayLogStatus;
    }


    /**
     * 转换re返回状态
     *
     * @param repayApplySubmitResp
     * @return
     */
    public String transferRepayLogStatus(RepayApplySubmitResp repayApplySubmitResp) {
        String repayLogStatus = null;
        if (repayApplySubmitResp == null || repayApplySubmitResp.getStatus() == null) {
            return TransStatusEnum.PAY_FAILED.name();
        }
        switch (repayApplySubmitResp.getStatus()) {
            case SUCCESS:
            case PRE_LOCK:
                repayLogStatus = TransStatusEnum.PAY_SUCCESS.name();
                break;
            case PART_SUCCESS:
                repayLogStatus = TransStatusEnum.PAY_PART_SUCCESS.name();
                break;
            case INIT:
            case PROCESSING:
                repayLogStatus = TransStatusEnum.REPAYMENT_UNKNOWN.name();
                break;
            case FAILURE:
            case INIT_ABORT:
                repayLogStatus = TransStatusEnum.PAY_FAILED.name();
                break;
            default:
                break;
        }

        return repayLogStatus;
    }

    /**
     * 推送给LP的流水消息
     *
     * @param transLogId
     */
    private void pushTransLogToLP(String transLogId, String repayCardId, String businessType, TransLog transLog) {
        if (null != null) {
            transLog.setBusinessType(businessType);
            transLog.setTransType(TransType.USER_PAY.toString());
            transLog.setTransLogId(transLogId);
            transLog.setIncomeSerial(((TradeSubmitResp) null).getSubmitTradeNo());
            List<ExecutableTradeDom> executableTrades = ((TradeSubmitResp) null).getExecutableTrades();
            if (CollectionUtils.isNotEmpty(executableTrades)) {
                transLog.setAmount(executableTrades.get(0).getAmount());
            }
            switch (((TradeSubmitResp) null).getHandleStatus()) {
                case SUCCESS:
                    transLog.setStatus(TransStatusType.PAY_SUCCESS.name());
                    break;
                case FAILURE:
                case FAILURE_ABORT:
                case INIT_ABORT:
                    transLog.setStatus(TransStatusType.PAY_FAILED.name());
                    break;
                default:
                    transLog.setStatus(TransStatusType.REPAYMENT_UNKNOWN.name());
                    break;
            }
        } else {
            transLog.setTransLogId(transLogId);
            transLog.setStatus(TransStatusType.REPAYMENT_UNKNOWN.name());
        }

        if (StringUtils.isNotEmpty(repayCardId)) {
            CardBo cardBo = cardDelegator.getCardsByCardId(repayCardId);
            if (cardBo != null) {
                transLog.setCardNo(cardBo.getCardNo());
                transLog.setCardBankName(cardBo.getBankName());
            }
        }

        transLog.setOrderDescrible(SYSTEM);
        transLogService.saveTransLog(transLog);
    }


    /**
     * 储蓄卡还款提交
     */
    private List<RepayApplySubmitResp> submitDebitToReRepay(String uid, PreRepaySubmitBo debitSubmitBo, String parentLogId, String behaviorId) {
        if (debitSubmitBo != null && CollectionUtils.isNotEmpty(debitSubmitBo.getRepayOrderInfoList())) {
            List<RepayApplySubmitResp> result = Lists.newArrayList();
            result.add(handleSubmitRepay(uid, debitSubmitBo, parentLogId));
            return result;
        }
        return Lists.newArrayList();
    }

    /**
     * 微信还款提交
     */
    private String submitWeChatRepay(String uid, boolean isPack, PreRepaySubmitBo weChatSubmitBo, String clientIp, String parentLogId, String behaviorId, List<RepayApplySubmitResp> reWechatResultRespList, List<RepayApplySubmitResp> reResultRespList) {
        if (null == behaviorId) {
            behaviorId = UUID.randomUUID().toString();
            log.info("uid {} behaviorId 为空，添加behaviorId {}", uid, behaviorId);
        }
        if (weChatSubmitBo != null && CollectionUtils.isNotEmpty(weChatSubmitBo.getRepayOrderInfoList())) {
            PrePayReq prePayReq = PrePayReq.builder()
                    .uid(uid)
                    .sessionId(ParameterThreadLocal.getSessionId())
                    .clientIp(clientIp)
                    .thirdPayType(ThirdPayType.WeChat.name())
                    .isPackPay(isPack)
                    .build();

            List<String> weChatRepayList = Lists.newArrayList();
            List<String> orderRepayList = Lists.newArrayList();
            List<String> businessTypeList = Lists.newArrayList();
            weChatSubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> {
                repayOrderInfo.getRepayList().forEach(repayPlanInfo ->
                        weChatRepayList.add(repayPlanInfo.getStagePlanNo()));
                orderRepayList.add(repayOrderInfo.getOrderNo());
                businessTypeList.add(repayOrderInfo.getBusinessType());
            });

            Joiner joiner = Joiner.on(",").skipNulls();
            String orderStr = CollectionUtils.isNotEmpty(orderRepayList) ? joiner.join(orderRepayList) : null;

            Set<String> businessTypeSet = Sets.newHashSet(businessTypeList);
            String businessTypeStr = CollectionUtils.isNotEmpty(businessTypeSet) ? joiner.join(businessTypeSet) : null;

            if (StringUtils.isNotEmpty(businessTypeStr) && businessTypeStr.length() > MAX_TRANS_LOG_BIZ_TYPE_LEN) {
                // 此处置空, 避免因数据库表长度限制插入失败, 此字段并不会被用做任何逻辑计算, 如以后需要子订单的business type, 则可以查询子流水
                businessTypeStr = null;
            }
            if (isPack) {
                prePayReq.setParentTransLogId(parentLogId);
                prePayReq.setIsPackPay(true);
                prePayReq.setThirdPayType(ThirdPayType.WeChat_Pack.name());
            }
            prePayReq.setStageOrderIdList(StringUtil.convertListToString(weChatRepayList));
            prePayReq.setBehaviorId(behaviorId);

            String weChatResult = weChatRepayService.confirmRepayment(prePayReq);

            if (isPack || AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_DEDUCT, configs)) {

                WeChatPayParamsReq weChatPayParams = JSON.parseObject(weChatResult, WeChatPayParamsReq.class);
                String bizSerial = behaviorId;
                RepayApplySubmitReq repayApplySubmitReq = buildReWeChatSubmitReq(bizSerial, uid, bizSerial, weChatSubmitBo.getRepayOrderInfoList(), PayType.WECHAT_PAY, weChatPayParams);
                repayApplySubmitReq.setExtInfoMap(obtainExtend(RepayChannel.WECHAT.name(), DeductType.MANUAL_REPAY.name(), orderStr, businessTypeStr, null, behaviorId));
                RepayApplySubmitResp repayApplySubmitResp;
                // 增加场景码
                repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
                try {
                    repayApplySubmitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);
                } catch (Exception e) {
                    throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_CODE, ErrorResponseConstants.REPAY_PIPELINE_INSERT_ERROR_MSG, e);
                }
                reResultRespList.add(repayApplySubmitResp);
                reWechatResultRespList.add(repayApplySubmitResp);
                weChatResult = JSON.toJSONString(buildAppWechatParams(repayApplySubmitResp));

                ParameterThreadLocal.setUid(uid);

                RepayLog repayLog = new RepayLog();
                repayLog.setUid(uid);
                repayLog.setRepayLogId(bizSerial);
                repayLog.setParentLogId(parentLogId);
                Integer amount = weChatSubmitBo.getRepayOrderInfoList().stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getRepayAmount).sum();
                repayLog.setRepayAmount(amount);
                repayLog.setRepayCardId("");
                repayLog.setBusinessType(businessTypeStr);
                repayLog.setStatus(transferRepayLogStatus(repayApplySubmitResp));
                repayLog.setFailCause(repayApplySubmitResp.getStatus().toString());
                repayLog.setExtend(weChatRepayService.pickWechatBizSerial(repayApplySubmitResp));
                repayLog.setOrderNo(orderStr);
                repayLog.setPlanNo(JSON.toJSONString(weChatRepayList));
                repayLog.setIsPack(StringUtils.isNotEmpty(parentLogId));
                repayLog.setRepayChannel(RepayChannel.WECHAT.name());

                repayLogService.insertRepayLog(repayLog);
                return weChatResult;
            }

            return weChatResult;
        }
        return null;
    }

    /**
     * 向tradeOrder写入数据时，将其表中不存在但又必要的数据放到extend中；
     */
    public Map<String, String> obtainExtend(String repayChannel, String deductType, String orderNo, String
            businessType, String cardNo, String behaviorId) {
        HashMap<String, String> extend = new HashMap<>();
        extend.put("repay_channel", repayChannel);
        extend.put("deduct_type", deductType);
        extend.put("order_no", orderNo);
        extend.put("business_type", businessType);
        extend.put("card_no", cardNo);
        extend.put("behaviorId", behaviorId);
        return extend;
    }


    /**
     * 获取微信还款请求参数-repayengine
     */
    public RepayApplySubmitReq buildReWeChatSubmitReq(String repayLogId, String uid,
                                                      String payInstrumentNo,
                                                      List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList,
                                                      PayType payType,
                                                      WeChatPayParamsReq weChatPayParams) {
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        final Integer[] repayAmount = {0};
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
        repayOrderInfoList.forEach(repayOrderInfo -> {
            repayAmount[0] += repayOrderInfo.getRepayAmount();
            repayOrderInfo.getRepayList().forEach(repayPlanInfo -> stagePlanItemList.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .orderNo(repayOrderInfo.getOrderNo())
                    .stagePlanNo(repayPlanInfo.getStagePlanNo())
                    .amount(repayPlanInfo.getStageRepayAmount())
                    .stageNo(repayPlanInfo.getStageNo())
                    .build()));
        });

        boolean allOrderRepayAny = repayOrderInfoList.stream().allMatch(repayOrderInfo -> BizTypeTag.REPAY_ANY.equals(repayOrderInfo.getRepayTag()));
        Map<String, String> extInfo = Maps.newHashMap();
        if (allOrderRepayAny) {
            extInfo.put("tag", BizTypeTag.REPAY_ANY);
        }
        RepayApplySubmitReq.PayItem payItem;
        if (1 == configs.getEnjoyPackSwitch()) {
            HashMap<String, String> extInfoMap = new HashMap<>();
            extInfoMap.put("weChatParams", JSON.toJSONString(weChatPayParams));
            payItem = RepayApplySubmitReq.PayItem.builder()
                    .payAmount(repayAmount[0])
                    .payInstrumentNo(payInstrumentNo)
                    .payType(payType)
                    .extInfoMap(extInfoMap)
                    .build();
        } else {
            if (null != weChatPayParams) {
                payItem = RepayApplySubmitReq.PayItem.builder()
                        .payAmount(repayAmount[0])
                        .payInstrumentNo(payInstrumentNo)
                        .payType(payType)
                        .weChatParams(modelMapper.map(weChatPayParams, RepayApplySubmitReq.PayItem.WeChatPayParams.class))
                        .build();
            } else {
                payItem = RepayApplySubmitReq.PayItem.builder()
                        .payAmount(repayAmount[0])
                        .payInstrumentNo(payInstrumentNo)
                        .payType(payType)
                        .build();
            }

        }
        payItemList.add(payItem);

        RepayApplySubmitReq applySubmitReq = RepayApplySubmitReq.builder()
                .bizSerial(repayLogId)
                .payItemList(payItemList)
                .repayAmount(repayAmount[0])
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.MANUAL_REPAY)
                .grayTag(RepaymentConstant.WECHAT_TAG)
                .stagePlanItemList(stagePlanItemList)
                .build();
        applySubmitReq.setUid(uid);
        applySubmitReq.setRequestSource(SYSTEM);
        applySubmitReq.setExtInfoMap(extInfo);
        applySubmitReq.setGrayTag(RepaymentConstant.WECHAT_TAG);
        return applySubmitReq;
    }

    /**
     * 构建repayengine还款提交请求
     */
    private RepayApplySubmitReq buildRepaySubmit(String repayLogId, String uid, String
            payInstrumentNo, List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList, PayType payType) {

        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        boolean allOrderRepayAny = repayOrderInfoList.stream().allMatch(repayOrderInfo -> BizTypeTag.REPAY_ANY.equals(repayOrderInfo.getRepayTag()));
        Map<String, String> extInfo = Maps.newHashMap();
        if (allOrderRepayAny) {
            extInfo.put("tag", BizTypeTag.REPAY_ANY);
        }

        final Integer[] repayAmount = {0};
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
        repayOrderInfoList.forEach(repayOrderInfo -> {
            repayAmount[0] += repayOrderInfo.getRepayAmount();
            repayOrderInfo.getRepayList().forEach(repayPlanInfo -> stagePlanItemList.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .orderNo(repayOrderInfo.getOrderNo())
                    .stagePlanNo(repayPlanInfo.getStagePlanNo())
                    .amount(repayPlanInfo.getStageRepayAmount())
                    .stageNo(repayPlanInfo.getStageNo())
                    .build()));
        });


        RepayApplySubmitReq.PayItem payItem = RepayApplySubmitReq.PayItem.builder()
                .payAmount(repayAmount[0])
                .payInstrumentNo(payInstrumentNo)
                .payType(payType)
                .build();
        payItemList.add(payItem);

        RepayApplySubmitReq applySubmitReq = RepayApplySubmitReq.builder()
                .bizSerial(repayLogId)
                .payItemList(payItemList)
                .repayAmount(repayAmount[0])
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.MANUAL_REPAY)
                .stagePlanItemList(stagePlanItemList)
                .extInfoMap(extInfo)
                .build();
        applySubmitReq.setUid(uid);
        applySubmitReq.setRequestSource(SYSTEM);

        if (repayOrderInfoList.size() > 1) {
            applySubmitReq.setGrayTag(RepaymentConstant.PACK_REPAY_TAG);
        }

        return applySubmitReq;
    }


    public void buildEarlySettleForLandInsure(PreRepaySubmitBo.RepayOrderInfo
                                                      repayOrderInfo, List<String> specialBanks) {
        if (!specialBanks.contains(repayOrderInfo.getBank())) {
            return;
        }
        List<PreRepaySubmitBo.RepayPlanInfo> repayList = repayOrderInfo.getRepayList();
        //分期还款金额累加
        Integer tempRepayAmount = repayList.stream().mapToInt(PreRepaySubmitBo.RepayPlanInfo::getStageRepayAmount).sum();
        int difference = Math.abs(tempRepayAmount - repayOrderInfo.getRepayAmount());
        //获取分期最后一期
        PreRepaySubmitBo.RepayPlanInfo repayPlanInfo = repayList.get(repayList.size() - 1);
        //设置最后一期的还款金额：
        repayPlanInfo.setStageRepayAmount(repayPlanInfo.getStageRepayAmount() - difference);
    }


    /**
     * 试算还款结果
     *
     * @param uid
     * @param preRepaySubmitBo
     */
    public void resetRepayOrderInfo(String uid, PreRepaySubmitBo preRepaySubmitBo) {
        if (CollectionUtils.isNotEmpty(preRepaySubmitBo.getRepayOrderInfoList())) {
            boolean exceed = preRepaySubmitBo.getRepayOrderInfoList().stream()
                    .anyMatch(repayOrderInfo -> repayOrderInfo.getRepayList().stream().anyMatch(PreRepaySubmitBo.RepayPlanInfo::isExceed));

            boolean earlySettleSubmit = earlySettleService.earlySettleSubmitSupported(uid,
                    preRepaySubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getOrderNo).collect(Collectors.toList()),
                    PendingRepaymentTypeEnum.TOTAL.name());

            //大地保险特殊开户处理
            List<String> specialBanks = configs.getSpecialBanksForLandInsure();
            preRepaySubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> {
                if (repayOrderInfo.isClear() && earlySettleSubmit) {//支持提前结清
                    resetRepayOrderTrial(uid, repayOrderInfo);
                    //提前结清下：大地保险当作轻资产处理
                    buildEarlySettleForLandInsure(repayOrderInfo, specialBanks);
                } else if (ProductEnum.ANY_REPAY.name().equals(repayOrderInfo.getProduct()) && repayOrderInfo.isClear() && !exceed) {
                    resetRepayOrderTrial(uid, repayOrderInfo);
                } else if (specialBanks.contains(repayOrderInfo.getBank())) {//大地需要试算
                    resetRepayOrderTrial(uid, repayOrderInfo);
                }
            });

            preRepaySubmitBo.setTotalRepayAmount(preRepaySubmitBo.getRepayOrderInfoList().stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getTotalAmount).sum());
            preRepaySubmitBo.setActualRepayAmount(preRepaySubmitBo.getRepayOrderInfoList().stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getRepayAmount).sum());
        }
    }


    /**
     * 结清金额通过试算接口获取
     * 随借随还试算走的是来接口
     */
    private void resetRepayOrderTrial(String uid, PreRepaySubmitBo.RepayOrderInfo repayOrderInfo) {

        List<PreRepaySubmitBo.RepayPlanInfo> repayPlanInfoList = Lists.newArrayList();
        boolean exceed = repayOrderInfo.getRepayList().stream().anyMatch(PreRepaySubmitBo.RepayPlanInfo::isExceed);
        // 调RE试算接口
        if (ProductEnum.ANY_REPAY.name().equals(repayOrderInfo.getProduct()) && !(configs.getRepayAnyTrialSwitchConfig() != null && configs.getRepayAnyTrialSwitchConfig() == 1)) {
            RepayTrialCalculationResp repayTrialCalculationResp = repayAmountDetailService.getRepayTrialCalculationResp(uid, repayOrderInfo.getRepayList().stream()
                    .map(PreRepaySubmitBo.RepayPlanInfo::getStagePlanNo).collect(Collectors.toList()));

            repayOrderInfo.setRepayAmount(repayTrialCalculationResp.getRepayAmount());
            repayOrderInfo.setTotalAmount(repayTrialCalculationResp.getRepayAmount());

            if (!exceed) {
                repayOrderInfo.setRepayTag(BizTypeTag.REPAY_ANY);
            }
            Map<Integer, List<RepayTrialCalculationResp.PlanRepayTrial>> integerListMap = repayTrialCalculationResp.getPlanRepayTrialList().stream().collect(Collectors.groupingBy(RepayTrialCalculationResp.PlanRepayTrial::getStageNo));
            repayOrderInfo.getRepayList().forEach(repayPlanInfo -> repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder()
                    .stagePlanNo(repayPlanInfo.getStagePlanNo())
                    .stageRepayAmount(integerListMap.get(repayPlanInfo.getStageNo()).get(0).getAmount()).build()));
        } else {
            //组装试算参数
            List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = repayOrderInfo.getRepayList().stream().map(repayPlanInfo -> RepayTrialReq.StageRepayTrial.builder()
                    .stagePlanNo(repayPlanInfo.getStagePlanNo())
                    .stageOrderNo(repayOrderInfo.getOrderNo())
                    .stageNo(repayPlanInfo.getStageNo())
                    .build()).collect(Collectors.toList());
            RepayTrialResp repayTrialResp = repayAmountDetailService.getRepayTrialResp(uid, stageRepayTrialList, repayOrderInfo.getTotalAmount());
            Map<Integer, String> stageNoMap = Maps.newHashMap();
            repayOrderInfo.getRepayList().forEach(repayPlanInfo -> stageNoMap.put(repayPlanInfo.getStageNo(), repayPlanInfo.getStagePlanNo()));

            repayTrialResp.getPlanRepayTrialList().forEach(planRepayTrial -> repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder()
                    .stageNo(planRepayTrial.getStageNo())
                    .stagePlanNo(stageNoMap.get(planRepayTrial.getStageNo()))
                    .stageRepayAmount(planRepayTrial.getPlanRepayAmount()).build()));
            if (assetBankConfigService.lightAssetBank(repayOrderInfo.getBank())) {
                int planSum = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPlanRepayAmount).sum();
                int diffAmount = repayTrialResp.getRepayAmount() - planSum;
                if (diffAmount != 0 && CollectionUtils.isNotEmpty(repayPlanInfoList)) {
                    lightBankResetPlanInfo(repayPlanInfoList, diffAmount);
                }
                repayOrderInfo.setRepayAmount(repayTrialResp.getRepayAmount());
                repayOrderInfo.setTotalAmount(repayTrialResp.getTotalAmount());
            } else {
                repayOrderInfo.setRepayAmount(repayTrialResp.getRepayAmount());
                repayOrderInfo.setTotalAmount(repayTrialResp.getTotalAmount());
            }

            if (ProductEnum.ANY_REPAY.name().equals(repayOrderInfo.getProduct())) {
                repayOrderInfo.setTotalAmount(repayTrialResp.getRepayAmount());
                if (!exceed) {
                    repayOrderInfo.setRepayTag(BizTypeTag.REPAY_ANY);
                }
            }
        }
        repayOrderInfo.setRepayList(repayPlanInfoList);
    }

    /**
     * 获取还款分期列表
     */
    private List<String> getRepayList(String token, String repayChannel) {
        if (StringUtils.isEmpty(token)) {
            return Lists.newArrayList();
        }

        JSONObject tokenInfo = JSON.parseObject(cacheService.get(token));
        if (tokenInfo == null) {
            return Lists.newArrayList();
        }
        return (List<String>) tokenInfo.get(repayChannel);
    }

    /**
     * 进行还款校验
     */
    private void checkRepay(List<String> repayList, String uid, String repayLevel, String scene) {
        if (CollectionUtils.isNotEmpty(repayList)) {
            if (StringUtils.equals(RepayLevel.BY_STAGE_NO.name(), repayLevel)) {
                commonCheckService.checkRepay(uid, repayList, PendingRepaymentTypeEnum.THIRTY_DAY.name(), scene);
            } else {
                commonCheckService.checkRepay(uid, repayList, PendingRepaymentTypeEnum.TOTAL.name(), scene);
            }
        } else {
            throw new CjjClientException(ErrorResponseConstants.PACK_REPAY_CACHE_ERROR_CODE, ErrorResponseConstants.PACK_REPAY_CACHE_ERROR_MSG);
        }
    }

    /**
     * 将还款数据按订单归类
     */
    private PreRepaySubmitBo buildPreRepaySubmitBo(List<String> repayList, String uid, String repayLevel, String
            scene) {
        List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(repayList)) {
            String product = "";
            if (StringUtils.equals(RepayLevel.BY_STAGE_NO.name(), repayLevel)) {
                if (DETAILS.equals(scene)) {
                    repayOrderInfoList = getRepayOrderInfoList(repayList, uid, product);
                } else {
                    repayOrderInfoList = buildRepayOrderInfoListByTradeOrder(repayList, uid);
                }
            } else {
                for (String orderNo : repayList) {
                    repayOrderInfoList.add(buildOrderStageRepayOrderInfo(uid, product, orderNo));
                }
            }
        }

        return PreRepaySubmitBo.builder()
                .totalRepayAmount(repayOrderInfoList.stream().mapToInt(PreRepaySubmitBo.RepayOrderInfo::getTotalAmount).sum())
                .repayOrderInfoList(repayOrderInfoList)
                .build();
    }

    private PreRepaySubmitBo.RepayOrderInfo buildOrderStageRepayOrderInfo(String uid, String product, String
            orderNo) {
        StageOrderInfoResp stageOrderDto = loanOrderFeignClient.getStageOrder(orderNo, uid);
        Map<String, Object> ordersResp = loanDelegator.getOrders(uid, Lists.newArrayList(stageOrderDto.getBusinessType()), stageOrderDto.getOrderNo(), "true");
        List<OrdersInfo> orders = JSON.parseArray(JSONObject.toJSONString(ordersResp.get("orderInfoList")), OrdersInfo.class);
        OrderInfo orderInfo = JSON.parseObject(JSON.toJSONString(orders.get(0)), OrderInfo.class);
        if (CollectionUtils.isNotEmpty(orders)) {
            product = orders.get(0).getProduct();
        }
        List<PreRepaySubmitBo.RepayPlanInfo> repayPlanInfoList = Lists.newArrayList();
        final Integer[] repayAmount = {0};
        final boolean[] exceed = {false};
        if (commonService.isSeamless(stageOrderDto.getBank())) {
            BankStageOrderBo orderBo = pendingRepaymentService.getStageOrderFromBankGateway(stageOrderDto.getBank(), stageOrderDto.getOrderNo());
            orderInfo.getPlanInfoList().forEach(planInfo -> {
                if (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus())) {
                    BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(planInfo.getStageNo(), orderBo.getStagePlans());
                    int days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanBo.getRepayDate())).getDays();
                    if (days < 0) {
                        exceed[0] = true;
                    }
                    repayAmount[0] += stagePlanBo.getTotalAmount();
                    repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder().stagePlanNo(planInfo.getStagePlanNo())
                            .exceed(exceed[0])
                            .stageNo(planInfo.getStageNo())
                            .stageRepayAmount(stagePlanBo.getTotalAmount()).build());
                }
            });
            Integer tmpRepayAmount = orderBo.getAmount() + LoandealUtils.nvl(orderBo.getEarlySettleFee(), 0);
            if (CollectionUtils.isEmpty(repayPlanInfoList)) {
                throw new CjjClientException(STAGE_PLAN_NOT_CHECK_CODE, repayDictService.getRepayCheckDictItem(STAGE_PLAN_NOT_CHECK_CODE));
            }
            if (repayAmount[0] - tmpRepayAmount != 0) {
                PreRepaySubmitBo.RepayPlanInfo repayPlanInfo = repayPlanInfoList.get(repayPlanInfoList.size() - 1);
                repayPlanInfo.setStageRepayAmount(repayPlanInfo.getStageRepayAmount() - (repayAmount[0] - tmpRepayAmount));
            }
            repayAmount[0] = tmpRepayAmount;
        } else {
            orderInfo.getPlanInfoList().forEach(planInfo -> {
                if (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus())) {
                    int days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(planInfo.getRepaymentDate())).getDays();
                    if (days < 0) {
                        exceed[0] = true;
                    }
                    repayAmount[0] += planInfo.getLeftAmount();
                    repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder().stagePlanNo(planInfo.getStagePlanNo())
                            .exceed(exceed[0])
                            .stageNo(planInfo.getStageNo())
                            .stageRepayAmount(planInfo.getLeftAmount()).build());
                }
            });
        }
        return PreRepaySubmitBo.RepayOrderInfo.builder()
                .product(product)
                .orderNo(stageOrderDto.getOrderNo())
                .businessType(stageOrderDto.getBusinessType())
                .repayAmount(repayAmount[0])
                .totalAmount(repayAmount[0])
                .clear(true)
                .bank(stageOrderDto.getBank())
                .repayList(repayPlanInfoList).build();
    }

    /**
     * 根据分期获取还款信息
     */
    public List<PreRepaySubmitBo.RepayOrderInfo> getRepayOrderInfoList(List<String> repayList, String
            uid, String product) {
        List<PreRepaySubmitBo.RepayOrderInfo> repayOrderInfoList = Lists.newArrayList();
        List<StagePlanResp> stagePlanDtoList = queryStagePlanListMemoizationService.get(QueryStagePlanListMemoizationService.Param.builder().uid(uid).repayList(repayList).build());
        Map<String, List<StagePlanResp>> repayOrderMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
        for (String orderNo : repayOrderMap.keySet()) {
            repayOrderInfoList.add(buildStageRepayOrderInfo(uid, repayOrderMap.get(orderNo), product, orderNo));
        }

        return repayOrderInfoList;
    }

    private PreRepaySubmitBo.RepayOrderInfo buildStageRepayOrderInfo(String
                                                                             uid, List<StagePlanResp> stagePlanDtoList, String product, String orderNo) {
        StageOrderInfoResp stageOrderDto = loanOrderFeignClient.getStageOrder(orderNo, uid);
        Map<String, Object> ordersResp = loanDelegator.getOrders(uid, Lists.newArrayList(stageOrderDto.getBusinessType()), stageOrderDto.getOrderNo(), "false");
        List<OrdersInfo> orders = JSON.parseArray(JSON.toJSONString(ordersResp.get("orderInfoList")), OrdersInfo.class);
        if (CollectionUtils.isNotEmpty(orders)) {
            product = orders.get(0).getProduct();
        }
        List<PreRepaySubmitBo.RepayPlanInfo> repayPlanInfoList = Lists.newArrayList();
        final Integer[] repayAmount = {0};
        final boolean[] clear = {false};
        final boolean[] exceed = {false};
        if (commonService.isSeamless(stageOrderDto.getBank())) {
            BankStageOrderBo orderBo = pendingRepaymentService.getStageOrderFromBankGateway(stageOrderDto.getBank(), stageOrderDto.getOrderNo());
            stagePlanDtoList.forEach(stagePlanDto -> {
                BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanDto.getStageNo(), orderBo.getStagePlans());
                if (stagePlanBo.getStageNo().equals(stageOrderDto.getStage())) {
                    clear[0] = true;
                }
                int days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanBo.getRepayDate())).getDays();
                if (days < 0) {
                    exceed[0] = true;
                }
                repayAmount[0] += stagePlanBo.getTotalAmount();
                repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder()
                        .stagePlanNo(stagePlanDto.getStagePlanNo())
                        .exceed(exceed[0])
                        .stageNo(stagePlanDto.getStageNo())
                        .stageRepayAmount(stagePlanBo.getTotalAmount()).build());
            });
            if (clear[0]) {
                Integer tmpRepayAmount = orderBo.getAmount() + LoandealUtils.nvl(orderBo.getEarlySettleFee(), 0);
                if (CollectionUtils.isEmpty(repayPlanInfoList)) {
                    throw new CjjClientException(STAGE_PLAN_NOT_CHECK_CODE, repayDictService.getRepayCheckDictItem(STAGE_PLAN_NOT_CHECK_CODE));
                }
                if (repayAmount[0] - tmpRepayAmount != 0) {
                    PreRepaySubmitBo.RepayPlanInfo repayPlanInfo = repayPlanInfoList.get(repayPlanInfoList.size() - 1);
                    repayPlanInfo.setStageRepayAmount(repayPlanInfo.getStageRepayAmount() - (repayAmount[0] - tmpRepayAmount));
                }
                repayAmount[0] = tmpRepayAmount;
            }
        } else {
            stagePlanDtoList.forEach(stagePlanDto -> {
                if (stagePlanDto.getStageNo().equals(stageOrderDto.getStage())) {
                    clear[0] = true;
                }
                int days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays();
                if (days < 0) {
                    exceed[0] = true;
                }
                repayAmount[0] += stagePlanDto.getLeftAmount();
                repayPlanInfoList.add(PreRepaySubmitBo.RepayPlanInfo.builder().stagePlanNo(stagePlanDto.getStagePlanNo())
                        .exceed(exceed[0])
                        .stageNo(stagePlanDto.getStageNo())
                        .stageRepayAmount(stagePlanDto.getLeftAmount()).build());
            });
        }
        return PreRepaySubmitBo.RepayOrderInfo.builder()
                .product(product)
                .orderNo(stageOrderDto.getOrderNo())
                .businessType(stageOrderDto.getBusinessType())
                .repayAmount(repayAmount[0])
                .totalAmount(repayAmount[0])
                .clear(clear[0])
                .bank(stageOrderDto.getBank())
                .repayList(repayPlanInfoList).build();
    }


    /**
     * 提交还款到repayengine
     */
    @AllArgsConstructor
    public class DebitSubmitToReRepay implements Callable<RepayApplySubmitResp> {

        private String uid;

        private String debitCardId;

        private String parentLogId;

        private String behaviorId;

        private PreRepaySubmitBo.RepayOrderInfo repayOrderInfo;

        private CountDownLatch countDownLatch;

        private CommonReqParams commonReqParams;

        @Override
        public RepayApplySubmitResp call() {
            return doRepay(uid, debitCardId, parentLogId, repayOrderInfo, countDownLatch, commonReqParams);
        }

        private RepayApplySubmitResp doRepay(String uid, String debitCardId, String parentLogId, PreRepaySubmitBo.RepayOrderInfo repayOrderInfo, CountDownLatch countDownLatch, CommonReqParams commonReqParams) {
            RepayApplySubmitResp repayApplySubmitResp = null;
            boolean isPack = StringUtils.isNotEmpty(parentLogId);
            String repayLogId = UUID.randomUUID().toString();
            try {
                commonReqParams.applyToCurrentThread();
                RepayApplySubmitReq repayApplySubmitReq = buildRepaySubmit(repayLogId, uid, debitCardId, Lists.newArrayList(repayOrderInfo), PayType.DEBIT_CARD);
                // 增加场景码
                repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
                repayApplySubmitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);

                List<String> planNos = repayOrderInfo.getRepayList().stream().map(PreRepaySubmitBo.RepayPlanInfo::getStagePlanNo).distinct().collect(Collectors.toList());

                ParameterThreadLocal.setUid(uid);

                RepayLog repayLog = new RepayLog();
                repayLog.setUid(uid);
                repayLog.setRepayLogId(repayLogId);
                repayLog.setParentLogId(parentLogId);
                repayLog.setRepayAmount(repayOrderInfo.getRepayAmount());
                repayLog.setRepayCardId(debitCardId);
                repayLog.setBusinessType(repayOrderInfo.getBusinessType());
                repayLog.setStatus(transferRepayLogStatus(repayApplySubmitResp));
                repayLog.setFailCause(repayApplySubmitResp.getDesc());
                repayLog.setExtend("");
                repayLog.setOrderNo(repayOrderInfo.getOrderNo());
                repayLog.setPlanNo(JSON.toJSONString(planNos));
                repayLog.setIsPack(isPack);
                repayLog.setRepayChannel(RepayChannel.BANK.name());

                repayLogService.insertRepayLog(repayLog);

                TransLog transLog = new TransLog();
                transLog.setUid(uid);
                transLog.setOrderNo(repayOrderInfo.getOrderNo());
                transLog.setParentLogId(parentLogId);
                transLog.setTransTime(new Date());
                transLog.setTransType(TransType.USER_PAY.name());
                transLog.setDeductType(DeductType.MANUAL_REPAY.name());
                transLog.setIsPack(isPack);
                transLog.setRepayChannel(RepayChannel.BANK.name());
                transLog.setPlanNo(JSON.toJSONString(planNos));
                transLog.setBusinessType(repayOrderInfo.getBusinessType());
                transLog.setTransType(TransType.USER_PAY.toString());
                transLog.setTransLogId(repayLogId);
                transLog.setStatus(transferRepayLogStatus(repayApplySubmitResp));
                if (StringUtils.isNotEmpty(debitCardId)) {
                    CardBo cardBo = cardDelegator.getCardsByCardId(debitCardId);
                    if (cardBo != null) {
                        transLog.setCardNo(cardBo.getCardNo());
                        transLog.setCardBankName(cardBo.getBankName());
                    }
                }

                transLog.setOrderDescrible(SYSTEM);
                transLogService.saveTransLog(transLog);
            } catch (Exception e) {
                log.warn("调用re失败，orderNo:{}" + repayOrderInfo.getOrderNo(), e);
            } finally {
                countDownLatch.countDown();
            }
            return repayApplySubmitResp;
        }
    }

    private List<RepayApplySubmitReq.PayItem> getPayItem(PreRepaySubmitBo preRepaySubmitBo, PayType payType) {
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payAmount(preRepaySubmitBo.getTotalRepayAmount())
                .payInstrumentNo(preRepaySubmitBo.getPayInstrumentNo())
                .payType(payType)
                .build());
    }


    private RepayApplySubmitReq buildRepayApplySubmitReq(String uid, String repayLogId, EnjoyPaySubmitBo
            enjoyPaySubmitBo) {
        String billCycle = "";
        if (CollectionUtils.isNotEmpty(enjoyPaySubmitBo.getBillCycleList())) {
            billCycle = enjoyPaySubmitBo.getBillCycleList().get(0);
        }
        RepayApplySubmitReq applySubmitReq = RepayApplySubmitReq.builder()
                .bizSerial(repayLogId)
                .billCycle(billCycle)
                .payItemList(enjoyPaySubmitBo.getPayItemList())
                .repayAmount(enjoyPaySubmitBo.getActualRepayAmount())
                .repayType(RepayType.BY_AMOUNT)
                .repayWay(RepayWay.MANUAL_REPAY)
                .stagePlanItemList(enjoyPaySubmitBo.getStagePlanItemList())
                .build();
        applySubmitReq.setUid(uid);
        applySubmitReq.setRequestSource(SYSTEM);
        if (configs.getRepayApplyVersion() != null && StringUtils.isNotEmpty(configs.getRepayApplyVersion())) {
            applySubmitReq.setGrayVersion(configs.getRepayApplyVersion());
        } else {
            applySubmitReq.setGrayVersion(CommonConstants.TRADE_ORDER_SUBMIT_VERSION);
        }
        // 微信还款需要特别的tag标示
        applySubmitReq.setGrayTag(RepaymentConstant.WECHAT_TAG);

        return applySubmitReq;
    }


    /**
     * 获取 溢缴款相关信息
     *
     * @return
     * @Param
     */
    public GetBalanceResp getAccountBalanceInfo(String uid) {
        GetBalanceResp accountBalance = null;
        try {
            //溢缴款账户
            List<GetBalanceResp> list = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, Lists.newArrayList(BizTypeCode.ENJOY_PAY.name()));
            if (CollectionUtils.isNotEmpty(list)) {
                accountBalance = list.get(0);
            }
        } catch (Exception e) {
            log.warn("accountBalanceRpc.listBalances fail uid:" + uid);
        }
        return accountBalance;
    }

    /**
     * 轻资产结清重置分期金额信息
     *
     * @param repayPlanInfoList
     * @param diffAmount
     */
    private void lightBankResetPlanInfo(List<PreRepaySubmitBo.RepayPlanInfo> repayPlanInfoList, int diffAmount) {
        for (PreRepaySubmitBo.RepayPlanInfo repayPlanInfo : repayPlanInfoList) {
            if (diffAmount == 0) {
                break;
            }
            if (repayPlanInfo.getStageRepayAmount() + diffAmount > 0) {
                repayPlanInfo.setStageRepayAmount(repayPlanInfo.getStageRepayAmount() + diffAmount);
                diffAmount = 0;
            } else {
                diffAmount = repayPlanInfo.getStageRepayAmount() + diffAmount - 1;
                repayPlanInfo.setStageRepayAmount(1);
            }
        }
    }


    /**
     * 还款结果页资方集合
     *
     * @param debitSubmitBo
     * @param weChatSubmitBo
     */
    private Sets.SetView<String> collectBanks(PreRepaySubmitBo debitSubmitBo, PreRepaySubmitBo weChatSubmitBo) {
        Set<String> debitBanks = debitSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getBank).collect(Collectors.toSet());
        Set<String> weChatBanks = weChatSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getBank).collect(Collectors.toSet());

        Sets.SetView<String> union = Sets.union(debitBanks, weChatBanks);
        log.info("资方集合collectBanks:{},uid:{},r_i:{}", JSONObject.toJSONString(union), ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestId());
        return union;
    }

    /**
     * 还款结果页提示话术支持by资方配置
     *
     * @param collectBanks
     */
    private String byAssetIdReturnRepayPrompt(Sets.SetView<String> collectBanks) {
        if (CollectionUtils.isEmpty(collectBanks) || MapUtils.isEmpty(configs.getAssetIdWeight())) {
            return configs.getByAssetIdReturnRepayPrompt().get(DEFAULT);
        }

        Integer temp = 0;
        String selectedBank = null;
        for (String bank : collectBanks) {
            if (configs.getAssetIdWeight().get(bank) != null) {
                Integer weight = configs.getAssetIdWeight().get(bank);
                if (weight > temp) {
                    temp = weight;
                    selectedBank = bank;
                }
            }
        }

        if (StringUtils.isEmpty(selectedBank)) {
            return configs.getByAssetIdReturnRepayPrompt().get(DEFAULT);
        }

        //按照设计来说，权重配置的资方和返回话术配置的资方应该是一一对应的，为防止两边不一致做返回默认话术处理
        String bankMsg = configs.getByAssetIdReturnRepayPrompt().get(selectedBank);
        if (StringUtils.isEmpty(bankMsg)) {
            log.error("权重配置的资方和返回话术配置的资方不一致，请检查配置。uid:{},selectedBank:{}", ParameterThreadLocal.getUid(), selectedBank);
            return configs.getByAssetIdReturnRepayPrompt().get(DEFAULT);
        }
        return bankMsg;
    }

    /**
     * @param repayList
     * @param uid
     * @return
     */
    public List<PreRepaySubmitBo.RepayOrderInfo> buildRepayOrderInfoListByTradeOrder
    (List<String> repayList, String uid) {
        List<StagePlanDom> stagePlanDoms = queryLendingStagePlanMemoizationService.get(uid);
        Map<String, List<StagePlanDom>> repayOrderMap = stagePlanDoms.stream()
                .filter(stagePlanDom -> repayList.contains(stagePlanDom.getPlanNo()))
                .collect(Collectors.groupingBy(StagePlanDom::getOrderNo));
        return repayOrderMap.entrySet().stream().map(stagePlanDomMap -> {
            List<PreRepaySubmitBo.RepayPlanInfo> repayPlanInfoList = stagePlanDomMap.getValue().stream()
                    .map(stagePlanDom -> {
                        int days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDom.getRepayDate())).getDays();
                        return PreRepaySubmitBo.RepayPlanInfo.builder()
                                .stagePlanNo(stagePlanDom.getPlanNo())
                                .exceed(days < 0)
                                .stageNo(stagePlanDom.getCurrStage())
                                .stageRepayAmount(stagePlanDom.getLeftAmount())
                                .build();
                    }).collect(Collectors.toList());
            int repayAmount = stagePlanDomMap.getValue().stream().mapToInt(stagePlanDom -> Optional.ofNullable(stagePlanDom.getLeftAmount()).orElse(0)).sum();
            boolean clear = stagePlanDomMap.getValue().stream().anyMatch(stagePlanDom -> stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage()));
            return PreRepaySubmitBo.RepayOrderInfo.builder()
                    .product(stagePlanDomMap.getValue().get(0).getProduct())
                    .orderNo(stagePlanDomMap.getKey())
                    .businessType(stagePlanDomMap.getValue().get(0).getAccountType())
                    .repayAmount(repayAmount)
                    .totalAmount(repayAmount)
                    .clear(clear)
                    .bank(stagePlanDomMap.getValue().get(0).getAssetBank())
                    .repayList(repayPlanInfoList)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 还享花提交到RE
     *
     * @param req
     * @param reResultRespList
     * @param enjoyPaySubmitBo
     */
    private JSONObject enjoyRepaySubmitToRe(RepaymentConfirmReq
                                                    req, List<RepayApplySubmitResp> reResultRespList, EnjoyPaySubmitBo enjoyPaySubmitBo) {
        String parentLogId = UUID.randomUUID().toString();
        if (RepayMethodEnum.WECHAT.name().equals(enjoyPaySubmitBo.getRepayMethod())) {
            parentLogId = enjoyPaySubmitBo.getPayInstrumentNo();
        }
        try {
            RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(req.getUid(), parentLogId, enjoyPaySubmitBo);
            // 增加场景码
            repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
            RepayApplySubmitResp submitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);
            log.info("还款走repeyengine submit,结果:{},r_i:{}", JSON.toJSONString(submitResp), ParameterThreadLocal.getRequestId());
            RepayLog repayLog = new RepayLog();
            repayLog.setUid(req.getUid());
            repayLog.setRepayLogId(parentLogId);
            repayLog.setBusinessType(req.getProductType());
            repayLog.setRepayAmount(enjoyPaySubmitBo.getActualRepayAmount());
            repayLog.setIsPack(req.isPackRepayment());
            repayLog.setRepayChannel(enjoyPaySubmitBo.getRepayMethod());
            repayLog.setRepayCardId(req.getDebitCardId());
            repayLog.setExtend(weChatRepayService.pickWechatBizSerial(submitResp));
            if (configs.getRepayLogStatusSwitch() == 1) {
                repayLog.setStatus(TransStatusEnum.REPAYMENT_UNKNOWN.name());
            } else {
                repayLog.setStatus(transferRepayLogStatus(submitResp));
            }

            repayLogService.insertRepayLog(repayLog);

            TransLog transLog = new TransLog();
            transLog.setUid(req.getUid());
            transLog.setTransLogId(parentLogId);
            transLog.setTransTime(new Date());
            transLog.setTransType(TransType.USER_PAY.name());
            transLog.setDeductType(DeductType.MANUAL_REPAY.name());
            transLog.setBusinessType(req.getProductType());
            transLog.setAmount(enjoyPaySubmitBo.getActualRepayAmount());
            transLog.setIsPack(req.isPackRepayment());
            transLog.setRepayChannel(enjoyPaySubmitBo.getRepayMethod());
            transLog.setStatus(TransStatusEnum.REPAYMENT_UNKNOWN.name());
            transLog.setOrderDescrible(SYSTEM);
            if (configs.getRepayLogStatusSwitch() == 1) {
                pushTransLogWithReToLP(parentLogId, req.getDebitCardId(), submitResp, req.getProductType(), transLog);
            } else {
                pushTransLogWithReToLP(parentLogId, req.getDebitCardId(), null, req.getProductType(), transLog);
            }
            reResultRespList.add(submitResp);
            return buildAppWechatParams(submitResp);
        } catch (Exception e) {
            log.warn("调用repayEngine失败，uid:{}", req.getUid(), e);
        }
        return null;
    }


    /**
     * 推送给LP的流水消息-还款调用repayEngine
     *
     * @param transLogId
     */
    private void pushTransLogWithReToLP(String transLogId, String repayCardId, RepayApplySubmitResp
            repayApplySubmitResp, String businessType, TransLog transLog) {
    }

    public JSONObject buildAppWechatParams(RepayApplySubmitResp repayApplySubmitResp) {
        JSONObject json = null;
        Map<String, Object> extend = repayApplySubmitResp.getExtend();
        if (null != extend && null != extend.get(WECHAT_PARAMS)) {
            json = JSON.parseObject(extend.get(WECHAT_PARAMS).toString());
            if (null != json.get(EXTEND)) {
                Map<String, Object> wechatExtend = JSON.parseObject(json.get(EXTEND).toString(), Map.class);
                for (Map.Entry<String, Object> entry : wechatExtend.entrySet()) {
                    json.put(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        return json;
    }

    private RepayApplySubmitResp handleSubmitRepay(String uid, PreRepaySubmitBo debitSubmitBo, String parentLogId) {
        RepayApplySubmitResp repayApplySubmitResp;
        String repayLogId = UUID.randomUUID().toString();
        RepayApplySubmitReq repayApplySubmitReq = buildRepaySubmit(repayLogId, uid, debitSubmitBo.getPayInstrumentNo(), debitSubmitBo.getRepayOrderInfoList(), PayType.DEBIT_CARD);
        // 增加场景码
        repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
        repayApplySubmitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);
        List<String> planNos = Lists.newArrayList();
        debitSubmitBo.getRepayOrderInfoList().forEach(repayOrderInfo -> planNos.addAll(repayOrderInfo.getRepayList().stream().map(PreRepaySubmitBo.RepayPlanInfo::getStagePlanNo).distinct().collect(Collectors.toList())));

        ParameterThreadLocal.setUid(uid);

        RepayLog repayLog = new RepayLog();
        repayLog.setUid(uid);
        repayLog.setRepayLogId(repayLogId);
        repayLog.setParentLogId(parentLogId);
        repayLog.setRepayAmount(repayApplySubmitReq.getRepayAmount());
        repayLog.setRepayCardId(debitSubmitBo.getPayInstrumentNo());
        repayLog.setBusinessType(null != debitSubmitBo.getProductType() ? debitSubmitBo.getProductType() : debitSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getBusinessType).collect(Collectors.joining(",")));
        repayLog.setStatus(transferRepayLogStatus(repayApplySubmitResp));
        repayLog.setFailCause(repayApplySubmitResp.getDesc());
        repayLog.setExtend("");
        repayLog.setPlanNo(JSON.toJSONString(planNos));
        repayLog.setOrderNo(debitSubmitBo.getRepayOrderInfoList().stream().map(PreRepaySubmitBo.RepayOrderInfo::getOrderNo).collect(Collectors.joining(",")));
        repayLog.setIsPack(StringUtils.isNotEmpty(parentLogId));
        repayLog.setRepayChannel(RepayChannel.BANK.name());


        repayLogService.insertRepayLog(repayLog);
        return repayApplySubmitResp;
    }


}
