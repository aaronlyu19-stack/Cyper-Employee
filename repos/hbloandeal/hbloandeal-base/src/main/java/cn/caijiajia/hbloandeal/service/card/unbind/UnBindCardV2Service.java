package cn.caijiajia.hbloandeal.service.card.unbind;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.*;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.common.bo.SupportBankNameBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.DefaultDebitCardService;
import cn.caijiajia.hbloandeal.service.card.h5.H5CardSupportService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.CreditCardPaymentConstants;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.req.view.PendingPlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.UnSettleStageOrderResp;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.view.PendingPlanQueryResp;
import cn.caijiajia.tradeorder.common.resp.view.dom.StageOrderDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午4:04 2018/1/31
 * @Description:
 */
@Slf4j
@Service
public class UnBindCardV2Service implements ApplicationContextAware {

    //paymentengine hbCode 解绑卡成功响应码
    public static final Integer UNBIND_SUCCESS_PAYMENTENGINE_CODE = 108000000;

    //默认异常key
    public static final String DEFAULT_EXCEPTION_KEY = "default";

    private ApplicationContext applicationContext;

    @Autowired
    private DefaultDebitCardService defaultDebitCardService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private TradeViewFeignClient tradeViewFeignClient;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private H5CardSupportService h5CardSupportService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Autowired
    private UnBindCardFeignClient unBindCardFeignClient;

    @Autowired
    private CardManageService cardManageService;


    private static final String OUTER_ASSET_HAVE_DEFAULT_CARD = "outerAssetHaveDefaultCard";

    private static final String OUTER_ASSET_NOT_HAVE_DEFAULT_CARD = "outerAssetNotHaveDefaultCard";

    private static final String INNER_ASSET_HAVE_DEFAULT_CARD = "innerAssetHaveDefaultCard";

    private static final String INNER_ASSET_NOT_HAVE_DEFAULT_CARD = "innerAssetNotHaveDefaultCard";

    /**
     * 解绑信用卡和储蓄卡
     *
     * @param cardUnBindBo 请求解绑卡Bo
     * @param key          场景key
     * @return 解绑结果
     */
    public CardUnBindResultBo unBindCard(CardUnBindBo cardUnBindBo, String key) throws Exception {

        CardUnBindResultBo resultBo = new CardUnBindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);

        List<String> serviceList = CardOperateConstants.queryCardV2UnBindService(key);
        if (CollectionUtils.isEmpty(serviceList)) {
            throw new CjjClientException(CardOperateConstants.NOT_CONFIGURED_SERVICE_ERROR, CardOperateConstants.NOT_CONFIGURED_SERVICE_MSG);
        }

        for (String serviceImpl : serviceList) {
            ICardUnBindV2Node cardUnBindNode = applicationContext.getBean(serviceImpl, ICardUnBindV2Node.class);
            CardUnBindResultBo response = cardUnBindNode.unBindCard(cardUnBindBo);
            BeanUtils.copyProperties(response, resultBo);

            if (CardBindStatusEnum.FAILED.equals(response.getStatus())) {
                break;
            }
        }

        return resultBo;
    }

    /**
     * 解绑卡-调用paymengengine
     *
     * @param uid,cardId 用户唯一标识，卡唯一标识
     * @return 解绑结果
     */
    public void unBindCardByPaymentEngine(String uid, String cardId) {
        try {
            //调用paymentengine解绑卡
            UnBindCardReq req = buildUnBindCardReq(uid, cardId);
            UnBindCardResp unBindCardResp = unBindCardFeignClient.unBindCard(req);
            //处理解绑卡结果
            unbindExceptionMappingHandler(unBindCardResp, uid);
        } catch (Exception e) {
            //抛出业务异常
            if (e instanceof CjjException) {
                throw e;
            }
            //其余场景抛出默认异常
            log.error("调用paymentengine解绑卡异常,uid:{}", uid, e);
            Map<String, JSONObject> unBindCardExceptionMap = configs.getUnbindCardExceptionMap();
            CardUnBindExceptionBo defaultException = unBindCardExceptionMap.get(DEFAULT_EXCEPTION_KEY).toJavaObject(CardUnBindExceptionBo.class);
            throw new CjjServerException(defaultException.getCode(), defaultException.getMessage());
        }
    }


    /**
     * 解绑卡异常映射处理-调用paymengengine
     *
     * @param unBindCardResp 解绑卡结果
     */
    private void unbindExceptionMappingHandler(UnBindCardResp unBindCardResp, String uid) {
        //解绑成功直接返回
        if (Objects.isNull(unBindCardResp) || UNBIND_SUCCESS_PAYMENTENGINE_CODE.equals(unBindCardResp.getHbCode())) {
            return;
        }
        //获取解绑卡异常映射配置
        Map<String, JSONObject> unBindCardExceptionMap = configs.getUnbindCardExceptionMap();
        String hbCode = unBindCardResp.getHbCode().toString();
        //获取默认异常
        CardUnBindExceptionBo defaultException = unBindCardExceptionMap.get(DEFAULT_EXCEPTION_KEY).toJavaObject(CardUnBindExceptionBo.class);
        //通过hbCode获取映射异常信息并抛出
        JSONObject cardUnBindExceptionJSONObject = unBindCardExceptionMap.get(hbCode);
        if (Objects.isNull(cardUnBindExceptionJSONObject)) {
            //返回码无效场景抛出默认异常
            log.warn("调用paymentengine解绑卡返回码无效,uid:{}", uid);
            throw new CjjServerException(defaultException.getCode(), defaultException.getMessage());
        }
        CardUnBindExceptionBo cardUnBindExceptionBo = cardUnBindExceptionJSONObject.toJavaObject(CardUnBindExceptionBo.class);
        if (Objects.nonNull(cardUnBindExceptionBo)) {
            throw new CjjClientException(cardUnBindExceptionBo.getCode(), cardUnBindExceptionBo.getMessage());
        }
        //其余场景抛出默认异常
        throw new CjjServerException(defaultException.getCode(), defaultException.getMessage());
    }


    /**
     * 解绑卡结果解析校验
     *
     * @param resp 解绑卡校验结果
     * @return 解绑卡异常信息
     */
    public CardUnBindExceptionBo cardUnBindResult(UnBindCardCheckResp resp) {

        if (Objects.isNull(resp) || UNBIND_SUCCESS_PAYMENTENGINE_CODE.equals(resp.getHbCode())) {
            return null;
        }
        //获取解绑卡异常映射配置
        Map<String, JSONObject> unBindCardExceptionMap = configs.getUnbindCardExceptionMap();
        String hbCode = resp.getHbCode().toString();
        //获取默认异常
        CardUnBindExceptionBo defaultException = unBindCardExceptionMap.get(DEFAULT_EXCEPTION_KEY).toJavaObject(CardUnBindExceptionBo.class);
        //通过hbCode获取映射异常信息并抛出
        JSONObject cardUnBindExceptionJSONObject = unBindCardExceptionMap.get(hbCode);
        if (Objects.isNull(cardUnBindExceptionJSONObject)) {
            return defaultException;
        }
        CardUnBindExceptionBo cardUnBindExceptionBo = cardUnBindExceptionJSONObject.toJavaObject(CardUnBindExceptionBo.class);
        if (Objects.nonNull(cardUnBindExceptionBo)) {
            return cardUnBindExceptionBo;
        }
        //其余场景抛出默认异常
        return defaultException;
    }

    /**
     * 解绑卡-调用paymengengine
     *
     * @param uid,cardId 用户唯一标识，卡唯一标识
     * @return 解绑结果
     */
    private UnBindCardReq buildUnBindCardReq(String uid, String cardId) {
        UnBindCardReq req = new UnBindCardReq();
        req.setBizSerial(UUID.randomUUID().toString());
        req.setUid(uid);
        req.setCardId(cardId);
        req.setTransType(TransTypeEnum.UNBIND_CARD);
        req.setCardChannel(Function.BALANCE_TRANSFER);
        req.setRequestSource(HbloandealConstants.SERVICE_NAME);
        return req;
    }

    /**
     * 是否能解绑
     *
     * @param uid    用户ID
     * @param cardNo 卡号
     * @return true 可以解绑，没有再借订单，且不是默认卡
     */
    private boolean canUnbindH5API(String uid, String cardNo) {
        Set<BankAssetBo> banks = Sets.newHashSet();
        Set<String> bankNames = Sets.newHashSet();
        Set<String> defaultDebitCardNos = Sets.newHashSet();

        banks = getPendingAPIOrderBanks(uid, banks, bankNames);
        if (!banks.isEmpty()) {
            //获取卡列表
            defaultDebitCardNos = h5CardSupportService.getDefaultCards(ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestChannel(), BusinessTypeEnum.API_ASSET, null, null);
            log.info("defaultH5APIDebitCardNos:{}", JSON.toJSONString(defaultDebitCardNos));
            if (defaultDebitCardNos.isEmpty()) {
                return false;
            }
            for (String defaultDebitCardNo : defaultDebitCardNos) {
                if (cardNo.equals(defaultDebitCardNo)) {
                    //存在未结清的订单，且该渠道的默认扣款卡为此卡，不能删除
                    log.info("canUnbind=false#banks:" + JSON.toJSONString(banks) + "#defaultDebitCardNos:" + JSON.toJSONString(defaultDebitCardNos) + "#cardNo:" + cardNo);
                    return false;
                }
            }
        }
        return true;
    }

    public boolean canUnbind(CardUnBindBo cardUnBindBo) {
        if (ParameterThreadLocal.getRequestChannel().endsWith("API")) {
            return canUnbindH5API(cardUnBindBo.getUid(), cardUnBindBo.getCardNo());
        }

        Set<BankAssetBo> banks = Sets.newHashSet();
        Set<String> bankNames = Sets.newHashSet();
        if (ParameterThreadLocal.getRequestChannel().endsWith("API")) {
            banks = getPendingAPIOrderBanks(cardUnBindBo.getUid(), banks, bankNames);
        } else {
            banks = getPendingOrderBanks(cardUnBindBo.getUid(), banks);
        }
        log.info("unbindcard bankList:", JSON.toJSONString(banks));

        // 是否能解绑判断
        return judgeCanUnbind(cardUnBindBo, banks);
    }

    /**
     * 判断是否可以解绑银行卡。
     * <p>
     * 首先检查是否有银行资产信息，若无，则可以直接解绑；若有，则进一步判断。
     * 其次，检查是否至少存在一张默认卡，若不存在，则可以解绑。
     * 最后，对于在贷用户，如果仅有一张支持批扣的银行卡，该卡不支持解绑。
     * </p>
     *
     * @param cardUnBindBo 用户解绑银行卡的信息
     * @param banks        用户的所有银行卡资产信息
     * @return true表示可以解绑，false表示不可以解绑
     */
    private boolean judgeCanUnbind(CardUnBindBo cardUnBindBo, Set<BankAssetBo> banks) {

        // 为空则直接返回可以解绑
        if (banks.isEmpty()) {
            return true;
        }

        // 遍历银行资产信息
        for (BankAssetBo bank : banks) {
            // 判断当前资方是否还合作
            List<String> notCooperationAssetBank = configs.getNotCooperationAssetBanks();
            if (notCooperationAssetBank.contains(bank.getBank())) {
                continue;
            }

            // 判断是否不存在默认卡
            if (judgeNotHaveDefaultCard(cardUnBindBo, banks, bank)) {
                return false;
            }
        }

        // 检查是否在贷用户且仅有一张支持批扣的银行卡，是则不可以解绑
        if (onlyOneSupportCard(cardUnBindBo)) {
            return false;
        }

        // 记录可以解绑的日志信息
        log.info("canUnbind=true#banks:" + JSON.toJSONString(banks) + "#defaultDebitCardNos:" + "#cardUnBindBo:" + JSON.toJSONString(cardUnBindBo));
        return true;
    }


    /**
     * 判断是否不存在默认卡
     * <p>
     * 此方法用于判断用户是否不存在默认的借记卡。在尝试解绑银行卡时，如果该卡是用户的默认扣款卡，
     * 并且存在未结清的订单，那么不允许解绑。此方法会查询用户的默认扣款卡信息，并根据查询结果决定是否允许解绑。
     *
     * @param cardUnBindBo 包含用户要解绑的银行卡信息的对象。
     * @param banks        用户已绑定的所有银行卡信息集合。
     * @param bank         当前需要判断是否能解绑的银行资产信息对象。
     * @return boolean 返回值为true表示不能解绑（即用户不存在默认卡且为未结清订单的扣款卡），false表示可以解绑。
     */
    private boolean judgeNotHaveDefaultCard(CardUnBindBo cardUnBindBo, Set<BankAssetBo> banks, BankAssetBo bank) {
        // 查询用户默认扣款卡信息
        DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo = DefaultDebitCardInfoQueryBo.builder().uid(cardUnBindBo.getUid()).bank(bank.getBank()).assetId(bank.getAssetId()).build();
        DefaultDebitCardInfo defaultDebitCardInfo = defaultDebitCardService.queryDefaultDebitCard(defaultDebitCardInfoQueryBo);
        log.info("bank:{}, assetId: {},defaultDebitCardInfo:{}", bank.getBank(), bank.getAssetId(), JSON.toJSONString(defaultDebitCardInfo));
        if (defaultDebitCardInfo != null) {
            if (cardUnBindBo.getCardNo().equals(defaultDebitCardInfo.getCardNo())) {
                // 当前卡是默认扣款卡且有未结清订单，不允许解绑
                buildDisableUnbindCardMsg(defaultDebitCardInfoQueryBo.getOuterAsset(), true, cardUnBindBo, bank);
                log.info("canUnbind=false#banks:" + JSON.toJSONString(banks) + "#defaultDebitCardNos:" + JSON.toJSONString(defaultDebitCardInfo.getCardNo()) + "#cardUnBindBo:" + JSON.toJSONString(cardUnBindBo));
                return true;
            }
        } else {
            // 未查询到默认扣款卡，返回true表示不可以解绑
            buildDisableUnbindCardMsg(defaultDebitCardInfoQueryBo.getOuterAsset(), false, cardUnBindBo, bank);
            return true;
        }

        return false;
    }

    /**
     * 判断是否为外部资方，并根据是否存在默认卡设置不可解绑卡片的消息。
     *
     * @param outerAsset       是否为外部资方。true表示是外部资方，false表示不是外部资方（即为还呗）。
     * @param existDefaultCard 是否存在默认卡。true表示存在默认卡，false表示不存在默认卡。
     * @param cardUnBindBo     用于存储解绑卡片消息的对象。
     * @param bank             解绑卡相关的资方信息
     */
    private void buildDisableUnbindCardMsg(Boolean outerAsset, boolean existDefaultCard, CardUnBindBo cardUnBindBo, BankAssetBo bank) {

        // 获取解绑卡片消息的配置
        Map<String, String> unbindCardMsg = configs.getCardUnbindMsgs();
        if (outerAsset) {
            // 如果是外部资方
            if (existDefaultCard) {
                // 存在默认卡时设置相应的消息
                cardUnBindBo.setDisableUnbindCardMsg(unbindCardMsg.get(OUTER_ASSET_HAVE_DEFAULT_CARD));
            } else {
                // 不存在默认卡时设置相应的消息
                cardUnBindBo.setDisableUnbindCardMsg(unbindCardMsg.get(OUTER_ASSET_NOT_HAVE_DEFAULT_CARD));

                // 外部资方未查询到默认卡打印日志做相关告警
                logMonitorService.unbindCardQueryDefaultCardNull(cardUnBindBo, bank);
            }
        } else {
            // 如果是还呗
            if (existDefaultCard) {
                // 存在默认卡时设置相应的消息
                cardUnBindBo.setDisableUnbindCardMsg(unbindCardMsg.get(INNER_ASSET_HAVE_DEFAULT_CARD));
            } else {
                // 不存在默认卡时设置相应的消息
                cardUnBindBo.setDisableUnbindCardMsg(unbindCardMsg.get(INNER_ASSET_NOT_HAVE_DEFAULT_CARD));
            }
        }
    }


    /**
     * 检查是否仅有一张与还呗绑定且支持批扣的卡片。
     * 如果是仅有一张，并且这张卡即将被解绑，则更新解绑消息和代码，表明该卡不支持解绑。
     *
     * @param cardUnBindBo 包含待解绑卡片信息的对象
     * @return boolean 如果仅有一张支持解绑的卡片且即将被解绑，则返回true，否则返回false。
     */
    private boolean onlyOneSupportCard(CardUnBindBo cardUnBindBo) {

        // 查询支持的银行卡片信息
        SupportBankNameBo supportBankNameBo = signCardService.getSupportBankName(null, null);
        // 客户中心sdk迁移
        CardBriefsResp cardBriefsResp = customerSdk.getCardBriefs(ParameterThreadLocal.getUid());
        if (Objects.isNull(cardBriefsResp) || CollectionUtils.isEmpty(cardBriefsResp.getCardBriefs())) {
            return false;
        }

        // 筛选出所有和还呗已绑定、支持批扣功能、且属于支持银行的卡片
        List<String> cardBriefList = cardBriefsResp.getCardBriefs().stream()
                .filter(cardBrief -> supportJudge(supportBankNameBo, cardBrief))
                .map(CardBriefsResp.CardBrief::getCardId)
                .collect(Collectors.toList());
        // 如果筛选出的卡片数量恰好为1，并且与待解绑的卡片ID一致，则更新解绑状态
        if (1 == cardBriefList.size() && cardBriefList.get(0).equals(cardUnBindBo.getCardId())) {
            cardUnBindBo.setDisableUnbindCardMsg(ErrorResponseConstants.NOT_SUPPORT_UNBIND_CARD_ERR_MSG);
            cardUnBindBo.setDisableUnbindCardCode(ErrorResponseConstants.NOT_SUPPORT_UNBIND_CARD_ERR_CODE);
            return true;
        }
        return false;
    }

    /**
     * 判断是否是支持的银行
     *
     * @param supportBankNameBo 支持银行名称的业务对象，包含支持的银行全称和简称信息。
     * @param cardBrief         卡片简要信息，包含卡片功能和发行银行等。
     * @return 返回true 如果卡片支持BT，并且发行银行在支持的银行名单中（包括全称和简称）；否则返回false。
     */
    private boolean supportJudge(SupportBankNameBo supportBankNameBo, CardBriefsResp.CardBrief cardBrief) {
        // 判断卡片是否支持余额转账功能，并且确认supportBankNameBo不为null
        return CollectionUtils.isNotEmpty(cardBrief.getFunctions())
                && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER)
                && Objects.nonNull(supportBankNameBo)
                // 判断银行名称是否在支持的银行全称或简称列表中
                && (supportBankNameBo.getSupportBankNames().contains(cardBrief.getBankName()) || supportBankNameBo.getSupportBankShortNames().contains(cardBrief.getBankName()));
    }


    /**
     * 获取API待还和放款中资方信息
     *
     * @param uid   用户ID
     * @param banks
     * @return
     */
    public Set<BankAssetBo> getPendingAPIOrderBanks(String uid, Set<BankAssetBo> banks, Set<String> bankNames) {
        PendingPlanQueryResp pendingPlanQueryResp = tradeViewFeignClient.queryPendingPlans(PendingPlanQueryReq.builder().uid(uid).includeChannelList(Lists.newArrayList(ParameterThreadLocal.getRequestChannel())).build());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = getLendingOrders(uid, ParameterThreadLocal.getRequestChannel());
        if (null != tnqBillRespFeignV2) {
            for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : tnqBillRespFeignV2.getLoanList()) {
                if (!bankNames.contains(loanInfoNewItemFeignV2.getBank())) {
                    bankNames.add(loanInfoNewItemFeignV2.getBank());
                    banks.add(BankAssetBo.builder().bank(loanInfoNewItemFeignV2.getBank()).assetId(loanInfoNewItemFeignV2.getAssetId()).build());
                }
            }
        }
        if (null != pendingPlanQueryResp && null != pendingPlanQueryResp.getStageOrderDomList()) {
            for (StageOrderDom orderInfoResp : pendingPlanQueryResp.getStageOrderDomList()) {
                if (!bankNames.contains(orderInfoResp.getAssetBank())) {
                    bankNames.add(orderInfoResp.getAssetBank());
                    banks.add(BankAssetBo.builder().bank(orderInfoResp.getAssetBank()).assetId(orderInfoResp.getAssetId()).build());
                }
            }
        }

        return banks;
    }

    /**
     * 获取处理中订单
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 订单信息
     */
    public TnqBillRespFeignV2 getLendingOrders(String uid, String channel) {
        TNQBillReqFeign reqBill = new TNQBillReqFeign();
        reqBill.setUid(uid);
        reqBill.setChannel(channel);
        reqBill.setRange("L");
        reqBill.setStatuses(Lists.newArrayList("P"));
        return tnqBillClientV2.tnqBillV2(reqBill);
    }

    /**
     * 获取待还订单的bank信息
     *
     * @param uid   用户ID
     * @param banks
     * @return
     */
    private Set<BankAssetBo> getPendingOrderBanks(String uid, Set<BankAssetBo> banks) {
        if (switchConfigService.unbindJudgeSwitch()) {
            return newGetPendingorderBanks(uid, banks);
        } else {
            return oldGetPendingorderBanks(uid, banks);
        }

    }

    private Set<BankAssetBo> newGetPendingorderBanks(String uid, Set<BankAssetBo> banks) {
        StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                .uid(uid)
                .build();
        UnSettleStageOrderResp unSettleStageOrderResp = tradeViewFeignClient.queryUnSettleStageOrder(stagePlanQueryReq);
        if (Objects.isNull(unSettleStageOrderResp) || CollectionUtils.isEmpty(unSettleStageOrderResp.getStageOrderInfoList())) {
            return banks;
        }
        for (UnSettleStageOrderResp.StageOrderInfo orderInfo : unSettleStageOrderResp.getStageOrderInfoList()) {
            boolean unsettle = StageOrderStatus.CREATED.toString().equals(orderInfo.getPlanStatus())
                    || StageOrderStatus.INVESTED.toString().equals(orderInfo.getPlanStatus())
                    || StageOrderStatus.THIRD_PAYING.toString().equals(orderInfo.getPlanStatus())
                    || StageOrderStatus.LENDING.toString().equals(orderInfo.getPlanStatus())
                    || StageOrderStatus.EXCEED.toString().equals(orderInfo.getPlanStatus());
            if (unsettle) {
                banks.add(BankAssetBo.builder().bank(orderInfo.getAssetBank()).assetId(orderInfo.getAssetProductId()).build());
            }
            //还享花特殊处理
            boolean epUnsettle = BillStatusEnum.NOT_OUT_ACCOUNT.name().equals(orderInfo.getPlanStatus())
                    || BillStatusEnum.OUT_ACCOUNT.name().equals(orderInfo.getPlanStatus());
            if (epUnsettle) {
                banks.add(BankAssetBo.builder().bank("null").build());
            }
        }
        return banks;
    }

    private Set<BankAssetBo> oldGetPendingorderBanks(String uid, Set<BankAssetBo> banks) {
        StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder().uid(uid).fetchPendingPlan(true).build();
        List<StagePlanDom> stagePlanDomList = tradeOrderFeignClient.queryStagePlan(stagePlanQueryReq);

        StageOrderInfoResp stageOrderInfoResp = loanDelegator.getOrders(uid, null, null, false);
        StageOrdersResp ordersResp = loanFeignClient.getOrdersInfo(uid, null, null, null, false, false);
        log.info("uid:{},stagePlanDomList:{},stageOrderInfoResp:{},ordersResp:{}", uid, JSON.toJSONString(stagePlanDomList), JSON.toJSONString(stageOrderInfoResp), JSON.toJSONString(ordersResp));

        for (OrdersInfo orderInfoResp : ordersResp.getOrdersInfoList()) {
            if (StageOrderStatus.THIRD_PAYING.toString().equals(orderInfoResp.getLendStatus()) || StageOrderStatus.CREATED.toString().equals(orderInfoResp.getLendStatus()) || StageOrderStatus.INVESTED.toString().equals(orderInfoResp.getLendStatus())) {
                banks.add(BankAssetBo.builder().bank(orderInfoResp.getBank()).assetId(orderInfoResp.getAssetId()).build());
            }
        }

        for (StagePlanDom orderInfoResp : stagePlanDomList) {
            if (orderInfoResp.isDownGrading()) {
                String unbindTradeorderDowngradingPrompt = configs.getUnbindTradeorderDowngradingPrompt();
                throw new CjjClientException(CreditCardPaymentConstants.CARD_CAN_NOT_UNBIND, unbindTradeorderDowngradingPrompt);
            }
            if (StageOrderStatus.CREATED.toString().equals(orderInfoResp.getPlanStatus()) || StageOrderStatus.INVESTED.toString().equals(orderInfoResp.getPlanStatus()) || StageOrderStatus.THIRD_PAYING.toString().equals(orderInfoResp.getPlanStatus()) || StageOrderStatus.LENDING.toString().equals(orderInfoResp.getPlanStatus()) || StageOrderStatus.EXCEED.toString().equals(orderInfoResp.getPlanStatus())) {
                banks.add(BankAssetBo.builder().bank(orderInfoResp.getAssetBank()).assetId(orderInfoResp.getAssetProductId()).build());
            }
            //还享花特殊处理
            if (BillStatusEnum.NOT_OUT_ACCOUNT.name().equals(orderInfoResp.getPlanStatus()) || BillStatusEnum.OUT_ACCOUNT.name().equals(orderInfoResp.getPlanStatus()) || BillStatusEnum.EXCEED.name().equals(orderInfoResp.getPlanStatus())) {
                banks.add(BankAssetBo.builder().bank("null").build());
            }
        }
        return banks;
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
