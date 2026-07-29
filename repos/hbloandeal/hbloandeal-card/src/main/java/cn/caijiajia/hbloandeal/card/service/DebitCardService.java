package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.AsyBindCardResultResp;
import cn.caijiajia.hbloandeal.bo.card.CardAsyConfig;
import cn.caijiajia.hbloandeal.bo.card.LightBindGrayResp;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeShenCe;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.bo.SupportBankBo;
import cn.caijiajia.hbloandeal.card.bo.VerifyCodeReq;
import cn.caijiajia.hbloandeal.card.config.DebitConfig;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.card.constant.VCodeSceneEnum;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.card.service.debitCard.*;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindSolutionVo;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindVo;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.BindCardSubSceneEnums;
import cn.caijiajia.hbloandeal.common.enums.CardPointSceneEnums;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.VCodeService;
import cn.caijiajia.hbloandeal.service.VcodeHandleService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.impl.CardService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.card.signcard.scene.ISceneService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanproduct.common.Resp.signcard.VCodeSendResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.request.BindCardResultReq;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.BindCardResultResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 功能描述：储蓄卡相关功能
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/27 3:33 下午
 */


@Slf4j
@Service
public class DebitCardService {

    @Resource
    private AssetBankConfigService assetBankConfigService;

    @Resource
    private CardSupportService cardSupportService;

    @Resource
    private DebitConfig debitConfig;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Autowired
    private VCodeService vCodeService;

    @Autowired
    private CardService cardService;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @Resource
    private ChangeMobileSceneServiceImpl changeMobileSceneServiceImpl;

    @Resource
    private H5ApiSceneServiceImpl h5ApiSceneService;

    @Resource
    private H5ApiBindCardSceneServiceImpl h5ApiBindCardSceneService;

    @Resource
    private LendV2CardService lendV2CardService;

    @Resource
    private BindDefaultCardServiceImpl bindDefaultCardService;

    @Resource
    private LPFunctions lpFunctions;

    @Resource
    private ModelMapper modelMapper;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private BankDataFeignClient bankDataFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private VcodeHandleService vcodeHandleService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    /**
     * 获取支持资方银行卡列表信息
     *
     * @param bank
     * @return
     */
    public List<SupportBankBo> getSupportBankList(String bank, String assetId) {
        //是重资产
        if (!assetBankConfigService.isLightAssetBank(bank)) {
            return debitConfig.getSupportBanks();
        }
        //轻资产
        return getLightSupportBankList(bank, assetId);
    }

    /**
     * 绑定储蓄卡页配置信息
     *
     * @return
     */
    public SupportBankBindVo getBindDebitInfoConf(String assetBank) {
        if (assetBankConfigService.isLightAssetBank(assetBank)) {
            return debitConfig.getSupportLightDebitBankBindInfo();
        }
        return debitConfig.getSupportDebitBankBindInfo();
    }


    /**
     * 获取解决方案页面内容
     *
     * @param code 失败原因
     * @return 解决方案页面内容
     */
    public SupportBankBindSolutionVo getSolutionPage(String code) {
        return SupportBankBindSolutionVo.builder().failedMessage(cardSupportService.getBindCardErrorMsgByCode(code)).solution(cardSupportService.getBindCardSolutionByCode(code)).build();
    }

    /**
     * 获取未收到验证码文案
     *
     * @return 未收到验证码文案
     */

    public String notReceiveMsg() {
        return "nnn";
    }


    /**
     * 储蓄卡发送动码
     *
     * @param debitBindReq 绑定储蓄卡参入请求
     * @return 发送动码返回结果
     */

    public VCodeSendOutput debitCardBindCodeSend(DebitBindReq debitBindReq) {
        VCodeSceneCode scene = VCodeSceneCode.valueOf(debitBindReq.getScene());
        VCodeSendOutput scenRes = handleScene(debitBindReq);
        if (null != scenRes) {
            return scenRes;
        }
        VCodeSendInput input = convertVCodeInputBo(debitBindReq);

        //整合动码发送请求的输入参数
        PreBindDebitCardReq req = signCardService.assembleSendVCodeReq(input);
        //根据不同场景调整输入参数
        ISceneService sceneService = signCardService.selectSceneService(input.getScene());
        sceneService.assembleOtherInfo(req, input);
        //未实名用户走旧的动码发送接口
        if (vCodeService.toLegacyVCode(req.getUid(), input.getProductType(), input.isDefaultCard())) {
            return signCardService.sendVCodeLegacy(input, req);
        }

        //调用paymentengine接口(一期有信用飞)
        boolean fromPaymentEngine = lendV2CardService.fromPaymentEngine(debitBindReq.getBank(), debitBindReq.getAssetId(), scene);
        if (fromPaymentEngine) {
            String lendType = null;
            String loanLifeToken = input.getLoanLifeToken();
            if (StringUtil.isNotEmpty(input.getLoanLifeToken())) {
                lendType = lendV2CacheService.queryPreLoanType(loanLifeToken);
                if (StringUtils.isBlank(lendType)) {
                    lendType = lendV2CacheService.getLendTypeNotErr(loanLifeToken);
                }
            }
            if ((VCodeSceneCode.RE_BIND.equals(scene) || VCodeSceneCode.BIND_DEBIT_CARD.equals(scene)) && !LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
                return flowTraceProxyUtil.getBean(this.getClass()).tryBindCardWithMonitor(req, debitBindReq, lendType, scene);
            } else {
                return tryBindCard(req, debitBindReq, lendType, scene);
            }
        }

        //尝试进行协议支付绑卡操作
        PreBindDebitCardResp resp;
        try {
            resp = cardEngineFeignClient.preBindDebitCard(req);
        } catch (Exception e) {
            //异常埋点
            cardService.buildCodeSendShenCe(input, true, e, null, VCodeShenCe.VCodeScene.SEND);
            throw e;
        }

        try {
            //调用后埋点
            burialPointRecordService.preBindDebitCardResp(debitBindReq, resp);
            cardService.buildCodeSendShenCe(input, false, null, resp, VCodeShenCe.VCodeScene.SEND);
        } catch (Exception e) {
            log.info("调用preBindDebitCard后埋点异常");
        }

        if (SignCardResultCode.isFailed(resp.getStatus())) {
            throw signCardService.buildUnifyCodeException(resp.getHbCode());
        }

        String popTips = signCardService.getPopTips(resp.getVCodeChannel());
        return VCodeSendOutput.builder().needVerifyCode(resp.getNeedVerifyVCode()).seqNo(resp.getSeqNo()).tip(popTips).showVoiceOpt(SignCardChannelCode.isVcode(resp.getVCodeChannel())).mobile(req.getMobile()).build();
    }

    /**
     *
     * @param debitBindReq
     * @return
     */
    @NotNull
    private VCodeSendInput convertVCodeInputBo(DebitBindReq debitBindReq) {
        VCodeSendInput input = new VCodeSendInput();
        input.setMobile(debitBindReq.getMobile());
        input.setCardId(debitBindReq.getCardId());
        input.setAssetBank(debitBindReq.getBank());
        input.setAssetProductId(debitBindReq.getAssetId());
        input.setCardNo(debitBindReq.getCardNo());
        input.setVCodeExtraData(debitBindReq.getVCodeExtraData());
        input.setScene(VCodeSceneCode.valueOf(debitBindReq.getScene()));
        input.setDefaultCard(debitBindReq.isDefaultCard());
        input.setLoanLifeToken(debitBindReq.getLoanLifeToken());
        input.setAmount(debitBindReq.getAmount());
        input.setSubScene(debitBindReq.getSubScene());
        input.setHasUsedEquity(debitBindReq.getHasSelectedEquity());
        return input;
    }

    private VCodeSendOutput handleScene(DebitBindReq debitBindReq) {
        switch (VCodeSceneEnum.valueOf(debitBindReq.getScene())) {
            case BIND_DEBIT_CARD:
                if (StringUtils.isBlank(debitBindReq.getCardNo())) {
                    return changeMobileSceneServiceImpl.handleScene(debitBindReq);
                }
                return null;
            case H5_BIND_DEBIT_CARD:
                return h5ApiBindCardSceneService.handleScene(debitBindReq);
            case H5_API_LEND:
            case H5_API_REPAY:
                return h5ApiSceneService.handleScene(debitBindReq);
            case H5_API_SET_DEFAULT_CARD:
                return bindDefaultCardService.handleScene(debitBindReq);
            default:
                return null;

        }
    }


    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_BIND_CARD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public VCodeSendOutput tryBindCardWithMonitor(PreBindDebitCardReq req, @FlowNodeBizData(type = ContextBizDataType.PROXY) DebitBindReq debitBindReq, String lendType, VCodeSceneCode scene) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        return tryBindCard(req, debitBindReq, lendType, scene);
    }

    /**
     * 信用飞尝试调用paymentengine接口
     *
     * @param req          入参准备
     * @param debitBindReq 埋点数据
     * @return 发送动码返回
     */
    public VCodeSendOutput tryBindCard(PreBindDebitCardReq req, DebitBindReq debitBindReq, String lendType, VCodeSceneCode scene) {
        Map<String, Object> extend = req.getExtend();
        if (MapUtils.isNotEmpty(extend)) {
            extend.remove("subSceneCode");
            extend.remove("loanLifeToken");
        }
        String bizSerial = UUID.randomUUID().toString();
        String subSceneCode = LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType) ? CommonConstant.ACCOUNT_TYPE_LIGHT_PRELOAN : CommonConstant.ACCOUNT_TYPE_LIGHT;
        if (VCodeSceneCode.BIND_DEBIT_CARD.equals(scene) && !LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
            subSceneCode = CommonConstant.NEW_BIND;
        }

        if (switchConfigService.offlineCardengineV2Switch() && VCodeSceneCode.RE_BIND.equals(scene) && !LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
            subSceneCode = CommonConstant.RE_BIND;
        }

        SceneCodeEnum sceneCode = SceneCodeEnum.LEND;
        if (CardPointSceneEnums.H_REPAY_BIND_CARD.name().equals(debitBindReq.getCardPointScene()) || BindCardSubSceneEnums.REPAY_NEW_BIND_CARD.name().equals(debitBindReq.getSubScene())) {
            sceneCode = SceneCodeEnum.REPAY;
        }
        // 子场景码优化REQ-23351 后续清理上面subscenecode逻辑
        if (switchConfigService.bindCardSubSceneCodeSwitch() && StringUtils.isNotBlank(debitBindReq.getSubScene())) {
            subSceneCode = configs.getBindCardSubSceneCodes().get(debitBindReq.getSubScene());
        }
        TryBindCardReq tryBindCardReq = TryBindCardReq.builder()
                .bizSerial(bizSerial)
                .uid(req.getUid())
                .cardNo(req.getCardNo())
                .certificateType(CertificateType.ID_CARD)
                .certificateNo(req.getIdNo())
                .bankMobile(req.getMobile())
                .verifyType(VerifyTypeEnum.SMS_TEXT)
                .transType(TransTypeEnum.BIND_CARD)
                .subTransType(SignCardTypeEnum.AGREEMENT)
                .subSceneCode(subSceneCode)
                .sceneCode(sceneCode)
                .assetBank(BankEnum.valueOf(req.getAssetBank()))
                .assetId(req.getAssetProductId())
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiType(BusinessTypeEnum.BALANCE_TRANSFER)
                .requestSource("hbloandeal")
                .reqExtInfo(extend)
                .userName(req.getUserName())
                .loanLifeToken(debitBindReq.getLoanLifeToken())
                .certificateNo(req.getIdNo())
                .build();
        TryBindCardResp tryBindCardResp;
        try {
            tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);
        } catch (Exception e) {
            burialPointRecordService.bindCardPoint(debitBindReq, null, e);
            throw e;
        }

        try {
            //调用后埋点
            burialPointRecordService.bindCardPoint(debitBindReq, tryBindCardResp, null);
        } catch (Exception e) {
            log.info("调用tryBindCard后埋点异常");
        }

        if (TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus()) && !CommonConstant.NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
            throw signCardService.buildUnifyCodeException(tryBindCardResp.getHbCode().toString());
        }

        // 如果pe返回不需要发动码，则兜底走vcode发动码（现在暂时只针对还款这样处理）
        if (req.getMustSendVCode() && CommonConstant.NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
            return vcodeHandleService.hbvCode(tryBindCardReq, tryBindCardResp);
        } else {
            //paymentEngine需要verifySerial和transSerial做动码验证
            return VCodeSendOutput.builder()
                    .needVerifyCode(!CommonConstant.NOT_SEND_CODE.equals(tryBindCardResp.getHbCode()))
                    .seqNo(tryBindCardResp.getTransSerial() + "&" + tryBindCardResp.getVerifySerial())
                    .tip(configs.getVcodeConfig().getIssuerOrAssetBankSend())
                    .mobile(req.getMobile())
                    .build();
        }
    }

    /**
     * 储蓄卡绑卡提交paymentengine验证
     *
     * @param input 请求入参
     */
    public ConfirmBindCardResp cardCodeVerify(VCodeVerifyInput input) {
        String[] split = input.getSeqNo().split(CommonConstant.SYMBOL);
        ConfirmBindCardReq confirmBindCardReq = ConfirmBindCardReq.builder().transSerial(split[0]).verifySerial(split[1]).verifyValue(input.getVcode()).build();
        ConfirmBindCardResp resp;
        try {
            resp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
        } catch (Exception e) {
            //神策埋点
            burialPointRecordService.verifyCardPoint(input, null, e);
            throw e;
        }

        try {
            //调用后埋点
            burialPointRecordService.verifyCardPoint(input, resp, null);
        } catch (Exception e) {
            log.info("调用confirmBindCard后埋点异常");
        }

        if (TransStatus.FAILURE.name().equals(resp.getTransStatus())) {
            throw signCardService.buildUnifyCodeException(resp.getHbCode().toString());
        }

        return resp;
    }

    /**
     * 是否调用paymentengine接口
     *
     * @param input 验证动码入参
     * @return 是否走paymentengine
     */
    public boolean isPaymentEngine(VCodeVerifyInput input) {
        String seqNo = input.getSeqNo();
        return seqNo.split(CommonConstant.SYMBOL).length > 1;
    }

    /**
     * 储蓄卡绑卡提交vcode验证
     *
     * @param input 请求入参
     */
    public void vCodeVerify(VCodeVerifyInput input) {
        String[] split = input.getSeqNo().split(CommonConstant.SYMBOL);
        lpFunctions.verifyVcode(split[2], split[1], input.getVcode());
    }

    /**
     * 动码发送
     *
     * @param debitBindReq
     * @return
     */
    @NotNull
    public VCodeSendResp sendVCode(@RequestBody @Valid DebitBindReq debitBindReq) {
        VCodeSendOutput output = debitCardBindCodeSend(debitBindReq);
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

    /**
     * 动码校验
     *
     * @param verifyVcodeReq
     */
    public VerifyVCodeResp verifyVCode(@RequestBody VerifyCodeReq verifyVcodeReq) {
        VCodeVerifyInput input = modelMapper.map(verifyVcodeReq, VCodeVerifyInput.class);
        //是否是还呗发送动码
        if (vcodeHandleService.hbvCodeSend(input)) {
            vcodeHandleService.vCodeVerify(input);
        }
        //尝试调用paymentengine接口
        else if (isPaymentEngine(input)) {
            ConfirmBindCardResp resp = cardCodeVerify(input);
            return cardManageService.asynchronousCardBind(verifyVcodeReq.getLoanLifeToken(), resp);
        } else {
            signCardService.signCardVCodeVerify(input);
        }
        return null;
    }


    /**
     * 异步绑卡结果查询
     *
     * @param transSerial
     * @param isTimeOut
     */
    public AsyBindCardResultResp debitCardResultQuery(String transSerial, boolean isTimeOut) {
        //判断是否超时
        if (BooleanUtils.isTrue(isTimeOut)) {
            throw signCardService.buildUnifyCodeException("1000065");
        }
        BindCardResultResp resultResp;
        try {
            resultResp = bindCardFeignClient.bindCardResult(BindCardResultReq.builder().transSerial(transSerial).build());
        } catch (Exception e) {
            log.info("异步绑卡结果查询异常", e);
            throw new CjjClientException();
        }
        if (null == resultResp) {
            return AsyBindCardResultResp.builder().resultStatus("PROCESS").build();
        }
        String result = resultResp.getTransStatus();
        //终态处理
        if (TransStatus.SUCCESS.name().equals(result)) {
            return AsyBindCardResultResp.builder().resultStatus("SUCCESS").build();
        } else if (TransStatus.FAILURE.name().equals(result)) {
            throw signCardService.buildUnifyCodeException(resultResp.getHbCode().toString());
        } else {
            return AsyBindCardResultResp.builder().resultStatus("PROCESS").build();
        }
    }

    /**
     * 获取轻资产支持资方银行卡列表信息
     *
     * @param bank
     * @param assetId
     * @return
     */
    public List<SupportBankBo> getLightSupportBankList(String bank, String assetId) {
        //轻资产
        BankInfoQueryReq bankInfoQueryReq = BankInfoQueryReq.builder()
                .assetBank(bank)
                .assetId(assetId)
                .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.name())
                .build();
        List<BankInfoQueryResp> bankInfoQueryRespList = bankDataFeignClient.getBankList(bankInfoQueryReq);
        if (CollectionUtils.isEmpty(bankInfoQueryRespList)) {
            return Lists.newArrayList();
        }
        List<SupportBankBo> supportBankBoList = Lists.newArrayList();
        bankInfoQueryRespList.forEach(x ->
                supportBankBoList.add(SupportBankBo.builder()
                        .bankName(x.getBankShortName())
                        .logoUrl(x.getBankIconUrl())
                        .phone(x.getBankPhone())
                        .build())
        );
        return supportBankBoList;
    }

    /**
     * 轻资产H5储蓄卡灰度查询
     *
     * @param bank
     * @return
     */
    public LightBindGrayResp lightBindGray(String bank) {
        boolean uidGray = 1 == configs.getLightH5BindGray();
        boolean bankGray = false;
        CardAsyConfig cardAsyConfig = configs.getAsyCardBankInfo();
        if (null != cardAsyConfig) {
            List<String> asyCardBankList = cardAsyConfig.getAsyCardBankList();
            if (CollectionUtils.isNotEmpty(asyCardBankList) && asyCardBankList.contains(bank)) {
                bankGray = true;
            }
        }
        return LightBindGrayResp.builder()
                .lightBindGray(uidGray || bankGray)
                .build();
    }
}
