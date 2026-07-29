package cn.caijiajia.payment.service.paychannel.baofoo.service.contractpay;

import cn.caijiajia.payment.bo.baofoo.InvokeInfoBo;
import cn.caijiajia.payment.bo.baofoo.ResponseInfoBo;
import cn.caijiajia.payment.common.constant.BaofooContractPayEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationCodeEnum;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.BaofooContractInnerDelegator;
import cn.caijiajia.payment.service.paychannel.baofoo.service.config.BaoFooConfigAdapter;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author LiLinZhi
 * @date 2018-04-09 下午2:23
 */
@Slf4j
@Service
public class BaofooContractValidationService extends AbstractContractValidationService implements IValidattion {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private Configs configs;

    @Resource
    private BaofooContractInnerDelegator baofooContractInnerDelegator;

    @Autowired
    private BaoFooConfigAdapter baoFooConfigAdapter;

    private static final String VERSION = "4.0.0.0";
    private static final String BF_VCODE_ERROR_CODE = "BF00105";
    private static final String BF_VCODE_INVALID_CODE = "BF00106";

    /**
     * 协议预绑卡
     */
    @Override
    public ValidationResult preContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        BaoFooPayProperty property = baoFooConfigAdapter.baoFooPayConfigDefault(
                form.getBizCode(), BizTypeEnum.CONTRACT_CERTIFICATION);
        Map<String, String> bizParams = Maps.newHashMap();
        bizParams.put("send_time", DateUtil.getNow(DateUtil.ALL));
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        bizParams.put("msg_id", extend.getSignContractNoLog().getPreTransSerial());
        bizParams.put("version", VERSION);
        bizParams.put("terminal_id", property.getTerminalId());
        bizParams.put("member_id", property.getMerchantId());
        bizParams.put("card_type", form.getCardType() == CardTypeEnum.DEBIT ? "101" : "102");
        bizParams.put("id_card_type", "01");
        Map<String, String> sensitiveParams = Maps.newHashMap();
        // 银行卡号|持卡人姓名|证件号|手机号
        sensitiveParams.put("acc_info", buildAccInfo( form ) );
        List<String> returnSensitiveList = Lists.newArrayList("unique_code");

        InvokeInfoBo invokeInfoBo = InvokeInfoBo.builder()
                .property(property)
                .baofooContractPayEnum(BaofooContractPayEnum.PRE_BIND_CARD)
                .bizInfoMap( bizParams)
                .sensitiveInfoMap( sensitiveParams )
                .returnSensitiveInfoList( returnSensitiveList )
                .build();
        PAY_LOG.info("宝付协议支付解密请求 " + JSON.toJSONString(invokeInfoBo), form.getUid());
        ResponseInfoBo responseInfoBo = baofooContractInnerDelegator.invokeRemote(invokeInfoBo);
        PAY_LOG.info("宝付协议支付解密响应 " + JSON.toJSONString(responseInfoBo), form.getUid());
        if( responseInfoBo.isSuccess()  ){
            paymentTransBo.setThirdPartySerial(responseInfoBo.getRespParams().get("unique_code"));
        }
        paymentTransBo.setThirdPartyMerchId(property.getMerchantId());

        return ValidationResult.builder()
                .status( responseInfoBo.isSuccess() ? ValidationResultEnum.SUCCESS : ValidationResultEnum.FAILED)
                .message(responseInfoBo.getErrorMsg())
                .statusOriginal(responseInfoBo.getBizRespCode())
                .thirdPartyResult(JSON.toJSONString( responseInfoBo.getRespParams()))
                .build();
    }

    /** 银行卡号|持卡人姓名|证件号|手机号 */
    private String buildAccInfo(CardValidationRequestForm form){
        List<String> infoList = Lists.newArrayList(form.getCardNo(), form.getName(), form.getCertificateNo(), form.getMobile());
        return Joiner.on("|").join( infoList);
    }

    /**
     * 协议确认绑卡
     */
    @Override
    public ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        BaoFooPayProperty property = baoFooConfigAdapter.baoFooPayConfigOfMerchantId(paymentTransBo.getThirdPartyMerchId());
        Map<String, String> bizParams = Maps.newHashMap();
        bizParams.put("send_time", DateUtil.getNow(DateUtil.ALL));
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        bizParams.put("msg_id", signContractNoLog.getResumeTransSerial());
        bizParams.put("version", VERSION);
        bizParams.put("terminal_id", property.getTerminalId());
        bizParams.put("member_id",  property.getMerchantId());

        Map<String, String> sensitiveParams = Maps.newHashMap();
        sensitiveParams.put("unique_code", paymentTransBo.getThirdPartySerial() + "|" + form.getVerfCode());
        List<String> returnSensitiveList = Lists.newArrayList("protocol_no");
        InvokeInfoBo invokeInfoBo = InvokeInfoBo.builder()
                .property(property)
                .baofooContractPayEnum(BaofooContractPayEnum.CONFIRM_BIND_CARD)
                .bizInfoMap( bizParams)
                .sensitiveInfoMap( sensitiveParams )
                .returnSensitiveInfoList( returnSensitiveList )
                .build();
        ResponseInfoBo responseInfoBo = baofooContractInnerDelegator.invokeRemote(invokeInfoBo);

        String contractNo = null;
        if( responseInfoBo.isSuccess()  ){
            contractNo =  responseInfoBo.getRespParams().get("protocol_no") ;
        }

        return ValidationResult.builder()
                .status( responseInfoBo.isSuccess() ? ValidationResultEnum.SUCCESS : ValidationResultEnum.FAILED)
                .code(getBfRespCode(responseInfoBo))
                .message( responseInfoBo.getErrorMsg() )
                .contractNo( contractNo )
                .thirdPartyResult(JSON.toJSONString( responseInfoBo.getRespParams()))
                .build();
    }

    /**
     * BF00105: 短信验证码错误
     * BF00106: 短信验证码失效
     */
    private Integer getBfRespCode(ResponseInfoBo responseInfoBo) {
        String bizRespCode = responseInfoBo.getBizRespCode();
        if (BF_VCODE_ERROR_CODE.equals(bizRespCode)) {
            return ValidationCodeEnum.VCODE_ERROR.getCode();
        } else if (BF_VCODE_INVALID_CODE.equals(bizRespCode)) {
            return ValidationCodeEnum.VCODE_INVALID.getCode();
        }

        if(configs.getBfContractValidCardCodeMock() != null) {
            log.error("宝付协议绑卡确认绑卡启用Mock! Info:{}", JSON.toJSONString(responseInfoBo));
            return configs.getBfContractValidCardCodeMock();
        }

        return null;
    }

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.BAOFOOPAY;
    }

    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.BAOFOOCONTRACTPAY;
    }

}
