package cn.caijiajia.hbloandeal.service.card;


import cn.caijiajia.bankgateway.common.req.QuerySupportBankReqV2;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.req.CardInfoForm;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.card.*;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.card.req.CardV2IsSendCodeReq;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import cn.caijiajia.hbloandeal.common.constants.CardOperateConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.delegator.ProductBaseFeignClient;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.VCodeService;
import cn.caijiajia.hbloandeal.service.card.bind.CardV2BindService;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.hbloandeal.service.card.setcard.CardV2SetService;
import cn.caijiajia.hbloandeal.service.card.unbind.UnBindCardV2Service;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loanproduct.common.Req.UnbindCardV2Req;
import cn.caijiajia.loanproduct.common.Resp.BankListResp;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.*;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.req.GetVCodeV2Req;
import cn.caijiajia.productbase.common.resp.GetVCodeResp;
import cn.caijiajia.productbase.common.resp.ValidVCodeResp;
import cn.caijiajia.user.common.constant.Meta;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * Created by chencheng on 2018/3/19.
 */
@Slf4j
@Service
public class CardV2ManageService {

    @Autowired
    private ProductBaseFeignClient productBaseFeignClient;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private VCodeService vcodeService;

    @Autowired
    private Configs configs;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private CardV2BindService cardV2BindService;

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Autowired
    private UnBindCardV2Service unBindCardV2Service;

    @Autowired
    private CardV2SetService cardV2SetService;

    @Autowired
    private LoanCustomerFeignClientProxy loanFeignClient;

    @Autowired
    private PreLoanCardService preLoanCardService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 绑卡入口V2
     */
    public void bindCard(CardV2BindReq bindCardReq, String uid) throws Exception {

        //设置用户信息
        UserApplyInfo userInfoResp = userApplyInfoDelegator.getUserApplyInfo(uid);
        UserInfo userInfo = new UserInfo();
        modelMapper.map(userInfoResp, userInfo);
        setUserInfo(bindCardReq, userInfo);

        //设置绑卡的场景key
        setBindCardKey(bindCardReq, uid);

        //绑卡
        CardV2BindResultBo resultBo = cardV2BindService.bindCard(bindCardReq);

        //处理绑卡结果
        doCardResult(resultBo, bindCardReq);

        //借款环节没有默认卡设置成默认卡
        bindAfterSetHbDefaultCard(bindCardReq);

        //设置卡
        setCardAfterBind(bindCardReq);
    }

    /**
     * 设置默认卡
     *
     * @param cardSetReq 卡的信息
     */
    public void setDefaultCard(CardV2SetCardReq cardSetReq) throws Exception {
        String uid = StringUtils.isNotBlank(cardSetReq.getUid()) ? cardSetReq.getUid() : ParameterThreadLocal.getUid();
        //预借款只保存默认卡信息到缓存
        if (LendTypeEnum.PRELOAN.toString().equals(cardSetReq.getType())) {
            preLoanCardService.setPreLoanDefaultCard(uid, cardSetReq.getCardId());
            return;
        }

        UserApplyInfo userInfo = userApplyInfoDelegator.getUserApplyInfo(uid);
        cardSetReq.setUid(uid);
        if (!AuditStatusEnum.ACCEPTED.name().equals(userInfo.getAuditStatus())) {
            throw new CjjClientException(CardOperateConstants.CARD_NOT_PERMIT_SET_CODE, CardOperateConstants.CARD_NOT_PERMIT_SET_MSG);
        }

        CardV2SetResultBo resultBo = cardV2SetService.setCard(cardSetReq, CardOperateConstants.CARD_V2_SET_DEFAULT_CARD);
        doCardResult(resultBo, cardSetReq);
    }

    /**
     * 从cardinfo设置卡
     *
     * @param cardSetReq 卡信息
     */
    public void setRepayDay(CardV2SetCardReq cardSetReq) {
        if (cardSetReq.getCardId().startsWith(CardOperateConstants.PRE_BIND_CARD_PREFIX)) {
            return;
        }
        newPutCardInfo(cardSetReq);
    }

    /**
     * 新- 保存卡信息到客户中心
     *
     * @param cardSetReq
     */
    private void newPutCardInfo(CardV2SetCardReq cardSetReq) {
        CardPutReq cardPutReq = new CardPutReq();
        cardPutReq.setUid(cardSetReq.getUid());
        cardPutReq.setRepaymentDay(String.valueOf(cardSetReq.getRepayDay()));
        cardPutReq.setOperationType(CardChangeTypeEnum.CHANGE_REPAYMENT_DAY);
        cardPutReq.setScene(SceneEnum.UPDATE_CARD);
        cardPutReq.setBizSerial(UUID.randomUUID().toString());
        cardPutReq.setChannel(ParameterThreadLocal.getRequestChannel());
        customerCardFeignClientProxy.updateCard(cardSetReq.getCardId(), cardPutReq);
    }

    /**
     * 设置用户相关信息
     */
    private void setUserInfo(CardV2BindReq bindCardReq, UserInfo userInfo) {
        bindCardReq.setUserInfo(userInfo);

        //设置卡信息
        cn.caijiajia.card.common.constant.CardType cardType = cn.caijiajia.card.common.constant.CardType.valueOf(bindCardReq.getCardType());
        // 客户中心sdk迁移
        CardBinVo cardBin = customerSdk.getCardBin(bindCardReq.getCardNo(), cardType, null);
        bindCardReq.setCardBank(cardBin.getBankName());

        if (StringUtils.isNotBlank(bindCardReq.getIdNo()) && StringUtils.isNotBlank(bindCardReq.getName())) {
            return;
        }

        // 查询用户真实姓名 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(ParameterThreadLocal.getUid());
        if (userRealInfo != null && StringUtils.isNotBlank(userRealInfo.getUname()) && StringUtils.isNotBlank(userRealInfo.getCertificateNo())) {
            bindCardReq.setIdNo(userRealInfo.getCertificateNo());
            bindCardReq.setName(userRealInfo.getUname());
        } else {
            bindCardReq.setName(userInfo.getName());
            bindCardReq.setIdNo(userInfo.getIdentificationNo());
        }

        if (StringUtils.isNotBlank(bindCardReq.getIdNo()) && StringUtils.isNotBlank(bindCardReq.getName())) {
            return;
        }

        // 从邦的第一张卡获取用户信息
        List<CardBriefsResp.CardBrief> cardBriefList = cardV2QueryService.getCardBriefListFromCard(ParameterThreadLocal.getUid(), null);
        if (CollectionUtils.isNotEmpty(cardBriefList)) {
            CardBriefsResp.CardBrief cardBrief = cardBriefList.get(0);
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardBrief.getCardId());
            bindCardReq.setIdNo(cardWrapper.getCard().getCertificateNo());
            bindCardReq.setName(cardWrapper.getCard().getUname());
        }
    }

    /**
     * 设置绑卡的场景key
     *
     * @param bindCardReq
     * @param uid
     */
    private void setBindCardKey(CardV2BindReq bindCardReq, String uid) {
        Boolean isSignBindCard = isSignBindCard();
        if (Boolean.TRUE.equals(isSignBindCard) && CardType.DEBIT.name().equals(bindCardReq.getCardType())) {
            setSignCardBindKey(bindCardReq);
        } else {
            unSignCardSetBindCardKey(bindCardReq, uid);
        }
    }

    /**
     * 非协议绑卡设置场景key
     */
    private void unSignCardSetBindCardKey(CardV2BindReq bindCardReq, String uid) {
        UserInfo userInfo = bindCardReq.getUserInfo();
        Boolean isFirstCard = isFirstCard(bindCardReq.getCardType());
        if (StringUtils.isBlank(userInfo.getAuditStatus())) {
            String key = isFirstCard ? CardOperateConstants.CARD_V2_UN_CREDIT_BIND_FIRST_CARD : CardOperateConstants.CARD_V2_UN_CREDIT_BIND_NO_FIRST_CARD;
            bindCardReq.setKey(key);
        } else {

            // 用户审核状态；
            AuditStatusEnum auditStatusEnum = AuditStatusEnum.valueOf(userInfo.getAuditStatus());

            // 过审；
            if (AuditStatusEnum.ACCEPTED.equals(auditStatusEnum)) {
                //根据传入的bank决定走哪个渠道验卡
                bindCardReq.setKey(getAcceptedBindKey(bindCardReq));
            }
            // 未过审；
            else {
                // 已实名；
                if (hasRealInfo(uid)) {
                    //根据传入的bank决定走哪个渠道验卡
                    bindCardReq.setKey(getAcceptedBindKey(bindCardReq));
                }
                // 未实名；
                else {
                    // 创建；
                    if (AuditStatusEnum.CREATED.equals(auditStatusEnum)) {
                        String key = isFirstCard ? CardOperateConstants.CARD_V2_UN_CREDIT_BIND_FIRST_CARD : CardOperateConstants.CARD_V2_UN_CREDIT_BIND_NO_FIRST_CARD;
                        bindCardReq.setKey(key);
                    }
                    // 审核中；
                    else if (AuditStatusEnum.AUDITING.equals(auditStatusEnum)) {
                        bindCardReq.setKey(CardOperateConstants.CARD_V2_AUDITING_BIND_CARD);
                    }
                    // 审核拒绝；
                    else if (AuditStatusEnum.DENIED.equals(auditStatusEnum)) {
                        bindCardReq.setKey(CardOperateConstants.CARD_V2_CREDIT_FAIL_BIND_CARD);
                    }
                }
            }
            log.info("根据用户审核状态和是否实名获取场景key，uid:{},auditStatus:{},sceneKey:{}", uid, auditStatusEnum.name(), bindCardReq.getKey());
        }
    }

    /**
     * 协议绑卡设置key
     *
     * @param bindCardReq
     */
    private void setSignCardBindKey(CardV2BindReq bindCardReq) {
        UserInfo userInfo = bindCardReq.getUserInfo();
        Boolean isFirstCard = isFirstCard(bindCardReq.getCardType());
        if (StringUtils.isBlank(userInfo.getAuditStatus())) {
            String key = isFirstCard ? CardOperateConstants.CARD_V2_SIGN_CARD_UN_CREDIT_BIND_FIRST_CARD : CardOperateConstants.CARD_V2_SIGN_CARD_UN_CREDIT_BIND_NO_FIRST_CARD;
            bindCardReq.setKey(key);
        } else {
            switch (AuditStatusEnum.valueOf(userInfo.getAuditStatus())) {
                case ACCEPTED:
                    bindCardReq.setKey(CardOperateConstants.CARD_V2_SIGN_CARD_CREDIT_SUCCESS_BIND_CARD);
                    break;
                case CREATED:
                    String key = isFirstCard ? CardOperateConstants.CARD_V2_SIGN_CARD_UN_CREDIT_BIND_FIRST_CARD : CardOperateConstants.CARD_V2_SIGN_CARD_UN_CREDIT_BIND_NO_FIRST_CARD;
                    bindCardReq.setKey(key);
                    break;
                case AUDITING:
                    bindCardReq.setKey(CardOperateConstants.CARD_V2_SIGN_CARD_AUDITING_BIND_CARD);
                    break;
                case DENIED:
                    bindCardReq.setKey(CardOperateConstants.CARD_V2_SIGN_CARD_CREDIT_FAIL_BIND_CARD);
                    break;
            }
        }
    }

    private String getAcceptedBindKey(CardV2BindReq bindCardReq) {
        //根据渠道以及卡类型觉得走哪个渠道验证卡
        if (configs.getCardVaildConfig() != null && StringUtils.isNotEmpty(bindCardReq.getInstitute())) {
            Map<String, JSONObject> cardVaildConfig = configs.getCardVaildConfig();
            JSONObject json = cardVaildConfig.get(bindCardReq.getInstitute());
            if (json != null) {
                //根据卡类型配置
                String validType = json.getString(bindCardReq.getCardType());
                if (StringUtils.isNotEmpty(validType)) {
                    if (CardOperateConstants.CARD_VALID_OUTER.equals(validType)) {
                        return CardOperateConstants.CARD_V2_CREDIT_SUCCESS_VALID_BY_OUTER;
                    }
                }
            }
        }
        return CardOperateConstants.CARD_V2_CREDIT_SUCCESS_VALID_BY_INNER;
    }

    /**
     * 判断用户绑定的卡是不是第一张
     */
    private Boolean isFirstCard(String cardType) {
        List<CardBriefsResp.CardBrief> cardBriefList = cardV2QueryService.getCardBriefListFromCard(ParameterThreadLocal.getUid(), null);
        if (CollectionUtils.isEmpty(cardBriefList)) {
            return true;
        }

        for (CardBriefsResp.CardBrief cardBrief : cardBriefList) {
            if (cardBrief.getCardType().name().equals(cardType)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 处理绑卡异常
     */
    private void doCardResult(CardResultBaseBo resultBo, Object bindCardReq) throws Exception {
        if (resultBo.getE() != null) {
            log.warn("卡处理出错, 请求参数:{}, 返回参数:{}", JSON.toJSONString(bindCardReq), JSON.toJSONString(resultBo));
            throw resultBo.getE();
        }

        if (CardBindStatusEnum.FAILED.equals(resultBo.getStatus())) {
            log.warn("卡处理出错, 请求参数:{}, 返回参数:{}", JSON.toJSONString(bindCardReq), JSON.toJSONString(resultBo));
            throw new CjjClientException(CardOperateConstants.CARD_BIND_ERROR_CODE, resultBo.getMessage());
        }
    }

    /**
     * 查询卡列表
     */
    public UserCardListVo queryUserCardList() {
        String uid = ParameterThreadLocal.getUid();
        String key = CardOperateConstants.MY_CARD_LIST_V2;
        CardQueryResultBo resultBo;
        try {
            resultBo = cardV2QueryService.queryUserCardList(uid, key);
        } catch (Exception e) {
            log.error("queryUserCardList error,requestId:" + ParameterThreadLocal.getRequestId(), e);
            throw new CjjClientException(e);
        }
        return doQueryCardResult(resultBo);
    }


    /**
     * 处理查询我的银行卡异常
     */
    private UserCardListVo doQueryCardResult(CardQueryResultBo resultBo) {
        if (null != resultBo.getE()) {
            log.error("queryUserCardList error,requestId:" + ParameterThreadLocal.getRequestId(), resultBo.getE());
            throw new CjjClientException(resultBo.getE());
        }
        if (CardBindStatusEnum.FAILED == resultBo.getStatus() && 200 != resultBo.getCode()) {
            log.warn("queryUserCardList fail,requestId is {}, result is {}", ParameterThreadLocal.getRequestId(), JSON.toJSONString(resultBo));
            if (resultBo.getErrorLevel() != null && resultBo.getErrorLevel() == 0) {
                throw new CjjClientException(resultBo.getCode(), resultBo.getMessage());
            }
            throw new CjjServerException(resultBo.getCode(), resultBo.getMessage());
        }

        return resultBo.getUserCardListVo();
    }

    /**
     * 解绑 调用cardFeignClient.putCard REMOVE
     * 是否是默认扣款卡、是的话有未结清的订单不能解绑
     *
     * @param unbindCardV2Req 解绑的cardId
     */
    public void unbind(UnbindCardV2Req unbindCardV2Req) throws Exception {
        String uid = ParameterThreadLocal.getUid();
        if(configs.getUnbindCardPaymentengineGrayConfig() == 1){
            unBindCardV2Service.unBindCardByPaymentEngine(uid, unbindCardV2Req.getCardId());
        }else {
            CardUnBindResultBo cardUnBindResultBo = null;
            //查看该用户未结清的订单，根据订单查看各个渠道的默认扣款卡 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(null, unbindCardV2Req.getCardId());
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                throw new CjjClientException(CardOperateConstants.UNBIND_ERROR_CODE, CardOperateConstants.UNBIND_ERROR_MSG);
            }
            CardVo cardVo = cardWrapper.getCard();
            CardUnBindBo cardUnBindBo = CardUnBindBo.builder()
                    .cardId(cardVo.getCardId())
                    .cardNo(cardVo.getCardNo())
                    .uid(uid)
                    .build();
            if (cn.caijiajia.card.common.constant.CardType.DEBIT.equals(cardVo.getCardType())) {
                if (!unBindCardV2Service.canUnbind(cardUnBindBo)) {
                    Map<String, String> unbindCardMsgs = configs.getLoanCardUnbindMsgs();
                    String disableUnbindCardMsg = unbindCardMsgs.get("disableUnbindCard");
                    int disableUnbindCardCode = CreditCardPaymentConstants.CARD_CAN_NOT_UNBIND;
                    if (StringUtils.isNotBlank(cardUnBindBo.getDisableUnbindCardMsg())) {
                        disableUnbindCardMsg = cardUnBindBo.getDisableUnbindCardMsg();
                    }
                    if (Objects.nonNull(cardUnBindBo.getDisableUnbindCardCode())) {
                        disableUnbindCardCode = cardUnBindBo.getDisableUnbindCardCode();
                    }
                    throw new CjjClientException(disableUnbindCardCode, disableUnbindCardMsg);
                }
            }

            String key = CardOperateConstants.CARD_V2_UN_BIND_CARD;
            cardUnBindResultBo = unBindCardV2Service.unBindCard(cardUnBindBo, key);
            doUnBindCardResult(cardUnBindResultBo, unbindCardV2Req);
        }

    }

    /**
     * 处理解绑卡结果
     *
     * @param resultBo
     * @return
     */
    private Map doUnBindCardResult(CardUnBindResultBo resultBo, UnbindCardV2Req unbindCardV2Req) {
        switch (resultBo.getStatus()) {
            case SUCCESS:
                return resultBo.getResult();
            case FAILED:
                log.debug("请求参数:", JSON.toJSONString(unbindCardV2Req));
//                printLog("解绑卡异常", resultBo, unbindCardV2Req);
                if (resultBo.getErrorLevel() != null && resultBo.getErrorLevel() == 0) {
                    throw new CjjClientException(resultBo.getCode(), resultBo.getMessage());
                }
                throw new CjjServerException(resultBo.getCode(), resultBo.getMessage());
            default:
                return null;
        }
    }

    /**
     * 绑卡完成后设置还呗默认卡
     *
     * @param bindCardReq
     * @throws Exception
     */
    private void bindAfterSetHbDefaultCard(CardV2BindReq bindCardReq) throws Exception {
        if (AuditStatusEnum.ACCEPTED.name().equals(bindCardReq.getUserInfo().getAuditStatus()) && LendTypeEnum.isLoan(bindCardReq.getType())) {
            CustomerResp defaultCard = loanFeignClient.getCustomerByUid(ParameterThreadLocal.getUid());
            if ((CardType.DEBIT.name().equals(bindCardReq.getCardType()) && (defaultCard == null || StringUtils.isBlank(defaultCard.getDefaultDebitCard()))) || CardType.CREDIT.name().equals(bindCardReq.getCardType())) {
                CardV2SetCardReq cardSetReq = CardV2SetCardReq.builder().cardId(bindCardReq.getCardId()).bank(BankEnum.SELF.name()).type(bindCardReq.getType()).build();
                setDefaultCard(cardSetReq);
            }
        }
        if (LendTypeEnum.PRELOAN.toString().equals(bindCardReq.getType()) && CardType.DEBIT.name().equals(bindCardReq.getCardType())) {
            CardV2SetCardReq cardSetReq = CardV2SetCardReq.builder().cardId(bindCardReq.getCardId()).bank(BankEnum.SELF.name()).type(bindCardReq.getType()).build();
            setDefaultCard(cardSetReq);
        }
    }

    /**
     * 绑卡后设置卡信息
     *
     * @param bindCardReq
     * @throws Exception
     */
    public void setCardAfterBind(CardV2BindReq bindCardReq) throws Exception {
        if (CardType.CREDIT.name().equals(bindCardReq.getCardType()) && (bindCardReq.getRepayDay() != null || bindCardReq.getMessageRemind() != null)) {
            CardV2SetCardReq setCardReq = CardV2SetCardReq.builder().cardId(bindCardReq.getCardId()).build();
            if (bindCardReq.getRepayDay() != null) {
                setCardReq.setUid(ParameterThreadLocal.getUid());
                setCardReq.setRepayDay(bindCardReq.getRepayDay());
                setRepayDay(setCardReq);
            }
        }
    }


    /**
     * 走协议绑卡的客户端版本
     *
     * @return
     */
    public Boolean isSignBindCard() {
        Map<String, String> versionConf = configs.getSignCardOsVersionConf();
        if ("i".equals(ParameterThreadLocal.getOs())) {
            if (ParameterThreadLocal.getIv() > Integer.parseInt(versionConf.get("ios"))) {
                return true;
            }
        } else if ("a".equals(ParameterThreadLocal.getOs())) {
            if (ParameterThreadLocal.getIv() > Integer.parseInt(versionConf.get("android"))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 校验是否需要发动码
     */
    public CardV2IsSendCode checkIsSendCode(CardV2IsSendCodeReq hasCodeReq) {
        String uid = ParameterThreadLocal.getUid();
        CardVo cardVo = customerSdk.getCard(uid, hasCodeReq.getCardId()).getCard();
        String bank = StringUtil.isNullOrEmpty(hasCodeReq.getBank()) ?
                BankConstants.SELF : hasCodeReq.getBank();


        GetVCodeV2Req getVCodeReq = GetVCodeV2Req.builder().scene(SignCardSceneEnum.SET_DEFAULT_CARD)
                .uid(uid)
                .uName(cardVo.getUname())
                .idNo(cardVo.getCertificateNo())
                .bank(bank)
                .assetId(hasCodeReq.getAssetId())
                .cardNo(cardVo.getCardNo())
                .cardType(cardVo.getCardType().name())
                .cardMobile(cardVo.getMobile())
                .cardBank(cardVo.getBankName())
                .vCodeMobile(cardVo.getMobile())
                .smsType(Meta.SmsType.SMS.name()).build();

        GetVCodeResp vCodeResp = productBaseFeignClient.getVCodeV2(getVCodeReq);
        return convertCardV2IsSendCode(getVCodeReq, vCodeResp);
    }

    private CardV2IsSendCode convertCardV2IsSendCode(GetVCodeV2Req getVCodeReq, GetVCodeResp vCodeResp) {
        if (vCodeResp == null) {
            throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
        }

        if (vCodeResp.getNeedSendVCode() && vCodeResp.getStatus() != null && ValidVCodeResp.VCodeResultEnum.FAILED.name().equals(vCodeResp.getStatus().name())) {
            throw vcodeService.buildVCodeException(vCodeResp.getCode(), getVCodeReq.getScene());
        }

        if (vCodeResp.getNeedSendVCode()) {
            return CardV2IsSendCode.builder()
                    .needSendCode(vCodeResp.getNeedSendVCode())
                    .seqNo(vCodeResp.getToken())
                    .mobile(getVCodeReq.getCardMobile())
                    .channel(vCodeResp.getChannel())
                    .tip(configs.getVcodeConfig().getIssuerSend())
                    .build();
        } else {
            return CardV2IsSendCode.builder()
                    .needSendCode(vCodeResp.getNeedSendVCode())
                    .channel(vCodeResp.getChannel())
                    .build();
        }
    }

    /**
     * 获取支持银行信息
     */
    public BankListResp getSupportDebitCardBank(String token, String businessType, String loanLifeToken, String bank, String assetId) {
        if (null != bank && null != assetId) {
            return lightSupportBank(bank, assetId);
        }
        //轻资产重构
        BankListResp lightResp = lightProcess(loanLifeToken);
        if (null != lightResp) {
            log.info("筛选结束-轻资产重构流程-by资方筛选支持的储蓄卡，loanLifeToken:{}", loanLifeToken);
            return lightResp;
        }
        BankListResp bankListResp = new BankListResp();
        List<Map<String, String>> bankList = configs.getSupportDebitCardBank();
        Set<String> unSupport = Sets.newHashSet();
        List<Map<String, String>> supportBanks = Lists.newArrayList();
        List<String> orderBanks = Lists.newArrayList();
        List<OrderInfoResp> orderInfoList = getProgressingOrders(ParameterThreadLocal.getUid());
        if (!org.springframework.util.CollectionUtils.isEmpty(orderInfoList)) {
            for (OrderInfoResp orderInfoResp : orderInfoList) {
                if (configs.getSeamlessBanks().contains(orderInfoResp.getBank())) {
                    orderBanks.add(orderInfoResp.getBank());
                }
            }
        }
        if (orderBanks.isEmpty()) {
            bankListResp.setBanks(bankList);
        } else {
            List<cn.caijiajia.bankgateway.common.bo.CardBo> cardBos = Lists.newArrayList();
            for (Map<String, String> map : bankList) {
                cn.caijiajia.bankgateway.common.bo.CardBo queryCardBo = cn.caijiajia.bankgateway.common.bo.CardBo.builder()
                        .bankName(map.get("bankName"))
                        .cardType(cn.caijiajia.card.common.constant.CardType.DEBIT)
                        .build();
                cardBos.add(queryCardBo);
            }

            // 过滤掉轻资产资方不支持的银行
            for (String orderBank : orderBanks) {
                if (commonService.isSeamless(orderBank)) {
                    QuerySupportBankReqV2 querySupportBankReq = QuerySupportBankReqV2.builder()
                            .cardBos(cardBos)
                            .bankEnum(orderBank)
                            .build();
                    QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBankV2(querySupportBankReq);
                    for (QuerySupportBankResp.SupportBank supportBank : querySupportBankResp.getSupportBanks()) {
                        if (Boolean.FALSE.equals(supportBank.getIsSupport())) {
                            unSupport.add(supportBank.getBankName());
                        }
                    }
                }
            }
            for (Map<String, String> map : bankList) {
                if (!unSupport.contains(map.get("bankName"))) {
                    supportBanks.add(map);
                }
            }
            bankListResp.setBanks(supportBanks);
        }
        return bankListResp;
    }

    public List<OrderInfoResp> getProgressingOrders(String uid) {
        List<OrderInfoResp> progressingOrders = getProgressingOrderList(uid);
        List<OrderInfoResp> seamLessProgressingOrders = Lists.newArrayList();
        for (OrderInfoResp orderInfoResp : progressingOrders) {
            if (isSeamlessBank(orderInfoResp.getBank())) {
                seamLessProgressingOrders.add(orderInfoResp);
            }
        }
        return seamLessProgressingOrders;
    }

    /**
     * 判断是否是轻资产资方
     *
     * @param bank 资方名称
     * @return 是否是轻资产
     */
    public boolean isSeamlessBank(String bank) {
        boolean isSeamlessBank = false;
        List<String> seamlessBanks = configs.getSeamlessBanks();
        if (!org.springframework.util.CollectionUtils.isEmpty(seamlessBanks)) {
            if (seamlessBanks.contains(bank)) {
                isSeamlessBank = true;
            }
        }
        return isSeamlessBank;
    }

    public List<OrderInfoResp> getProgressingOrderList(String uid) {
        List<String> businessTypeEnumList = Lists.newArrayList();
        businessTypeEnumList.add(BusinessTypeEnum.BALANCE_TRANSFER.toString());
        businessTypeEnumList.add(BusinessTypeEnum.CASH.toString());
        businessTypeEnumList.add(BusinessTypeEnum.CREDIT_TRANSACTION.toString());
        businessTypeEnumList.add(cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.toString());
        businessTypeEnumList.add(cn.caijiajia.loanutil.enums.BusinessTypeEnum.TRAFFIC_TRANSFER.toString());
        StageOrderInfoResp stageOrderInfoResp = orderInfoMapToOrderInfoResp(loanDelegator.getOrders(uid, businessTypeEnumList, null, "false"));
        List<OrderInfoResp> progressingOrders = Lists.newArrayList();
        for (OrderInfoResp orderInfoResp : stageOrderInfoResp.getOrderInfoList()) {
            if (StageOrderStatus.LENDING.toString().equals(orderInfoResp.getLendStatus()) ||
                    StageOrderStatus.THIRD_PAYING.toString().equals(orderInfoResp.getLendStatus()) ||
                    StageOrderStatus.EXCEED.toString().equals(orderInfoResp.getLendStatus())) {
                progressingOrders.add(orderInfoResp);
            }
        }
        return progressingOrders;
    }

    /**
     * 将订单信息转成对象
     */
    public StageOrderInfoResp orderInfoMapToOrderInfoResp(Map<String, Object> ordersResp) {
        StageOrderInfoResp stageOrderInfoResp = new StageOrderInfoResp();
        List<OrderInfoResp> orderInfoList = Lists.newArrayList();
        List<OrdersInfo> orders = JSON.parseArray(JSONObject.toJSONString(ordersResp.get("orderInfoList")), OrdersInfo.class);
        if (CollectionUtils.isNotEmpty(orders)) {
            for (int i = 0; i < orders.size(); i++) {
                try {
                    OrderInfoResp orderInfoResp = JSON.parseObject(JSON.toJSONString(orders.get(i)), OrderInfoResp.class);
                    orderInfoList.add(orderInfoResp);
                } catch (Exception e) {
                    throw new CjjClientException(e);
                }
            }
        }
        stageOrderInfoResp.setOrderInfoList(orderInfoList);
        return stageOrderInfoResp;
    }

    /**
     * 获取用户实名信息；
     *
     * @param uid 用户id；
     * @return 返回实名信息；
     */
    public UserRealInfo requestUserRealInfo(String uid) {
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);
        log.info("获取用户实名信息:{}", JSON.toJSONString(userRealInfo));
        return userRealInfo;
    }

    /**
     * 用户是否实名；
     *
     * @param uid 用户id；
     * @return 用户是否实名；
     */
    public boolean hasRealInfo(String uid) {
        boolean result = requestUserRealInfo(uid) != null;
        log.info("用户是否实名,uid:{},result:{}", uid, result);
        return result;
    }


    //轻资产重构
    private BankListResp lightProcess(String loanLifeToken) {
        //兼容老版本
        if (StringUtil.isNullOrEmpty(loanLifeToken)) {
            return null;
        }
        //兼容预借款重构-老版本
        String lendType = cacheService.queryPreLoanType(loanLifeToken);
        if (StringUtil.isNotEmptyToString(lendType).equals(LendTypeEnum.PRELOAN.name())) {
            return null;
        }
        boolean lightAssetBankLend = cacheService.isLightAssetBankLend(loanLifeToken);
        if (lightAssetBankLend && 1 == configs.getLendV3Gray() && 1 == configs.getLightLendGray()) {
            log.info("开始进入轻资产重构流程-by资方筛选支持的储蓄卡，loanLifeToken:{}", loanLifeToken);
            BankListResp bankListResp = new BankListResp();
            List<Map<String, String>> banks = Lists.newArrayList();
            //获取当前缓存的资方
            String bank = cacheService.getAssetBank(loanLifeToken);
            //公共轻资产筛选
            Map<String, List<String>> commonSupportBankMap = configs.getFundcoreCardSupportBanks();
            if (CollectionUtils.isNotEmpty(commonSupportBankMap.get(bank))) {
                return dealBankMap(commonSupportBankMap.get(bank), bank, banks, bankListResp);
            }
            //马上轻资产筛选
            if ("MSXF".equals(bank)) {
                List<String> msSupportBanks = configs.getMsxfdockingCardSupportanks();
                if (CollectionUtils.isNotEmpty(msSupportBanks)) {
                    return dealBankMap(msSupportBanks, bank, banks, bankListResp);
                }
            }
            //万达轻资产筛选
            if ("WANDA".equals(bank)) {
                List<String> wdSupportBanks = configs.getWandadockingCardSupportBanks();
                if (CollectionUtils.isNotEmpty(wdSupportBanks)) {
                    return dealBankMap(wdSupportBanks, bank, banks, bankListResp);
                }
            }
        }
        return null;
    }

    /**
     * 获取轻资产支持的银行卡信息
     *
     * @param bank
     * @param assetId
     * @return
     */
    private BankListResp lightSupportBank(String bank, String assetId) {
        log.info("开始进入轻资产资方筛选支持的储蓄卡，bank:{}, asstId:{} ", bank, assetId);
        BankListResp bankListResp = new BankListResp();
        List<Map<String, String>> banks = Lists.newArrayList();
        //公共轻资产筛选
        Map<String, List<String>> commonSupportBankMap = configs.getFundcoreCardSupportBanks();
        if (CollectionUtils.isNotEmpty(commonSupportBankMap.get(bank))) {
            return dealBankMap(commonSupportBankMap.get(bank), bank, banks, bankListResp);
        }
        //马上轻资产筛选
        if ("MSXF".equals(bank)) {
            List<String> msSupportBanks = configs.getMsxfdockingCardSupportanks();
            if (CollectionUtils.isNotEmpty(msSupportBanks)) {
                return dealBankMap(msSupportBanks, bank, banks, bankListResp);
            }
        }
        //万达轻资产筛选
        if ("WANDA".equals(bank)) {
            List<String> wdSupportBanks = configs.getWandadockingCardSupportBanks();
            if (CollectionUtils.isNotEmpty(wdSupportBanks)) {
                return dealBankMap(wdSupportBanks, bank, banks, bankListResp);
            }
        }
        return bankListResp;
    }

    private BankListResp dealBankMap(List<String> supportBanks, String bank, List<Map<String, String>> banks, BankListResp bankListResp) {
        supportBanks.forEach(x -> {
            String bankLogoUrl = Optional.of(configs.getBankPictureUrls())
                    .map(e -> e.get(x))
                    .map(e -> e.get("DEBIT"))
                    .orElse(String.valueOf(configs.getBankPictureUrls().get("default")));
            Map<String, String> result = Maps.newHashMap();
            result.put("bankName", x);
            result.put("logoUrl", bankLogoUrl);
            banks.add(result);
        });
        bankListResp.setBanks(banks);
        return bankListResp;
    }

    /**
     * 处理支持绑卡的配置和协议相关信息
     *
     * @param extendInfo
     */
    public void pickCardExtendInfo(Map<String, Object> extendInfo) {
        Map<String, Object> supportConfig = configs.getCardSupportConfig();
        for (Map.Entry<String, Object> cardConfig : supportConfig.entrySet()) {
            extendInfo.put(cardConfig.getKey(), cardConfig.getValue());
        }
    }

}
