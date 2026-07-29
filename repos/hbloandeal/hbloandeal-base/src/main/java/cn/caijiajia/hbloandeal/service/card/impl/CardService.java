package cn.caijiajia.hbloandeal.service.card.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.ResumeBindDebitCardReq;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.configs.PreLoanConfig;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeShenCe;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.BaseResutStatusEnums;
import cn.caijiajia.hbloandeal.common.req.SignPaymentSendReq;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentSendResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.domain.ResignLog;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.lend.resp.VcodeSendResp;
import cn.caijiajia.hbloandeal.lend.resp.VcodeVerifyResp;
import cn.caijiajia.hbloandeal.mapper.ResignLogMapper;
import cn.caijiajia.hbloandeal.producer.CardProducer;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.behavior.BehaviorService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.service.card.ICardService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.card.signcard.SignAgreementService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.tradepwd.TradePasswordService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.loanproduct.common.constant.VcodeTemplate;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CardService implements ICardService {

    public static final String SCENE = ":SCENE:";
    private static final String LOAN_DEAL = "hbloandeal";

    public static final String VCODE_SEND = "sendVcode";
    public static final String SURE_TO_LEAVE = "您与成功借款仅一步之遥，确认要离开吗？";

    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private SignCardServiceImpl signCardServiceImpl;

    @Autowired
    SignPaymentService signPaymentService;

    @Autowired
    private Configs configs;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private PreLoanConfigService preLoanConfigService;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SignAgreementService signAgreementService;

    @Autowired
    private TradePasswordService tradePasswordService;

    public static final String SIGN_KEY = ":signAgreement";

    @Autowired
    private BehaviorService behaviorService;

    @Autowired
    private CardProducer cardProducer;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private DictClient dictClient;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private ResignLogService resignLogService;

    @Autowired
    private ResignLogMapper resignLogMapper;

    @Autowired
    private VcodeHandleService vcodeHandleService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 动码发送接口
     */
    @Override
    public VcodeSendResp signCardVCodeSend(VcodeSendReq vcodeSendReq) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        String lendType = vcodeSendReq.getLendType();
        PreLoanConfig preLoanConfig = preLoanConfigService.getPreLoanConfig(lendType);
        boolean preLoanSign = LendTypeUtil.isHeavyPreLoan(lendType);
        if (configs.getPreLoanSignSwitch() != null && configs.getPreLoanSignSwitch() == 1) {
            preLoanSign = false;
        }
        // 预借款、一键贷二期
        if (LendTypeUtil.isLightPreLoan(lendType) || preLoanSign) {
            SignPaymentSendResp signPaymentSendResp = signPaymentService.send(SignPaymentSendReq.builder()
                    .cardId(vcodeSendReq.getRepayCardId())
                    .lendType(lendType)
                    .build());

            if (BooleanUtils.isFalse(signPaymentSendResp.getSignStatus())) {
                return VcodeSendResp.builder()
                        .seqNo(signPaymentSendResp.getSeqNo())
                        .mobile(signPaymentSendResp.getMobile())
                        .needVerifyCode(true)
                        .vcodeDesc(vcodeSendReq.isAllLoanFlag() ? preLoanConfig.getPreLoanAllLoanMessage() : preLoanConfig.getPreLoanMessage())
                        .detentionInfo(VcodeSendResp.DetentionInfo.builder()
                                .detentionDesc(SURE_TO_LEAVE)
                                .negativeMsg("狠心放弃")
                                .positiveMsg("继续借款")
                                .build())
                        .build();
            }
        }

        String[] banks = StringUtils.isNotEmpty(vcodeSendReq.getBanks()) ? vcodeSendReq.getBanks().split(",") : new String[]{""};
        String[] assetIds = StringUtils.isNotEmpty(vcodeSendReq.getAssetIds()) ? vcodeSendReq.getAssetIds().split(",") : new String[]{""};
        VCodeSendOutput output = VCodeSendOutput.builder().needVerifyCode(false).build();
        VcodeSendResp resp = VcodeSendResp.builder().build();

        if (StringUtils.isNotBlank(vcodeSendReq.getBankInfoToken())) {
            if (VCodeSceneCode.SWITCH_DEBIT_CARD.name().equals(vcodeSendReq.getScene())) {
                resp.setNeedVerifyCode(output.isNeedVerifyCode());
                resp.setTips(null);
                resp.setSeqNo(null);
                resp.setMobile(null);
                return resp;
            }
            output = buildVCodeSendOutput(vcodeSendReq, banks, assetIds, resp);
        } else {
            if (tradePasswordService.needTradePassword(lendType, false)
                    && VcodeTemplate.LEND.name().equals(vcodeSendReq.getScene())) {
                if (StringUtils.isNotEmpty(cacheService.get(vcodeSendReq.getLoanLifeToken() + SIGN_KEY))) {
                    output.setNeedVerifyCode(false);
                } else {
                    output = signAgreementService.signAgreement(buildVcodeSendInput(vcodeSendReq, banks[0], assetIds[0]));
                }
            } else {
                output = signCardService.signCardVCodeSend(buildVcodeSendInput(vcodeSendReq, banks[0], assetIds[0]));
            }
        }

        resp.setNeedVerifyCode(output.isNeedVerifyCode());
        if (BooleanUtils.isFalse(resp.getNeedVerifyCode())) {
            resp.setTips(null);
            resp.setSeqNo(null);
            resp.setMobile(null);
        } else {
            haveSendVcode(vcodeSendReq, preLoanConfig, output, resp);
        }
        return resp;
    }


    public void haveSendVcode(VcodeSendReq vcodeSendReq, PreLoanConfig preLoanConfig, VCodeSendOutput output, VcodeSendResp resp) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        FlowTraceContextThreadLocal.addNo(vcodeSendReq.getBankInfoToken());
        resp.setTips(output.getTip());
        resp.setSeqNo(output.getSeqNo());
        resp.setMobile(output.getMobile());
        resp.setBankInfoToken(vcodeSendReq.getBankInfoToken());
        resp.setDetentionInfo(VcodeSendResp.DetentionInfo.builder()
                .detentionDesc(SURE_TO_LEAVE)
                .negativeMsg("狠心放弃")
                .positiveMsg("继续借款")
                .build());
        if (LendTypeUtil.isPreLoan(vcodeSendReq.getLendType())) {
            resp.setVcodeDesc(vcodeSendReq.isAllLoanFlag() ? preLoanConfig.getPreLoanAllLoanMessage() : preLoanConfig.getPreLoanMessage());
        }
    }


    /**
     * 动码验证接口
     */
    @Override
    public VcodeVerifyResp signCardVCodeVerify(VcodeVerifyReq vcodeVerifyReq) {
        String[] banks = null;
        if (StringUtils.isNotEmpty(vcodeVerifyReq.getBanks())) {
            banks = vcodeVerifyReq.getBanks().split(",");
        }
        // 重签约验动码修改重签约表数据
        updateResignLog(vcodeVerifyReq);

        if (StringUtils.isNotBlank(vcodeVerifyReq.getBankInfoToken()) && null != banks && banks.length > 1) {
            if (StringUtils.isNotBlank(cacheService.get(vcodeVerifyReq.getLoanLifeToken() + "_" + VCODE_SEND))) {
                List<String> sendVcodeList = JSON.parseObject(cacheService.get(vcodeVerifyReq.getLoanLifeToken() + "_" + VCODE_SEND), List.class);
                if (sendVcodeList.contains(VCodeSceneCode.SEND_VCODE.name())) {
                    signResume(vcodeVerifyReq);
                    return VcodeVerifyResp.builder().needVerifyCode(false).build();
                }
                signResume(vcodeVerifyReq);
                return VcodeVerifyResp.builder().needVerifyCode(true).build();
            }
        } else {
            signResume(vcodeVerifyReq);
            if (banks == null) {
                cacheService.set(vcodeVerifyReq.getLoanLifeToken() + SIGN_KEY, BankEnum.SELF.name(), configs.getRedisTimeout(), TimeUnit.SECONDS);
            } else {
                cacheService.set(vcodeVerifyReq.getLoanLifeToken() + SIGN_KEY, banks[0], configs.getRedisTimeout(), TimeUnit.SECONDS);
            }
        }
        return VcodeVerifyResp.builder().needVerifyCode(false).build();
    }

    /**
     * 重签约验动码修改重签约表数据
     *
     * @param vcodeVerifyReq
     */
    private void updateResignLog(VcodeVerifyReq vcodeVerifyReq) {
        try {
            ResignLog resignLog = resignLogService.selectResignLogBySeqNo(vcodeVerifyReq.getSeqNo());
            if (Objects.nonNull(resignLog)) {
                resignLog.setSignStatus(BaseResutStatusEnums.SUCCESS.name());
                resignLogMapper.updateByPrimaryKeySelective(resignLog);
            }
        } catch (Exception e) {
            log.error("重签约验动码修改重签约表数据异常:{}", JSON.toJSONString(vcodeVerifyReq));
        }

    }


    @Override
    @FlowNode(nodeId= HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_SENDVCODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public VcodeSendResp signCardVCodeSendV2(@FlowNodeBizData(type = ContextBizDataType.PROXY)VcodeSendV2Req vcodeSendV2Req) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        String loanLifeToken = vcodeSendV2Req.getLoanLifeToken();
        VcodeSendResp resp = VcodeSendResp.builder().build();
        // 构建动码发送参数
        VCodeSendInput vCodeSendInput = buildVcodeSendInputV2(vcodeSendV2Req, loanLifeToken);

        VCodeSendOutput output;
        if (tradePasswordService.needTradePassword(lendV2CacheService.getLendType(vcodeSendV2Req.getLoanLifeToken()), false)
                && VcodeTemplate.LEND.name().equals(vcodeSendV2Req.getScene())) {
            // 已经验过动码了 不需要再弹动码
            String bank = cacheService.get(vcodeSendV2Req.getLoanLifeToken() + SIGN_KEY);
            if (StringUtils.isNotEmpty(bank) && lendV2CacheService.getAssetBank(loanLifeToken).equals(bank)) {
                output = VCodeSendOutput.builder().needVerifyCode(false).build();
            } else {
                // 会走到协议支付模块
                output = signAgreementService.signAgreement(vCodeSendInput);
            }
        } else {
            output = signCardService.signCardVCodeSend(vCodeSendInput);
        }

        if (BooleanUtils.isFalse(output.isNeedVerifyCode())) {
            resp.setNeedVerifyCode(false);
            resp.setTips(null);
            resp.setSeqNo(null);
            resp.setMobile(null);
            lendPrepositionRecordService.lendSubmitVCodeRecord("null", loanLifeToken, true);

            hbloandealLoanMapService.sendVcodeEnd();
            return resp;
        }
        if (Boolean.TRUE.equals(output.getChangeMobile())) {
            resp.setChangeMobile(true);
        }
        lendPrepositionRecordService.lendSubmitVCodeRecord(output.getMobile(), loanLifeToken, true);
        resp.setNeedVerifyCode(true);
        resp.setTips(output.getTip());
        resp.setSeqNo(output.getSeqNo());
        resp.setMobile(output.getMobile());
        resp.setDetentionInfo(VcodeSendResp.DetentionInfo.builder()
                .detentionDesc(SURE_TO_LEAVE)
                .negativeMsg("狠心放弃")
                .positiveMsg("继续借款")
                .build());
        hbloandealLoanMapService.sendVcodeEnd();
        return resp;
    }

    @Override
    public VerifyVCodeResp paymentEngineCodeVerify(VCodeVerifyInput verifyReq) {
        String[] banks = null;
        if (StringUtils.isNotEmpty(verifyReq.getBanks())) {
            banks = verifyReq.getBanks().split(",");
        }
        ConfirmBindCardResp resp = paymentCodeVerify(verifyReq);
        if (banks == null) {
            cacheService.set(verifyReq.getLoanLifeToken() + SIGN_KEY, BankEnum.SELF.name(), configs.getRedisTimeout(), TimeUnit.SECONDS);
        } else {
            cacheService.set(verifyReq.getLoanLifeToken() + SIGN_KEY, banks[0], configs.getRedisTimeout(), TimeUnit.SECONDS);
        }

        return cardManageService.asynchronousCardBind(verifyReq.getLoanLifeToken(), resp);
    }



    public ConfirmBindCardResp paymentCodeVerify(VCodeVerifyInput verifyReq) {
        String[] split = verifyReq.getSeqNo().split("&");
        ConfirmBindCardReq confirmBindCardReq = ConfirmBindCardReq.builder()
                .transSerial(split[0])
                .verifySerial(split[1])
                .verifyValue(verifyReq.getVcode())
                .loanLifeToken(verifyReq.getLoanLifeToken())
                .build();
        ConfirmBindCardResp resp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
        //基于反欺诈借款需求，此时缓存是否验证过协议支付
        lendV2CacheService.cachePaymentEngineSignAgreementResult(verifyReq.getLoanLifeToken(), resp.getTransStatus());
        if (TransStatus.FAILURE.name().equals(resp.getTransStatus())) {
            throw signCardServiceImpl.buildUnifyCodeException(resp.getHbCode().toString());
        }
        return resp;
    }

    /**
     * 构造动码发送输入参数
     */
    private VCodeSendInput buildVcodeSendInputV2(VcodeSendV2Req vcodeSendV2Req, String loanLifeToken) {

        //从缓存中获取数据
        String bank = lendV2CacheService.getAssetBank(loanLifeToken);
        String assetId = lendV2CacheService.getAssetProductId(loanLifeToken);
        String bizType = lendV2CacheService.getBizType(loanLifeToken);
        bank = LPUtils.nvl(bank, BankConstants.SELF);
        VCodeSendInput vCodeSendInput = new VCodeSendInput();
        vCodeSendInput.setAssetBank(bank);
        vCodeSendInput.setSubScene(vcodeSendV2Req.getSubScene());
        vCodeSendInput.setScene(VCodeSceneCode.valueOf(vcodeSendV2Req.getScene()));
        vCodeSendInput.setAssetProductId(assetId);
        vCodeSendInput.setBizType(BizTypeCode.valueOf(bizType));
        vCodeSendInput.setMobile(vcodeSendV2Req.getMobile());
        vCodeSendInput.setCardId(LoandealUtils.nvl(vcodeSendV2Req.getRepayCardId(), vcodeSendV2Req.getLendCardId()));
        vCodeSendInput.setLoanLifeToken(vcodeSendV2Req.getLoanLifeToken());
        vCodeSendInput.setUid(ParameterThreadLocal.getUid());
        vCodeSendInput.setAmount(vcodeSendV2Req.getLendAmt());
        vCodeSendInput.setHasUsedEquity(vcodeSendV2Req.getHasSelectedEquity());
        return vCodeSendInput;
    }


    /**
     * 协议支付验证
     */
    private void signResume(VcodeVerifyReq vcodeVerifyReq) {
        ResumeBindDebitCardReq req = new ResumeBindDebitCardReq();
        req.setUid(ParameterThreadLocal.getUid());
        req.setSeqNo(vcodeVerifyReq.getSeqNo());
        req.setVcode(vcodeVerifyReq.getVcode());
        req.setRequestSource(LOAN_DEAL);
        ResumeBindDebitCardResp resp = new ResumeBindDebitCardResp();
        try {
            VCodeVerifyInput input = VCodeVerifyInput.builder().seqNo(vcodeVerifyReq.getSeqNo()).vcode(vcodeVerifyReq.getVcode()).build();
            if (vcodeHandleService.hbvCodeSend(input)) {
                vcodeHandleService.vCodeVerify(input);
                lendV2CacheService.cacheSignAgreementResultNew(HbLoandealConstants.NO_VALUE, vcodeVerifyReq.getLoanLifeToken());
                resp.setStatus(SignCardResultCode.SUCCESS);
                resp.setVCodeChannel(SignCardChannelCode.VCODE);
            } else if (vcodeHandleService.isPaymentEngine(input)) {
                ConfirmBindCardResp confirmBindCardResp = vcodeHandleService.cardCodeVerify(input);
                resp.setMessage(confirmBindCardResp.getMessage());
                resp.setHbCode(Objects.nonNull(confirmBindCardResp.getHbCode())?confirmBindCardResp.getHbCode().toString():null);
                if(TransStatus.FAILURE.name().equals(confirmBindCardResp.getTransStatus())){
                    lendV2CacheService.cacheSignAgreementResultNew(HbLoandealConstants.NO_VALUE, vcodeVerifyReq.getLoanLifeToken());
                    resp.setStatus(SignCardResultCode.FAILED);
                }else {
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
            buildCodeVerifyShenCe(vcodeVerifyReq, true, exception, null, VCodeShenCe.VCodeScene.VERIFIED);
            throw exception;
        }

        try {
            //调用后埋点
            buildCodeVerifyShenCe(vcodeVerifyReq, false, null, resp, VCodeShenCe.VCodeScene.VERIFIED);
            behaviorService.saveContractBehavior(vcodeVerifyReq, resp);
        } catch (Exception e) {
            log.info("调用resumeBindDebitCard后埋点异常");
        }

        if (SignCardResultCode.isFailed(resp.getStatus())) {
            throw signCardServiceImpl.buildUnifyCodeException(resp.getHbCode());
        }

    }

    /**
     * 构造动码发送输入参数
     */
    private VCodeSendInput buildVcodeSendInput(VcodeSendReq vcodeSendReq, String bank, String assetId) {
        bank = LPUtils.nvl(bank, BankConstants.SELF);
        VCodeSendInput vCodeSendInput = new VCodeSendInput();
        vCodeSendInput.setAssetBank(bank);
        vCodeSendInput.setScene(VCodeSceneCode.valueOf(vcodeSendReq.getScene()));
        vCodeSendInput.setAssetProductId(assetId);
        vCodeSendInput.setBizType(BizTypeCode.valueOf(vcodeSendReq.getBusinessType()));
        vCodeSendInput.setMobile(vcodeSendReq.getMobile());
        vCodeSendInput.setCardId(LoandealUtils.nvl(vcodeSendReq.getRepayCardId(), vcodeSendReq.getLendCardId()));
        vCodeSendInput.setLoanLifeToken(vcodeSendReq.getLoanLifeToken());
        vCodeSendInput.setLendType(vcodeSendReq.getLendType());
        vCodeSendInput.setSubScene(vcodeSendReq.getSubScene());
        vCodeSendInput.setAmount(vcodeSendReq.getLendAmt());
        return vCodeSendInput;
    }

    /**
     * 构造动码发送返回参数
     */
    private VCodeSendOutput buildVCodeSendOutput(VcodeSendReq vcodeSendReq, String[] banks, String[] assetIds, VcodeSendResp resp) {
        VCodeSendOutput output = VCodeSendOutput.builder().needVerifyCode(false).build();
        ArrayList sendVcodeList = Lists.newArrayList();

        if (banks.length > 1) {
            boolean sendVcodeFlag = false;
            if (VCodeSceneCode.LEND.name().equals(vcodeSendReq.getScene())) {
                vcodeSendReq.setScene(VCodeSceneCode.LEND_NEW.name());
            }
            for (int i = 0; i < banks.length; i++) {
                output = signCardService.signCardVCodeSend(buildVcodeSendInput(vcodeSendReq, banks[i], assetIds[i]));
                if (output.isNeedVerifyCode()) {
                    if (cacheService.get(vcodeSendReq.getLoanLifeToken() + "_" + VCODE_SEND) != null) {
                        sendVcodeList = JSON.parseObject(cacheService.get(vcodeSendReq.getLoanLifeToken() + "_" + VCODE_SEND), ArrayList.class);
                    }
                    sendVcodeList.add(banks[i]);
                    cacheService.set(vcodeSendReq.getLoanLifeToken() + "_" + VCODE_SEND, JSON.toJSONString(sendVcodeList), configs.getRedisTimeout(), TimeUnit.HOURS);
                    sendVcodeFlag = true;
                    resp.setVcodeDesc("本次借款将拆分多笔进行发放, 需要验证多次动码<br/><font color='9A9DA0'>正在验证</font><font color='333E45'>&nbsp;" + assetBankConfigService.getBankName(banks[i]) + "</font>");
                    break;
                }
            }
            if (!sendVcodeFlag && StringUtils.isEmpty(cacheService.get(vcodeSendReq.getLoanLifeToken() + "_" + VCODE_SEND))) {
                vcodeSendReq.setScene(VCodeSceneCode.SEND_VCODE.name());
                PreBindDebitCardReq preBindDebitCardReq = signCardServiceImpl.assembleSendVCodeReq(buildVcodeSendInput(vcodeSendReq, null, null));
                preBindDebitCardReq.setMustSendVCode(true);
                PreBindDebitCardResp preBindDebitCardResp = cardEngineFeignClient.preBindDebitCard(preBindDebitCardReq);
                output.setSeqNo(preBindDebitCardResp.getSeqNo());
                output.setNeedVerifyCode(preBindDebitCardResp.getNeedVerifyVCode());
                output.setMobile(vcodeSendReq.getMobile());
            }
        } else {
            output = signCardService.signCardVCodeSend(buildVcodeSendInput(vcodeSendReq, banks[0], assetIds[0]));
        }
        return output;
    }


    /**
     * 构造动码发送神策埋点参数
     */

    public void buildCodeSendShenCe(VCodeSendInput input, boolean isException, Exception e, PreBindDebitCardResp preBindDebitCardResp, VCodeShenCe.VCodeScene vCodeScene) {

        VCodeShenCe vCodeSendInput = new VCodeShenCe();
        StringBuilder stringBuffer = new StringBuilder();

        vCodeSendInput.setVCodeScene(vCodeScene);
        vCodeSendInput.setUid(ParameterThreadLocal.getUid());
        vCodeSendInput.setScene(input.getScene().toString());

        if (!isException && preBindDebitCardResp == null) {
            vCodeSendInput.setSignCardResultCode("INIT");
        }

        if (preBindDebitCardResp != null) {
            vCodeSendInput.setSignCardChannelCode(preBindDebitCardResp.getVCodeChannel());
            vCodeSendInput.setSignCardResultCode(preBindDebitCardResp.getStatus().toString());
            if (SignCardResultCode.isFailed(preBindDebitCardResp.getStatus())) {
                String mappingExceptionMsg = getSendCodeErrorMsg(preBindDebitCardResp.getHbCode());
                stringBuffer.append(mappingExceptionMsg);
                vCodeSendInput.setMappingExceptionMsg(mappingExceptionMsg);
                vCodeSendInput.setCardengineExceptionCode(preBindDebitCardResp.getHbCode());
                vCodeSendInput.setCardengineExceptionMsg(preBindDebitCardResp.getMessage());
            }

            if (null != input.getScene() && null != preBindDebitCardResp.getSeqNo()) {
                cacheService.set(ParameterThreadLocal.getUid() + SCENE + preBindDebitCardResp.getSeqNo(), input.getScene().toString(), configs.getRedisTimeout(), TimeUnit.HOURS);
            }
        }

        vCodeSendInput.setIsException(isException);
        if (isException) {
            vCodeSendInput.setExceptionMsg(e.getMessage());
            stringBuffer.append(e.getMessage());
        }
        vCodeSendInput.setCustomerExceptionMsg(stringBuffer.toString());
        vCodeSendInput.setCardId(input.getCardId());
        vCodeSendInput.setAssetBank(input.getAssetBank());
        vCodeSendInput.setCardNo(input.getCardNo());


        if (StringUtils.isNotEmpty(input.getCardNo())) {
            // 客户中心sdk迁移
            CardBinVo cardBin = customerSdk.getCardBin(input.getCardNo(), CardType.DEBIT, null);
            vCodeSendInput.setCardBank(cardBin.getBankName());
        } else if (StringUtils.isNotEmpty(input.getCardId())) {
            CardIdsForm cardIdsForm = new CardIdsForm();
            cardIdsForm.setCardIds(Lists.newArrayList(input.getCardId()));
            // 客户中心sdk迁移
            CardsWrapper cardsByCardIds = customerSdk.getCardsByCardIds(ParameterThreadLocal.getUid(), cardIdsForm);
            if (CollectionUtils.isNotEmpty(cardsByCardIds.getCards())) {
                vCodeSendInput.setCardBank(cardsByCardIds.getCards().get(0).getBankName());

                vCodeSendInput.setCardNo(cardsByCardIds.getCards().get(0).getCardNo());
            }
        }

        cardProducer.sendLendStepMsg(vCodeSendInput);
        sendMetricsLogger(vCodeSendInput);
    }

    private String getSendCodeErrorMsg(String hbCode) {
        if (StringUtils.isEmpty(hbCode) || "C-10000".equals(hbCode)) {
            return cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.VERIFY_VCODE_FAIL_UNKNOWN_MSG;
        }

        DictItem dictItem = dictClient.getDictItem(CommonConstants.SEND_VERIFY_CODE_MSG, hbCode);
        if (dictItem == null || dictItem.getDictCode() == null) {
            dictItem = dictClient.getDictItem(CommonConstants.SEND_VERIFY_CODE_MSG, CommonConstants.DEFAULT);
        }

        return dictItem.getDictItemName();
    }


    /**
     * 构建动码验证神策埋点参数
     */

    public void buildCodeVerifyShenCe(VcodeVerifyReq verifyReq, boolean isException, Exception e, ResumeBindDebitCardResp resumeBindDebitCardResp, VCodeShenCe.VCodeScene vCodeScene) {

        VCodeShenCe vCodeSendInput = new VCodeShenCe();
        StringBuilder stringBuffer = new StringBuilder();
        String verifyScene = verifyReq.getScene();

        vCodeSendInput.setVCodeScene(vCodeScene);
        vCodeSendInput.setUid(ParameterThreadLocal.getUid());
        if (StringUtils.isBlank(verifyScene)) {
            verifyScene = cacheService.get(ParameterThreadLocal.getUid() + SCENE + verifyReq.getSeqNo());
        }

        vCodeSendInput.setScene(verifyScene);
        vCodeSendInput.setVcode(verifyReq.getVcode());

        //验证动码银行卡号由cardengine返回，入参中没有
        if (resumeBindDebitCardResp != null) {
            vCodeSendInput.setSignCardChannelCode(resumeBindDebitCardResp.getVCodeChannel());
            vCodeSendInput.setSignCardResultCode(resumeBindDebitCardResp.getStatus().toString());

            saveTodaySignedTimes(resumeBindDebitCardResp, verifyScene);
            if (SignCardResultCode.isFailed(resumeBindDebitCardResp.getStatus())) {
                String mappingExceptionMsg = getSendCodeErrorMsg(resumeBindDebitCardResp.getHbCode());
                vCodeSendInput.setCardengineExceptionMsg(resumeBindDebitCardResp.getMessage());
                vCodeSendInput.setMappingExceptionMsg(mappingExceptionMsg);
                vCodeSendInput.setCardengineExceptionCode(resumeBindDebitCardResp.getHbCode());
                stringBuffer.append(mappingExceptionMsg);
            }

            vCodeSendInput.setCardId(resumeBindDebitCardResp.getCardId());
            vCodeSendInput.setCardNo(resumeBindDebitCardResp.getCardNo());
            if (StringUtils.isNotEmpty(resumeBindDebitCardResp.getCardNo())) {
                // 客户中心sdk迁移
                CardBinVo cardBin = customerSdk.getCardBin(resumeBindDebitCardResp.getCardNo(), CardType.DEBIT, null);
                vCodeSendInput.setCardBank(cardBin.getBankName());
            }
        }

        vCodeSendInput.setIsException(isException);
        if (isException) {
            vCodeSendInput.setExceptionMsg(e.getMessage());
            stringBuffer.append(e.getMessage());
        }

        vCodeSendInput.setCustomerExceptionMsg(stringBuffer.toString());
        vCodeSendInput.setAssetBank(verifyReq.getBanks());

        cardProducer.sendLendStepMsg(vCodeSendInput);
        sendMetricsLogger(vCodeSendInput);
    }

    /**
     * 资方今日成功签约次数：待还页面和提交页面
     *
     * @param resumeBindDebitCardResp
     * @param verifyScene
     */
    private void saveTodaySignedTimes(ResumeBindDebitCardResp resumeBindDebitCardResp, String verifyScene) {
        //今日成功签约次数
        if (VCodeSceneCode.LEND_SUBMIT.name().equals(verifyScene)) {
            if (SignCardResultCode.SUCCESS.name().equals(resumeBindDebitCardResp.getStatus().toString()) && SignCardChannelCode.DOCKING.name().equals(resumeBindDebitCardResp.getVCodeChannel().toString())) {
                int signTimes = 1;
                String timesStr = cacheService.get(ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name());
                if (StringUtils.isNoneBlank(timesStr)) {
                    signTimes = signTimes + Integer.parseInt(timesStr);
                }
                log.info("uid:{}资方今日成功签约{}次", ParameterThreadLocal.getUid(), signTimes);
                cacheService.set(ParameterThreadLocal.getUid() + DateUtil.convert2Str(new Date(), DateUtil.NYR) + SignCardChannelCode.DOCKING.name(), String.valueOf(signTimes), 24, TimeUnit.HOURS);
            }
        }
    }


    /**
     * 发送
     */
    public void sendMetricsLogger(VCodeShenCe vCodeShenCe) {
        try {
            MetricsLogger.logJson("vcode_shence_info", vCodeShenCe);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},动码发送、验证异常", vCodeShenCe.getUid(), ParameterThreadLocal.getRequestId()));
        }
    }


}
