package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.enums.VcodeTemplate;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.ConfirmBindCardReq;
import cn.caijiajia.paymentengine.common.request.ConfirmNoCodeBindCardReq;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.VcodeResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * vcode相关的动码操作放在这里
 *
 * @author hh～～
 * @date 2022/8/21 11:53 AM
 */
@Service
public class VcodeHandleService {

    @Autowired
    private VcodeFeignClient vCodeDelegator;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Autowired
    private SwitchConfigService switchConfigService;

    public static final Integer CONFIRM_NO_CODE_BIND_CARD_SUCC_CODE = 108000000;

    private static final Integer VCODE_VERIFY_MAX_SIZE = 3;

    /**
     * 还呗系统发送动码
     *
     * @param tryBindCardReq 请求
     * @return 动码返回
     */
    public VCodeSendOutput hbvCode(TryBindCardReq tryBindCardReq, TryBindCardResp tryBindCardResp) {
        Map<String, String> params = new HashMap<>();
        params.put("mobile", tryBindCardReq.getBankMobile());
        params.put("type", VcodeTemplate.COMMON.getTemplateId().toString());
        params.put("smsType", Meta.SmsType.SMS.name());

        String result = vCodeDelegator.sendCode(params);

        VcodeResp vcodeResp = StringUtils.isNotBlank(result) ? JSON.parseObject(result, VcodeResp.class) : null;
        if (vcodeResp == null || StringUtils.isBlank(vcodeResp.getSeqNo())) {
            throw new CjjClientException(ErrorResponseConstants.SEND_VCODE_FAIL_CODE, ErrorResponseConstants.SEND_VCODE_FAIL_MSG);
        }
        return VCodeSendOutput.builder()
                .needVerifyCode(true)
                .seqNo(HbloandealConstants.HB_CODE_SEND + "&" + vcodeResp.getSeqNo() + "&" + tryBindCardReq.getBankMobile() + "&" + tryBindCardResp.getBizSerial())
                .tip(null)
                .showVoiceOpt(false)
                .mobile(tryBindCardReq.getBankMobile())
                .build();
    }


    /**
     * 是否为HB发动的动码
     *
     * @param input 验证动码入参
     * @return 是否走paymentengine
     */
    public boolean hbvCodeSend(VCodeVerifyInput input) {
        String[] split = input.getSeqNo().split(HbloandealConstants.SYMBOL);
        return HbloandealConstants.HB_CODE_SEND.equals(split[0]);
    }


    /**
     * 是否调用paymentengine接口
     *
     * @param input 验证动码入参
     * @return 是否走paymentengine
     */
    public boolean isPaymentEngine(VCodeVerifyInput input) {
        String seqNo = input.getSeqNo();
        return seqNo.split(HbloandealConstants.SYMBOL).length > 1;
    }

    /**
     * 储蓄卡绑卡提交vcode验证
     *
     * @param input 请求入参
     */
    public void vCodeVerify(VCodeVerifyInput input) {
        String[] split = input.getSeqNo().split(HbloandealConstants.SYMBOL);
        lpFunctions.verifyVcode(split[2], split[1], input.getVcode());
        // vcode验证成功之后需要调用paymentengine的无码绑卡接口
        boolean needConfirmNoCodeBindCard = switchConfigService.offlineCardengineV2Switch() && split.length > VCODE_VERIFY_MAX_SIZE && StringUtils.isNotBlank(split[VCODE_VERIFY_MAX_SIZE]);
        if (needConfirmNoCodeBindCard) {
            ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = bindCardFeignClient.confirmNoCodeBindCard(ConfirmNoCodeBindCardReq.builder().bizSerial(split[3]).build());
            if (!CONFIRM_NO_CODE_BIND_CARD_SUCC_CODE.equals(confirmNoCodeBindCardResp.getHbCode())) {
                throw new CjjClientException(ErrorResponseConstants.VERIFY_VCODE_FAIL_CODE, ErrorResponseConstants.VERIFY_VCODE_FAIL_MSG);
            }
        }
    }

    /**
     * 储蓄卡绑卡提交paymentengine验证
     *
     * @param input 请求入参
     */
    public ConfirmBindCardResp cardCodeVerify(VCodeVerifyInput input) {
        String[] split = input.getSeqNo().split(HbloandealConstants.SYMBOL);
        ConfirmBindCardReq confirmBindCardReq = ConfirmBindCardReq.builder().transSerial(split[0]).verifySerial(split[1]).verifyValue(input.getVcode()).build();
        ConfirmBindCardResp resp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);

        if (TransStatus.FAILURE.name().equals(resp.getTransStatus())) {
            throw signCardService.buildUnifyCodeException(resp.getHbCode().toString());
        }

        return resp;
    }
}
