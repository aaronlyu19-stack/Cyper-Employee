package cn.caijiajia.payment.service.paychannel.jdpay.service.contractpay;

import java.util.Date;
import java.util.function.Supplier;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindOnput;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.paychannel.jdpay.JDPayTransService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 京东协议支付
 */
@Slf4j
@Component
public class JdContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String SIT_ENV_FLAG = "sit";
    private static final String DEV_ENV_FLAG = "dev";

    /**
     * 协议签约使用的bizCode
     */
    private static final String SIGN_CONTRACT_BIZ_CODE = "CCREPAY";

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private JdContractPayContractNoLimitRule jdContractPayContractNoLimitRule;

    @Autowired
    private JDPayTransService jdPayTransService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        if (!StringUtils.isBlank(env)
                && (SIT_ENV_FLAG.equals(env) || DEV_ENV_FLAG.equals(env))) {
            // sit 环境
            transLog.setMerchSerial(StringUtils.join(env, jdPayTransService.querySerialNo()));
            return;
        }
        transLog.setMerchSerial(jdPayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.JD_CONTRACT_PAY_SWITCH, form.getUid())) {
            return false;
        }

        // 签约成功记录
        boolean success = jdContractPayContractNoLimitRule.checkPayRuleV2(form);

        if (!success) {
            if (syncSignContractInfoSuccess(form)) {
                return true;
            }

            PAY_LOG.info("「跳过京东协议支付渠道」不符合规则", form.getUid());
            return false;
        }

        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.JDPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.JDCONTRACTPAY;
    }

    /**
     * 同步协议签约记录
     *
     * @param form
     * @return true：同步成功，false：同步失败
     */
    private boolean syncSignContractInfoSuccess(UserPayForm form) {
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.JD_USER_PAY_SYNC_SIGN_CONTRACT_INFO_SWITCH, form.getUid())) {
            // 协议签约信息不存在时，无需同步
            return false;
        }

        try {
            // 1.从支付机构查询协议号
            String merchantId = payConfigCommonGather.merchantIdInitialize(
                            SIGN_CONTRACT_BIZ_CODE, PayChannelEnum.valueOf(getChannel().name()),
                            BizTypeEnum.CONTRACT_CERTIFICATION)
                    .orElseThrow(createConfigNotFoundException(SIGN_CONTRACT_BIZ_CODE, BizTypeEnum.CONTRACT_CERTIFICATION));
            String signContractInfoNo = getSignContractInfoNo(form, merchantId);
            if (StringUtils.isBlank(signContractInfoNo)) {
                return false;
            }

            // 2.协议号持久化
            saveSignContractInfo(signContractInfoNo, form, merchantId);
            return true;
        } catch (Exception e) {
            log.info("协议号同步失败", e);
            return false;
        }
    }

    /**
     * 获取协议号信息
     *
     * @param userPayForm
     * @param merchantId
     * @return
     */
    private String getSignContractInfoNo(UserPayForm userPayForm, String merchantId) {
        BankCardInfoBo bankCardInfoBoFullParam = userPayForm.getBankCardInfoBoFullParam();
        SignContractFindInput signContractFindInput = new SignContractFindInput();
        // 查询商户号

        signContractFindInput.setMerchId(merchantId);
        signContractFindInput.setCardNo(userPayForm.getCardNo());
        signContractFindInput.setName(userPayForm.getName());
        signContractFindInput.setMobile(bankCardInfoBoFullParam.getMobileFullParam());
        signContractFindInput.setCertificateNo(userPayForm.getCertificateNo());
        signContractFindInput.setThirdPartyChannel(ThirdPartyChannel.JDPAY);

        SignContractFindOnput signContractFindOnput = signContractService.find(signContractFindInput);

        return signContractFindOnput.getContractNo();
    }

    /**
     * 商户号信息查询异常
     *
     * @param bizCode
     * @param bizType
     * @return
     */
    private Supplier<CjjServerException> createConfigNotFoundException(String bizCode, BizTypeEnum bizType) {
        return () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_BASE_CONFIG_NOT_FOUND, "bizCode:" + bizCode + ", bizType:" + bizType);
    }

    /**
     * 保存协议签约信息
     *
     * @param signContractNo
     * @param userPayForm
     * @param merchId
     */
    private void saveSignContractInfo(String signContractNo, UserPayForm userPayForm, String merchId) {
        PaymentTransDo paymentTransDo = assemblePaymentTransDos(signContractNo, userPayForm, merchId);
        paymentTransRepository.insert(paymentTransDo, TransType.SIGN_CONTRACT, AsyncFlag.SYNC);
    }

    /**
     * 组装协议签约信息
     *
     * @param signContractNo
     * @param userPayForm
     * @param merchId
     * @return
     */
    private PaymentTransDo assemblePaymentTransDos(String signContractNo, UserPayForm userPayForm, String merchId) {
        TransResultStatus signContractResult = TransResultStatus.SUCCESS;
        String thirdPartyMessage = "京东支付渠道协议号共享-撞库";

        BankCardInfoBo bankCardInfoBoFullParam = userPayForm.getBankCardInfoBoFullParam();
        PaymentTransInfo paymentTransInfo = PaymentTransDo.builder()
                .orderNo(paymentSequenceService.getPaymentTransSerialNo())
                .channelList(ThirdPartyChannel.JDCONTRACTPAY.name())
                .bizCode(SIGN_CONTRACT_BIZ_CODE)
                .result(signContractResult.name())
                .uid(userPayForm.getUid())
                .name(userPayForm.getName())
                .cardNo(userPayForm.getCardNo())
                .cardType(userPayForm.getCardType().name())
                .mobile(bankCardInfoBoFullParam.getMobileFullParam())
                .certificateNo(userPayForm.getCertificateNo())
                .thirdPartyChannel(ThirdPartyChannel.JDPAY.name())
                .thirdPartyMessage(thirdPartyMessage)
                .thirdPartyMerchDay(new Date())
                .transType(TransType.SIGN_CONTRACT.name())
                .certificateType(CertificateType.ID_CARD.name())
                .thirdPartyMerchId(merchId)
                .build();

        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        extend.setDebitCardNo(userPayForm.getCardNo());
        extend.setDebitCardName(bankCardInfoBoFullParam.getBankNameFullParam());

        PaymentTransInfo.SignContractNoLog paymentTransSign = new PaymentTransInfo.SignContractNoLog();
        paymentTransSign.setChannelFlag((byte) 1);
        paymentTransSign.setContractNo(signContractNo);
        paymentTransSign.setPreStatus(signContractResult.name());
        paymentTransSign.setSilentSignFlag(Boolean.TRUE);
        extend.setSignContractNoLog(paymentTransSign);
        paymentTransInfo.setExtend(extend);

        PaymentTransDo paymentTransDo = modelMapper.map(paymentTransInfo, PaymentTransDo.class);
        paymentTransDo.setFinishAt(new Date());

        return paymentTransDo;
    }
}
