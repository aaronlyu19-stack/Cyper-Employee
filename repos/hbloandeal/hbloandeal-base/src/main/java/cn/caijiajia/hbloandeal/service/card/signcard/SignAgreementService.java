package cn.caijiajia.hbloandeal.service.card.signcard;

import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.ProtocolSignSprklingParamsBo;
import cn.caijiajia.hbloandeal.bo.ProtocolSignSprklingResultBo;
import cn.caijiajia.hbloandeal.bo.SupplementInLoaningConfig;
import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.supplement.SpecialBlockBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.bo.vcode.ThirdPayShenCe;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.common.enums.VcodeTemplate;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLog;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLogExample;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import cn.caijiajia.hbloandeal.producer.CardProducer;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.VCodeService;
import cn.caijiajia.hbloandeal.service.behavior.BehaviorService;
import cn.caijiajia.hbloandeal.service.card.impl.CardService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockDealService;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.user.common.constant.Meta;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: 协议支付
 * @date:2020/2/26
 **/
@Slf4j
@Service
public class SignAgreementService {

    @Autowired
    private SignCardServiceImpl signCardService;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private BehaviorService behaviorService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private Configs configs;


    @Resource
    private LendV2CacheService lendV2CacheService;

    @Resource
    private SupplementLoanLogMapper supplementLoanLogMapper;

    @Resource
    private RiskBlockDealService riskBlockDealService;

    @Autowired
    private CardService cardService;

    @Autowired
    private UserDelegator userDelegator;

    @Autowired
    private VcodeFeignClient vCodeDelegator;


    @Autowired
    private CardProducer cardProducer;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private BaseSignAgreementService baseSignAgreementService;

    @Autowired
    private VCodeService vCodeService;

    //极速借款V1.0版本场景值
    public static final String H_QUICKLEND_V_1_SUBMIT_BIND = "H_QUICKLEND_V1_SUBMIT_BIND";

    //极速借款V1版本标识
    public static final String CONVENIENT_VERSION_V1 = "1";

    /**
     * 协议支付
     *
     * @param input VCodeSendInput
     * @return VCodeSendOutput
     */
    public VCodeSendOutput signAgreement(VCodeSendInput input) {

        Boolean changeMobile = false;
        ProtocolSignSprklingResultBo protocolSignSprklingResultBo = null;
        if (switchConfigService.protocolSignSwitch() && configs.getExeProtocolSignSprklingConfBo().getScenes().contains(input.getScene().name())) {
            //通过缓存判断是否是极速借款1.0,并设置场景值
            String subScene = getConvenientLendSubScene(input);

            ProtocolSignSprklingParamsBo protocolSignSprklingParamsBo = ProtocolSignSprklingParamsBo.builder()
                    .cardId(input.getCardId())
                    .scene(input.getScene().name())
                    .subScene(subScene)
                    .assetBank(input.getAssetBank())
                    .loanLifeToken(input.getLoanLifeToken())
                    .assetProductId(input.getAssetProductId())
                    .build();
            protocolSignSprklingResultBo = baseSignAgreementService.protocolSignSprklingResult(protocolSignSprklingParamsBo);
            changeMobile = changeMobileInLend(input.getLoanLifeToken());
            if (Boolean.TRUE.equals(changeMobile)) {
                return signCardService.handleMobileChangeSendVcode(input);
            } else if (Objects.nonNull(protocolSignSprklingResultBo)) {
                if (protocolSignSprklingResultBo.getMustNeedVCode() && !protocolSignSprklingResultBo.getNeedSign()) {
                    // 走vcode发（注意，如果不是lend则需要另外传不同的templateId）
                    return vCodeService.sendVCode(input.getSmsType(),  VcodeTemplate.LEND.getTemplateId().toString(),"", input.getLoanLifeToken());
                } else if (!protocolSignSprklingResultBo.getMustNeedVCode() && !protocolSignSprklingResultBo.getNeedSign()) {
                    return VCodeSendOutput.builder().needLegacyVerify(false).build();
                }
            }
        } else {
            if (signCardService.notNeedSign(input.getUid(), input.getCardId()) && !assetBankConfigService.requireProtocolPayment(input.getAssetBank(), input.getAssetProductId())) {
                // 不需要签约且是和payment签约的资方，获取缓存中风控返回的是否更换手机号执行项，提示客户端需要展示入口；
                if (VCodeSceneCode.LEND.equals(input.getScene())) {
                    changeMobile = changeMobileInLend(input.getLoanLifeToken());
                    if (Boolean.FALSE.equals(changeMobile)) {
                        return VCodeSendOutput.builder().needLegacyVerify(false).build();
                    }
                    // vcode 验证动码
                    String seqNo = sendVcodeInMobileChange(getRegisterMobile(), input.getLoanLifeToken());
                    return VCodeSendOutput.builder().seqNo(seqNo).needVerifyCode(true).needLegacyVerify(false).changeMobile(true).build();
                } else {
                    return VCodeSendOutput.builder().needLegacyVerify(false).build();
                }
            }
        }


        // 整合动码发送请求的输入参数
        PreBindDebitCardReq req = signCardService.assembleSendVCodeReq(input);
        req.setDefaultCard(false);
        req.setMustSendVCode(false);

        // 调用paymentengine接口
        String lendType = input.getLendType();
        if (StringUtils.isBlank(lendType)) {
            lendType = lendV2CacheService.queryPreLoanType(input.getLoanLifeToken());
        }
        if (StringUtils.isBlank(lendType)) {
            lendType = lendV2CacheService.getLendTypeNotErr(input.getLoanLifeToken());
        }
        input.setLendType(lendType);
        return signCardService.tryBindCard(req, input, protocolSignSprklingResultBo);
    }

    /**
     * 通过缓存判断是否是极速借款1.0,并设置场景值
     *
     * @param input 动码发送参数
     * @return 如果是极速借款1.0返回则对应子场景H_QUICKLEND_V_1_SUBMIT_BIND，否则返回传入参数的子场景
     */
    public String getConvenientLendSubScene(VCodeSendInput input) {
        try {
            if(Objects.isNull(input)){
                return null;
            }
            String subScene = input.getSubScene();
            //查询缓存判断是否是极速借款1.0
            String cacheSubScene = lendV2CacheService.queryConvenientLendV1SubScene(input.getLoanLifeToken());
            if(StringUtils.isNotBlank(cacheSubScene) && CONVENIENT_VERSION_V1.equals(cacheSubScene)){
                subScene = H_QUICKLEND_V_1_SUBMIT_BIND;
            }
            return subScene;
        } catch (Exception e) {
            log.warn("极速借款版本缓存获取异常", e);
            return null;
        }
    }

    /**
     * 借款动码环节根据风控更换手机号是否要发送手机动码
     *
     * @param loanLifeToken
     * @return true 要发送手机号， false 不需要发送动码
     */
    public Boolean changeMobileInLend(String loanLifeToken) {
        Boolean changeMobile = false;
        Integer vcodeComplateCount = supplementLoanLogMapper.getVocodeCount(loanLifeToken);
        if (vcodeComplateCount > 0) {
            return false;
        }

        SpecialBlockBo specialBlockBo = lendV2CacheService.getLendBlockSpecialInfo(loanLifeToken);
        log.info("全链路{}获取修改手机号结果{}", ParameterThreadLocal.getUid(), JSON.toJSONString(specialBlockBo));
        // 根据风控返回的是否更换手机号来显示入口；
        if (null != specialBlockBo && null != specialBlockBo.getChangeMobile()) {
            ExecutionItem changeMobileItem = specialBlockBo.getChangeMobile();
            Boolean force = ExecutionItemType.FORCE.name().equals(changeMobileItem.getType());

            if (force) {
                changeMobile = true;
            } else {
                Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig = configs.getSupplementInLoaningConfig();
                SupplementInLoaningConfig changeMobileConfig = supplementInLoaningConfig.get(LoanSupplementItem.MOBILE_PHONE_INFO);
                SupplementUpperDegreeBo supplementUpperDegreeBo = riskBlockDealService.haveTimeInOptionItems(ParameterThreadLocal.getUid(), changeMobileConfig,null);
                changeMobile = supplementUpperDegreeBo.getHaveTimes();
            }
            // 如果是需要修改手机号，则保存数据；
            if (changeMobile) {
                SupplementLoanLogExample updateExample = new SupplementLoanLogExample();
                updateExample.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
                SupplementLoanLog supplementLoanLog = new SupplementLoanLog();
                supplementLoanLog.setCodeSupp(force ? SupplementLoanConstants.FORCE_SUPPLEMENT_IN_LOAN : SupplementLoanConstants.OPTIONAL_SUPPLEMENT_IN_LOAN);
                supplementLoanLogMapper.updateByExampleSelective(supplementLoanLog, updateExample);
            }

        }
        return changeMobile;
    }

    /**
     * 缓存修改手机号的发送动码
     *
     * @param vcode
     * @param loanLifeToken
     */
    public void saveVcodeSeq(String vcode, String loanLifeToken) {
        lendV2CacheService.cacheMobileChangeVcodeInfo(vcode, loanLifeToken);
    }


    /**
     * 获取注册手机号
     *
     * @return true 显示， false 不显示
     */
    public String getRegisterMobile() {
        try {
            User user = userDelegator.getUserInfo(ParameterThreadLocal.getUid());
            log.info("{}获取手机号{}", ParameterThreadLocal.getUid(), user.getMobile());
            return user.getMobile();
        } catch (Exception err) {
            log.warn("获取注册手机号失败,{}", ParameterThreadLocal.getUid());
            throw new CjjClientException(err);
        }

    }


    /**
     * 发送还呗动码
     *
     * @param mobile
     * @return
     */
    public String sendVcodeInMobileChange(String mobile, String loanLifeToken) {
        Map<String, String> params = new HashMap<>();
        params.put("mobile", mobile);
        params.put("type", String.valueOf(cn.caijiajia.loanproduct.common.constant.VcodeTemplate.COMMON.getTemplateId()));
        params.put("smsType", Meta.SmsType.SMS.name());

        Map retMap = (Map) JSON.parse(vCodeDelegator.sendCode(params));
        String seqNo = (String) retMap.get("seqNo");
        saveVcodeSeq(seqNo, loanLifeToken);
        return seqNo;
    }

    /**
     * 保存三方支付签约信息
     *
     * @param thirdPayShenCe
     */
    public void signThirdPayInfo(ThirdPayShenCe thirdPayShenCe) {
        cardProducer.sendThirdPayStepMsg(thirdPayShenCe);
        sendMetricsThirdPayLogger(thirdPayShenCe);
    }

    /**
     * 三方支付相关埋点签约信息
     */
    public void sendMetricsThirdPayLogger(ThirdPayShenCe thirdPayShenCe) {
        try {
            MetricsLogger.logJson("vcode_shence_info", thirdPayShenCe);
        } catch (Exception e) {
            log.info(String.format("uid{%s},reqId{%s},动码发送、验证异常", thirdPayShenCe.getUid(), ParameterThreadLocal.getRequestId()));
        }
    }

}
