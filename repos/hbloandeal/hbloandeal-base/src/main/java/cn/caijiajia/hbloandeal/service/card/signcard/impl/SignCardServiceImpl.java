package cn.caijiajia.hbloandeal.service.card.signcard.impl;

import cn.caijiajia.bankgateway.common.req.CardIsSignedReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.ResumeBindDebitCardReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorProcessEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorStepEnum;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.card.CardV2IsSendCode;
import cn.caijiajia.hbloandeal.bo.card.OutSideBindCardPageBo;
import cn.caijiajia.hbloandeal.bo.card.ResignBo;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeShenCe;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.req.CardV2IsSendCodeReq;
import cn.caijiajia.hbloandeal.common.bo.SupportBankNameBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constant.StagePlanStatusEnum;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.enums.BaseResutStatusEnums;
import cn.caijiajia.hbloandeal.common.enums.BindCardSubSceneEnums;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.req.OutSideBindCardPageReq;
import cn.caijiajia.hbloandeal.common.req.ResignLocationInfoInsertReq;
import cn.caijiajia.hbloandeal.common.resp.OutSideBindCardPageResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.RepayConfigs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.form.VCodeV2Form;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.behavior.BehaviorService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.card.CardV2ManageService;
import cn.caijiajia.hbloandeal.service.card.impl.CardService;
import cn.caijiajia.hbloandeal.service.card.signcard.BaseSignAgreementService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.card.signcard.SignAgreementService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.scene.*;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.service.repay.ThirdPayService;
import cn.caijiajia.hbloandeal.service.sign.rpc.RpcServiceWrapper;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.hbloandeal.vo.VcodeVo;
import cn.caijiajia.lendengine.common.constant.VcodeTemplate;
import cn.caijiajia.lendengine.common.req.SendVCodeReq;
import cn.caijiajia.lendengine.common.resp.SendVCodeResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanproduct.common.Req.signcard.VerifyVCodeReq;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.OneClickBindCardFeignClient;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.VcodeResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.lend.trialscheme.TrialSchemeCacheService.LEND_AMOUNT_V1;
import static cn.caijiajia.hbloandeal.service.lend.trialscheme.TrialSchemeCacheService.STAGE_V1;

/**
 * @author liMingLiang
 * @date 2018/11/9
 * @description
 */
@Slf4j
@Service
public class SignCardServiceImpl implements ISignCardService {

    private static final String HB_LOAN_DEAL = "hbloandeal";
    private static final String PRE_LOAN_DEFAULT_CARD = ":preLoanDefaultCard";

    /**
     * paymentEngine返回108030006码表示渠道方不要发送动码,但是并不是异常
     */
    private static final Integer NOT_SEND_CODE = 108030006;

    @Autowired
    private BindDebitCardSceneServiceImpl bindDebitCardSceneServiceImpl;
    @Autowired
    private SwitchDebitCardSceneServiceImpl switchDebitCardSceneServiceImpl;
    @Autowired
    private SignDebitCardSceneServiceImpl signDebitCardSceneServiceImpl;
    @Autowired
    private UserPaySceneServiceImpl userPaySceneServiceImpl;
    @Autowired
    private ReBindSceneServiceImpl reBindSceneServiceImpl;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private UserDelegator userDelegator;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private CardV2ManageService cardV2ManageService;

    @Autowired
    private VcodeFeignClient vCodeDelegator;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private BehaviorService behaviorService;

    @Autowired
    private TradeOrderFeignClient tradeOrderDelegator;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private RpcServiceWrapper rpcServiceWrapper;

    @Resource
    private SignAgreementService signAgreementService;

    @Autowired
    private CardService cardService;

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private DictClient dictClient;

    @Autowired
    private LendLightHeavyServiceImpl lendLightHeavyService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Autowired
    private ValidationFeignClient validationFeignClient;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private UserLocationInfoService userLocationInfoService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private ResignLogService resignLogService;

    @Autowired
    private VcodeHandleService vcodeHandleService;

    @Autowired
    private BaseSignAgreementService baseSignAgreementService;

    @Autowired
    private OneClickBindCardFeignClient oneClickBindCardFeignClient;

    @Autowired
    private BankDataFeignClient bankDataFeignClient;

    @Autowired
    private CustomerSdkSupportService customerSdk;

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);

    private static final String SYMBOL = "&";

    @Override
    public void signCardVCodeVerify(VCodeVerifyInput input) {
        ResumeBindDebitCardReq req = new ResumeBindDebitCardReq();
        req.setUid(ParameterThreadLocal.getUid());
        req.setSeqNo(input.getSeqNo());
        req.setVcode(input.getVcode());
        req.setRequestSource(HB_LOAN_DEAL);
        ResumeBindDebitCardResp resp = new ResumeBindDebitCardResp();
        VcodeVerifyReq vcodeVerifyReq = new VcodeVerifyReq();
        BeanUtils.copyProperties(input, vcodeVerifyReq);
        try {
            if (vcodeHandleService.hbvCodeSend(input)) {
                vcodeHandleService.vCodeVerify(input);
                lendV2CacheService.cacheSignAgreementResultNew(HbLoandealConstants.NO_VALUE, vcodeVerifyReq.getLoanLifeToken());
                resp.setStatus(SignCardResultCode.SUCCESS);
                resp.setVCodeChannel(SignCardChannelCode.VCODE);
            } else if (vcodeHandleService.isPaymentEngine(input)) {
                ConfirmBindCardResp confirmBindCardResp = vcodeHandleService.cardCodeVerify(input);
                resp.setMessage(confirmBindCardResp.getMessage());
                resp.setHbCode(Objects.nonNull(confirmBindCardResp.getHbCode()) ? confirmBindCardResp.getHbCode().toString() : null);
                if (TransStatus.FAILURE.name().equals(confirmBindCardResp.getTransStatus())) {
                    lendV2CacheService.cacheSignAgreementResultNew(HbLoandealConstants.NO_VALUE, vcodeVerifyReq.getLoanLifeToken());
                    resp.setStatus(SignCardResultCode.FAILED);
                } else {
                    lendV2CacheService.cacheSignAgreementResultNew(HbLoandealConstants.YES_VALUE, vcodeVerifyReq.getLoanLifeToken());
                    resp.setStatus(SignCardResultCode.SUCCESS);
                }
            } else {
                resp = cardEngineFeignClient.resumeBindDebitCard(req);
                //基于反欺诈借款需求，此时缓存是否验证过协议支付
                lendV2CacheService.cacheSignAgreementResult(resp.getVCodeChannel(), vcodeVerifyReq.getLoanLifeToken(), resp.getStatus());
            }
        } catch (Exception exception) {
            //神策埋点
            cardService.buildCodeVerifyShenCe(vcodeVerifyReq, true, exception, null, VCodeShenCe.VCodeScene.VERIFIED);
            throw exception;
        }

        //调用后埋点
        try {
            cardService.buildCodeVerifyShenCe(vcodeVerifyReq, false, null, resp, VCodeShenCe.VCodeScene.VERIFIED);
            behaviorService.verifyCardPoint(input, resp);
        } catch (Exception e) {
            log.debug("调用resumeBindDebitCard后埋点异常");
        }

        if (SignCardResultCode.isFailed(resp.getStatus())) {
            saveBindDebitCardFail(resp);
            resignLogService.updateResignLogByVerifyStatus(input.getSeqNo(), BaseResutStatusEnums.FAILED.name());
            throw buildUnifyCodeException(resp.getHbCode());
        }
        resignLogService.updateResignLogByVerifyStatus(input.getSeqNo(), BaseResutStatusEnums.SUCCESS.name());

    }

    private void saveBindDebitCardFail(ResumeBindDebitCardResp resp) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("type", "BIND_CARD");
            userBehavior.put("scene", UserBehaviorSceneEnum.LEND.name());

            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder().scene(UserBehaviorSceneEnum.LEND.name()).process(UserBehaviorProcessEnum.BIND_CARD.name()).step(UserBehaviorStepEnum.DEBIT_CARD_COMMIT.name()).behaviorResult(BehaviorResultEnum.FAIL.name()).userBehavior(JSON.toJSONString(userBehavior)).resultDescribe(resp.getMessage()).build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("「saveBindDebitCardFail」发送埋点信息失败：{}", ParameterThreadLocal.getRequestId(), e);
        }
    }


    @Override
    public VCodeSendOutput signCardVCodeSend(VCodeSendInput input) {

        // 前置校验
        sendVcodePreCheck(input);

        VCodeSceneCode scene = input.getScene();
        if (VCodeSceneCode.SEND_VCODE.equals(scene)) {
            return sendVCode(input);
        }

        ProtocolSignSprklingResultBo protocolSignSprklingResultBo = null;
        if (switchConfigService.protocolSignSwitch() && configs.getExeProtocolSignSprklingConfBo().getScenes().contains(scene.name())) {
            //通过缓存判断是否是极速借款1.0,并设置场景值
            String subScene = signAgreementService.getConvenientLendSubScene(input);

            ProtocolSignSprklingParamsBo protocolSignSprklingParamsBo = ProtocolSignSprklingParamsBo.builder()
                    .cardId(input.getCardId())
                    .scene(scene.name())
                    .subScene(subScene)
                    .assetBank(input.getAssetBank())
                    .assetProductId(input.getAssetProductId())
                    .build();
            protocolSignSprklingResultBo = baseSignAgreementService.protocolSignSprklingResult(protocolSignSprklingParamsBo);
            Boolean changeMobile = signAgreementService.changeMobileInLend(input.getLoanLifeToken());
            if (Boolean.TRUE.equals(changeMobile)) {
                return handleMobileChangeSendVcode(input);
            } else if (Objects.nonNull(protocolSignSprklingResultBo)) {
                if (protocolSignSprklingResultBo.getMustNeedVCode() && !protocolSignSprklingResultBo.getNeedSign()) {
                    // 走vcode发
                    return vCodeService.sendVCode(input.getSmsType(), cn.caijiajia.hbloandeal.common.enums.VcodeTemplate.LEND.getTemplateId().toString(), "", input.getLoanLifeToken());
                } else if (!protocolSignSprklingResultBo.getMustNeedVCode() && !protocolSignSprklingResultBo.getNeedSign()) {
                    return VCodeSendOutput.builder().needLegacyVerify(false).build();
                }
            }
        } else {
            if (VCodeSceneCode.LEND.equals(scene)) {
                if (notNeedSign(input.getUid(), input.getCardId()) && !assetBankConfigService.requireProtocolPayment(input.getAssetBank(), input.getAssetProductId())) {
                    // 获取缓存中风控返回的是否更换手机号执行项，提示客户端需要展示入口；
                    Boolean changeMobile = signAgreementService.changeMobileInLend(input.getLoanLifeToken());
                    if (Boolean.FALSE.equals(changeMobile)) {
                        return VCodeSendOutput.builder().needLegacyVerify(false).build();
                    }
                    return handleMobileChangeSendVcode(input);
                }
            }
        }

        if (!switchConfigService.signEntryPreLendResultSwitch(SwitchConfigService.RESIGN_SEND_CODE_SWITCH)) {
            if (VCodeSceneCode.LEND_SUBMIT.equals(scene) || VCodeSceneCode.MY_BILL.equals(scene)) {
                boolean showEntry = false;
                if (VCodeSceneCode.LEND_SUBMIT.equals(scene)) {
                    showEntry = showResignEntry(input.getUid(), input.getCardId()) || CollectionUtils.isNotEmpty(notResignBankInConfList(input.getUid(), input.getCardId()));
                }
                if (VCodeSceneCode.MY_BILL.equals(scene)) {
                    showEntry = showResignEntry(input.getUid(), input.getCardId());
                }
                if (!showEntry && !assetBankConfigService.requireProtocolPayment(input.getAssetBank(), input.getAssetProductId())) {
                    //不展示入口&& 不支持签约
                    return VCodeSendOutput.builder().needLegacyVerify(false).build();
                }
            }
        }

        PreBindDebitCardReq req = assembleSendVCodeReq(input);
        ISceneService sceneService = selectSceneService(input.getScene());
        sceneService.assembleOtherInfo(req, input);
        if (vCodeService.toLegacyVCode(req.getUid(), input.getProductType(), input.isDefaultCard())) {
            return sendVCodeLegacy(input, req);
        }

        if (cn.caijiajia.cardengine.common.constant.BizTypeCode.isEnjoyPay(input.getProductType())) {
            req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(input.getProductType()));
            req.setAssetBank(null);
            req.setAssetProductId(null);
        }

        // 调用paymentengine接口
        String lendType = input.getLendType();
        String loanLifeToken = input.getLoanLifeToken();
        if (StringUtils.isBlank(lendType) && StringUtil.isNotEmpty(input.getLoanLifeToken())) {
            lendType = lendV2CacheService.getLendType(loanLifeToken);
        }
        input.setLendType(lendType);
        VCodeSendOutput vCodeSendOutput = tryBindCard(req, input, protocolSignSprklingResultBo);
        // 重签约落入数据
        insertResignInfoByScene(input, vCodeSendOutput.getSeqNo());
        return vCodeSendOutput;
    }

    /**
     * 动码发送前置校验
     * 如果当前设置的卡不在支持的银行列表内则不支持设置
     *
     * @param input
     */
    private void sendVcodePreCheck(VCodeSendInput input) {

        if (!switchConfigService.defaultCardSetCheckSwitch()) {
            return;
        }
        // 如果是设置默认卡需判断当前卡是否支持
        if (VCodeSceneCode.SWITCH_DEBIT_CARD.equals(input.getScene()) && BindCardSubSceneEnums.isDefaultCardSetScene(input.getSubScene())) {

            // 查询获取支持的默认卡
            SupportBankNameBo supportBankNameBo = getSupportBankName(input.getAssetBank(), input.getAssetProductId());

            // 判断当前卡是否支持设置默认卡
            judgeSupportSetDefaultCard(input, supportBankNameBo);
        }
    }

    /**
     * @param assetBank
     * @param assetId
     * @return
     */
    public SupportBankNameBo getSupportBankName(String assetBank, String assetId) {
        BankInfoQueryReq bankInfoQueryReq = BankInfoQueryReq.builder()
                .assetBank(assetBank)
                .assetId(assetId)
                .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.name())
                .build();
        List<BankInfoQueryResp> bankInfoQueryRespList = bankDataFeignClient.getBankList(bankInfoQueryReq);
        if (CollectionUtils.isEmpty(bankInfoQueryRespList)) {
            return null;
        }
        // 获取支持的卡列表的银行卡名称
        List<String> supportBankNames = bankInfoQueryRespList.stream()
                .map(BankInfoQueryResp::getBankName)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        List<String> supportBankShortNames = bankInfoQueryRespList.stream()
                .map(BankInfoQueryResp::getBankShortName)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        return SupportBankNameBo.builder()
                .supportBankNames(supportBankNames)
                .supportBankShortNames(supportBankShortNames)
                .build();
    }

    /**
     * 判断当前卡是否支持设置默认卡
     *
     * @param input
     * @param supportBankNameBo
     */
    private void judgeSupportSetDefaultCard(VCodeSendInput input, SupportBankNameBo supportBankNameBo) {
        if (Objects.isNull(supportBankNameBo)) {
            return;
        }
        // 根据cardid查询卡信息  客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), input.getCardId());
        if (Objects.isNull(cardWrapper)) {
            return;
        }
        String bankName = cardWrapper.getCard().getBankName();
        // 判断当前卡是否支持
        if (supportBankNameBo.getSupportBankNames().contains(bankName) || supportBankNameBo.getSupportBankShortNames().contains(bankName)) {
            return;
        } else {
            throw new CjjClientException(ErrorResponseConstants.DONT_SUPPORT_SET_DEFAULT_CARD_ERROR_CODE, ErrorResponseConstants.DONT_SUPPORT_SET_DEFAULT_CARD_ERROR_MSG);
        }
    }

    /**
     * 借款提交环节更换手机号动码发送
     *
     * @param input
     * @return
     */
    public VCodeSendOutput handleMobileChangeSendVcode(VCodeSendInput input) {
        String mobile = signAgreementService.getRegisterMobile();
        String seqNo = signAgreementService.sendVcodeInMobileChange(mobile, input.getLoanLifeToken());
        return VCodeSendOutput.builder()
                .seqNo(seqNo)
                .needVerifyCode(true)
                .needLegacyVerify(false)
                .changeMobile(true)
                .build();
    }

    /**
     * 重签约落入签约记录
     *
     * @param input
     */
    private void insertResignInfoByScene(VCodeSendInput input, String seqNo) {
        try {
            if (Objects.nonNull(input.getVCodeExtraData()) && Objects.nonNull(input.getVCodeExtraData().get("reSignScene"))) {
                String reSignScene = (String) input.getVCodeExtraData().get("reSignScene");
                String reSignType = (String) input.getVCodeExtraData().get("reSignType");
                resignLogService.insertResignInfoByScene(reSignScene, reSignType, seqNo, ParameterThreadLocal.getUid());
            }
        } catch (Exception e) {
            log.error("重签约落入记录异常:{}", JSON.toJSONString(input), e);
        }

    }


    /**
     * 仅使用vcode验证动码
     *
     * @return
     * @Param
     */
    public VCodeSendOutput sendVCode(VCodeSendInput input) {
        try {
            User user = userDelegator.getUserInfo(ParameterThreadLocal.getUid());

            String mobile = user.getMobile();
            cn.caijiajia.loanproduct.common.constant.VcodeTemplate vcodeTemplate = cn.caijiajia.loanproduct.common.constant.VcodeTemplate.COMMON;
            String smsType = LPUtils.nvl(input.getSmsType(), Meta.SmsType.SMS).name();

            Map<String, String> params = new HashMap<>();
            params.put("mobile", mobile);
            params.put("type", vcodeTemplate.getTemplateId().toString());
            if (StringUtils.isNotEmpty(smsType)) {
                params.put("smsType", smsType);
            }
            String result = vCodeDelegator.sendCode(params);

            VcodeResp vcodeResp = StringUtils.isNotBlank(result) ? JSON.parseObject(result, VcodeResp.class) : null;
            if (vcodeResp == null || StringUtils.isBlank(vcodeResp.getSeqNo())) {
                throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
            } else {
                String popTips = getPopTips(SignCardChannelCode.VCODE);
                // 重签约落入数据
                insertResignInfoByScene(input, vcodeResp.getSeqNo());
                return VCodeSendOutput.builder().needVerifyCode(true).seqNo(vcodeResp.getSeqNo()).tip(popTips).showVoiceOpt(false).mobile(user.getMobile()).build();
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
        }
    }


    public VCodeSendOutput sendVCodeLegacy(VCodeSendInput input, PreBindDebitCardReq req) {
        VCodeV2Form vCodeV2Form = new VCodeV2Form();
        vCodeV2Form.setPhoneNum(req.getMobile());
        VCodeSceneCode sceneCode = input.getScene();
        if (VCodeSceneCode.BIND_DEBIT_CARD.equals(sceneCode)) {
            vCodeV2Form.setVcodeTemplate(cn.caijiajia.loanproduct.common.constant.VcodeTemplate.BIND_DEBIT);
        } else {
            vCodeV2Form.setVcodeTemplate(cn.caijiajia.loanproduct.common.constant.VcodeTemplate.COMMON);
        }
        if (sceneCode == VCodeSceneCode.SWITCH_DEBIT_CARD) {
            CardV2IsSendCode cardV2IsSendCode = cardV2ManageService.checkIsSendCode(CardV2IsSendCodeReq.builder().cardId(req.getCardId()).bank(req.getAssetBank()).assetId(req.getAssetProductId()).build());

            setDefaultCardForPreLoan(cardV2IsSendCode, req);

            return VCodeSendOutput.builder().showVoiceOpt(false).needVerifyCode(cardV2IsSendCode.getNeedSendCode()).needLegacyVerify(true).seqNo(cardV2IsSendCode.getSeqNo()).tip(cardV2IsSendCode.getTip()).mobile(cardV2IsSendCode.getMobile()).build();
        }
        vCodeV2Form.setSmsType(req.getSmsType());
        vCodeV2Form.setBank(req.getAssetBank());
        vCodeV2Form.setAssetId(req.getAssetProductId());
        vCodeV2Form.setCardId(req.getCardId());
        vCodeV2Form.setCardNo(req.getCardNo());
        vCodeV2Form.setCardType(CardType.DEBIT.name());
        vCodeV2Form.setIdNo(req.getIdNo());
        vCodeV2Form.setName(req.getUserName());
        VcodeVo vcodeVo = vCodeService.sendVcode2(vCodeV2Form);
        // 重签约落入数据
        insertResignInfoByScene(input, vcodeVo.getSeqNo());
        String seqNo = HbloandealConstants.HB_CODE_SEND + "&" + vcodeVo.getSeqNo() + "&" + req.getMobile() + "&" + input.getLoanLifeToken();
        return VCodeSendOutput.builder().showVoiceOpt(false).needVerifyCode(true).needLegacyVerify(true).seqNo(seqNo).tip(vcodeVo.getPopTips()).mobile(req.getMobile()).build();
    }

    private void setDefaultCardForPreLoan(CardV2IsSendCode cardV2IsSendCode, PreBindDebitCardReq req) {
        if (cardV2IsSendCode.getNeedSendCode() != null && cardV2IsSendCode.getNeedSendCode()) {
            return;
        }
        if (req.getDefaultCard() != null && req.getDefaultCard()) {
            String key = ParameterThreadLocal.getUid() + PRE_LOAN_DEFAULT_CARD;
            cacheService.set(key, req.getCardId(), 1, TimeUnit.DAYS);
        }
    }

    private VCodeSendOutput getVCodeFormLendEngine(PreBindDebitCardReq req) {
        SendVCodeReq sendVCodeReq = new SendVCodeReq();
        sendVCodeReq.setUid(req.getUid());
        sendVCodeReq.setVcodeTemplate(VcodeTemplate.valueOf(req.getVCodeTemplate()));
        sendVCodeReq.setCardId(req.getCardId());
        sendVCodeReq.setAssetBank(req.getAssetBank());
        sendVCodeReq.setAssetProductId(req.getAssetProductId());
        sendVCodeReq.setSmsType(req.getSmsType());
        sendVCodeReq.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        sendVCodeReq.setExtend(req.getExtend());
        SendVCodeResp sendVCodeResp = lendEngineFeignClient.sendVCode(sendVCodeReq);

        String popTips = null;
        if (!sendVCodeResp.isShowVoiceOpt()) {
            popTips = configs.getVcodeConfig().getIssuerOrAssetBankSend();
        }
        return VCodeSendOutput.builder().seqNo(sendVCodeResp.getVcodeSeqNo()).needVerifyCode(true).tip(popTips).showVoiceOpt(sendVCodeResp.isShowVoiceOpt()).mobile(req.getMobile()).build();
    }


    /**
     * 整合动码发送请求的输入参数
     *
     * @param input
     * @return
     */
    public PreBindDebitCardReq assembleSendVCodeReq(VCodeSendInput input) {
        String bank = LPUtils.nvl(input.getAssetBank(), BankConstants.SELF);
        input.setAssetBank(bank);

        PreBindDebitCardReq req = new PreBindDebitCardReq();
        req.setUid(ParameterThreadLocal.getUid());
        req.setCardId(input.getCardId());
        req.setCardNo(input.getCardNo());
        req.setMobile(input.getMobile());
        req.setAssetBank(bank);
        req.setAssetProductId(input.getAssetProductId());
        req.setDefaultCard(input.isDefaultCard());
        req.setSmsType(LPUtils.nvl(input.getSmsType(), Meta.SmsType.SMS).name());
        req.setRequestSource(HB_LOAN_DEAL);
        req.setVCodeTemplate(getVCodeTemplate(input.getBizType()).name());
        req.setIdNo(input.getIdNo());
        req.setUserName(input.getUserName());
        String cardMobile = assembleCardInfoByCardIdAndGetCardMobile(req);
        assembleUserInfo(req);
        req.setUpdateMobile(!StringUtils.equals(cardMobile, req.getMobile()));

        List<String> repayList = getRepaymentOrderIds(input.getVCodeExtraData());
        //如果repayList为空，则从缓存中取还款订单号
        if (CollectionUtils.isEmpty(repayList)) {
            repayList = lendV2CacheService.queryRepaymentList(input.getLoanLifeToken());
        }
        // 构建pe动码发送扩展参数
        buildExtendParamNew(input, req, repayList);

        if (StringUtil.isNullOrEmpty(req.getAssetProductId()) && configs.getBankHaveAssetId().contains(req.getAssetBank())) {
            log.debug("获取资方信息{}", JSON.toJSONString(req));
            req.setAssetProductId(pickAssetProduct(repayList));
        }
        if (assetBankConfigService.requireProtocolPayment(input.getAssetBank(), req.getAssetProductId())) {
            req.setVCodeChannel(SignCardChannelCode.DOCKING);
        } else {
            req.setVCodeChannel(SignCardChannelCode.PAYMENT);
        }
        return req;
    }

    /***
     * 新流程 构建pe动码发送扩展参数
     * @param input
     * @param req
     * @param repayList
     */
    private void buildExtendParamNew(VCodeSendInput input, PreBindDebitCardReq req, List<String> repayList) {

        try {
            // 获取扩展参数池
            List<String> params = configs.getPeVcodeExtendPatams();
            if (CollectionUtils.isEmpty(params)) {
                return;
            }

            // 数据准备-获取订单分期计划（只有还款使用）
            List<StagePlanDom> stagePlanDomList = buildParamDataPrepare(input, req);

            // 参数组装
            Map<String, Object> extendParams = Maps.newHashMap();
            params.forEach(paramKey -> buildParams(
                    BuildVcodeSendExtendParamDataBo.builder()
                            .input(input)
                            .paramKey(paramKey)
                            .repayList(repayList)
                            .req(req)
                            .hasUsedEquity(input.getHasUsedEquity())
                            .stagePlanDomList(stagePlanDomList)
                            .build(), extendParams)
            );
            req.setExtend(extendParams);
            log.info("组装扩展参数：{}", JSON.toJSONString(extendParams));
        } catch (Exception e) {
            log.info("动码发送扩展参数发送失败:{}", JSON.toJSONString(input), e);
        }
    }

    /**
     * 扩展参数构建
     *
     * @param buildVcodeSendExtendParamDataBo
     */
    private void buildParams(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {

        // 获取参数
        switch (buildVcodeSendExtendParamDataBo.getParamKey()) {
            case HbloandealConstants.LEND_AMOUNT:
                buildParamLendAmt(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.STAGE:
                buildParamStage(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.ORDER_NO:
                buildParamOrderNo(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.SCENE:
                buildParamScene(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.REPAYMENT_LIST:
                buildParamRepaymentList(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.LOAN_LIFE_TOKEN:
                buildParamLoanLifeToken(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.SUB_SCENE_CODE:
                buildSubSceneCode(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.AMOUNT:
                buildAmount(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            case HbloandealConstants.HAS_USED_EQUITY:
                buildHasUsedEquity(buildVcodeSendExtendParamDataBo, extendParams);
                break;
            default:
                break;
        }
    }

    /**
     * 扩展参数给是否使用权益
     *
     * @param buildVcodeSendExtendParamDataBo 参数列表
     * @param extendParams                    扩展参数
     */
    private void buildHasUsedEquity(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        if(Objects.nonNull(buildVcodeSendExtendParamDataBo.getHasUsedEquity())){
            extendParams.put(HbloandealConstants.HAS_USED_EQUITY, buildVcodeSendExtendParamDataBo.getHasUsedEquity());
        }
    }

    /**
     * 传入发送动码操作时页面上的金额
     *
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildAmount(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        if (Objects.nonNull(buildVcodeSendExtendParamDataBo.getInput()) && Objects.nonNull(buildVcodeSendExtendParamDataBo.getInput().getAmount())) {
            extendParams.put(HbloandealConstants.AMOUNT, buildVcodeSendExtendParamDataBo.getInput().getAmount());
        }
    }

    /**
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildSubSceneCode(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        if (StringUtils.isNotEmpty(buildVcodeSendExtendParamDataBo.getInput().getLoanLifeToken())) {
            //轻资产预借款相关
            String lendType = lendV2CacheService.queryPreLoanType(buildVcodeSendExtendParamDataBo.getInput().getLoanLifeToken());
            if (StringUtils.isBlank(lendType)) {
                lendType = lendV2CacheService.getLendTypeNotErr(buildVcodeSendExtendParamDataBo.getInput().getLoanLifeToken());
            }
            if (StringUtil.isNotEmpty(lendType) && LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
                extendParams.put(HbloandealConstants.SUB_SCENE_CODE, "preloan_L");
            }
        }
    }

    /**
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamLoanLifeToken(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        if (StringUtils.isNotBlank(buildVcodeSendExtendParamDataBo.getInput().getLoanLifeToken())) {
            extendParams.put(HbloandealConstants.LOAN_LIFE_TOKEN, buildVcodeSendExtendParamDataBo.getInput().getLoanLifeToken());
        }
    }

    /**
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamRepaymentList(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        extendParams.put(HbloandealConstants.REPAYMENT_LIST, buildVcodeSendExtendParamDataBo.getRepayList());
    }

    /**
     * 构建场景参数
     *
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamScene(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        extendParams.put(HbloandealConstants.SCENE, buildVcodeSendExtendParamDataBo.getInput().getScene());
    }

    /**
     * 构建订单号
     *
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamOrderNo(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        try {
            VCodeSendInput input = buildVcodeSendExtendParamDataBo.getInput();
            List<StagePlanDom> stagePlanDomList = buildVcodeSendExtendParamDataBo.getStagePlanDomList();
            if (VCodeSceneCode.REPAY.equals(input.getScene()) && CollectionUtils.isNotEmpty(stagePlanDomList)) {
                Map<String, Object> vCodeExtraData = input.getVCodeExtraData();
                if (MapUtils.isNotEmpty(vCodeExtraData)) {
                    List<String> repaymentList = (List<String>) vCodeExtraData.get(HbloandealConstants.REPAYMENT_LIST);
                    if (CollectionUtils.isNotEmpty(repaymentList)) {
                        StagePlanDom stagePlan;
                        if (PendingRepaymentTypeEnum.TOTAL.name().equals(vCodeExtraData.get(HbloandealConstants.REPAYMENT_TYPE))) {
                            stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getOrderNo())).findFirst().orElse(new StagePlanDom());
                        } else {
                            stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).findFirst().orElse(new StagePlanDom());
                        }
                        extendParams.put(HbloandealConstants.ORDER_NO, stagePlan.getOrderNo());
                    }
                } else {
                    extendParams.put(HbloandealConstants.ORDER_NO, stagePlanDomList.get(0).getOrderNo());
                }
            }
            //还款新绑储蓄卡场景,通过分期计划确认订单号，并放入扩展字段中
            if (VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())) {
                buildBindDebitCardOrderNo(buildVcodeSendExtendParamDataBo, extendParams, stagePlanDomList);
            }
        } catch (Exception e) {
            log.warn("扩展参数-订单号构造异常", e);
        }

    }

    /**
     * 构造扩展参数订单号——还款绑卡场景
     *
     * @param buildVcodeSendExtendParamDataBo,extendParams,stagePlanDomList 动码扩展参数构造实体，扩展参数，分期计划列表
     */
    private static void buildBindDebitCardOrderNo(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams, List<StagePlanDom> stagePlanDomList) {
        List<String> repaymentList = buildVcodeSendExtendParamDataBo.getRepayList();
        if (CollectionUtils.isNotEmpty(repaymentList) && CollectionUtils.isNotEmpty(stagePlanDomList)) {
            //如repayList中没有分期号，则通过订单号过滤
            StagePlanDom stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).findFirst().orElse(new StagePlanDom());
            if (StringUtils.isBlank(stagePlan.getOrderNo())) {
                stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getOrderNo())).findFirst().orElse(new StagePlanDom());
            }
            extendParams.put(HbloandealConstants.ORDER_NO, stagePlan.getOrderNo());
        }
    }

    private List<StagePlanDom> buildParamDataPrepare(VCodeSendInput input, PreBindDebitCardReq req) {
        if (VCodeSceneCode.REPAY.equals(input.getScene()) || VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())) {
            //传入参数请求订单分期计划
            StagePlanQueryReq stagePlanQueryReq = new StagePlanQueryReq();
            stagePlanQueryReq.setFetchPendingPlan(true);
            stagePlanQueryReq.setUid(req.getUid());
            List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
            if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
                return stagePlanDoms.stream().filter(stagePlanDom -> StagePlanStatusEnum.LENDING.name().equals(stagePlanDom.getPlanStatus())).collect(Collectors.toList());
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    /**
     * 构建期数信息
     *
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamStage(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        VCodeSendInput input = buildVcodeSendExtendParamDataBo.getInput();
        List<StagePlanDom> stagePlanDomList = buildVcodeSendExtendParamDataBo.getStagePlanDomList();
        boolean lendBindCard = VCodeSceneCode.LEND.equals(input.getScene()) || (VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())
                && !BindCardSubSceneEnums.REPAY_NEW_BIND_CARD.name().equals(input.getSubScene()));
        if (lendBindCard) {
            // 无资方或者产品id不传
            if (StringUtils.isBlank(input.getAssetBank()) || StringUtils.isBlank(input.getAssetProductId())) {
                return;
            }
            String stage = StringUtils.isBlank(input.getLoanLifeToken()) || lendV2CacheService.getStage(input.getLoanLifeToken()) == null ? null : lendV2CacheService.getStage(input.getLoanLifeToken()).toString();
            extendParams.put(HbloandealConstants.STAGE, stage);
        } else if (VCodeSceneCode.REPAY.equals(input.getScene()) && CollectionUtils.isNotEmpty(stagePlanDomList)) {
            Map<String, Object> vCodeExtraData = input.getVCodeExtraData();
            if (MapUtils.isNotEmpty(vCodeExtraData)) {
                List<String> repaymentList = (List<String>) vCodeExtraData.get(HbloandealConstants.REPAYMENT_LIST);
                if (CollectionUtils.isNotEmpty(repaymentList)) {
                    StagePlanDom stagePlan;
                    if (PendingRepaymentTypeEnum.TOTAL.name().equals(vCodeExtraData.get(HbloandealConstants.REPAYMENT_TYPE))) {
                        stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getOrderNo())).findFirst().orElse(new StagePlanDom());
                    } else {
                        stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).findFirst().orElse(new StagePlanDom());
                    }
                    extendParams.put(HbloandealConstants.STAGE, stagePlan.getCurrStage().toString());
                }
            } else {
                extendParams.put(HbloandealConstants.STAGE, stagePlanDomList.get(0).getCurrStage().toString());
            }
        }
    }

    /**
     * 构建借款金额
     *
     * @param buildVcodeSendExtendParamDataBo
     * @param extendParams
     */
    private void buildParamLendAmt(BuildVcodeSendExtendParamDataBo buildVcodeSendExtendParamDataBo, Map<String, Object> extendParams) {
        VCodeSendInput input = buildVcodeSendExtendParamDataBo.getInput();
        List<StagePlanDom> stagePlanDomList = buildVcodeSendExtendParamDataBo.getStagePlanDomList();
        boolean lendBindCard = VCodeSceneCode.LEND.equals(input.getScene()) || (VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())
                && !BindCardSubSceneEnums.REPAY_NEW_BIND_CARD.name().equals(input.getSubScene()));
        if (lendBindCard) {
            // 无资方或者产品id不传
            if (StringUtils.isBlank(input.getAssetBank()) || StringUtils.isBlank(input.getAssetProductId())) {
                return;
            }
            String lendAmount = StringUtils.isBlank(input.getLoanLifeToken()) || lendV2CacheService.getLendAmount(input.getLoanLifeToken()) == null ? null : lendV2CacheService.getLendAmount(input.getLoanLifeToken()).toString();
            extendParams.put(HbloandealConstants.LEND_AMOUNT, lendAmount);
        } else if (VCodeSceneCode.REPAY.equals(input.getScene()) && CollectionUtils.isNotEmpty(stagePlanDomList)) {
            Map<String, Object> vCodeExtraData = input.getVCodeExtraData();
            if (MapUtils.isNotEmpty(vCodeExtraData)) {
                List<String> repaymentList = (List<String>) vCodeExtraData.get(HbloandealConstants.REPAYMENT_LIST);
                if (CollectionUtils.isNotEmpty(repaymentList)) {
                    StagePlanDom stagePlan;
                    if (PendingRepaymentTypeEnum.TOTAL.name().equals(vCodeExtraData.get(HbloandealConstants.REPAYMENT_TYPE))) {
                        stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getOrderNo())).findFirst().orElse(new StagePlanDom());
                    } else {
                        stagePlan = stagePlanDomList.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).findFirst().orElse(new StagePlanDom());
                    }
                    extendParams.put(HbloandealConstants.LEND_AMOUNT, stagePlan.getLeftAmount());
                }
            } else {
                extendParams.put(HbloandealConstants.LEND_AMOUNT, stagePlanDomList.get(0).getLeftAmount());
            }
        }
    }

    private void tongChengInComing(VCodeSendInput input, PreBindDebitCardReq req) {
        boolean buildLendParams = (VCodeSceneCode.LEND.equals(input.getScene()) || VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())) && StringUtils.isNotBlank(input.getLoanLifeToken());
        if (buildLendParams) {
            String lendAmount;
            String stage;
            lendAmount = lendV2CacheService.getLendAmount(input.getLoanLifeToken()) == null ? null : lendV2CacheService.getLendAmount(input.getLoanLifeToken()).toString();
            stage = lendV2CacheService.getStage(input.getLoanLifeToken()) == null ? null : lendV2CacheService.getStage(input.getLoanLifeToken()).toString();

            if (StringUtils.isEmpty(lendAmount) || StringUtils.isEmpty(stage)) {
                lendAmount = cacheService.get(input.getLoanLifeToken() + LEND_AMOUNT_V1);
                stage = cacheService.get(input.getLoanLifeToken() + STAGE_V1);
            }

            HashMap<String, Object> map = new HashMap<>();
            map.put(HbloandealConstants.LEND_AMOUNT, lendAmount);
            map.put(HbloandealConstants.STAGE, stage);
            req.setExtend(map);

        } else if (VCodeSceneCode.REPAY.equals(input.getScene()) || VCodeSceneCode.SWITCH_DEBIT_CARD.equals(input.getScene())) {
            //传入参数请求订单分期计划
            StagePlanQueryReq stagePlanQueryReq = new StagePlanQueryReq();

            stagePlanQueryReq.setFetchPendingPlan(true);
            stagePlanQueryReq.setUid(req.getUid());
            List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);

            if (CollectionUtils.isEmpty(stagePlanDoms)) {
                return;
            }

            List<StagePlanDom> collect = stagePlanDoms.stream().filter(stagePlanDom -> BankConstants.TCQZC.equals(stagePlanDom.getAssetBank()) && StagePlanStatusEnum.LENDING.name().equals(stagePlanDom.getPlanStatus())).collect(Collectors.toList());

            if (CollectionUtils.isEmpty(collect)) {
                return;
            }
            HashMap<String, Object> map = getExtraData(input, collect);
            req.setExtend(map);
        }
    }

    /**
     * 获取同程还款订单信息
     *
     * @param input
     * @param collect
     * @return
     */
    private HashMap<String, Object> getExtraData(VCodeSendInput input, List<StagePlanDom> collect) {
        HashMap<String, Object> map = new HashMap<>();
        Map<String, Object> vCodeExtraData = input.getVCodeExtraData();
        if (MapUtils.isNotEmpty(vCodeExtraData)) {
            List<String> repaymentList = (List<String>) vCodeExtraData.get(HbloandealConstants.REPAYMENT_LIST);
            if (CollectionUtils.isNotEmpty(repaymentList)) {
                StagePlanDom stagePlan;
                if (PendingRepaymentTypeEnum.TOTAL.name().equals(vCodeExtraData.get(HbloandealConstants.REPAYMENT_TYPE))) {
                    stagePlan = collect.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getOrderNo())).findFirst().orElse(new StagePlanDom());
                } else {
                    stagePlan = collect.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).findFirst().orElse(new StagePlanDom());
                }
                map.put(HbloandealConstants.LEND_AMOUNT, stagePlan.getLeftAmount());
                map.put(HbloandealConstants.STAGE, stagePlan.getCurrStage().toString());
                map.put(HbloandealConstants.ORDER_NO, stagePlan.getOrderNo());
            }
        } else {
            map.put(HbloandealConstants.LEND_AMOUNT, collect.get(0).getLeftAmount());
            map.put(HbloandealConstants.STAGE, collect.get(0).getCurrStage().toString());
            map.put(HbloandealConstants.ORDER_NO, collect.get(0).getOrderNo());
        }
        return map;
    }

    /**
     * 获取vCodeExtraData里面的订单列表参数传到cardengine 然后在传给资金，资金自由确定是否把订单传给资方
     *
     * @param vCodeExtraData
     * @return
     */
    private List<String> getRepaymentOrderIds(Map<String, Object> vCodeExtraData) {
        List<String> repaymentList = new ArrayList<>();
        if (MapUtils.isNotEmpty(vCodeExtraData)) {
            repaymentList = (List<String>) vCodeExtraData.get(HbloandealConstants.REPAYMENT_LIST);
        }
        return repaymentList;
    }

    /**
     * 根据 CardId 获取卡号，并返回卡中记录的手机号
     *
     * @param req
     */
    private String assembleCardInfoByCardIdAndGetCardMobile(PreBindDebitCardReq req) {
        String cardId = req.getCardId();
        if (StringUtils.isBlank(cardId)) {
            return null;
        }
        CardBo cardBo = getCardByCardId(cardId);
        if (cardBo == null) {
            throw new CjjClientException(ErrorResponseConstants.CAN_NOT_FIND_CARD_CODE, ErrorResponseConstants.CAN_NOT_FIND_CARD_MSG);
        }
        req.setCardNo(cardBo.getCardNo());
        if (StringUtils.isNotEmpty(cardBo.getMobile())) {
            req.setMobile(cardBo.getMobile());
        }
        return cardBo.getMobile();
    }

    public CardBo getCardByCardId(String cardId) {
        String uid = ParameterThreadLocal.getUid();
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(uid, cardId);
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            return cardDelegator.getCardsByCardNo(cardId);
        }
        return modelMapper.map(cardWrapper.getCard(), CardBo.class);
    }

    /**
     * 获取客户端动码验证弹窗的话术提示
     *
     * @param vCodeChannel
     * @return
     */
    public String getPopTips(SignCardChannelCode vCodeChannel) {
        if (SignCardChannelCode.isDocking(vCodeChannel) || SignCardChannelCode.isPayment(vCodeChannel)) {
            return configs.getVcodeConfig().getIssuerOrAssetBankSend();
        }
        return null;
    }

    /**
     * 根据系统已有的记录，获取用户身份证号，真实姓名，手机号
     *
     * @param req
     */
    private void assembleUserInfo(PreBindDebitCardReq req) {
        if (StringUtils.isNotBlank(req.getUserName()) && StringUtils.isNotBlank(req.getIdNo())) {
            return;
        }
        User user = userDelegator.getUserInfo(req.getUid());
        req.setMobile(LPUtils.nvl(req.getMobile(), user.getMobile()));
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(req.getUid());
        if (userRealInfo != null) {
            req.setIdNo(userRealInfo.getCertificateNo());
            req.setUserName(userRealInfo.getUname());
        } else {
            UserApplyInfo userApplyInfo = userApplyInfoDelegator.getUserApplyInfo(req.getUid());
            req.setIdNo(userApplyInfo.getIdentificationNo());
            req.setUserName(userApplyInfo.getName());
        }
    }

    /**
     * 根据业务类型获取用于 VCODE 系统的验证码模板
     *
     * @param bizType
     * @return
     */
    private VcodeTemplate getVCodeTemplate(BizTypeCode bizType) {
        if (bizType == null) {
            return VcodeTemplate.COMMON;
        }
        switch (bizType) {
            case BALANCE_TRANSFER:
            case CASH:
            case BUSINESS_LOAN:
            case HB_IMPREST:
            case TRIAL_FUND:
                return VcodeTemplate.LEND;
            case HUGE_LOAN:
            case LARGE_LOAN:
                return VcodeTemplate.LARGE_LOAN;
            default:
                return VcodeTemplate.COMMON;
        }
    }

    /**
     * 根据不同场景发送动码
     *
     * @param sceneEnum
     * @return
     */
    public ISceneService selectSceneService(VCodeSceneCode sceneEnum) {
        switch (sceneEnum) {
            case BIND_DEBIT_CARD:
                return bindDebitCardSceneServiceImpl;
            case SIGN_DEBIT_CARD:
                return signDebitCardSceneServiceImpl;
            case LEND_NEW:
            case SWITCH_DEBIT_CARD:
                return switchDebitCardSceneServiceImpl;
            case LEND:
                return lendLightHeavyService;
            case LEND_SUBMIT:
            case MY_BILL:
            case REPAY:
                return userPaySceneServiceImpl;
            case RE_BIND:
                return reBindSceneServiceImpl;
            default:
                throw new CjjClientException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, "协议支付 SceneService 选择异常");
        }
    }


    /**
     * 是否展示重新签约入口
     *
     * @param uid    uid
     * @param cardId 卡Id
     * @return true-展示入口
     */
    public boolean showResignEntry(String uid, String cardId) {
        Integer showResignEntrySwitch = configs.getShowResignEntrySwitch();
        if (showResignEntrySwitch == 0) {
            return false;
        }

        if (StringUtils.isBlank(uid)) {
            uid = ParameterThreadLocal.getUid();
        }

        // 没有默认卡不展示重新签约入口
        DefaultDebitCardResp debitCardResp = rpcServiceWrapper.getDefaultCard(uid);
        if (Objects.isNull(debitCardResp)) {
            return false;
        }

        List<PaymentContractNoResp> resp = getPaymentSignTimes(cardId);
        if (resp.isEmpty()) {
            return true;
        }
        int todaySign = 0;
        for (PaymentContractNoResp contract : resp) {
            if (DateUtil.isNow(contract.getCreatedAt())) {
                todaySign++;
            }
        }
        String timesStr = cacheService.get(ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name());
        log.debug(ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name() + ":SUCCESS, {}", timesStr);
        if (StringUtils.isNotBlank(timesStr)) {
            todaySign += Integer.parseInt(timesStr);
        }

        int totalSignTimes = resp.size();
        Integer maxResignPaymentTimes = configs.getMaxResignEntryTimes();
        return totalSignTimes < maxResignPaymentTimes && todaySign == 0;
    }


    /**
     * 要进行协议支付的资方；
     * //在前置的配置的和资方协议支付的资方列表
     *
     * @param uid    uid
     * @param cardId 卡号
     * @return 需要进行协议支付的资方；
     */
    public List<BankAssetBo> notResignBankInConfList(String uid, String cardId) {
        List<BankAssetBo> result = Lists.newArrayList();
        Integer showResignEntrySwitch = configs.getShowResignEntrySwitch();
        if (showResignEntrySwitch == 0) {
            return result;
        }

        if (StringUtils.isBlank(uid)) {
            uid = ParameterThreadLocal.getUid();
        }

        // 今日签约次数
        int todaySign = 0;
        List<PaymentContractNoResp> resp = getPaymentSignTimes(cardId);
        for (PaymentContractNoResp contract : resp) {
            if (DateUtil.isNow(contract.getCreatedAt())) {
                todaySign++;
            }
        }

        // 超过了今天支付的次数，
        // 今天签约次数 =资方签约次数+payment签约次数；
        String timesStr = cacheService.get(ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name());
        log.debug("查询资方签约: " + ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name() + ":SUCCESS, {}", timesStr);
        if (StringUtils.isNotBlank(timesStr)) {
            todaySign = todaySign + Integer.parseInt(timesStr);
        }
        if (todaySign >= configs.getMaxResignPaymentTimesIncludeBankSwitch()) {
            log.info("今日签约次数:{}", todaySign);
            return result;
        }

        // 没有默认卡不展示重新签约入口
        DefaultDebitCardResp debitCardResp = rpcServiceWrapper.getDefaultCard(uid);
        if (Objects.isNull(debitCardResp)) {
            return result;
        }
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        if (null == cardWrapper || null == cardWrapper.getCard()) {
            log.debug("获取卡信息出错，uid:{}, cardId:{}", uid, cardId);
            return result;
        }
        List<BankAssetBo> bankAssets = configs.getResignBanks();
        Map<String, Future<Boolean>> resignStatusMap = Maps.newHashMap();
        for (BankAssetBo bankAssetBo : bankAssets) {
            CardIsSignedReq req = new CardIsSignedReq(uid, bankAssetBo.getBank(), cardWrapper.getCard().getCardNo());
            resignStatusMap.put(bankAssetBo.getAssetId(), taskExecutor.submit(() -> bankGatewayProxyService.isFundSigned(req)));
        }
        for (Map.Entry<String, Future<Boolean>> resignStatus : resignStatusMap.entrySet()) {
            try {
                log.debug("{} 签约状态查询：{}", resignStatus.getKey(), resignStatus.getValue().get());
                if (Boolean.FALSE.equals(resignStatus.getValue().get())) {
                    Optional<BankAssetBo> bankAssetBoOptional = bankAssets.stream().filter(bankAssetBo -> resignStatus.getKey().equalsIgnoreCase(bankAssetBo.getAssetId())).findFirst();
                    bankAssetBoOptional.ifPresent(result::add);
                }
            } catch (Exception e) {
                log.error("签约状态查询失败，uid:{}, message: {}", uid, e);
            }
        }

        List<BankAssetBo> banks = Lists.newArrayList();
        for (BankAssetBo bankAssetBo : bankAssets) {
            if (result.stream().anyMatch(bank -> bankAssetBo.getAssetId().equals(bank.getAssetId()))) {
                banks.add(bankAssetBo);
            }
        }
        log.info("未协议签约资方信息:{}, uid:{}", JSON.toJSONString(banks), uid);
        return banks;
    }


    /**
     * 判断是否需要签约协议支付 银行卡签约次数超过配置次数则不需要签约
     *
     * @param uid    uid
     * @param cardId 卡Id
     * @return 是否需要跟payment签约 true-不需要签约  false-需要
     */
    public boolean notNeedSign(String uid, String cardId) {
        return !needSign(uid, cardId);

    }

    /**
     * payment签约记录
     *
     * @param cardId
     * @return
     */
    public List<PaymentContractNoResp> getPaymentSignTimes(String cardId) {
        List<PaymentContractNoResp> resp = new ArrayList<>();
        try {
            CardBo cardInfo = getCardByCardId(cardId);
            if (Objects.isNull(cardInfo) || StringUtils.isBlank(cardInfo.getCardNo())) {
                return resp;
            }

            resp = paymentFeignClient.getContractNosByCardNo(cardInfo.getCardNo());
            return resp;

        } catch (Exception e) {
            log.warn("getPaymentSignTimes error:", e);
            return resp;
        }
    }

    /**
     * 判断是否需要签约协议支付 银行卡签约次数超过配置次数则不需要签约
     *
     * @param uid    uid
     * @param cardId 卡Id
     * @return 是否需要签约 true-需要签约  false-不需要
     */
    public boolean needSign(String uid, String cardId) {
        List<PaymentContractNoResp> resp = getPaymentSignTimes(cardId);
        if (resp.isEmpty()) {
            return true;
        }

        int signTimes = resp.size();
        Integer maxResignPaymentTimes = configs.getMaxResignPaymentTimes();
        return signTimes < maxResignPaymentTimes;

    }

    /**
     * 发动码和验动码异常抛给客户端
     *
     * @return
     */
    public CjjClientException buildUnifyCodeException(String hbCode) {
        if (StringUtils.isEmpty(hbCode) || "C-10000".equals(hbCode)) {
            return new CjjClientException(cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.VERIFY_VCODE_FAIL_UNKNOWN_CODE, cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.VERIFY_VCODE_FAIL_UNKNOWN_MSG);
        }

        DictItem dictItem = dictClient.getDictItem(CommonConstants.SEND_VERIFY_CODE_MSG, hbCode);
        if (dictItem == null || dictItem.getDictCode() == null) {
            dictItem = dictClient.getDictItem(CommonConstants.SEND_VERIFY_CODE_MSG, CommonConstants.DEFAULT);
        }
        String mappingExceptionMsg = dictItem.getDictItemName();
        int errorCode = Integer.parseInt(hbCode);
        return new CjjClientException(errorCode, mappingExceptionMsg, CjjException.ErrorLevel.NORMAL);
    }

    /**
     * 获取assertId
     *
     * @param repayList
     * @return
     */
    private String pickAssetProduct(List<String> repayList) {
        if (CollectionUtils.isEmpty(repayList)) {
            return null;
        }
        try {
            for (String planNo : repayList) {
                String orderNo = planNo.substring(0, planNo.length() - 4);
                StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), null, Lists.newArrayList(orderNo), null, true, false);
                if (null != ordersInfo && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                    return ordersInfo.getOrdersInfoList().get(0).getAssetId();
                }
            }
        } catch (Exception err) {
            log.info("获取assertId失败，{}", repayList);
        }

        return null;
    }

    /**
     * 信用飞尝试调用paymentengine接口
     *
     * @param req 入参准备
     * @return 发送动码返回
     */
    public VCodeSendOutput tryBindCard(PreBindDebitCardReq req, VCodeSendInput input, ProtocolSignSprklingResultBo protocolSignSprklingResultBo) {
        String bizSerial = UUID.randomUUID().toString();

        Map<String, Object> extend = req.getExtend();
        if (MapUtils.isNotEmpty(extend)) {
            extend.remove("subSceneCode");
            extend.remove("loanLifeToken");
        }
        String lendType = input.getLendType();
        String subSceneCode = LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType) ? "preloan_L" : "L";
        SceneCodeEnum sceneCode = VCodeSceneCode.REPAY.equals(input.getScene()) || VCodeSceneCode.MY_BILL.equals(input.getScene()) ? SceneCodeEnum.REPAY : SceneCodeEnum.LEND;
        if (!LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
            if (VCodeSceneCode.BIND_DEBIT_CARD.equals(input.getScene())) {
                subSceneCode = CommonConstants.NEW_BIND;
            } else if (VCodeSceneCode.SWITCH_DEBIT_CARD.equals(input.getScene())) {
                subSceneCode = CommonConstants.SET_PRI_REPAYCARD;
                sceneCode = SceneCodeEnum.WALLET;
            }
        }
        BusinessTypeEnum busiType = BusinessTypeEnum.BALANCE_TRANSFER;
        if (switchConfigService.fixBindCardBusiTypeSwitch() && BizTypeCode.isEnjoyPay(input.getProductType())) {
            busiType = BusinessTypeEnum.valueOf(input.getProductType());
        }
        // 子场景码优化REQ-23351 后续清理上面subscenecode逻辑
        if (switchConfigService.bindCardSubSceneCodeSwitch() && StringUtils.isNotBlank(input.getSubScene())) {
            subSceneCode = configs.getBindCardSubSceneCodes().get(input.getSubScene());
        }
        TryBindCardReq tryBindCardReq = TryBindCardReq.builder()
                .bizSerial(bizSerial)
                .uid(req.getUid())
                .cardNo(req.getCardNo())
                .loanLifeToken(input.getLoanLifeToken())
                .certificateType(CertificateType.ID_CARD)
                .certificateNo(req.getIdNo())
                .bankMobile(req.getMobile())
                .verifyType(VerifyTypeEnum.SMS_TEXT)
                .transType(TransTypeEnum.BIND_CARD)
                .subTransType(SignCardTypeEnum.AGREEMENT)
                .subSceneCode(subSceneCode)
                .sceneCode(sceneCode)
                .assetBank(StringUtils.isBlank(req.getAssetBank()) ? null : BankEnum.valueOf(req.getAssetBank()))
                .assetId(req.getAssetProductId())
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiType(busiType)
                .reqExtInfo(extend)
                .requestSource("hbloandeal")
                .userName(req.getUserName())
                .certificateNo(req.getIdNo())
                .build();
        TryBindCardResp tryBindCardResp;
        tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);

        if (TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus()) && !NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
            // 记录paymentengine原始报错，切面里使用
            lendV2CacheService.cachePaymentEngineErrorMessage(tryBindCardResp.getMessage(), input.getLoanLifeToken());
            throw buildUnifyCodeException(tryBindCardResp.getHbCode().toString());
        }
        //
        if (NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
            return dealPENotSendVCode(req, input, protocolSignSprklingResultBo, tryBindCardReq, tryBindCardResp);
        } else {
            //paymentEngine需要verifySerial和transSerial做动码验证
            return VCodeSendOutput.builder()
                    .needVerifyCode(!NOT_SEND_CODE.equals(tryBindCardResp.getHbCode()))
                    .seqNo(tryBindCardResp.getTransSerial() + "&" + tryBindCardResp.getVerifySerial())
                    .tip(configs.getVcodeConfig().getIssuerOrAssetBankSend())
                    .mobile(req.getMobile())
                    .build();
        }
    }

    /**
     * 处理paymentengine返回不需要发码的处理
     *
     * @param req
     * @param input
     * @param protocolSignSprklingResultBo
     * @param tryBindCardReq
     * @param tryBindCardResp
     * @return
     */
    private VCodeSendOutput dealPENotSendVCode(PreBindDebitCardReq req, VCodeSendInput input, ProtocolSignSprklingResultBo protocolSignSprklingResultBo, TryBindCardReq tryBindCardReq, TryBindCardResp tryBindCardResp) {
        boolean mustSendVCode = req.getMustSendVCode() || (Objects.nonNull(protocolSignSprklingResultBo) && protocolSignSprklingResultBo.getMustNeedVCode());
        if (mustSendVCode) {
            // 如果业务要求必须要发码，则走vcode进行动码发送
            if (VCodeSceneCode.LEND.equals(input.getScene())) {
                return vCodeService.sendVCode(Meta.SmsType.SMS, VcodeTemplate.LEND.getTemplateId().toString(), tryBindCardResp.getBizSerial(), tryBindCardReq.getLoanLifeToken());
            } else {
                return vcodeHandleService.hbvCode(tryBindCardReq, tryBindCardResp);
            }
        } else {
            // 否则返回不需要验码
            return VCodeSendOutput.builder()
                    .needVerifyCode(false)
                    .build();
        }
    }

    @Override
    public void paymentEngineCodeVerify(VCodeVerifyInput verifyInput) {
        String[] split = verifyInput.getSeqNo().split(SYMBOL);
        ConfirmBindCardReq confirmBindCardReq = ConfirmBindCardReq.builder().transSerial(split[0]).verifySerial(split[1]).verifyValue(verifyInput.getVcode()).build();
        ConfirmBindCardResp resp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);

        if (TransStatus.FAILURE.name().equals(resp.getTransStatus())) {
            resignLogService.updateResignLogByVerifyStatus(verifyInput.getSeqNo(), BaseResutStatusEnums.FAILED.name());
            throw buildUnifyCodeException(resp.getHbCode().toString());
        }
        resignLogService.updateResignLogByVerifyStatus(verifyInput.getSeqNo(), BaseResutStatusEnums.SUCCESS.name());
    }

    @Override
    public void insertResignLocationInfo(ResignLocationInfoInsertReq resignLocationInfoInsertReq) {
        try {
            userLocationInfoService.insertUserLocationInfo(resignLocationInfoInsertReq);
        } catch (Exception e) {
            log.error("重签约落log数据异常：{}", JSON.toJSONString(resignLocationInfoInsertReq), e);
        }
    }

    @Override
    public void verifyVcode(VerifyVCodeReq verifyVCodeReq) {

        VCodeVerifyInput input = modelMapper.map(verifyVCodeReq, VCodeVerifyInput.class);
        if (vcodeHandleService.hbvCodeSend(input)) {
            vcodeHandleService.vCodeVerify(input);
        } else if (lendV2CardService.isPaymentEngine(input.getSeqNo())) {
            paymentEngineCodeVerify(input);
        } else {
            signCardVCodeVerify(input);
        }
    }

    @Override
    public OutSideBindCardPageResp outSideBindCardPage(OutSideBindCardPageReq outSideBindCardPageReq) {

        // precheck
        OutSideBindCardPageBo outSideBindCardPageBo = configs.getOutSideBindCardPageBo();
        boolean checkPass = StringUtils.isBlank(outSideBindCardPageReq.getAssetBank())
                || CollectionUtils.isEmpty(outSideBindCardPageBo.getLendAssetBanks())
                || !outSideBindCardPageBo.getLendAssetBanks().contains(outSideBindCardPageReq.getAssetBank());
        if (checkPass) {
            return OutSideBindCardPageResp.builder()
                    .jumpThirdPage(false)
                    .build();
        } else {
            // 组装请求参数
            OneClickBindCardApplyReq oneClickBindCardApplyReq = buildBindCardApplyReq(outSideBindCardPageReq, SceneCodeEnum.LEND.name(), outSideBindCardPageBo);
            OneClickBindCardApplyResp oneClickBindCardApplyResp = oneClickBindCardFeignClient.oneClickBindCardApply(oneClickBindCardApplyReq);
            if (VcodeHandleService.CONFIRM_NO_CODE_BIND_CARD_SUCC_CODE.equals(oneClickBindCardApplyResp.getHbCode())) {
                return OutSideBindCardPageResp.builder()
                        .jumpThirdPage(true)
                        .thirdPageUrl(oneClickBindCardApplyResp.getBankUrl())
                        .jumpThirdDesc(outSideBindCardPageBo.getJumpThirdDesc())
                        .build();
            } else {
                throw new CjjClientException(cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.CARD_DEAL_ERR_CODE, cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.CARD_DEAL_ERR_MSG);
            }
        }
    }

    /**
     * 一键绑卡申请参数
     *
     * @param outSideBindCardPageReq
     * @return
     */
    private OneClickBindCardApplyReq buildBindCardApplyReq(OutSideBindCardPageReq outSideBindCardPageReq, String scene, OutSideBindCardPageBo outSideBindCardPageBo) {
        // 客户中心sdk迁移
        CustomerInfoRes customerInfoRes = customerSdk.queryCustomerInfo(CustomerInfoReq.builder()
                .uid(outSideBindCardPageReq.getUid())
                .build());
        if (Objects.isNull(customerInfoRes)) {
            throw new CjjClientException(cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.USER_IDCAR_INFO_NOT_EXIST_ERROR_CODE, cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.USER_IDCAR_INFO_NOT_EXIST_ERROR_MSG);
        }
        return OneClickBindCardApplyReq
                .builder()
                .cardType(CardTypeEnum.DEBIT)
                .transType(TransTypeEnum.PARTNER_BIND_CARD)
                .bizSerial(UUID.randomUUID().toString())
                .userName(customerInfoRes.getName())
                .subTransType(SignCardTypeEnum.AGREEMENT)
                .pageUrl(outSideBindCardPageBo.getNotifyUrl())
                .sceneCode(SceneCodeEnum.valueOf(scene))
                .uid(customerInfoRes.getUid())
                .certificateNo(customerInfoRes.getIdentificationNo())
                .certificateType(CertificateType.ID_CARD)
                .requestSource(HbloandealConstants.SERVICE_NAME)
                .assetBank(BankEnum.valueOf(outSideBindCardPageReq.getAssetBank()))
                .assetId(outSideBindCardPageReq.getAssetId())
                .build();
    }


    /**
     * 是否需要展示入口
     *
     * @param uid    用户ID
     * @param cardId 卡号
     * @return true： 显示入口， false： 不显示
     */
    public ResignBo resignEntryInfo(String uid, String cardId, String scene) {
        Integer showResignEntrySwitch = configs.getShowResignEntrySwitch();
        if (showResignEntrySwitch == 0) {
            return ResignBo.builder().needSign(false).build();
        }

        if (StringUtils.isBlank(uid)) {
            uid = ParameterThreadLocal.getUid();
        }

        // 没有默认卡不展示重新签约入口
        DefaultDebitCardResp debitCardResp = rpcServiceWrapper.getDefaultCard(uid);
        if (Objects.isNull(debitCardResp)) {
            return ResignBo.builder().needSign(false).build();
        }
        if (null == cardId) {
            return ResignBo.builder().needSign(false).build();
        }

        List<PaymentContractNoResp> resp = getPaymentSignTimes(cardId);
        // 不是借款提交接口，需要1.N日无签约 2. 支付宝 3. payment 次数；
        if (!"LEND_SUBMIT".equalsIgnoreCase(scene)) {
            return buildBillResignBo(uid, resp);
        } else {
            return buildSubmitResignBo(uid, cardId, resp);

        }


    }

    /**
     * 构建提交场景签约参数
     *
     * @param uid    用户ID
     * @param cardId 卡信息
     * @param resp   payment 渠道签约返回信息
     * @return
     */
    private ResignBo buildSubmitResignBo(String uid, String cardId, List<PaymentContractNoResp> resp) {
        if (resp.isEmpty()) {
            resp = Lists.newArrayList();
        }
        // payment 有签约记录
        int allowSign = 0;
        for (PaymentContractNoResp contract : resp) {
            if (DateUtil.isBetweenDays(contract.getCreatedAt(), repayConfigs.getReSignAllowDays())) {
                allowSign++;
            }
        }

        // 超过了今天支付的次数，
        // 今天签约次数 =资方签约次数+payment签约次数；
        String timesStr = cacheService.get(uid + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name());
        log.info("查询资方签约: " + uid + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name() + ":SUCCESS, {}", timesStr);
        if (StringUtils.isNotBlank(timesStr)) {
            allowSign = allowSign + Integer.parseInt(timesStr);
        }
        if (allowSign >= configs.getMaxResignPaymentTimesIncludeBankSwitch()) {
            log.info("今日包含资方签约次数:{}", allowSign);
        } else {
            //2.资方
            List<BankAssetBo> bankAssets = configs.getResignBanks();
            Map<String, Future<Boolean>> resignStatusMap = Maps.newHashMap();
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, cardId);
            if (null != cardWrapper) {
                List<BankAssetBo> resignBanks = Lists.newArrayList();

                for (BankAssetBo bankAssetBo : bankAssets) {
                    CardIsSignedReq req = new CardIsSignedReq(uid, bankAssetBo.getBank(), cardWrapper.getCard().getCardNo());
                    resignStatusMap.put(bankAssetBo.getAssetId(), taskExecutor.submit(() -> bankGatewayProxyService.isFundSigned(req)));
                }
                for (Map.Entry<String, Future<Boolean>> resignStatus : resignStatusMap.entrySet()) {
                    try {
                        log.info("{} 签约状态查询：{}", resignStatus.getKey(), resignStatus.getValue().get());
                        if (Boolean.FALSE.equals(resignStatus.getValue().get())) {
                            Optional<BankAssetBo> bankAssetBoOptional = bankAssets.stream().filter(bankAssetBo -> resignStatus.getKey().equalsIgnoreCase(bankAssetBo.getAssetId())).findFirst();
                            bankAssetBoOptional.ifPresent(resignBanks::add);
                        }
                    } catch (Exception e) {
                        log.error("签约状态查询失败，uid:{}, message: {}", uid, e);
                    }
                }

                //重新确认顺序
                List<BankAssetBo> banks = Lists.newArrayList();
                for (BankAssetBo bankAssetBo : bankAssets) {
                    if (resignBanks.stream().anyMatch(bank -> bankAssetBo.getAssetId().equals(bank.getAssetId()))) {
                        banks.add(bankAssetBo);
                    }
                }
                log.info("未协议签约资方信息:{}, uid:{}", JSON.toJSONString(banks), uid);
                if (!banks.isEmpty()) {
                    return ResignBo.builder().needSign(true).type("docking").bankList(banks).build();
                }
            }
        }


        //3. 支付宝

        boolean supportSignAlipay = supportSignAlipay(uid);
        log.info("用户{}支付支付宝签约{}", uid, supportSignAlipay);
        if (Boolean.TRUE.equals(supportSignAlipay)) {
            if (Boolean.FALSE.equals(haveBeenSignAlipay(uid))) {
                return ResignBo.builder().needSign(true).type("alipay").build();
            }
        }

        boolean needSign = resp.size() < configs.getMaxResignEntryTimes();
        return ResignBo.builder().needSign(needSign).type("payment").build();
    }

    /**
     * 账单页签约逻辑
     *
     * @param uid  用户ID
     * @param resp payment 签约渠道信息
     * @return
     */
    private ResignBo buildBillResignBo(String uid, List<PaymentContractNoResp> resp) {
        log.info("async get bill resign info {}, ", uid);
        if (resp.isEmpty()) {
            resp = Lists.newArrayList();
        }
        // payment 有签约记录
        int allowSign = 0;
        for (PaymentContractNoResp contract : resp) {
            if (DateUtil.isBetweenDays(contract.getCreatedAt(), repayConfigs.getReSignAllowDays())) {
                allowSign++;
            }
        }
        // 超过了今天支付的次数，
        // 今天签约次数 =资方签约次数+payment签约次数；
        String timesStr = cacheService.get(uid + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name());
        log.info("查询资方签约: " + uid + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name() + ":SUCCESS, {}", timesStr);
        if (StringUtils.isNotBlank(timesStr)) {
            allowSign = allowSign + Integer.parseInt(timesStr);
        }
        //如果今日有签约过，则不显示
        if (allowSign > 0) {
            return ResignBo.builder().needSign(false).build();
        }

        //3. 支付宝
        boolean supportSignAlipay = supportSignAlipay(uid);
        log.info("用户{}支付支付宝签约{}", uid, supportSignAlipay);
        if (Boolean.TRUE.equals(supportSignAlipay)) {
            boolean haveBeenSignAlipay = haveBeenSignAlipay(uid);
            if (Boolean.FALSE.equals(haveBeenSignAlipay)) {
                return ResignBo.builder().needSign(true).type("alipay").build();
            }
        }


        boolean needSign = resp.size() < configs.getMaxResignEntryTimes();
        return ResignBo.builder().needSign(needSign).type("payment").build();
    }


    /**
     * 获取是否在payment 有标记签约成功
     *
     * @param uid 用户ID
     * @return true 支付宝签约成功，支付宝签约失败
     */
    public boolean haveBeenSignAlipay(String uid) {
        QueryChannelContractStatusReq queryChannelContractStatusReq = new QueryChannelContractStatusReq();
        queryChannelContractStatusReq.setUid(uid);
        ChannelContractInfoResp channelContractInfoResp = validationFeignClient.querySignContractInfo(queryChannelContractStatusReq);
        if (null == channelContractInfoResp || CollectionUtils.isEmpty(channelContractInfoResp.getContractInfoList())) {
            return false;
        }
        List<ChannelContractInfoResp.ContractInfo> contractInfoList = channelContractInfoResp.getContractInfoList();
        return contractInfoList.stream().anyMatch(contractInfo -> "ALIPAY".equals(contractInfo.getThirdPartyChannel()));
    }

    /**
     * 获取是否自持支付宝签约
     * 超过5秒钟返回false
     *
     * @param uid
     * @return
     */
    public boolean supportSignAlipay(String uid) {
        try {
            Future<List<RepayToolCheckWrapper>> repayToolRes;
            final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
            repayToolRes = executorService.submit(() -> {
                ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
                return thirdPayService.getThirdPaySignList(uid, null);
            });
            //规定时间内是否有返回结果
            List<RepayToolCheckWrapper> repayToolCheckWrapperList = repayToolRes.get(repayConfigs.getHbloandealRepayTimeOutConf().get("resign"), TimeUnit.MILLISECONDS);
            return repayToolCheckWrapperList.stream().anyMatch(repayToolCheckWrapper -> PayType.ALIPAY_SDK.name().equalsIgnoreCase(repayToolCheckWrapper.getPayType()) && BooleanUtils.isTrue(repayToolCheckWrapper.getAlipay().getSupported()));
        } catch (Exception e) {
            log.info("repayToolRes get Error", e);
            return false;
        }

    }
}
