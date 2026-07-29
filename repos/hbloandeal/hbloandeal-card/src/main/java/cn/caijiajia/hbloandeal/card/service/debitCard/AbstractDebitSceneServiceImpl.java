package cn.caijiajia.hbloandeal.card.service.debitCard;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.card.service.BurialPointRecordService;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.VcodeHandleService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;

/**
 * 功能描述：公共方法获取卡的信息
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2022/1/12 2:22 下午
 */
@Slf4j
@Service
public abstract class AbstractDebitSceneServiceImpl {


    @Resource
    private UserDelegator userDelegator;

    @Resource
    private UserApplyInfoDelegator userApplyInfoDelegator;
    @Resource
    protected BindCardFeignClient bindCardFeignClient;
    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @Autowired
    protected SignCardServiceImpl signCardService;
    @Autowired
    private VcodeHandleService vcodeHandleService;

    @Autowired
    protected Configs configs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 构建请求paymentengine 参数
     *
     * @param debitBindReq
     * @return
     */
    protected TryBindCardReq buildPaymentEngineReq(DebitBindReq debitBindReq) {

        String bizSerial = UUID.randomUUID().toString();
        TryBindCardReq tryBindCardReq = TryBindCardReq.builder()
                .bizSerial(bizSerial)
                .uid(ParameterThreadLocal.getUid())
                .assetBank(BankEnum.valueOf(LPUtils.nvl(debitBindReq.getBank(), BankConstants.SELF)))
                .assetId(debitBindReq.getAssetId())
                .cardNo(debitBindReq.getCardNo())
                .cardId(debitBindReq.getCardId())
                .verifyType(VerifyTypeEnum.SMS_TEXT)
                .certificateType(CertificateType.ID_CARD)
                .transType(TransTypeEnum.BIND_CARD)
                .bankMobile(debitBindReq.getMobile())
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiType(BusinessTypeEnum.BALANCE_TRANSFER)
                .requestSource("hbloandeal")
                .build();
        // 处理手机号
        fillBankMobile(tryBindCardReq, debitBindReq);
        //处理身份证信息
        fillUserInfo(tryBindCardReq, debitBindReq);
        return tryBindCardReq;
    }

    protected VCodeSendOutput executeDebitService(TryBindCardReq tryBindCardReq, BankInfoReq bankInfoReq) {
        TryBindCardResp tryBindCardResp;
        try {
            tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);
        } catch (Exception e) {
            burialPointRecordService.bindCardPoint(bankInfoReq, null, e);
            throw e;
        }

        try {
            //调用后埋点
            burialPointRecordService.bindCardPoint(bankInfoReq, tryBindCardResp, null);
        } catch (Exception e) {
            log.info("调用tryBindCard后埋点异常");
        }

        //paymentEngine返回108030006码表示渠道方不要发送动码并不是异常，但是还呗需要自己发动码
        if (CommonConstant.NOT_SEND_CODE.equals(tryBindCardResp.getHbCode()) && switchConfigService.offlineCardengineV2Switch()) {
            return vcodeHandleService.hbvCode(tryBindCardReq,tryBindCardResp);
        }

        if (TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus())) {
            throw signCardService.buildUnifyCodeException(tryBindCardResp.getHbCode().toString());
        }

        //paymentEngine需要verifySerial和transSerial做动码验证
        return VCodeSendOutput.builder()
                .needVerifyCode(true)
                .seqNo(tryBindCardResp.getTransSerial() + "&" + tryBindCardResp.getVerifySerial())
                .tip(configs.getVcodeConfig().getIssuerOrAssetBankSend())
                .mobile(tryBindCardReq.getBankMobile())
                .build();
    }


    /**
     * 饿了吗 H5API发送动码有兜底逻辑，当资方不需要发送动码时，还呗系统自己发送动码。
     *
     * @param tryBindCardReq
     * @return
     */
    protected VCodeSendOutput executeService(TryBindCardReq tryBindCardReq) {
        //银行卡绑定申请
        TryBindCardResp tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);

        //paymentEngine返回108030006码表示渠道方不要发送动码并不是异常，但是还呗需要自己发动码
        if (CommonConstant.NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
            return vcodeHandleService.hbvCode(tryBindCardReq,tryBindCardResp);
        }

        if (TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus())) {
            throw signCardService.buildUnifyCodeException(tryBindCardResp.getHbCode().toString());
        }

        //paymentEngine需要verifySerial和transSerial做动码验证
        return VCodeSendOutput.builder()
                .needVerifyCode(true)
                .seqNo(tryBindCardResp.getTransSerial() + "&" + tryBindCardResp.getVerifySerial())
                .tip(configs.getVcodeConfig().getIssuerOrAssetBankSend())
                .mobile(tryBindCardReq.getBankMobile())
                .build();
    }


    /**
     * 如果没有带手机号，获取默认卡的手机号
     *
     * @param tryBindCardReq 调用paymentEngine 参数
     * @param debitBindReq   原始请求入参
     */
    private void fillBankMobile(TryBindCardReq tryBindCardReq, DebitBindReq debitBindReq) {

        if (StringUtils.isNotBlank(tryBindCardReq.getBankMobile())) {
            return;
        }
        String cardId = debitBindReq.getCardId();
        if (StringUtils.isBlank(cardId)) {
            return;
        }
        CardBo cardBo = signCardService.getCardByCardId(cardId);
        if (cardBo == null) {
            throw new CjjClientException(ErrorResponseConstants.CAN_NOT_FIND_CARD_CODE, ErrorResponseConstants.CAN_NOT_FIND_CARD_MSG);
        }
        tryBindCardReq.setCardNo(cardBo.getCardNo());
        if (StringUtils.isNotEmpty(cardBo.getMobile())) {
            tryBindCardReq.setBankMobile(cardBo.getMobile());
        }
    }


    /**
     * 填充用户身份证信息
     *
     * @param tryBindCardReq 调用paymentEngine 参数
     * @param debitBindReq   原始请求入参
     */
    private void fillUserInfo(TryBindCardReq tryBindCardReq, DebitBindReq debitBindReq) {

        if (StringUtils.isNotBlank(tryBindCardReq.getCertificateNo())) {
            return;
        }
        User user = userDelegator.getUserInfo(tryBindCardReq.getUid());
        tryBindCardReq.setBankMobile(LPUtils.nvl(tryBindCardReq.getBankMobile(), user.getMobile()));
        // 客户中心sdk迁移
        UserRealInfo userRealInfo = customerSdk.getUserRealInfo(tryBindCardReq.getUid());

        if (userRealInfo != null) {
            tryBindCardReq.setCertificateNo(userRealInfo.getCertificateNo());
        } else {
            UserApplyInfo userApplyInfo = userApplyInfoDelegator.getUserApplyInfo(tryBindCardReq.getUid());
            tryBindCardReq.setCertificateNo(userApplyInfo.getIdentificationNo());
        }
    }

}
