package cn.caijiajia.payment.service.common.paychannel.wechat;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.WeChatConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.ThirdAppPayConstants;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.WeChatCheckNameEnum;
import cn.caijiajia.payment.common.req.WechatTransferReq;
import cn.caijiajia.payment.common.resp.WechatTransferResp;
import cn.caijiajia.payment.domain.bo.common.wechat.WechatBaseResult;
import cn.caijiajia.payment.domain.bo.common.wechat.WechatTransferParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WechatTransferQueryParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WechatTransferQueryResult;
import cn.caijiajia.payment.domain.bo.common.wechat.WechatTransferResult;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyOutput;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.egress.IPaymentDynamicAliasClient;
import cn.caijiajia.payment.service.common.paychannel.wechat.constants.WeChatEgressApi;
import cn.caijiajia.payment.service.common.paychannel.wechat.util.XmlStreamUtils;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.constant.MerchPayGrayInterfaceIdConstants;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.RandomUtil;
import cn.caijiajia.payment.util.SignUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WechatService {

    @Autowired
    private WeChatImpl weChatImpl;

    @Autowired
    private IPaymentDynamicAliasClient paymentDynamicAliasClient;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private IMerchPayService merchPayService;

    private static final String FAIL_CODE = "FAIL";
    private static final String UNKNOWN_ERROR_CODE = "SYSTEMERROR";

    /**
     * 企业付款到用户钱包
     *
     * @param transferReq
     * @return
     */
    public WechatTransferResp transfer(WechatTransferReq transferReq) {
        return transferPaymentTrans(transferReq);
    }

    /**
     * 企业付款到用户钱包
     *
     * @param transferReq
     * @return
     */
    public WechatTransferResp transferPaymentTrans(WechatTransferReq transferReq) {

        // 接口名称
        if (merchPayService.v3GraySwitch(MerchPayGrayInterfaceIdConstants.WECHAT_TRANSFERS, transferReq.getBizCode(), transferReq.getUid())) {
            // 代付新逻辑
            MerchPayApplyInput merchPayApplyInput = MerchPayApplyInput.mapWechatTransferReq2This(transferReq);
            MerchPayApplyOutput merchPayApplyOutput = merchPayService.apply(merchPayApplyInput);

            // 查订单表状态
            TransResultStatus transResultStatus = merchPayApplyOutput.getTransResultStatus();
            cn.caijiajia.loanutil.enums.TransResultStatus loanResultStatus = cn.caijiajia.loanutil.enums.TransResultStatus.UNKNOWN;
            if (PayUtils.isUnknownStatus(merchPayApplyOutput.getTransResultStatus())) {
                transResultStatus = TransResultStatus.UNKNOWN;
            }
            if (TransResultStatus.SUCCESS.equals(transResultStatus)) {
                loanResultStatus = cn.caijiajia.loanutil.enums.TransResultStatus.SUCCESS;
            } else if (TransResultStatus.FAILED.equals(transResultStatus)) {
                loanResultStatus = cn.caijiajia.loanutil.enums.TransResultStatus.FAILED;
            }

            return WechatTransferResp.builder()
                    .message(merchPayApplyOutput.getMessage())
                    .transResult(transResultStatus.name())
                    .transResultStatus(loanResultStatus)
                    .build();
        }

        PaymentTransInfo paymentTransInfo = preTransferPaymentTrans(transferReq);
        if (paymentTransInfo == null) {
            return WechatTransferResp.builder()
                    .message(ErrorResponseConstants.WE_CHAT_TRANSFER_ERROR)
                    .transResultStatus(cn.caijiajia.loanutil.enums.TransResultStatus.FAILED)
                    .transResult(TransResultStatus.FAILED.name())
                    .build();
        }

        WechatTransferParam wechatTransferParam = buildWechatTransferParam(transferReq, paymentTransInfo.getThirdPartyMerchSerial());

        String respStr = paymentDynamicAliasClient.doPostWeChatXml(WeChatEgressApi.TRANSFER, XmlStreamUtils.toXmlStr(wechatTransferParam), wechatTransferParam.getMchid());
        WechatTransferResult transferResult = XmlStreamUtils.parseXmlStr(WechatTransferResult.class, respStr);

        handleNetException(transferResult);

        TransResult transResult = new TransResult();
        cn.caijiajia.loanutil.enums.TransResultStatus loanResultStatus;
        if (TransResultStatus.SUCCESS.toString().equals(transferResult.getResultCode())) {
            // 交易成功
            transResult.setResult(TransResultStatus.SUCCESS);
            transResult.setThirdPartySerial(transferResult.getPaymentNo());

            loanResultStatus = cn.caijiajia.loanutil.enums.TransResultStatus.SUCCESS;
        } else {
            // unknown 或者 同步返回fail，最终交易结果以查询接口返回结果为准
            transResult = getPayResultPaymentTrans(paymentTransInfo);

            loanResultStatus = cn.caijiajia.loanutil.enums.TransResultStatus.valueOf(transResult.getResult().toString());
        }

        if (PayUtils.isFinalStatus(transResult.getResult())) {
            // 交易终态，更新交易结果
            paymentTransService.updateUnknownTransResult(ThirdPartyChannel.WeChat, paymentTransInfo.getOrderNo(), transResult);
        }

        WechatTransferResp wechatTransferResp = WechatTransferResp.builder()
                .transResultStatus(loanResultStatus)
                .transResult(transResult.getResult().name())
                .build();
        return wechatTransferResp;
    }

    public PaymentTransInfo preTransferPaymentTrans(WechatTransferReq transferReq) {
        if (StringUtils.isBlank(transferReq.getClientIp()) || ThirdAppPayConstants.CLIENT_IP_EMPTY.equals(transferReq.getClientIp())) {
            transferReq.setClientIp(ParameterThreadLocal.getRemoteAddr());
        }

        PaymentTransInfo paymentTransInfo = null;
        String bizSerial = transferReq.getBizSerial();
        String key = "PAYMENT:WE_CHAT_TRANSFER:" + bizSerial;
        try {
            distributedLock.lock(key);
            // 交易是否已存在
            checkTransExist(transferReq.getBizSerial(), TransType.MERCH_PAY);

            // 交易流水号
            String merchSerial = weChatImpl.querySerialNo();
            // 订单号
            String orderNo = paymentSequenceService.getPaymentTransSerialNo();
            Date merchDay = new Date();

            // insert unknown payment_trans
            paymentTransInfo = initUnknownPaymentTransfer(transferReq, merchSerial, orderNo, merchDay);

            // insert trans_log
            initTransferTransLog(transferReq, merchSerial, orderNo, merchDay);

        } catch (Exception e) {
            if (e instanceof  CjjClientException) {
                throw e;
            }
            log.error("微信企业付款异常. req:{}", JSON.toJSONString(transferReq), e);
        } finally {
            distributedLock.unlock(key);
        }
        return paymentTransInfo;
    }

    protected void checkTransExist(String bizSerial, TransType transType) {
        PaymentTransExample paymentTransExample = new PaymentTransExample();
        paymentTransExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andThirdPartyChannelEqualTo(ThirdPartyChannel.WeChat.name())
                .andTransTypeEqualTo(transType.name());
        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(paymentTransExample);

        if (!CollectionUtils.isEmpty(paymentTrans)) {
            throw new CjjClientException(ErrorResponseConstants.DUPLICATE_REQUEST_CODE, ErrorResponseConstants.DUPLICATE_REQUEST_MESSAGE);
        }

        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.WECHAT_APP_PAY_USER_PAY_STOP_SEARCH_TRANS_LOG_SWITCH)) {
            // 兼容老的申请

            TransLog transLog = transLogService.getTransLog(bizSerial, ThirdPartyChannel.WeChat, transType);
            if (transLog != null) {
                throw new CjjClientException(ErrorResponseConstants.DUPLICATE_REQUEST_CODE, ErrorResponseConstants.DUPLICATE_REQUEST_MESSAGE);
            }
        }

    }

    /**
     * 查询企业付款结果
     *
     * @param transLog
     * @return
     */
    public TransResult getPayResult(TransLog transLog) {
        String bizSerial = transLog.getBizSerial();
        WechatTransferQueryParam wechatTransferQueryParam = buildWechatTransferQueryParam(bizSerial, transLog.getBizCode());
        String respStr = paymentDynamicAliasClient.doPostWeChatXml(WeChatEgressApi.TRANSFER_RESULT, XmlStreamUtils.toXmlStr(wechatTransferQueryParam), wechatTransferQueryParam.getMchId());
        WechatTransferQueryResult transferQueryResult = XmlStreamUtils.parseXmlStr(WechatTransferQueryResult.class, respStr);
        handleNetException(transferQueryResult);

        TransResult transResult = convertOrderResult(bizSerial, transferQueryResult);
        updateQueryTransLog(transLog.getTransSerial(), transResult, transferQueryResult);
        return transResult;

    }

    /**
     * 查询企业付款结果
     *
     * @param paymentTransInfo
     * @return
     */
    public TransResult getPayResultPaymentTrans(PaymentTransInfo paymentTransInfo) {
        String merchSerial = paymentTransInfo.getThirdPartyMerchSerial();
        WechatTransferQueryParam wechatTransferQueryParam = buildWechatTransferQueryParam(merchSerial, paymentTransInfo.getBizCode());
        String respStr = paymentDynamicAliasClient.doPostWeChatXml(WeChatEgressApi.TRANSFER_RESULT, XmlStreamUtils.toXmlStr(wechatTransferQueryParam), wechatTransferQueryParam.getMchId());
        WechatTransferQueryResult transferQueryResult = XmlStreamUtils.parseXmlStr(WechatTransferQueryResult.class, respStr);
        handleNetException(transferQueryResult);

        TransResult transResult = convertOrderResult(merchSerial, transferQueryResult);
        transResult.setThirdPartySerial(transferQueryResult.getDetailId());
        return transResult;

    }

    private void updateQueryTransLog(String transSerial, TransResult transResult ,WechatTransferQueryResult queryResult) {
        TransLog updateTransLog = new TransLog();
        updateTransLog.setTransSerial(transSerial);
        updateTransLog.setMessage(transResult.getMessage());
        updateTransLog.setResult(transResult.getResult().toString());
        updateTransLog.setThirdPartySerial(queryResult.getDetailId());
        String payTime = queryResult.getTransferTime();
        if (StringUtils.isNotBlank(payTime)) {
            updateTransLog.setThirdPartyPayTime(DateUtil.stringToDate(payTime));
        }

        transLogMapper.updateByPrimaryKeySelective(updateTransLog);
    }

    private void handleNetException(WechatBaseResult wechatBaseResult) {
        if (TransResultStatus.SUCCESS.toString().equals(wechatBaseResult.getReturnCode())) {
            return;
        }
        throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_CODE, wechatBaseResult.getReturnMsg());
    }

    private PaymentTransInfo initUnknownPaymentTransfer(WechatTransferReq transferReq, String merchSerial, String orderNo, Date merchDay) {
        PaymentTransInfo paymentTrans = new PaymentTransInfo();

        paymentTrans.setOrderNo(orderNo);
        paymentTrans.setBizSerial(transferReq.getBizSerial());
        paymentTrans.setThirdPartyMerchSerial(merchSerial);
        paymentTrans.setTransType(TransType.MERCH_PAY.toString());

        paymentTrans.setResult(TransResultStatus.UNKNOWN.toString());

        paymentTrans.setUid(transferReq.getUid());
        String name = transferReq.getReUserName();
        if (WeChatCheckNameEnum.NO_CHECK.toString().equals(transferReq.getCheckName())) {
            name = WeChatCheckNameEnum.NO_CHECK.toString();
        }
        paymentTrans.setName(name);
        paymentTrans.setCertificateType(CertificateType.WECHAT_OPENID.toString());
        paymentTrans.setCertificateNo(transferReq.getOpenId());
        paymentTrans.setAmount(Long.valueOf(transferReq.getAmount()));
        paymentTrans.setBizCode(transferReq.getBizCode());
        paymentTrans.setThirdPartyChannel(ThirdPartyChannel.WeChat.toString());

        WeChatConfig weChatConfig = weChatImpl.getWeChatConfigByBizCode(transferReq.getBizCode());
        paymentTrans.setThirdPartyMerchId(weChatConfig.getMchId());
        paymentTrans.setThirdPartyMerchDay(merchDay);

        if (!StringUtils.isBlank(transferReq.getTransactionChannelSource())) {
            paymentTrans.setTransactionChannelSource(transferReq.getTransactionChannelSource());
        }
        paymentTransRepository.insert(paymentTrans, TransType.MERCH_PAY, AsyncFlag.SYNC);

        return paymentTrans;
    }

    private TransLog initTransferTransLog(WechatTransferReq transferReq, String merchSerial, String orderNo, Date merchDay) {
        TransLog transLog = new TransLog();
        String transSerial = UUID.randomUUID().toString();
        String name = transferReq.getReUserName();
        if (WeChatCheckNameEnum.NO_CHECK.toString().equals(transferReq.getCheckName())) {
            name = WeChatCheckNameEnum.NO_CHECK.toString();
        }

        transLog.setTransSerial(transSerial);
        transLog.setBizSerial(transferReq.getBizSerial());
        transLog.setOrderNo(orderNo);
        transLog.setMerchSerial(merchSerial);

        transLog.setTransType(TransType.MERCH_PAY.toString());
        transLog.setUid(transferReq.getUid());
        transLog.setName(name);
        transLog.setCertificateType(CertificateType.WECHAT_OPENID.toString());
        transLog.setCertificateNo(transferReq.getOpenId());
        transLog.setAmount(transferReq.getAmount());
        transLog.setBizCode(transferReq.getBizCode());
        transLog.setThirdPartyChannel(ThirdPartyChannel.WeChat.toString());

        WeChatConfig weChatConfig = weChatImpl.getWeChatConfigByBizCode(transferReq.getBizCode());
        transLog.setMerchId(weChatConfig.getMchId());
        transLog.setMerchDate(merchDay);
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        if (!StringUtils.isBlank(transferReq.getTransactionChannelSource())) {
            transLog.setTransactionChannelSource(transferReq.getTransactionChannelSource());
        }
        transLogMapper.insertSelective(transLog);
        return transLog;
    }

    private WechatTransferQueryParam buildWechatTransferQueryParam(String bizSerial, String bizCode) {
        WeChatConfig weChatConfig = weChatImpl.getWeChatConfigByBizCode(bizCode);
        WechatTransferQueryParam wechatTransferQueryParam = new WechatTransferQueryParam();
        wechatTransferQueryParam.setAppid(weChatConfig.getAppId());
        wechatTransferQueryParam.setMchId(weChatConfig.getMchId());
        wechatTransferQueryParam.setPartnerTradeNo(bizSerial);
        wechatTransferQueryParam.setNonceStr(RandomUtil.generateUpperString(16));
        wechatTransferQueryParam.setSign(SignUtil.getWeChatSign(wechatTransferQueryParam, weChatConfig.getKey()));
        wechatTransferQueryParam.setMerchantId(weChatConfig.getMchId());
        return wechatTransferQueryParam;
    }

    private WechatTransferParam buildWechatTransferParam(WechatTransferReq transferReq, String merchSerial) {
        WeChatConfig weChatConfig = weChatImpl.getWeChatConfigByBizCode(transferReq.getBizCode());
        WechatTransferParam wechatTransferParam = new WechatTransferParam();
        BeanUtils.copyProperties(transferReq, wechatTransferParam);

        wechatTransferParam.setOpenid(transferReq.getOpenId());
        // 商户订单号
        wechatTransferParam.setPartnerTradeNo(merchSerial);
        wechatTransferParam.setSpbillCreateIp(transferReq.getClientIp());

        wechatTransferParam.setMchAppid(weChatConfig.getAppId());
        wechatTransferParam.setMchid(weChatConfig.getMchId());
        wechatTransferParam.setNonceStr(RandomUtil.generateUpperString(16));
        wechatTransferParam.setSign(SignUtil.getWeChatSign(wechatTransferParam, weChatConfig.getKey()));
        wechatTransferParam.setMerchantId(weChatConfig.getMchId());
        return wechatTransferParam;
    }

    private TransResult convertOrderResult(String bizSerial, WechatTransferQueryResult transferQueryResult) {
        String resultCode = transferQueryResult.getResultCode();
        String errorCode = transferQueryResult.getErrCode();
        String tradeState = transferQueryResult.getStatus();
        String message = transferQueryResult.getErrCodeDes();

        // 系统异常
        if (UNKNOWN_ERROR_CODE.equals(errorCode)) {
            log.warn("WeChat SYSTEM ERROR! bizSerial:" + transferQueryResult.getPartnerTradeNo());
            return TransResult.builder().result(TransResultStatus.UNKNOWN).message(message).build();
        }

        // 失败
        if (FAIL_CODE.equals(resultCode)) {
            return TransResult.builder().result(TransResultStatus.FAILED).message(message).build();
        }

        // 交易流水号校验
        if (!bizSerial.equals(transferQueryResult.getPartnerTradeNo())) {
            log.error("微信企业付款交易流水号异常. bizSerial:{}; partnerTradeNo:{}", bizSerial, transferQueryResult.getPartnerTradeNo());
            return TransResult.builder().result(TransResultStatus.UNKNOWN).message(message).build();
        }

        if (TransResultStatus.SUCCESS.toString().equals(tradeState)) {
            return TransResult.builder().result(TransResultStatus.SUCCESS).build();
        }
        if (TransResultStatus.FAILED.toString().equals(tradeState)) {
            return TransResult.builder().result(TransResultStatus.FAILED).message(message).build();
        }

        return TransResult.builder().result(TransResultStatus.UNKNOWN).message(message).build();
    }

}
