package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardInput;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.RepaymentTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.dto.QueryPlanListDto;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepayApplySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.delegator.CnchargeFeignDelegator;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.repository.IManualDeductionFlowRepository;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.querycard.AoCardService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.MathUtils;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.bo.DefaultDebitCardBo;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cncharge.common.bo.req.KeFuDeductLoanFeeReq;
import cn.caijiajia.cncharge.common.bo.req.KeFuLoanFeeReq;
import cn.caijiajia.cncharge.common.bo.resp.KeFuDeductLoanFeeResp;
import cn.caijiajia.cncharge.common.bo.resp.KeFuLoanFeeCardResp;
import cn.caijiajia.cncharge.common.bo.resp.KeFuLoanFeeOrderResp;
import cn.caijiajia.cncharge.feignclient.ChargeRpc;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.dto.StagePlanDto;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp.PlanRepayTrial;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.productconfig.common.constant.ChannelEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ManualDeductionRpcService {

    private static final Cache<String, CustomerResp> customerNoCache;
    private static final Cache<String, CustomerResp> customerUidCache;
    private static final Cache<String, UserApplyInfoResp> userInfoCache;
    private static final Cache<String, DefaultDebitCardResp> debitCardUidCache;
    /**
     * 资方默认卡
     */
    private static final Cache<String, DefaultDebitCardResp> fundsDebitCardUidAssetBankCache;
    private static final Cache<String, List<QueryCardOut>> allDebitCardUidCache;
    private static final Cache<String, CardVo> cardIdCache;
    private static final Cache<String, OrderInfoBo> stageOrderNoCache;
    private static final Cache<String, StagePlanDto> stagePlanNoCache;

    static {
        customerNoCache = CacheBuilder.newBuilder()
                .maximumSize(16)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(8).build();

        customerUidCache = CacheBuilder.newBuilder()
                .maximumSize(16)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(8).build();

        userInfoCache = CacheBuilder.newBuilder()
                .maximumSize(8)
                .expireAfterWrite(300, TimeUnit.SECONDS)
                .expireAfterAccess(300, TimeUnit.SECONDS)
                .initialCapacity(4).build();

        debitCardUidCache = CacheBuilder.newBuilder()
                .maximumSize(32)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(16).build();
        fundsDebitCardUidAssetBankCache = CacheBuilder.newBuilder()
                .maximumSize(32)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(16).build();
        allDebitCardUidCache = CacheBuilder.newBuilder()
                .maximumSize(32)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(16).build();

        cardIdCache = CacheBuilder.newBuilder()
                .maximumSize(16)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(8).build();

        stageOrderNoCache = CacheBuilder.newBuilder()
                .maximumSize(64)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(32).build();

        stagePlanNoCache = CacheBuilder.newBuilder()
                .maximumSize(128)
                .expireAfterWrite(600, TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(64).build();
    }

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IManualDeductionFlowRepository manualDeductionFlowRepository;

    @Autowired
    private AoCardService aoCardService;


    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private CnchargeFeignDelegator cnchargeFeignDelegator;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Autowired
    private ChargeRpc chargeRpc;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private CardCommonService cardCommonService;

    @Autowired
    private Configs configs;

    public CustomerResp getCustomerByCustomerNo(String customerNo) {

        // ~ Read from local cache
        CustomerResp customerResp = this.getCustomerByLocalCache(customerNo, customerNoCache);

        if (customerResp != null) {
            return customerResp;
        }

        // ~ Call the "loan" to get the customer by customerNo
        try {
            customerResp = loanRpcService.getByCustomerNo(customerNo);
        } catch (Exception exception) {
            log.warn("[CustomerRpc call failed]: Cannot get the customer by customerNo: {}", customerNo);
        }

        if (customerResp != null) {
            customerNoCache.put(customerNo, customerResp);
        }

        return customerResp;
    }

    public CustomerResp getCustomerByUid(String uid) {

        // ~ Read from local cache
        CustomerResp customerResp = this.getCustomerByLocalCache(uid, customerUidCache);

        if (customerResp != null) {
            return customerResp;
        }

        // ~ Call the "loan" to get the customer by uid
        try {
            customerResp = loanRpcService.getCustomerByUid(uid);
        } catch (Exception exception) {
            log.warn("[CustomerRpc call failed]: Cannot get the customer by uid: {}", uid);
        }

        if (customerResp != null) {
            customerUidCache.put(uid, customerResp);
        }

        return customerResp;
    }

    /*public DefaultDebitCardResp getDebitCardResp(String uid, String channel) {

        if (StringUtils.isBlank(uid)) {
            return null;
        }

        // ~ Read from local cache
        DefaultDebitCardResp debitCardResp = debitCardUidCache.getIfPresent(uid);

        if (debitCardResp != null) {
            return debitCardResp;
        }

        // ~ Call the "cardengine" to get the user's default debit card
        DefaultDebitCardQueryReq debitCardQueryReq = new DefaultDebitCardQueryReq();
        debitCardQueryReq.setUid(uid);
        debitCardQueryReq.setRequestSource(Constants.REQUEST_SOURCE);

        if (StringUtils.startsWithIgnoreCase(uid, Constants.BIZ_TYPE_JXD)) {
            debitCardQueryReq.setSystemNo(SystemNoCode.LANSHAN);
            debitCardQueryReq.setBizType(BizTypeCode.JXD);
        } else {
            cardCommonService.convertSystemNoAndBizType(channel, debitCardQueryReq);
        }

        try {
            debitCardResp = delegatorBuildService.fetchDefaultDebitCard(debitCardQueryReq);
        } catch (Exception exception) {
            log.warn("[SignDebitCardRpc call failed]: Cannot get the debit card by uid: {}", uid);
            debitCardResp = null;
        }

        if (debitCardResp != null) {
            debitCardUidCache.put(uid, debitCardResp);
        }

        return debitCardResp;
    }*/

    /**
     * 用户在不同资方下的默认借记卡
     *
     * @param uid
     * @param assetBank
     * @return
     */
    public DefaultDebitCardResp getFundsDebitCardResp(String uid, String assetBank, String channel) {

        if (StringUtils.isBlank(uid) ||
                (StringUtils.isBlank(assetBank) || (BankEnum.valueOf(assetBank) == null))) {
            return null;
        }

        String uidBankKey = String.join("-", uid, assetBank);
        // ~ Read from local cache
        DefaultDebitCardResp debitCardResp = fundsDebitCardUidAssetBankCache.getIfPresent(uidBankKey);

        if (debitCardResp != null) {
            return debitCardResp;
        }

        // ~ Call the "cardengine" to get the user's default debit card
        DefaultDebitCardQueryReq debitCardQueryReq = new DefaultDebitCardQueryReq();
        debitCardQueryReq.setUid(uid);
        debitCardQueryReq.setRequestSource(Constants.REQUEST_SOURCE);
        debitCardQueryReq.setAssetBank(BankEnum.valueOf(assetBank));

        if (StringUtils.startsWithIgnoreCase(uid, Constants.BIZ_TYPE_JXD)) {
            debitCardQueryReq.setSystemNo(SystemNoCode.LANSHAN);
            debitCardQueryReq.setBizType(BizTypeCode.JXD);
        } else {
            cardCommonService.convertSystemNoAndBizType(channel, debitCardQueryReq);

        }

        try {
            debitCardResp = delegatorBuildService.fetchDefaultDebitCard(debitCardQueryReq);
        } catch (Exception exception) {
            log.warn("[SignDebitCardRpc call failed]: Cannot get the debit card by uid: {}, assetBank: {}", uid, assetBank, exception);
            debitCardResp = null;
        }

        if (debitCardResp != null) {

            fundsDebitCardUidAssetBankCache.put(uidBankKey, debitCardResp);
        }

        return debitCardResp;
    }

    public List<QueryCardOut> getAllDebitCardResp(String uid, String assetBank, String channel, String businessType) {

        if (StringUtils.isBlank(uid)
                || StringUtils.isBlank(assetBank)
                || BankEnum.valueOf(assetBank) == null) {
            log.info("getAllDebitCardResp req is null");
            return null;
        }

        // ~ Call the "AoCardService" to get the user's all debit cards
        QueryCardInput queryCardInput = QueryCardInput.builder()
                .uid(uid)
                .assetBank(BankEnum.valueOf(assetBank))
                .channel(channel)
                .businessType(businessType)
//                .filterChannel(filterChannel)
                .build();

        List<QueryCardOut> allDebitCard = Collections.emptyList();
        try {
            allDebitCard = this.aoCardService.getAllDebitCard(queryCardInput);
        } catch (Exception exception) {
            log.warn("[AoCardService call failed]: Cannot get the debit card by uid: {}, assetBank: {}", uid, assetBank, exception);
        }

        log.debug("getAllDebitCardResp allDebitCard = {}", JSON.toJSONString(allDebitCard));
        return allDebitCard;
    }

    /**
     * <p>Get the card info by given card no. This
     * method will call the "card" to get the card info.</p>
     *
     * @param cardNo The card no that need query
     * @return {@link CardVo}
     */
    public CardVo getCardVoByCardNo(String cardNo) {

        // ~ Read from local cache
        CardVo cardVo = this.getCardVoByLocalCache(cardNo);

        if (cardVo != null) {
            return cardVo;
        }

        // ~ Call the "card" to get the card info
//        CardWrapper cardWrapper = cardFeignDelegator.getCardByCardNo(cardNo);
        CardWrapper cardWrapper = cardProxy.getCardByCardNo(cardNo, null, null);

        if (cardWrapper != null && (cardVo = cardWrapper.getCard()) != null) {
            cardIdCache.put(cardNo, cardVo);
        }

        return cardVo;
    }

    /**
     * <p>Get the card info by given card id. This
     * method will call the "card" to get the card info.</p>
     *
     * @param cardId The card id that need query
     * @return {@link CardVo}
     */
    public CardVo getCardVoByCardId(String cardId) {

        // ~ Read from local cache
        CardVo cardVo = this.getCardVoByLocalCache(cardId);

        if (cardVo != null) {
            return cardVo;
        }

        // ~ Call the "card" to get the card info
//        CardWrapper cardWrapper = cardFeignDelegator.getCardByCardId(cardId);
        CardWrapper cardWrapper = cardProxy.getCard(cardId);

        if (cardWrapper != null && (cardVo = cardWrapper.getCard()) != null) {
            cardIdCache.put(cardId, cardVo);
        }

        return cardVo;
    }

    /**
     * <p>Get the user's debit card No, if the <code>defaultDebitCard</code>
     * was given and it's not blank, it would be returned. If the default
     * debit card is empty, this method will call the "cardengine" to get
     * the user's default debit card in database.</p>
     *
     * @param uid                The user who needs to get the debit card.
     * @param defaultDebitCardNo The debit card No passed in the client, if it is
     *                           not empty, it will be used by default.
     * @return The user's debit card No, <code>null</code> will be return if the
     * uid was not given.
     */
    public String getDebitCardNo(String uid, String defaultDebitCardNo) {

        // ~ Return the debit card that given by client
        if (StringUtils.isNotBlank(defaultDebitCardNo)) {
            return defaultDebitCardNo;
        }

        DefaultDebitCardResp debitCardResp = cardCommonService.getDebitCardResp(uid, null);

        if (debitCardResp != null) {
            return debitCardResp.getCardNo();
        }

        return null;
    }

    public OrderInfoBo getStageOrder(String orderNo) {

        // ~ Read from local cache
        OrderInfoBo orderInfo = this.getOrderInfoByLocalCache(orderNo);

        if (orderInfo != null) {
            return orderInfo;
        }

        // ~ Call the "loan" to get the stage order info
        try {
            StageOrderResp stageOrderResp = loanRpcService.getStageOrder(orderNo);
            orderInfo = this.convertStageOrderRespToOrderInfo(stageOrderResp);
        } catch (Exception exception) {
            log.warn("[StageOrderRpc call failed]: Cannot get the stage order by orderNo: {}", orderNo);
        }

        if (orderInfo != null) {
            stageOrderNoCache.put(orderNo, orderInfo);
        }

        return orderInfo;
    }

    /**
     * <p>Get the stage order info by stage order No, this
     * method will call the "loan" system. And null will
     * be return if the order No is empty or invalid.</p>
     *
     * <p>Only use the order No, the "loan" system will
     * throw the exception, the uid is a required field.</p>
     *
     * @param orderNo The stage order No
     * @return {@link OrderInfoBo}
     */
    public OrderInfoBo getStageOrder(String orderNo, String uid) {

        // ~ Read from local cache
        OrderInfoBo orderInfo = this.getOrderInfoByLocalCache(orderNo);

        if (orderInfo != null) {
            return orderInfo;
        }

        // ~ Call the "loan" to get the stage order info
        GetStageOrdersReq getStageOrdersReq = GetStageOrdersReq.builder().uid(uid).orderNo(orderNo).build();
        GetStageOrdersResp orders = null;
        try {
            orders = loanRpcService.getOrders(getStageOrdersReq);
        } catch (Exception exception) {
            log.warn("[StageOrderRpc call failed]: Cannot get the stage order by uid: {} and orderNo: {}", uid, orderNo);
        }

        if (orders != null && CollectionUtils.isNotEmpty(orders.getOrderInfoList())) {
            OrderInfo orderInfoFromLoan = orders.getOrderInfoList().get(0);
            orderInfo = this.modelMapper.map(orderInfoFromLoan, OrderInfoBo.class);
        }

        return orderInfo;
    }

    public UserApplyInfoResp getUserInfo(String uid) {

        if (StringUtils.isBlank(uid)) {
            return null;
        }

        // ~ Read from local cache
        UserApplyInfoResp userApplyInfo = userInfoCache.getIfPresent(uid);

        // ~ Read by RPC
        if (userApplyInfo == null) {

            try {
                UserApplyInfoReq req = UserApplyInfoReq.builder()
                        .uid(uid)
                        .build();
                List<UserApplyInfoResp> userApplyInfoResps = personasFeignClientProxy.getUserApplyInfo(req);
                if (CollectionUtils.isEmpty(userApplyInfoResps)) {
                    throw new CjjClientException(12001, "根据uid获取不到用户信息");
                }
                userApplyInfo = userApplyInfoResps.get(0);
            } catch (Exception exception) {
                log.warn("[UserApplyInfoRpc call failed]: Cannot get the user info by uid: {}", uid);
            }
        }

        if (userApplyInfo != null) {
            userInfoCache.put(uid, userApplyInfo);
        }

        return userApplyInfo;
    }

    public String getUidByTrialInputItems(RepaymentTrialInput repaymentTrialInput) {

        if (repaymentTrialInput == null) {
            return null;
        }

        String uid = null;
        // 身份证号被脱敏，不建议再使用
        String identificationNo = repaymentTrialInput.getIdentificationNo();
        String mobile = repaymentTrialInput.getMobile();

        if (StringUtils.isNotBlank(identificationNo) || StringUtils.isNotBlank(mobile)) {

            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().mobile(repaymentTrialInput.getMobile())
                    .idCard(repaymentTrialInput.getIdentificationNo()).build();
            try {
                uid = workOrderCommonService.getUidWithPersonas(userApplyInfoReq);
            } catch (Exception exception) {
                log.warn("[UserApplyInfoRpc call failed]: Cannot get the user info by: {}", JSON.toJSONString(userApplyInfoReq));
                throw exception;
            }
        }
        String customerNo = repaymentTrialInput.getCustomerNo();
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(customerNo)) {
            CustomerResp customerResp = this.getCustomerByCustomerNo(customerNo);
            uid = (customerResp == null ? null : customerResp.getUid());
        }

        return uid;
    }

    public StagePlanDto getStagePlan(String uid, String stagePlanNo) {

        if (StringUtils.isBlank(stagePlanNo)) {
            return null;
        }

        // ~ Read from local cache
        StagePlanDto stagePlanDto = stagePlanNoCache.getIfPresent(stagePlanNo);

        // ~ Read by RPC
        if (stagePlanDto == null) {

            QueryPlanListDto queryPlanListDto = new QueryPlanListDto();
            queryPlanListDto.setUid(uid);
            queryPlanListDto.setPlanNoList(Lists.newArrayList(stagePlanNo));
            List<StagePlanDto> stagePlanList = Lists.newArrayList();

            try {
//                stagePlanList = stagePlanRpcService.getStagePlanList(queryPlanListDto, this.stageOrderRpc.getHttpClient());
//                stagePlanList = loanFeignDelegator.getPlanInfo(queryPlanListDto);
                QueryPlanListReq queryPlanListReq = transToQueryPlanListReq(queryPlanListDto);
                List<StagePlanResp> stagePlanResps = loanOrderFeignClientProxy.getPlanInfo(queryPlanListReq);
                for (StagePlanResp v : stagePlanResps) {
                    StagePlanDto planDto = new StagePlanDto();
                    BeanUtils.copyProperties(v, planDto);
                    stagePlanList.add(planDto);
                }

            } catch (Exception exception) {
                log.warn("[StagePlanRpcService call failed]: Cannot get the stage plan by uid: {} and stagePlanNo: {}",
                        uid, stagePlanNo);
            }

            if (CollectionUtils.isNotEmpty(stagePlanList)) {
                List<StagePlanDto> stagePlanListFilter = stagePlanList.stream()
                        .filter(plan -> stagePlanNo.equals(plan.getStagePlanNo())).collect(Collectors.toList());

                stagePlanDto = CollectionUtils.isEmpty(stagePlanListFilter) ? null : stagePlanListFilter.get(0);
            }

            if (stagePlanDto != null) {
                stagePlanNoCache.put(stagePlanNo, stagePlanDto);
            }
        }

        return stagePlanDto;
    }

    private QueryPlanListReq transToQueryPlanListReq(QueryPlanListDto queryPlanListDto) {
        QueryPlanListReq queryPlanListReq = new QueryPlanListReq();
        BeanUtils.copyProperties(queryPlanListDto, queryPlanListReq);
        return queryPlanListReq;
    }

    // --------------------
    // Service
    // --------------------

    public List<CardBo> wrapperCardBoList(DefaultDebitCardBo defaultDebitCardBo) {

        List<CardBo> cardBoList = Lists.newArrayListWithExpectedSize(1);

        if (defaultDebitCardBo == null) {
            return cardBoList;
        }

        CardBo cardBo = this.modelMapper.map(defaultDebitCardBo, CardBo.class);
        cardBo.setBankName(defaultDebitCardBo.getCardBankName());
        cardBoList.add(cardBo);

        return cardBoList;
    }

    public List<CardBo> wrapperAllDebitCards(List<QueryCardOut> allDebitCards) {

        if (allDebitCards == null) {

            return Collections.emptyList();
        }

        List<CardBo> cardBos = new ArrayList<>();
        for (QueryCardOut debitCard : allDebitCards) {
            CardBo cardBo = new CardBo();
            cardBo.setCardId(debitCard.getCardId());
            cardBo.setBankCode(debitCard.getBankCode());
            cardBo.setBankName(debitCard.getBankName());
            cardBo.setCardNo(debitCard.getCardNo());
            cardBo.setDefault(debitCard.getIsDefault());

            cardBos.add(cardBo);
        }
        return cardBos;

//        return allDebitCards.stream()
//                .map((QueryCardOut queryCardOut) -> this.modelMapper.map(queryCardOut, CardBo.class))
//                .collect(Collectors.toList());

    }

    /**
     * Create a new instance of {@link ManualDeductionFlow} with
     * some initiated fields.
     */
    public ManualDeductionFlow newManualDeductionFlow() {

        ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
        Date now = new Date();
        manualDeductionFlow.setCreatedAt(now);
        manualDeductionFlow.setUpdatedAt(now);
        manualDeductionFlow.setStatus(Constants.Status.PROCESSING);
        manualDeductionFlow.setStatusDesc("当前人工扣款请求已提交");

        return manualDeductionFlow;
    }

    /**
     * <p>Call the "loan" system to get the order info list,
     * and reorganized them as the stagePlanNo <=> OrderInfoBo
     * format. To reduce the number of the caller loops.</p>
     *
     * <p>The format of the response map just like this:
     * <pre>
     * {
     *   "stagePlanNo1": {
     *     // orderInfo1   -----------
     *   },                           |__ The same one OrderInfo
     *   "stagePlanNo2": {            |
     *     // orderInfo1   -----------
     *   },
     *   "stagePlanNo3": {
     *     // orderInfo2
     *   },
     *   // ...
     * }
     * </pre></p>
     *
     * @param stageOrdersReq  The parameter that the StageOrderRpc needed
     * @param orderFilterItem Contains the fields that used to filter the orders
     * @return The mapping of stagePlanNo and the order it belongs to
     */
    public Map<String, OrderInfo> getOrderInfoMap(GetStageOrdersReq stageOrdersReq, OrderFilterItem orderFilterItem) {

        List<OrderInfo> orderInfoList;

        // ~ 获取订单列表
        try {
            GetStageOrdersResp orders = loanRpcService.getOrders(stageOrdersReq);
            orderInfoList = orders.getOrderInfoList();
        } catch (Exception exception) {
            orderInfoList = Collections.emptyList();
        }

        // ~ 对订单列表进行过滤
        List<OrderInfo> orderInfoListFilter = orderInfoList.stream().filter(orderInfo -> {

            // ~ When the filter item is null, needn't execute the filter process
            if (orderFilterItem == null) {
                return true;
            }

            // Filter by bank field
            if (this.validateNonNecessaryField(orderInfo.getBank(), ChannelEnum.FOCUS_LOAN_CORE.toString())) {
                return false;
            }

            // Filter by exceed status
            if ((!Constants.ALL.equals(orderFilterItem.getExceedStatus())) &&
                    (!this.validateNonNecessaryField(orderFilterItem.getExceedStatus(), orderInfo.getExceedStatus()))) {
                return false;
            }

            // Filter by bill date (only the order belongs to enjoy pay)
            if (this.isEnjoyPayOrder(orderInfo) &&
                    (!this.validateNonNecessaryField(orderFilterItem.getBillDate(), orderInfo.getLendTime()))) {
                return false;
            }

            // ~ Filter by plan info list
            List<OrderInfo.PlanInfo> planInfoList = this.filterPlanInfoList(orderInfo.getPlanInfoList(), orderFilterItem);
            if (CollectionUtils.isEmpty(planInfoList)) {
                return false;
            }
            orderInfo.setPlanInfoList(planInfoList);
            return true;
        }).collect(Collectors.toList());

        // ~ 将订单列表转换为 stagePlanNo <=> orderInfo 的 map
        return this.reduceOrderInfoMap(orderInfoListFilter);
    }

    /**
     * Reorganized the orderInfoList as the stagePlanNo
     * <=> OrderInfo format. To reduce the number of
     * the caller loops.
     */
    private Map<String, OrderInfo> reduceOrderInfoMap(final List<OrderInfo> orderInfoList) {

        final Map<String, OrderInfo> orderInfoMap = Maps.newHashMap();

        orderInfoList.forEach(orderInfo -> {
            List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();

            if (CollectionUtils.isNotEmpty(planInfoList)) {

                for (OrderInfo.PlanInfo planInfo : planInfoList) {
                    final String key = planInfo.getStagePlanNo();
                    orderInfoMap.put(key, orderInfo);
                }
            }
        });

        return orderInfoMap;
    }


    /**
     * <p>Filter the plan info list, only keep the plans that
     * matched some the rules.</p>
     *
     * @param planInfoList The plan info list that need filtered.
     * @return Filtered plan info list.
     */
    private List<OrderInfo.PlanInfo> filterPlanInfoList(
            List<OrderInfo.PlanInfo> planInfoList, final OrderFilterItem orderFilterItem) {

        if (CollectionUtils.isEmpty(planInfoList)) {
            return Collections.emptyList();
        }

        return planInfoList.stream().filter(planInfo -> {

            boolean needKeepPlan = true;

            // ~ Whether need filter by client parameters
            if (orderFilterItem != null) {
                Date trialDate = DateUtil.convert2Date(orderFilterItem.getTrialDate(), Constants.DATE_FORMAT_SHORT);

                // Filter by trial date
                if (Constants.TRIAL_TYPE_REPAY.equals(orderFilterItem.getCalType()) && trialDate != null) {
                    Date repaymentDate = planInfo.getRepaymentDate();

                    if (repaymentDate != null && (repaymentDate.getTime() > trialDate.getTime())) {
                        needKeepPlan = false;
                    }
                }
            }

            // Filter by plan status
            if (!Constants.ORDER_STATUS_LENDING.equals(planInfo.getLendStatus())) {
                needKeepPlan = false;
            }

            // ~ Keep current stage plan
            return needKeepPlan;

        }).collect(Collectors.toList());
    }

    private List<OrdersInfo.PlanInfo> filterPlanInfoListNew(
            List<OrdersInfo.PlanInfo> planInfoList, final RepaymentTrialInput repaymentTrialInput) {

        if (CollectionUtils.isEmpty(planInfoList)) {
            return Collections.emptyList();
        }

        return planInfoList.stream().filter(planInfo -> {
            boolean needKeepPlan = true;

            if (repaymentTrialInput != null) {
                Date trialDate = DateUtil.convert2Date(repaymentTrialInput.getTrialDate(), Constants.DATE_FORMAT_SHORT);

                if (Constants.TRIAL_TYPE_REPAY.equals(repaymentTrialInput.getCalType()) && trialDate != null) {
                    Date repaymentDate = planInfo.getRepaymentDate();

                    if (repaymentDate != null && (repaymentDate.getTime() > trialDate.getTime())) {
                        needKeepPlan = false;
                    }
                }
            }

            return needKeepPlan;

        }).collect(Collectors.toList());
    }

    /**
     * 将给定的客户信息与卡信息添加到给定的试算结果构建器中。
     */
    public void appendToBuilder(RepaymentTrialOutput.RepaymentTrialOutputBuilder builder,
                                CustomerResp customerResp, DefaultDebitCardResp debitCardResp) {

        if (builder == null) {
            return;
        }

        if (customerResp != null) {
            builder
                    .customerNo(customerResp.getCustomerNo())
                    .identificationNo(workOrderCommonService.desensitization(customerResp.getIdentificationNo(), TuominEnum.IDCARD))
                    .mobile(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE))
                    .name(customerResp.getName());
        }

        if (debitCardResp != null) {
            builder
                    .defaultDebitCardId(debitCardResp.getCardId())
                    .defaultDebitCardNo(workOrderCommonService.desensitization(debitCardResp.getCardNo(), TuominEnum.CARD_NO));
        }
    }

    /**
     * 将 repayengine 需要的扣款参数（扣款卡信息）补全，并将其添加到
     * tradeorder 的扣款参数构建器中。
     *
     * @param tradeSubmitReqBuilder      tradeorder 扣款参数构建器
     * @param repayApplySubmitReqBuilder repayengine 扣款参数构建器
     * @param manualDeductionInput       扣款传入的客户端参数，根据这些参数获取扣款卡信息
     * @param forBill                    当前请求是否是账单维度相关的请求，账单需要一些特殊逻辑
     */
    public void appendPayItemListToBuilder(TradeSubmitReq.TradeSubmitReqBuilder tradeSubmitReqBuilder,
                                           RepayApplySubmitReq.RepayApplySubmitReqBuilder repayApplySubmitReqBuilder,
                                           ManualDeductionInput manualDeductionInput, boolean forBill) {

        if (tradeSubmitReqBuilder == null || repayApplySubmitReqBuilder == null || manualDeductionInput == null) {
            return;
        }

        // ~ 查询扣款卡的卡号
        String cardNo = manualDeductionInput.getDeductCardId();
        String uid = manualDeductionInput.getUid();
        Integer payAmount = manualDeductionInput.getDeductAmount();

        if (StringUtils.isBlank(cardNo)) {
            cardNo = this.getDebitCardNo(uid, manualDeductionInput.getDeductCardId());
            if (StringUtils.isBlank(cardNo)) {
                throw new CjjClientException(422, Constants.Error.Client.INVALID_CARD_INFO);
            }
        }

        // ~ 构建支付信息列表，将支付信息存入 repayApplySubmitReqBuilder
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayListWithExpectedSize(1);
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayInstrumentNo(cardNo);
        payItem.setPayAmount(payAmount);
        payItemList.add(payItem);

        repayApplySubmitReqBuilder.payItemList(payItemList);
        RepayApplySubmitReq repayApplySubmitReq = repayApplySubmitReqBuilder.build();

        // ~ 将 repayApplySubmitReqBuilder 存入到 tradeSubmitReqBuilder
        if (forBill) {
            // 账单扣款不允许携带 stagePlanItemList 参数
            repayApplySubmitReq.setStagePlanItemList(null);
        }
        tradeSubmitReqBuilder.tradeInfo(JSON.toJSONString(repayApplySubmitReq))
                .cardId(payItem.getPayInstrumentNo());
    }

    /**
     * <p>Calculate the fees of the current order, which
     * will be recalculated by the stage plan.</p>
     *
     * @param orderInfo          Current order which need to be calculated.
     * @param planRepayTrialList The stage plan list of current order
     *                           that need to trial.
     * @return Returns the current {@link OrderInfoBo}, where the
     * fees hav been updated.
     */
    public OrderInfoBo calcOrder(final OrderInfoBo orderInfo, List<PlanRepayTrial> planRepayTrialList) {
        // 使用试算后的分期
        orderInfo.setPlanInfoList(null);

        if (orderInfo == null || StringUtils.isBlank(orderInfo.getOrderNo()) ||
                CollectionUtils.isEmpty(planRepayTrialList)) {
            return null;
        }

        // ~ Record the total fees
        orderInfo.setLeftAmount(0);
        orderInfo.setLeftPrincipal(0);
        orderInfo.setLeftFee(0);
        orderInfo.setLeftWarrantyFee(0);
        orderInfo.setLeftEarlySettleFee(0);
        orderInfo.setLeftLateFee(0);
        orderInfo.setLeftInterest(0);
        orderInfo.setMerchantFee(0);

        planRepayTrialList.stream()
                // Make sure that the current stage plan belongs to the current order
                .filter(planRepayTrial -> orderInfo.getOrderNo().equals(planRepayTrial.getStageOrderNo()))
                .forEach(planRepayTrial -> {

                    // Update the order left amount
                    orderInfo.setLeftAmount(
                            MathUtils.sum(orderInfo.getLeftAmount(), planRepayTrial.getAmount()));

                    // Update the order principal
                    orderInfo.setLeftPrincipal(
                            MathUtils.sum(orderInfo.getLeftPrincipal(), planRepayTrial.getPrincipal()));

                    // Update the order left fee
                    orderInfo.setLeftFee(
                            MathUtils.sum(orderInfo.getLeftFee(), planRepayTrial.getFee()));

                    // Update the order warranty fee
                    orderInfo.setLeftWarrantyFee(
                            MathUtils.sum(orderInfo.getLeftWarrantyFee(), planRepayTrial.getWarrantyFee()));

                    // Update the order early settle fee
                    orderInfo.setLeftEarlySettleFee(
                            MathUtils.sum(orderInfo.getLeftEarlySettleFee(), planRepayTrial.getEarlySettleFee()));

                    // Update the order left late fee
                    orderInfo.setLeftLateFee(
                            MathUtils.sum(orderInfo.getLeftLateFee(), planRepayTrial.getLateFee()));

                    // Update the order interest
                    orderInfo.setLeftInterest(
                            MathUtils.sum(orderInfo.getLeftInterest(), planRepayTrial.getInterest()));

                    // Update the order merchant fee
                    orderInfo.setMerchantFee(
                            MathUtils.sum(orderInfo.getMerchantFee(), planRepayTrial.getMerchantFee()));

                    // Calculate the stage plan list to orderInfo's planInfoList
                    this.calcStagePlanList(orderInfo, planRepayTrial);

                    // Calculate the total (小计)
                    orderInfo.setTotal(MathUtils.sum(
                            orderInfo.getLeftPrincipal(), orderInfo.getLeftFee(), orderInfo.getLeftWarrantyFee(),
                            orderInfo.getLeftEarlySettleFee(), orderInfo.getLeftLateFee(), orderInfo.getLeftInterest()));
                });

        // Adapt to the different business type
        orderInfo.setRepaymentType(this.isAnyPayOrder(orderInfo) ?
                RepaymentTypeEnum.REPAYMENT_ANY_PAY.getDesc() : RepaymentTypeEnum.REPAYMENT_STAGE.getDesc());

        return orderInfo;
    }

    /**
     * <p>This method will be called when the status of the manual
     * deduction flow would be updated. Validate whether the new
     * coming status could cover the current record status.</p>
     *
     * @param sourceStatusKey Current status
     * @param newStatusKey    New coming status
     * @return Whether this status update valid
     */
    public boolean validateStatus(String sourceStatusKey, String newStatusKey) {

        if (StringUtils.isBlank(sourceStatusKey) || StringUtils.isBlank(newStatusKey)) {
            return false;
        }

        Map<String, Constants.Status.StatusDetail> statusDetailMap = Constants.Status.getStatusDetailMap();
        final Constants.Status.StatusDetail sourceStatus = statusDetailMap.get(sourceStatusKey);
        final Constants.Status.StatusDetail newStatus = statusDetailMap.get(newStatusKey);

        if (sourceStatus == null || newStatus == null) {
            return false;
        }

        // ~ 如果当前已是终态，则此次状态在更新无效
        if (sourceStatus.isFinalStatus()) {
            return false;
        }

        // ~ 根据目标状态与当前状态的 index 大小判断
        return newStatus.getIndex() > sourceStatus.getIndex();
    }

    /**
     * 返回当前订单是否是上海银行订单
     */
    public boolean isShanghaiBankOrder(OrderInfo orderInfo) {

        return BankEnum.BOSC_V2.name().equals(orderInfo == null ? null : orderInfo.getBank());
    }

    /**
     * 返回当前订单是否是还享花订单
     */
    public boolean isEnjoyPayOrder(OrderInfo orderInfo) {

        return adFunctions.isBillOrder(orderInfo == null ? null : orderInfo.getBusinessType());
    }

    /**
     * 返回当前订单是否是还享花订单
     */
    public boolean isEnjoyPayOrderNew(OrdersInfo ordersInfo) {
        return adFunctions.isBillOrder(ordersInfo == null ? null : ordersInfo.getBusinessType());
    }

    /**
     * 返回当前订单是否是随借随还订单
     */
    public boolean isAnyPayOrder(OrderInfo orderInfo) {

        return ProductEnum.ANY_REPAY.name().equals(orderInfo == null ? null : orderInfo.getProduct());
    }

    /**
     * 通过给定的信息获取一个 {@link ManualDeductionFlow} 记录，
     * 并返回其状态是否是最终状态。
     */
    public boolean isFinalStatus(String uid, String orderNo) {

        if (StringUtils.isAnyBlank(uid, orderNo)) {
            throw new CjjServerException(500, "订单数据不完整");
        }

        List<ManualDeductionFlow> manualDeductionFlowList =
                this.manualDeductionFlowRepository.listByUidAndOrderNo(uid, orderNo);
        if (CollectionUtils.isEmpty(manualDeductionFlowList)) {
            return true;
        }

        for (ManualDeductionFlow manualDeductionFlow : manualDeductionFlowList) {
            if (Constants.CHARGE_LANSHAN.equals(manualDeductionFlow.getDeductItemType())) {
                continue;
            }
            Map<String, Constants.Status.StatusDetail> statusDetailMap = Constants.Status.getStatusDetailMap();
            final Constants.Status.StatusDetail status = statusDetailMap.get(manualDeductionFlow.getStatus());

            if (status == null) {
                continue;   // Dirty data, skip it
            }

            if (!status.isFinalStatus()) {
                return false;
            }
        }

        return true;
    }

    /**
     * 对分期列表进行分摊处理，将扣款总金额按顺序逐个分摊到每个分期，
     * 保证每个分期的扣款金额汇总后不会超过本次扣款总金额。对于分摊
     * 完总金额后未被分摊到的分期，应该切掉它们，不向下游系统提交。
     *
     * @param stagePlanItemList 待还款分期列表，分摊后的分期列表是其子集
     * @param deductAmount      本次扣款总金额
     */
    public List<RepayApplySubmitReq.StagePlanItem> allocateStagePlanList(
            List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList, Integer deductAmount) {

        int allocateTotalAmount = deductAmount;
        List<RepayApplySubmitReq.StagePlanItem> allocateStagePlanItemList = Lists.newArrayList();

        for (RepayApplySubmitReq.StagePlanItem stagePlanItem : stagePlanItemList) {
            Integer stagePlanAmount = stagePlanItem.getAmount();
            if (allocateTotalAmount > stagePlanAmount) {
                // 分摊的金额足够摊付当前分期的应还金额，不必对分期金额修改
                allocateTotalAmount -= stagePlanAmount;
                allocateStagePlanItemList.add(stagePlanItem);
            } else {
                // 分摊的金额不足支付当前分期，将剩余的分摊金额全部给到当前分期，终止分摊
                stagePlanItem.setAmount(allocateTotalAmount);
                allocateStagePlanItemList.add(stagePlanItem);
                break;
            }
        }

        return allocateStagePlanItemList;
    }

    public KeFuLoanFeeOrderResp getLoanFeeTrailList(String orderNo, String uid) {
        KeFuLoanFeeOrderResp resp = chargeRpc.getLoanFeeOrder(KeFuLoanFeeReq.builder()
                .orderNo(orderNo)
                .userId(uid)
                .build());

//        KeFuLoanFeeOrderResp resp = cnchargeFeignDelegator.keFuGetLoanFeeOrder(KeFuLoanFeeReq.builder()
//                .orderNo(orderNo)
//                .userId(uid).build());
        log.info("chargeRpc call getLoanFeeTrailList resp: {}", resp);
        return resp;
    }

    public List<CardBo> getLoanFeeCardList(String uid, String orderNo) {
        KeFuLoanFeeReq.builder()
                .userId(uid)
                .orderNo(orderNo)
                .build();
//        List<KeFuLoanFeeCardResp> keFuLoanFeeCardResps = cnchargeFeignDelegator.keFuGetLoanFeeCards(KeFuLoanFeeReq.builder()
//                .userId(uid)
//                .orderNo(orderNo)
//                .build());
        List<KeFuLoanFeeCardResp> keFuLoanFeeCardResps = chargeRpc.getLoanFeeCards(KeFuLoanFeeReq.builder()
                .userId(uid)
                .orderNo(orderNo)
                .build());

        List<CardBo> cardBos = keFuLoanFeeCardResps == null ? null : keFuLoanFeeCardResps.stream().map(item -> {
            CardBo cardBo = new CardBo();
            cardBo.setCardId(item.getCardId());
            cardBo.setCardNo(item.getCardNo());
            cardBo.setDefault(item.getIsDefault());
            return cardBo;
        }).collect(Collectors.toList());
        return cardBos;

    }

    public String loanFeeManualDeduction(ManualDeductionInput input) {
        List<Integer> stageNos = input.getManualFeeInfos().stream().map(ManualFeeInfo::getStage).collect(Collectors.toList());
        String bizSerial = AccountingOperationUtil.createSeqNo();
//        KeFuDeductLoanFeeResp resp = cnchargeFeignDelegator.keFuDeductLoanFee(KeFuDeductLoanFeeReq.builder()
//                .userId(input.getUid()).orderNo(input.getOrderNo())
//                .cardId(input.getDeductCardId()).bizSerial(bizSerial)
////                .loanFee(input.getDeductAmount()).build());
//        KeFuDeductLoanFeeResp resp = chargeRpc.deductLoanFeePay(KeFuDeductLoanFeeReq.builder()
//                .userId(input.getUid()).orderNo(input.getOrderNo())
//                .cardId(input.getDeductCardId()).bizSerial(bizSerial)
//                .loanFee(input.getDeductAmount()).build());
        KeFuDeductLoanFeeResp resp = cnchargeFeignDelegator.keFuDeductLoanFee(KeFuDeductLoanFeeReq.builder()
                .userId(input.getUid())
                .orderNo(input.getOrderNo())
                .cardId(input.getDeductCardId())
                .bizSerial(bizSerial)
                .stageNos(stageNos)
                .loanFee(input.getDeductAmount())
                .build());
        if (!Constants.Status.SUCCESS.equals(resp.getResult())) {
            throw new CjjClientException(9999, resp.getMessage());
        }
        return bizSerial;
    }

    // --------------------
    // Private
    // --------------------

    private CustomerResp getCustomerByLocalCache(String id, Cache<String, CustomerResp> localCache) {

        if (StringUtils.isBlank(id)) {
            return null;
        }

        // ~ Read from local cache
        return localCache.getIfPresent(id);
    }

    private OrderInfoBo getOrderInfoByLocalCache(String orderNo) {

        if (StringUtils.isBlank(orderNo)) {
            return null;
        }

        // ~ Read from local cache
        return stageOrderNoCache.getIfPresent(orderNo);
    }

    private CardVo getCardVoByLocalCache(String cardIdOrCardNo) {

        if (StringUtils.isBlank(cardIdOrCardNo)) {
            return null;
        }

        // ~ Read from local cache
        return cardIdCache.getIfPresent(cardIdOrCardNo);
    }

    private OrderInfoBo convertStageOrderRespToOrderInfo(StageOrderResp stageOderResp) {

        if (stageOderResp == null) {
            return null;
        }

        return this.modelMapper.map(stageOderResp, OrderInfoBo.class);
    }

    /**
     * <p>Validate the non necessary field, true will be return if
     * the param was not given. If the param was given, it will be
     * compared with the actual value, and return the result.</p>
     *
     * @param param  Input parameter value
     * @param actual Actually value
     * @return Whether the actually value is valid.
     */
    private boolean validateNonNecessaryField(String param, Object actual) {

        // ~ If the parameter is empty, return true means this field needn't validate
        if (StringUtils.isBlank(param)) {
            return true;
        }

        // ~ If the parameter is not empty but the actual value is null, return false
        if (actual == null) {
            return false;
        }

        // ~ When the actual value is a String, it need equals to the parameter
        if (actual instanceof String) {
            return StringUtils.equals(param, (String) actual);
        }
        // ~ When the actual value is a Date, it need lessOrEquals to the parameter
        else if (actual instanceof Date) {
            Date paramDate = DateUtil.convert2Date(param, Constants.DATE_FORMAT_SHORT);
            Date actualDate = (Date) actual;

            return (paramDate == null) || (actualDate.getTime() <= paramDate.getTime());
        }

        return true;
    }

    /**
     * 根据试算的结果，拼装页面需要的分期计划详情参数
     * 先清空分期信息
     */
    private void calcStagePlanList(final OrderInfoBo orderInfo, final PlanRepayTrial planRepayTrial) {
        List<OrderInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
        if (CollectionUtils.isEmpty(orderInfo.getPlanInfoList())) {
            planInfoList = Lists.newArrayList();
        }

        OrderInfoBo.PlanInfoBo planInfoBo = orderInfo.new PlanInfoBo();
        this.modelMapper.map(planRepayTrial, planInfoBo);

        // ~ Match the different business type
        planInfoBo.setRepaymentType(this.isAnyPayOrder(orderInfo) ?
                RepaymentTypeEnum.REPAYMENT_ANY_PAY.getDesc() : RepaymentTypeEnum.REPAYMENT_STAGE.getDesc());

        // ~ Mapping the different name fields
        planInfoBo.setAmount(MathUtils.toInt(planRepayTrial.getTotalAmount()));
        planInfoBo.setLeftAmount(MathUtils.toInt(planRepayTrial.getAmount()));
        planInfoBo.setLeftPrincipal(MathUtils.toInt(planRepayTrial.getPrincipal()));
        planInfoBo.setLeftFee(MathUtils.toInt(planRepayTrial.getFee()));
        planInfoBo.setLeftWarrantyFee(MathUtils.toInt(planRepayTrial.getWarrantyFee()));
        planInfoBo.setLeftLateFee(MathUtils.toInt(planRepayTrial.getLateFee()));
        planInfoBo.setLeftInterest(MathUtils.toInt(planRepayTrial.getInterest()));
        planInfoBo.setLeftEarlySettleFee(MathUtils.toInt(planRepayTrial.getEarlySettleFee()));

        // ~ Calculate the repayment date
        StagePlanDto stagePlan = this.getStagePlan(orderInfo.getUid(), planInfoBo.getStagePlanNo());
        if (stagePlan != null) {
            planInfoBo.setRepaymentDate(stagePlan.getRepaymentDate());
            planInfoBo.setLendStatus(stagePlan.getStatus());
        }

        // ~ Calculate the total (小计)
        planInfoBo.setTotal(MathUtils.sum(planInfoBo.getLeftPrincipal(), planInfoBo.getLeftFee(),
                planInfoBo.getLeftWarrantyFee(), planInfoBo.getLeftLateFee(), planInfoBo.getLeftInterest()));

        planInfoList.add(planInfoBo);
        orderInfo.setPlanInfoList(planInfoList);
    }

    public List<OrdersInfo> filterOrder(List<OrdersInfo> ordersInfos, RepaymentTrialInput repaymentTrialInput) {
        return ordersInfos.stream().filter(ordersInfo -> {
            if (StringUtils.equals(ordersInfo.getBank(), ChannelEnum.FOCUS_LOAN_CORE.toString())) {
                return false;
            }

            if (Constants.ALL.equals(repaymentTrialInput.getExceedStatus())) {

            }
            if (!Constants.ALL.equals(repaymentTrialInput.getExceedStatus())) {
                if (!Constants.EXCEED.equals(repaymentTrialInput.getExceedStatus()) &&
                        (!StringUtils.equals(repaymentTrialInput.getExceedStatus(), ordersInfo.getExceedStatus()))) {
                    return false;
                }
                if (Constants.EXCEED.equals(repaymentTrialInput.getExceedStatus()) && StringUtils.equals(repaymentTrialInput.getExceedStatus(), Constants.M0)) {
                    return false;
                }
            }

            if (this.isEnjoyPayOrderNew(ordersInfo) &&
                    (!this.validateNonNecessaryField(repaymentTrialInput.getBillDate(), ordersInfo.getCreatedAt()))) {
                return false;
            }

            List<OrdersInfo.PlanInfo> planInfoList = this.filterPlanInfoListNew(ordersInfo.getPlanInfoList(), repaymentTrialInput);
            if (CollectionUtils.isEmpty(planInfoList)) {
                return false;
            }
            ordersInfo.setPlanInfoList(planInfoList);
            return true;
        }).collect(Collectors.toList());

    }
}
