package cn.caijiajia.hbloandeal.service.enjoypay;


import cn.caijiajia.applycenter.common.req.IDCardInfoReq;
import cn.caijiajia.applycenter.common.vo.SubmitSupplementDataResp;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.creditdata.common.req.UserPhotoReq;
import cn.caijiajia.creditdata.common.resp.PhotoSupplierDataResp;
import cn.caijiajia.debitaccount.common.bo.OpenAccountSupportCard;
import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.constant.OpenAccountStep;
import cn.caijiajia.debitaccount.common.req.GetCardsReq;
import cn.caijiajia.debitaccount.common.resp.GetCardsResp;
import cn.caijiajia.debitaccount.feignclient.CreditCardRepaymentFeignClient;
import cn.caijiajia.debitaccount.feignclient.DebitAccountFeignClient;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.req.PreOpenReq;
import cn.caijiajia.debitaccountengine.common.req.ResumeOpenReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.common.resp.PreOpenResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.debitaccountengine.feignclient.DebitaccountFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.req.IdentificationApplyFormDataReq;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAccountConfig;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.req.VerifyVCodeEnjoyPayReq;
import cn.caijiajia.hbloandeal.card.req.VerifyVDebitCardEnjoyPayReq;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.EnjoyPayPayTypeEnum;
import cn.caijiajia.hbloandeal.common.req.OpenAccountReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.BindCardResp;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.OpenAccountQueryInfoResp;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.ApplyCenterFeignClient;
import cn.caijiajia.hbloandeal.delegator.CreditDataFeignClient;
import cn.caijiajia.hbloandeal.delegator.DebitAccountDelegator;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayAccountPageVo;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.enjoypay.bank.EnjoyPayForBXBankService;
import cn.caijiajia.hbloandeal.service.enjoypay.bank.EnjoyPayForWEBankService;
import cn.caijiajia.hbloandeal.service.enjoypay.support.EnjoyPaySupportService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loan.common.req.SetDefaultCardReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Req.signcard.SendVCodeReq;
import cn.caijiajia.loanproduct.common.Req.signcard.VerifyVCodeReq;
import cn.caijiajia.loanproduct.common.Resp.signcard.VCodeSendResp;
import cn.caijiajia.loanproduct.common.constant.AuditStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EnjoyPayAccountService {

    @Autowired
    private EnjoyPayForBXBankService bxBankService;

    @Autowired
    private EnjoyPayForWEBankService weBankService;

    @Autowired
    private Configs configs;

    @Autowired
    private DebitAccountDelegator debitAccountDelegator;

    @Autowired
    private EnjoyPaySupportService supportService;

    @Autowired
    private CreditDataFeignClient creditDataFeignClient;

    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private CreditCardRepaymentFeignClient creditCardRepaymentFeignClient;

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private DebitaccountFeignClient debitaccountFeignClient;

    @Autowired
    private SwitchConfigService switchConfigService;

    public static final String HBLOANDEAL = "hbloandeal";


    public static String REQUEST_SOURCE = "hbloandeal";

    public static String IDINFO_EXISTED_KEY = "_idinfoexistedkey";


    /**
     * 还享花（开户&&绑定）页面
     */
    public EnjoyPayAccountPageVo enjoyPayAccountPage(String uid) {

        EnjoyPayAccountConfig enjoyPayAccountConfig = configs.getEnjoyPayAccountConfig();

        EnjoyPayAccountPageVo enjoyPayAccountPageVo = new EnjoyPayAccountPageVo();

        List<EnjoyPayAccountPageVo.AccountCardInfo> accountCardInfoList = Lists.newArrayList();

        // 微众支付
        if (enjoyPayAccountConfig.isCanShowWeAccountPage()) {
            weBankService.buildWEBankAccountPage(uid, enjoyPayAccountPageVo, accountCardInfoList);
        }

        // 阿里支付
        if (enjoyPayAccountConfig.isCanShowCfAccountPage()) {
            bxBankService.buildBXBankAccountPage(uid, enjoyPayAccountPageVo, accountCardInfoList, EnjoyPayPayTypeEnum.ALI_PAY);
        }

        // 手机支付
        if (enjoyPayAccountConfig.isCanShowMpAccountPage()) {
            bxBankService.buildBXBankAccountPage(uid, enjoyPayAccountPageVo, accountCardInfoList, EnjoyPayPayTypeEnum.BX_MOBILE_PAY);
        }

        return enjoyPayAccountPageVo;
    }

    /**
     * 开户查询（百信）
     */
    public OpenAccountQueryInfoResp queryAccount(String uid, String accountType){
        OpenAccountQueryInfoResp accountInfoResp = new OpenAccountQueryInfoResp();
        if(DebitAccountChannel.BXBANK.name().equals(accountType)){
            AccountQueryReq queryReq = new AccountQueryReq();
            queryReq.setUid(uid);
            queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
            AccountQueryResp accountResp = debitAccountEngineFeignClient.query(queryReq);
            BeanUtils.copyProperties(accountResp,accountInfoResp);
            accountInfoResp = copy(accountResp,accountInfoResp);
            if(AppVersionConfig.supported(AppVersionEnum.BXBANK_POPDIALOG, configs)){
                if (OpenAccountStep.NONE.equals(accountInfoResp.getOpenAccountStep())){
                    PhotoSupplierDataResp photoSupplierDataResp = creditDataFeignClient.getUserLivePhotos(UserPhotoReq.builder().uid(uid).cutting(true).build());
                    if (photoSupplierDataResp != null
                            && photoSupplierDataResp.getIdCardBo().getIdCardFont() != null && photoSupplierDataResp.getIdCardBo().getIdCardBack() != null){
                        accountInfoResp.setIdInfoExisted(true);
                    }else {
                        accountInfoResp.setIdInfoExisted(false);
                    }
                }
                accountInfoResp.setCardNo(accountResp.getLinkedCardNo());
                getIdInfoExisted(accountInfoResp, uid);
            }else {
                PhotoSupplierDataResp photoSupplierDataResp = creditDataFeignClient.getUserLivePhotos(UserPhotoReq.builder().uid(uid).cutting(true).build());
                if (photoSupplierDataResp != null
                        && photoSupplierDataResp.getIdCardBo().getIdCardFont() != null && photoSupplierDataResp.getIdCardBo().getIdCardBack() != null){
                    accountInfoResp.setIdInfoExisted(true);
                }else {
                    accountInfoResp.setIdInfoExisted(false);
                }
                accountInfoResp.setCardNo(accountResp.getLinkedCardNo());
            }
        }

        return accountInfoResp;
    }

    /**
     * 百信身份证验证缓存
     *
     * @param accountInfoResp
     * @param uid
     */
    private void getIdInfoExisted(OpenAccountQueryInfoResp accountInfoResp, String uid) {
        if (!OpenAccountStep.FAILED.equals(accountInfoResp.getOpenAccountStep())) {
            return;
        }
        //先从redis中获取
        String key = cacheService.get(uid+IDINFO_EXISTED_KEY);
        if (StringUtils.isEmpty(key)) {
            accountInfoResp.setIdInfoExisted(false);
            return;
        }

        PhotoSupplierDataResp photoSupplierDataResp = creditDataFeignClient.getUserLivePhotos(UserPhotoReq.builder().uid(uid).cutting(true).build());
        boolean idInfoExisted = photoSupplierDataResp != null && photoSupplierDataResp.getIdCardBo().getIdCardFont() != null && photoSupplierDataResp.getIdCardBo().getIdCardBack() != null;
        accountInfoResp.setIdInfoExisted(idInfoExisted);
    }


    /**
     * 预开户（百信）
     */
    public PreOpenResp preOpenAccount(String uid,String accountType,String mobile){
        if (DebitAccountChannel.BXBANK.name().equals(accountType)){
            Integer hasSendCode = configs.getSendCodeConfig();
            boolean canMustSendVcode = hasSendCode.equals(1)? true:false;
            PreOpenReq preOpenReq = new PreOpenReq();
            preOpenReq.setUid(uid);
            preOpenReq.setApplyPhone(mobile);
            preOpenReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
            preOpenReq.setMustSendVcode(canMustSendVcode);
            return debitAccountEngineFeignClient.preOpen(preOpenReq);
        }
        return null;
    }

    /**
     * 开户
     * ps:当预开户入参canMustSendVcode为false的时候，预开户接口反回为空，其含义为不需要百信发动码
     *   然后，百信开户接口，客户端获取不到预开户的返回结果，会把needVerifyVcode传false
     */
    public void openAccount(String uid,OpenAccountReq openAccountReq){
        //开户前进行 银行卡号 校验
        if (StringUtil.isNullOrEmpty(openAccountReq.getCardId())){
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_OPEN_ACCOUNT_CARDID_NULL_ERROR,
                    ErrorResponseConstants.ENJOY_PAY_OPEN_ACCOUNT_CARDID_NULL_ERROR_MSG);
        }
        //开户前进行动码流水校验
        if(StringUtil.isNullOrEmpty(openAccountReq.getWeSeqNo()) && StringUtil.isNullOrEmpty(openAccountReq.getBxSeqNo())){
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_OPEN_ACCOUNT_SEQNO_NULL_ERROR,
                    ErrorResponseConstants.ENJOY_PAY_OPEN_ACCOUNT_SEQNO_NULL_ERROR_MSG);
        }
        openAccountByAccountType(uid,openAccountReq);

    }

    /**
     * 根据accountType进行开户；
     * 根据开关决定是否进行异步开户；
     */
    private void openAccountByAccountType(String uid, OpenAccountReq openAccountReq) {
        Integer sw = Optional.ofNullable(configs.getEnjoyPayOpenAccountAsyncSwitch()).orElse(0);
        if (sw == 1) {
            CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
            threadPoolTaskExecutor.submit(() -> {
                commonReqParams.applyToCurrentThread();
                doOpenAccountByAccountType(uid, openAccountReq);
            });
        } else {
            doOpenAccountByAccountType(uid, openAccountReq);
        }
    }

    private void doOpenAccountByAccountType(String uid, OpenAccountReq openAccountReq) {
        if(DebitAccountChannel.BXBANK.name().equals(openAccountReq.getAccountType())){
            String[] uids = new String[]{uid+IDINFO_EXISTED_KEY};
            cacheService.delete(uids);
            ResumeOpenReq resumeOpenReq = new ResumeOpenReq();
            resumeOpenReq.setApplyPhone(openAccountReq.getMobile());
            resumeOpenReq.setBizSerial(UUID.randomUUID().toString());
            resumeOpenReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
            resumeOpenReq.setLinkedCardId(openAccountReq.getCardId());
            resumeOpenReq.setSkipVerifyVcode(!openAccountReq.isNeedVerifyVcode());
            resumeOpenReq.setRequestSource(REQUEST_SOURCE);
            resumeOpenReq.setUid(uid);
            resumeOpenReq.setVcode(openAccountReq.getVcode());
            resumeOpenReq.setVcodeSeqNo(openAccountReq.getBxSeqNo());
            try{
                debitAccountEngineFeignClient.resumeOpen(resumeOpenReq);
            }catch (Exception e){
                log.debug("百信开户异常",e);
            }
        }
    }

    public OpenAccountQueryInfoResp copy(AccountQueryResp accountQueryResp, OpenAccountQueryInfoResp accountInfoResp) {
        BeanUtils.copyProperties(accountQueryResp,accountInfoResp);
        switch (accountQueryResp.getOpenStatus()){
            case NONE:
                accountInfoResp.setOpenAccountStep(OpenAccountStep.NONE);
                break;
            case PROCESSING:
                accountInfoResp.setOpenAccountStep(OpenAccountStep.PROCESSING);
                break;
            case FAILURE:
                accountInfoResp.setOpenAccountStep(OpenAccountStep.FAILED);
                break;
            case SUCCESS:
                accountInfoResp.setOpenAccountStep(OpenAccountStep.DONE);
                break;
                default:
                //do nothing
                break;
        }
        return accountInfoResp;
    }

    public SubmitSupplementDataResp saveIdCardInfo(IDCardInfoReq idCardInfoReq) {
        //调中台接口保存身份证信息，不关心返回什么，只要没有报错异常
        SubmitSupplementDataResp submitSupplementDataResp;
        try {
            submitSupplementDataResp = applyCenterFeignClient.saveIdCardInfo(idCardInfoReq);
            cacheService.set(idCardInfoReq.getUid()+IDINFO_EXISTED_KEY, "sign", configs.getIdCardTimeOutConfig(), TimeUnit.HOURS);
        } catch (Exception e) {
            throw e;
        }
        //还享花开户流程是否要身份证模糊缺边校验
        if (1 == configs.getEnjoyPayOpenAccountVerifyIdInfoSwitch()){
            //身份证模糊缺边校验
            IdentificationApplyFormDataReq req = new IdentificationApplyFormDataReq();
            BeanUtils.copyProperties(idCardInfoReq,req);
            applyCollectorFeignClient.verifyIdInfoByEnjoyPayForOpenAccount(req);
        }
        return submitSupplementDataResp;
    }

    public GetCardsResp getCards(String bankSource, String uid){
        if (StringUtil.isNullOrEmpty(bankSource)){
            return null;
        }
        GetCardsReq getCardsReq = GetCardsReq.builder()
                .bankSource(DebitAccountChannel.valueOf(bankSource))
                .uid(uid).build();
        if (switchConfigService.offlineDebiatccountSwitch()) {
            return debitaccountFeignClient.cards(getCardsReq);
        } else {
            return creditCardRepaymentFeignClient.cards(getCardsReq);
        }

    }

    public VCodeSendResp bindCardVCodeSend(SendVCodeReq sendVCodeReq,String uid){
        VCodeSendInput input = modelMapper.map(sendVCodeReq, VCodeSendInput.class);
        VCodeSendOutput output = signCardService.signCardVCodeSend(input);
        VCodeSendResp resp = VCodeSendResp.builder()
                .needVerifyCode(output.isNeedVerifyCode())
                .needLegacyVerify(BooleanUtils.isTrue(output.getNeedLegacyVerify()))
                .seqNo(output.getSeqNo())
                .tip(output.getTip())
                .mobile(output.getMobile())
                .build();
        if (BooleanUtils.isFalse(resp.getNeedVerifyCode())) {
            resp.setTip(null);
            resp.setSeqNo(null);
            resp.setMobile(null);
        }
        return resp;
    }

    public BindCardResp bindCardVCodeVerify(VerifyVCodeEnjoyPayReq verifyVCodeEnjoyPayReq, String uid){
        BindCardResp bindCardResp = new BindCardResp();
        //判断是否是在支持的17家储蓄卡之内
        Map<String,Object> resultMap = isSupportCard(verifyVCodeEnjoyPayReq.getCardNo(),verifyVCodeEnjoyPayReq.getBankSource(),"DEBIT");
        if (!(Boolean) resultMap.get("isSupport")){
            throw new CjjClientException(9526, (String)resultMap.get("message"));
        }
        VerifyVCodeReq verifyVCodeReq = new VerifyVCodeReq();
        verifyVCodeReq.setSeqNo(verifyVCodeEnjoyPayReq.getSeqNo());
        verifyVCodeReq.setVcode(verifyVCodeEnjoyPayReq.getVcode());
        VCodeVerifyInput input = modelMapper.map(verifyVCodeReq, VCodeVerifyInput.class);
        signCardService.signCardVCodeVerify(input);
        //绑卡完成后设置还呗默认卡
        setDefaultCardForEnjoyPay(uid,verifyVCodeEnjoyPayReq.getBankSource(),verifyVCodeEnjoyPayReq.getCardNo());
        //绑卡完成后根据cardNo获取CardId
        CardWrapper card = cardFeignClient.getCardByCardNo(verifyVCodeEnjoyPayReq.getCardNo(), uid, true);
        if (card != null && card.getCard() != null) {
            bindCardResp.setCardId(card.getCard().getCardId());
        }
        return bindCardResp;
    }

    /**
     * 绑卡完成后设置还呗默认卡
     *
     * @param uid
     * @param bankSource 百信、微众
     * @param cardNo 银行卡号
     * @throws Exception
     */
    public void setDefaultCardForEnjoyPay(String uid,String bankSource,String cardNo){
        UserApplyInfo userInfo = userApplyInfoDelegator.getUserApplyInfo(uid);
        if (AuditStatusEnum.ACCEPTED.name().equals(userInfo.getAuditStatus())) {
            CustomerResp defaultCard = loanCustomerFeignClient.getCustomerByUid(uid);
            if(defaultCard == null || StringUtils.isBlank(defaultCard.getDefaultDebitCard())){
                GetCardsReq getCardsReq = GetCardsReq.builder().bankSource(DebitAccountChannel.valueOf(bankSource)).uid(uid).build();
                GetCardsResp cardsResp = creditCardRepaymentFeignClient.cards(getCardsReq);
                if (null != cardsResp && CollectionUtils.isNotEmpty(cardsResp.getCardList())){
                    for (GetCardsResp.CardListInfo cardListInfo : cardsResp.getCardList()){
                        if (cardListInfo.getCardNo().equals(cardNo)){
                            ParameterThreadLocal.setUid(uid);
                            BindDefaultDebitCardReq bindDefaultDebitCardReq = BindDefaultDebitCardReq.builder().cardId(cardListInfo.getCardId()).build();
                            bindDefaultDebitCardReq.setUid(uid);
                            bindDefaultDebitCardReq.setRequestSource(HBLOANDEAL);
                            signDebitCardFeignClient.bindDefaultDebitCard(bindDefaultDebitCardReq);
                        }
                    }
                }
            }
        }
    }

    /**
     * 校验17家银行卡支持情况
     * @param bankSource 百信、微众
     * @param cardType 卡类型
     * @param cardNo 银行卡号
     * @return
     */
    public Map<String,Object> isSupportCard(String cardNo,String bankSource,String cardType){
        JSONObject bankInfo = JSON.parseObject(JSON.toJSONString(loanFeignClient.bankName(cardNo, cardType, false)));;
        String bankName = bankInfo.getString("bankName");
        Map<String, OpenAccountSupportCard> map = configs.getOpenAccountCardMap();
        Map<String,Object> result = new HashMap<>();
        if (MapUtils.isEmpty(map)) {
            result.put("isSupport",false);
            result.put("message","系统异常请稍后重试");
            return result;
        }
        OpenAccountSupportCard openAccountCardConfig = map.get(bankSource);
        if (ObjectUtils.isEmpty(openAccountCardConfig.getSupportInfo())) {
            result.put("isSupport",false);
            result.put("message","系统异常请稍后重试");
            return result;
        }
        OpenAccountSupportCard.SupportInfo supportInfo = openAccountCardConfig.getSupportInfo().get(cardType);

        //开关打开状态下 校验生效 false 则关闭校验
        if (!ObjectUtils.isEmpty(supportInfo) && supportInfo.isOpenFlag()) {
            if(CollectionUtils.isNotEmpty(supportInfo.getSupportList())){
                if(supportInfo.getSupportList().contains(bankName)){
                    result.put("isSupport",true);
                    result.put("message",null);
                    return result;
                }
            }
        }
        result.put("isSupport",false);
        result.put("message","暂不支持"+ bankName + "银行卡<br>换张卡试试哦～");
        return result;
    }

    /**
     * 发送动码前交验
     * @throws Exception
     */
    public void verifySupportDebitCard(VerifyVDebitCardEnjoyPayReq debitCardEnjoyPayReq){
        Map<String,Object> resultMap =isSupportCard(debitCardEnjoyPayReq.getCardNo(),debitCardEnjoyPayReq.getBankSource(),"DEBIT");
        if (!(Boolean) resultMap.get("isSupport")){
            throw new CjjClientException(9526, (String)resultMap.get("message"));
        }
    }
}
