package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.PayBo;
import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.configs.VcodeConfig;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.form.VCodeV2Form;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.vo.VcodeVo;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.VcodeSceneEnum;
import cn.caijiajia.loanproduct.common.constant.VcodeTemplate;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productbase.common.constant.SignCardSceneEnum;
import cn.caijiajia.productbase.common.constant.VCodeChannelEnum;
import cn.caijiajia.productbase.common.req.GetVCodeV2Req;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import cn.caijiajia.productbase.common.resp.GetVCodeResp;
import cn.caijiajia.productbase.common.resp.ValidVCodeResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.VcodeResp;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by roderickWang on 12/19/15.
 */
@Slf4j
@Service
public class VCodeService {
    @Autowired
    private VcodeFeignClient vCodeDelegator;
    @Autowired
    private UserDelegator userDelegator;
    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;
    @Autowired
    private Configs configs;

    @Autowired
    private CardDelegator cardDelegator;
    @Autowired
    private ProductBaseFeignClient productBaseDelegator;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Resource
    private CustomerSdkSupportService customerSdk;


    /**
     * @Description: 新动码验证，根据code 抛出异常
     * @Param: [validVCodeReq]
     * @return: cn.caijiajia.productbase.common.resp.ValidVCodeResp
     * @Author: chenxinxin
     * @Date: 2018/4/20
     */
    public void verifyVCode(ValidVCodeReq validVCodeReq) throws CjjClientException {
        try {
            //TODO:修改为调用productbase 验证动码
            ValidVCodeResp resp =  productBaseDelegator.validVCodeAndBindCard(validVCodeReq);
            log.info(ParameterThreadLocal.getRequestId() + "验动码结果" + JSON.toJSONString(resp));
            //验动码的时候会到发卡行验四要素，验证失败抛异常
            if (resp != null && ValidVCodeResp.VCodeResultEnum.FAILED == resp.getStatus()) {
                throw buildVCodeException(resp.getCode(), validVCodeReq.getScene());
            }
        } catch (HttpClientException e) {
            log.warn("验证动码异常" + ParameterThreadLocal.getRequestId() + e);
            if (e.getErrorResponse() != null) {
                if (e.getErrorResponse().getCode() == 3003 || e.getErrorResponse().getCode() == 3004 || e.getErrorResponse().getCode() == 3005) {
                    throw new CjjClientException(e.getErrorResponse().getCode(), e.getErrorResponse().getMessage(), CjjException.ErrorLevel.NORMAL);
                }
            }
            throw e;
        }
    }

    public UserRealInfo getVerifyUserInfo(String uid) {
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);

        if (userRealInfo != null) {
            return userRealInfo;
        } else {
            userRealInfo = new UserRealInfo();
            UserApplyInfo userApplyInfo = userApplyInfoDelegator.getUserApplyInfo(uid);
            userRealInfo.setCertificateNo(userApplyInfo.getIdentificationNo());
            userRealInfo.setUname(userApplyInfo.getName());
        }
        return userRealInfo;
    }


    /**
     * @Description: 根据场景判断是否需要调用productbase短信接口
     */
    public VcodeVo sendVcode2(VCodeV2Form form) {
        String seqNo;
        String popTips = null;
        VcodeSceneEnum vcodeSceneEnum = VcodeSceneEnum.DEFAULT;

        // 注册手机号
        User user = userDelegator.getUserInfo(ParameterThreadLocal.getUid());
        String phoneNum = user.getMobile();

        // 绑卡，借款，还款 走productbase,其他走vcode
        if (VcodeTemplate.BIND_DEBIT.equals(form.getVcodeTemplate())
                || VcodeTemplate.isLoan(form.getVcodeTemplate())
                || VcodeTemplate.REPAYMENT.equals(form.getVcodeTemplate())) {
            // 组装productbase 请求参数
            VcodeTemplate vcodeTemplate = form.getVcodeTemplate();
            SignCardSceneEnum signCardSceneEnum = (VcodeTemplate.BIND_DEBIT.equals(vcodeTemplate) ? SignCardSceneEnum.BIND_CARD :
                    (VcodeTemplate.isLoan(form.getVcodeTemplate()) ? SignCardSceneEnum.LOAN : SignCardSceneEnum.REPAY));
            GetVCodeV2Req getVCodeReq = GetVCodeV2Req.builder()
                    .scene(signCardSceneEnum)
                    .uid(ParameterThreadLocal.getUid())
                    .vCodeTemplateId(vcodeTemplate.getTemplateId())
                    .vCodeTemplateName(vcodeTemplate.name())
                    .assetId(StringUtils.isNotBlank(form.getAssetId()) ? form.getAssetId() : null)
                    .bank(StringUtils.isNotBlank(form.getBank()) ? form.getBank() : null)
                    .smsType(form.getSmsType())
                    .build();

            // 卡相关信息 绑卡 or 借还
            if (VcodeTemplate.BIND_DEBIT.equals(form.getVcodeTemplate())) {
                // 客户中心sdk迁移
                CardBinVo cardBinVo = customerSdk.getCardBin(form.getCardNo(), CardType.valueOf(form.getCardType()), null);
                getVCodeReq.setCardBank(cardBinVo.getBankName());
                getVCodeReq.setCardNo(form.getCardNo());
                getVCodeReq.setCardType(form.getCardType());
                getVCodeReq.setCardMobile(form.getPhoneNum());
                getVCodeReq.setVCodeMobile(form.getPhoneNum());
            } else {
                CardBo card = cardDelegator.getCardsByCardId(form.getCardId());
                if (card == null) {
                    card = cardDelegator.getCardsByCardNo(form.getCardId());
                }
                if (card == null) {
                    throw new CjjClientException(ErrorResponseConstants.CAN_NOT_FIND_CARD_CODE, ErrorResponseConstants.CAN_NOT_FIND_CARD_MSG);
                }
                // 客户中心sdk迁移
                CardBinVo cardBinVo = customerSdk.getCardBin(card.getCardNo(), CardType.DEBIT, null);
                getVCodeReq.setCardType(CardType.DEBIT.name());
                getVCodeReq.setCardNo(card.getCardNo());
                getVCodeReq.setCardId(card.getCardId());
                getVCodeReq.setCardBank(cardBinVo.getBankName());
                getVCodeReq.setVCodeMobile(phoneNum);
                getVCodeReq.setCardMobile(LPUtils.nvl(card.getMobile(), phoneNum));
            }
            // 姓名，身份证号 要素获取
            if (StringUtils.isNotBlank(form.getName())
                    && StringUtils.isNotBlank(form.getIdNo())) {
                getVCodeReq.setUName(form.getName());
                getVCodeReq.setIdNo(form.getIdNo());
            } else {
                UserRealInfo userRealInfo = getVerifyUserInfo(ParameterThreadLocal.getUid());
                if (userRealInfo != null) {
                    getVCodeReq.setUName(userRealInfo.getUname());
                    getVCodeReq.setIdNo(userRealInfo.getCertificateNo());
                }

            }

            GetVCodeResp getVCodeResp = productBaseDelegator.getVCodeV2(
                    GetVCodeV2Req.builder().assetId(getVCodeReq.getAssetId()).bank(getVCodeReq.getBank()).cardBank(getVCodeReq.getCardBank()).cardId(getVCodeReq.getCardId()).cardMobile(getVCodeReq.getCardMobile()).cardNo(getVCodeReq.getCardNo()).cardType(getVCodeReq.getCardType()).idNo(getVCodeReq.getIdNo()).scene(getVCodeReq.getScene()).smsType(getVCodeReq.getSmsType()).uid(getVCodeReq.getUid()).uName(getVCodeReq.getUName()).vCodeMobile(getVCodeReq.getVCodeMobile()).vCodeTemplateId(getVCodeReq.getVCodeTemplateId()).vCodeTemplateName(getVCodeReq.getVCodeTemplateName()).build()
            );
            log.info(ParameterThreadLocal.getRequestId() + "发动码结果：" + JSON.toJSONString(getVCodeResp));
            //发动码的时候第三方会先验卡四要素，如果验卡失败抛异常
            if (getVCodeResp != null && ValidVCodeResp.VCodeResultEnum.FAILED == getVCodeResp.getStatus()) {
                throw buildVCodeException(getVCodeResp.getCode(), getVCodeReq.getScene());
            }
            // DOCKING,PAYMENT  发送 属于第三方发送验证码
            if (getVCodeResp != null && (VCodeChannelEnum.DOCKING == getVCodeResp.getChannel()
                    || VCodeChannelEnum.PAYMENT == getVCodeResp.getChannel())) {
                vcodeSceneEnum = VcodeSceneEnum.THIRD_PARTY;
                if (VcodeTemplate.isLoan(form.getVcodeTemplate())
                        || VcodeTemplate.REPAYMENT.equals(form.getVcodeTemplate())) {
                    popTips = configs.getVcodeConfig().getIssuerSend();
                }
            }
            seqNo = getVCodeResp != null ? getVCodeResp.getToken() : null;

        } else {
            if (ObjectUtils.notEqual(form.getVcodeTemplate(), VcodeTemplate.REGISTER)) {
                Preconditions.checkArgument(StringUtils.isNotBlank(ParameterThreadLocal.getUid()), "发送动码，uid 为空，phoneNum = %s", phoneNum);
                Preconditions.checkArgument(StringUtils.isNotBlank(ParameterThreadLocal.getSessionId()), "发送非注册动码，sessionId 为空，phoneNum = %s", phoneNum);
                // session校验
                Map<String, String> params = Maps.newHashMap();
                params.put("uid", ParameterThreadLocal.getUid());
                params.put("sessionId", ParameterThreadLocal.getSessionId());
                userDelegator.verifySession(params);
            }

            if (form.getVcodeTemplate().equals(VcodeTemplate.RESET_LOGIN_PWD)) {
                //密码
                if (!userDelegator.mobileExist(phoneNum)) {
                    throw new CjjClientException(ErrorResponseConstants.MOBILE_CANT_RESET_CODE,
                            ErrorResponseConstants.MOBILE_CANT_RESET_MSG);
                }
            }

            Map<String, String> params = new HashMap<>();
            params.put("mobile", phoneNum);
            if (form.getVcodeTemplate() == null) {
                params.put("type", String.valueOf(cn.caijiajia.loanproduct.common.constant.VcodeTemplate.COMMON.getTemplateId()));
            } else {
                params.put("type", form.getVcodeTemplate().getTemplateId().toString());
            }
            if (StringUtils.isNotEmpty(form.getSmsType())) {
                params.put("smsType", form.getSmsType());
            }
            Map retMap = (Map) JSON.parse(vCodeDelegator.sendCode(params));
            seqNo = (String) retMap.get("seqNo");
        }
        PayBo payBo = new PayBo();
        payBo.setUid(ParameterThreadLocal.getUid());
        payBo.setBank(form.getBank());
        payBo.setAssetId(form.getAssetId());

        return VcodeVo.builder()
                .seqNo(seqNo)
                .vcodeSceneEnum(vcodeSceneEnum)
                .popTips(popTips)
                .build();
    }
    /**
     * 发动码和验动码异常抛给客户端
     * 1. 借款场景储蓄卡验证失败，弹窗提示，且需要跳转到借款第二步
     * 2. 还款场景蓄卡验证失败，弹窗提示，且需要刷新页面
     * 2. 动码输入错误，弹窗提示
     * 3. 动码过期，弹窗提示
     * 4. 调用超时，弹窗提示
     *
     * @return
     */
    public CjjClientException buildVCodeException(String code, SignCardSceneEnum signCardSceneEnum) {
        VcodeConfig vcodeConfig = configs.getVcodeConfig();
        if (null != vcodeConfig) {
            Map<String, VcodeConfig.ExceptionConfig> exceptionConfig = vcodeConfig.getExceptionConfig();
            if (null != exceptionConfig && exceptionConfig.containsKey(code)) {
                VcodeConfig.ExceptionConfig config = exceptionConfig.get(code);
                if (config.isNeedJump() && SignCardSceneEnum.LOAN == signCardSceneEnum) {
                    Map<String, Object> developerMsg = Maps.newHashMap();
                    developerMsg.put("jumpPage", config.getJumpPage());
                    return new CjjClientException(ErrorResponseConstants.VERIFY_VCODE_FAIL_CODE, config.getMsg(), JSON.toJSONString(developerMsg));
                } else if (config.isNeedRefresh() && SignCardSceneEnum.REPAY == signCardSceneEnum) {
                    return new CjjClientException(ErrorResponseConstants.VERIFY_VCODE_FAIL_REFRESH_CODE, config.getMsg());
                } else if (SignCardSceneEnum.SET_DEFAULT_CARD == signCardSceneEnum) {
                    return new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, config.getMsg());
                } else {
                    return new CjjClientException(ErrorResponseConstants.VERIFY_VCODE_FAIL_CODE, config.getMsg());
                }
            }
        }
        log.warn("build动码弹窗异常，未配置对应的code, requestId is {}, code is {}", ParameterThreadLocal.getRequestId(), code);
        return new CjjClientException(ErrorResponseConstants.VERIFY_VCODE_FAIL_CODE, ErrorResponseConstants.VERIFY_VCODE_FAIL_MSG);
    }

    /**
     * 未实名用户走旧的动码发送接口
     * @param uid
     * @return
     */
    public boolean toLegacyVCode(String uid,String productType,boolean isDefaultCard) {
        if (StringUtils.isBlank(uid)) {
            return true;
        }
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);
        if (userRealInfo == null || !uid.equals(userRealInfo.getUid())) {
            return !BizTypeCode.isEnjoyPay(productType) && isDefaultCard;
        }
        return false;
    }

    /**
     * 仅使用vcode验证动码
     *
     * bizSerial 验码特殊情况下  paymentengine 无码绑卡需要1用到
     * @return
     * @Param
     */
    public VCodeSendOutput sendVCode(Meta.SmsType smsType,String type,String bizSerial, String loanLifeToken) {
        try {
            User user = userDelegator.getUserInfo(ParameterThreadLocal.getUid());
            String mobile = user.getMobile();
            String smsTypeStr = LPUtils.nvl(smsType, Meta.SmsType.SMS).name();
            Map<String, String> params = new HashMap<>();
            params.put("mobile", mobile);
            params.put("type", type);
            if (StringUtils.isNotEmpty(smsTypeStr)) {
                params.put("smsType", smsTypeStr);
            }
            String result;
            if(cn.caijiajia.hbloandeal.common.enums.VcodeTemplate.LEND.getTemplateId().toString().equals(type)){
                result = hbloandealLoanMapService.securityLendVcodeSend(()->vCodeDelegator.sendCode(params), ParameterThreadLocal.getUid(), loanLifeToken);
            }else{
                result = vCodeDelegator.sendCode(params);
            }


            VcodeResp vcodeResp = StringUtils.isNotBlank(result) ? JSON.parseObject(result, VcodeResp.class) : null;
            if (vcodeResp == null || StringUtils.isBlank(vcodeResp.getSeqNo())) {
                throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
            } else {
                String popTips = getPopTips(SignCardChannelCode.VCODE);
                return VCodeSendOutput.builder()
                        .needVerifyCode(true)
                        .seqNo(HbloandealConstants.HB_CODE_SEND + "&" + vcodeResp.getSeqNo() + "&" + mobile + "&" + bizSerial)
                        .tip(popTips)
                        .showVoiceOpt(false)
                        .mobile(user.getMobile())
                        .build();
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
        }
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

}
