package cn.caijiajia.payment.service.paychannel.cmbcpay;

import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.jasmine.Token;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.bo.bizflow.MerchPayBo;
import cn.caijiajia.payment.bo.cmbcpay.BusModBo;
import cn.caijiajia.payment.bo.cmbcpay.CMBCPaymentRespBo;
import cn.caijiajia.payment.bo.cmbcpay.CMBCPaymentRespBodyBo;
import cn.caijiajia.payment.bo.cmbcpay.CMBCQueryRespBo;
import cn.caijiajia.payment.bo.cmbcpay.CMBCQueryRespBodyBo;
import cn.caijiajia.payment.bo.cmbcpay.CMBCRespInfoBo;
import cn.caijiajia.payment.bo.cmbcpay.CmbcMerchPayQueryReq;
import cn.caijiajia.payment.bo.cmbcpay.CmbcMerchPayReq;
import cn.caijiajia.payment.bo.cmbcpay.InfoBo;
import cn.caijiajia.payment.bo.cmbcpay.PayResultCodeEnum;
import cn.caijiajia.payment.bo.cmbcpay.PaymentInfoBo;
import cn.caijiajia.payment.bo.cmbcpay.PaymentReq;
import cn.caijiajia.payment.bo.cmbcpay.QueryResultInfoBo;
import cn.caijiajia.payment.bo.cmbcpay.QueryResultReq;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.TransLogsExtendKey;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.merchpay.CmbcMergePayInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExtend;
import cn.caijiajia.payment.repository.master.TransLogExtendMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.CmbcPayGwApi;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.payment.service.paychannel.cmbcpay.bo.MerchPayResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.CmbcPayClient;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.CmbcDirectPayConfig;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayResultReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResultResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.constants.CmbcPayConstants;
import cn.caijiajia.payment.service.repository.translog.util.PaymentTransUtils;
import cn.caijiajia.payment.service.util.TransLogUtils;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.TimeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.thoughtworks.xstream.XStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class CMBCPayImpl extends BaseService implements ThirdPartyChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final String RATE_LIMIT_KEY = "BUCKET_CMBC";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Autowired
    private Configs configs;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    @Autowired
    private CmbcPayClient cmbcPayClient;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Autowired
    private IPayGwClient payGwClient;

    @Autowired
    private PayGwFunctions payGwFunctions;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    private static final ImmutableMap<Class<?>, XStream> IMMUTABLE_XSTREAM_MAP;

    static {

        @SuppressWarnings("unchecked") ArrayList<Class<?>> xStreamClasses = Lists.newArrayList(PaymentReq.class, QueryResultReq.class);

        Map<Class<?>, XStream> xStreamMap = new HashMap<>();
        for (Class<?> xStreamClass : xStreamClasses) {
            xStreamMap.put(xStreamClass, cn.caijiajia.payment.util.XmlUtil.buildWeChatRequestXml(xStreamClass));
        }

        @SuppressWarnings("unchecked") List<Class<?>> xStreamClasses2 = Lists.newArrayList(CMBCQueryRespBo.class, CMBCPaymentRespBo.class);
        for (Class<?> aClass : xStreamClasses2) {
            xStreamMap.put(aClass, cn.caijiajia.payment.util.XmlUtil.genObjectFromXML(aClass));
        }

        IMMUTABLE_XSTREAM_MAP = ImmutableMap.copyOf(xStreamMap);

    }

    /**
     * 获取令牌后，实际调用进行交易
     */
    public MerchPayResp merchPayPaymentTrans(PaymentTrans paymentTrans, MerchPayBo merchPayBo) {
        PaymentCMBCPayInfoVo cmbcPayInfoConfig = configs.getPaymentCMBCPayInfo().get(merchPayBo.getMerchPayForm().getBizCode());

        // 代付使用收款方信息使用外部传入，根据外部参数重构 cmbcPayInfoConfig
        if (configs.getCmbcPayUseOutAccount().contains(paymentTrans.getBizCode())) {
            MerchPayForm merchPayForm = merchPayBo.getMerchPayForm();
            // 银企直连打款使用外部账户
            // 付款账号
            cmbcPayInfoConfig.setPayAccountNo(merchPayForm.getPayAccnbr());

            // 收款人账号
            cmbcPayInfoConfig.setAccountNo(merchPayForm.getCardNo());
            // 收款人户名
            cmbcPayInfoConfig.setAccountName(merchPayForm.getName());
            // 收款行行号
            cmbcPayInfoConfig.setBankNo(merchPayForm.getPayeeBankAssociatedCode());
        }

        saveMerchPayTrans(paymentTrans, merchPayBo, cmbcPayInfoConfig);

        if (configs.getCmbcPayUseOutAccount().contains(paymentTrans.getBizCode())) {
            // 走paygw
            CmbcMerchPayReq cmbcMerchPayReq = CmbcMerchPayReq.builder()
                    .merchPayBo(merchPayBo)
                    .cmbcPayInfoConfig(cmbcPayInfoConfig)
                    .build();
            TransResult transResult = payGatewayAdaptor.sendMsg(ThirdPartyChannel.CMBCPAY.name(), BizTypeEnumV2.valueOf(cmbcPayInfoConfig.getApi()), JSONObject.toJSONString(cmbcMerchPayReq), TransResult.class);

            MerchPayResp merchPayResp = new MerchPayResp();
            if (transResult == null) {
                return merchPayResp;
            }
            
            // 同步更新交易状态
            if (StringUtils.isEmpty(paymentTrans.getResult())
                    || PayUtils.isFinalStatus(transResult.getResult())) {
                updateDirectTransResultV2(paymentTrans.getOrderNo(), transResult);
            }
            merchPayResp.setResult(transResult.getResult());
            merchPayResp.setCode(transResult.getCode());
            merchPayResp.setMessage(transResult.getMessage());

            return merchPayResp;
        }

        if (StringUtils.equals(cmbcPayInfoConfig.getApi(), CmbcPayConstants.API_DIRECT_PAY)) {
            // 直接支付
            return doPayDirectPay(paymentTrans, merchPayBo, cmbcPayInfoConfig);
        } else {
            // 网银贷记
            return doPayOld(paymentTrans, merchPayBo, cmbcPayInfoConfig);
        }
    }

    /**
     * 获取令牌后，实际调用进行交易
     */
    public MerchPayResp merchCmbcMergePay(CmbcMergePayInput cmbcMergePayInput) {
        PaymentCMBCPayInfoVo cmbcPayInfoConfig = configs.getPaymentCMBCPayInfo().get(cmbcMergePayInput.getBizCode());

        // 直接支付
        return doPayDirectPay(cmbcMergePayInput, cmbcPayInfoConfig);
    }

    public void saveMerchPayTrans(PaymentTrans paymentTrans, MerchPayBo merchPayBo, PaymentCMBCPayInfoVo cmbcPayInfoConfig) {
        Date merchDay = new Date();
        paymentTrans.setThirdPartyMerchDay(merchDay);
        paymentTrans.setThirdPartyMerchSerial(merchPayBo.getMerchSerial());
        paymentTrans.setThirdPartyChannel(ThirdPartyChannel.CMBCPAY.toString());

        paymentTrans.setThirdPartyMerchId(cmbcPayInfoConfig.getMerchantId());

        TransLogExtend planListExtend = new TransLogExtend();
        planListExtend.setTransLogId(String.valueOf(paymentTrans.getOrderNo()));
        planListExtend.setKey(TransLogsExtendKey.KEY_ORDER_WZ_TRANSACTION_NO);
        planListExtend.setValue(merchPayBo.getMerchPayForm().getRemark());
        transLogExtendMapper.insertSelective(planListExtend);

        TransLog record = new TransLog();
        record.setTransSerial(merchPayBo.getMerchPayForm().getTransLogTransSerial());
        record.setMerchDate(merchDay);
        record.setMerchSerial(merchPayBo.getMerchSerial());
        record.setThirdPartyChannel(ThirdPartyChannel.CMBCPAY.toString());
        record.setMerchId(cmbcPayInfoConfig.getMerchantId());
        record.setName(cmbcPayInfoConfig.getAccountName());
        record.setCardNo(cmbcPayInfoConfig.getAccountNo());
        TransLogUtils.putExtend(record, ExtendKeyCode.CMBC_V2, BooleanUtils.isTrue(merchPayBo.getCmbcV2()) + "");
        transLogService.updateTransLogBeforeRequest(record);

        paymentTrans.setName(cmbcPayInfoConfig.getAccountName());
        paymentTrans.setCardNo(cmbcPayInfoConfig.getAccountNo());
        PaymentTransUtils.putExtend(paymentTrans, ExtendKeyCode.CMBC_V2, BooleanUtils.isTrue(merchPayBo.getCmbcV2()) + "");
        paymentTransService.updatePaymentTransBeforeRequest(paymentTrans);
    }

    @SuppressWarnings("Duplicates")
    private MerchPayResp doPayDirectPay(PaymentTrans paymentTrans, MerchPayBo form, PaymentCMBCPayInfoVo cmbcPayInfoConfig) {
        DirectPayReq req = DirectPayReq.builder()
                .amount(form.getMerchPayForm().getAmount().longValue())
                .remark(form.getMerchPayForm().getRemark())
                .cmbcDirectPayConfig(buildBaseConfig(cmbcPayInfoConfig))
                .bizSerial(paymentTrans.getThirdPartyMerchSerial())
                .build();
        DirectPayResp resp = cmbcPayClient.doDirectPay(req);
        MerchPayResp merchPayResp = new MerchPayResp();
        merchPayResp.setResult(TransResultStatus.UNKNOWN);
        merchPayResp.setCode(ErrorResponseConstants.PROCESSING_CODE);
        merchPayResp.setMessage(resp.getRespMsg());
        return merchPayResp;
    }

    @SuppressWarnings("Duplicates")
    private MerchPayResp doPayDirectPay(CmbcMergePayInput cmbcMergePayInput, PaymentCMBCPayInfoVo cmbcPayInfoConfig) {
        DirectPayReq req = DirectPayReq.builder()
                .amount(cmbcMergePayInput.getAmount())
                .remark(cmbcMergePayInput.getRemark())
                .cmbcDirectPayConfig(buildBaseConfig(cmbcPayInfoConfig))
                .bizSerial(cmbcMergePayInput.getMerchSerial())
                .build();
        DirectPayResp resp = cmbcPayClient.doDirectPay(req);
        MerchPayResp merchPayResp = new MerchPayResp();
        merchPayResp.setResult(TransResultStatus.UNKNOWN);
        merchPayResp.setCode(ErrorResponseConstants.PROCESSING_CODE);
        merchPayResp.setMessage(resp.getRespMsg());
        return merchPayResp;
    }

    @SuppressWarnings("Duplicates")
    private MerchPayResp doPayOld(PaymentTrans paymentTrans, MerchPayBo form, PaymentCMBCPayInfoVo paymentCMBCPayInfo) {
        TransResultStatus result;
        Integer code;
        String message;
        try {
            // 构建请求数据
            String reqXml = getPaymentData(paymentCMBCPayInfo, form.getMerchSerial(), form);
            PAY_LOG.info(LogPayLoad.of("银企直联网银贷记请求", reqXml));
            String resp = payGwClient.doPostCmbcPayXml(CmbcPayGwApi.CMBCPAY_PAY, reqXml);
            PAY_LOG.info(LogPayLoad.of("银企直联网银贷记响应", resp));

            // 构建返回对象
            CMBCPaymentRespBo cmbcPaymentRespBo = fromXML(CMBCPaymentRespBo.class, resp);

            // 处理返回结果
            CMBCRespInfoBo cpbo = cmbcPaymentRespBo.getRespInfoBo();
            if(cpbo.getReturnCode() == CmbcPayConstants.RET_COD_SUCCESS && cmbcPaymentRespBo.getCmbcPaymentRespBodyBo() != null){
                CMBCPaymentRespBodyBo cmbcPaymentRespBodyBo = cmbcPaymentRespBo.getCmbcPaymentRespBodyBo();
                if (CmbcPayConstants.ERRCOD.equals(cmbcPaymentRespBodyBo.getErrorCode())) {
                    result = TransResultStatus.UNKNOWN;
                    code = ErrorResponseConstants.PROCESSING_CODE;
                    message = ErrorResponseConstants.PROCESSING_MESSAGE;
                } else {
                    result = TransResultStatus.FAILED;
                    code = ErrorResponseConstants.TRANS_FAILED_CODE;
                    message = cmbcPaymentRespBodyBo.getErrorTxt();
                    log.warn("CMBC业务受理失败，异常信息：" + message);
                }
            }else{
                result = TransResultStatus.FAILED;
                code = Integer.valueOf(cpbo.getReturnCode());
                message = cpbo.getErrorMsg();
                log.warn("CMBC请求异常，异常信息：" + message);
            }

        } catch (CjjClientException e) {
            payGwFunctions.printLog(e, "招商银行银企直联「网银贷记」MerchPay 普通异常");
            result = TransResultStatus.UNKNOWN;
            code = e.getCode();
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        } catch (Exception e) {
            PAY_LOG.error(e, "招商银行银企直联「网银贷记」MerchPay 系统异常");
            result = TransResultStatus.UNKNOWN;
            code = ErrorResponseConstants.PROCESSING_CODE;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }
        MerchPayResp merchPayResp = new MerchPayResp();
        merchPayResp.setResult(result);
        merchPayResp.setCode(code);
        merchPayResp.setMessage(message);
        paymentTrans.setResult(result.toString());
        if (code != null) {
            paymentTrans.setThirdPartyCode(String.valueOf(code));
        }
        paymentTrans.setThirdPartyMessage(message);
        return merchPayResp;
    }

    private String getPaymentData(PaymentCMBCPayInfoVo paymentCMBCPayInfo, String merchSerialStr, MerchPayBo form){
        String serialNo = DateUtil.getNow("MMddHHmmss");
        InfoBo infoBo = getInfoVo(CmbcPayConstants.ONLINE_BANKING_CREDIT_FUNNAM,paymentCMBCPayInfo.getLgnnam());
        BusModBo busModBo = BusModBo.builder().busMod(paymentCMBCPayInfo.getBusCod()).build();
        PaymentInfoBo paymentInfoBo = PaymentInfoBo.builder()
                .serialNo(serialNo)
                .bankNo(paymentCMBCPayInfo.getPayBankNo())
                .payAccountNo(paymentCMBCPayInfo.getPayAccountNo())
                .protocolNo(paymentCMBCPayInfo.getProtocolsNo())
                .businessNum(merchSerialStr)
                .currencyType(CmbcPayConstants.CURRENCY_TYPE)
                .amount(MoneyUtil.fenInteger2YuanBigDecimal(form.getMerchPayForm().getAmount())) // 转换成元
                .accountName(paymentCMBCPayInfo.getAccountName())
                .accountNo(paymentCMBCPayInfo.getAccountNo())
                .dueBankNo(paymentCMBCPayInfo.getBankNo())
                .busType(paymentCMBCPayInfo.getBusType())
                .busClass(paymentCMBCPayInfo.getBusClass())
                .remarkTxt(form.getMerchPayForm().getRemark())
                .build();

        PaymentReq paymentReq = PaymentReq.builder()
                .infoBo(infoBo)
                .paymentInfoBo(paymentInfoBo)
                .busModBo(busModBo)
                .build();

        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>" + toXML(paymentReq);
    }

    private String getQueryResultData(PaymentCMBCPayInfoVo paymentCMBCPayInfo, PaymentTrans paymentTrans){
        InfoBo infoBo = getInfoVo(CmbcPayConstants.TRANS_QUERY_FUNNAM,paymentCMBCPayInfo.getLgnnam());
        String createdAt = new SimpleDateFormat("yyyy-MM-dd").format(paymentTrans.getCreatedAt());
        QueryResultInfoBo queryResultInfoBo = QueryResultInfoBo.builder()
                .busCod(CmbcPayConstants.BUS_COD)
                .businessNum(paymentTrans.getThirdPartyMerchSerial())
                .beginData(DateUtil.getSpecifiedDateString(createdAt, -1).replaceAll("-",""))
                .endData(DateUtil.getSpecifiedDateString(createdAt, 1).replaceAll("-",""))
                .build();

        QueryResultReq queryResultReq = QueryResultReq.builder()
                .infoBo(infoBo)
                .ntqryebyx(queryResultInfoBo)
                .build();

        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>" + toXML(queryResultReq);
    }

    private String toXML(Object object) {
        XStream xStream = IMMUTABLE_XSTREAM_MAP.get(object.getClass());
        Preconditions.checkNotNull(xStream, String.format("XStream 对象找不到 %s", object.getClass().toString()));
        return xStream.toXML(object);
    }

    private <T> T fromXML(Class<T> responseClass, String xml) {
        XStream xStream = IMMUTABLE_XSTREAM_MAP.get(responseClass);
        Preconditions.checkNotNull(xStream, String.format("XStream 对象找不到 %s", responseClass.toString()));
        return (T) xStream.fromXML(xml);
    }

    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        if (StringUtils.isBlank(paymentTrans.getThirdPartyMerchSerial())) {
            TransResult transResult = new TransResult();
            transResult.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
            transResult.setResult(TransResultStatus.UNKNOWN);
            transResult.setCode(ErrorResponseConstants.SUBMITTED_CODE);
            transResult.setMessage(ErrorResponseConstants.SUBMITTED_MESSAGE);
            return transResult;
        }

        if (configFunctions.isSwitchOn(FunSwitchCode.CMBC_PAY_V2) && PaymentTransUtils.fetchBooleanOfExtend(paymentTrans, ExtendKeyCode.CMBC_V2)) {
            TransResult result = new TransResult();
            result.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
            result.setMessage(ErrorResponseConstants.PROCESSING_MESSAGE);
            result.setResult(TransResultStatus.UNKNOWN);
            result.setCode(ErrorResponseConstants.PROCESSING_CODE);
            return result;
        }

        Token token = getToken();
        if (!token.isPass()) {
            TransResult result = new TransResult();
            result.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
            result.setMessage(calcRateLimiterStatus(token));
            result.setResult(TransResultStatus.UNKNOWN);
            result.setCode(ErrorResponseConstants.PROCESSING_CODE);
            return result;
        }
        return doGetTransResult(paymentTrans);
    }

    @SuppressWarnings("Duplicates")
    public TransResult doGetTransResult(PaymentTrans paymentTrans) {
        if (TransType.MERCH_PAY.toString().equals(paymentTrans.getTransType())) {
            PaymentCMBCPayInfoVo cmbcPayInfoConfig = configs.getPaymentCMBCPayInfo().get(paymentTrans.getBizCode());

            if (configs.getCmbcPayUseOutAccount().contains(paymentTrans.getBizCode())) {
                // todo-gzz: 结果查询走paygw
                return doPayResultByPayGw(paymentTrans, cmbcPayInfoConfig);
            }

            if (StringUtils.equals(cmbcPayInfoConfig.getApi(), CmbcPayConstants.API_DIRECT_PAY)) {
                return doPayResultDirectPay(paymentTrans, cmbcPayInfoConfig);
            } else {
                return doPayResultOld(paymentTrans, cmbcPayInfoConfig);
            }
        } else {
            throw new UnsupportedOperationException("银企直联不支持此业务");
        }
    }

    /**
     * 结果查询走 paygw
     *
     * @param paymentTrans
     * @param cmbcPayInfoConfig
     * @return
     */
    private TransResult doPayResultByPayGw(PaymentTrans paymentTrans, PaymentCMBCPayInfoVo cmbcPayInfoConfig) {

        CmbcMerchPayQueryReq cmbcMerchPayQueryReq = CmbcMerchPayQueryReq.builder()
                .paymentTrans(paymentTrans)
                .cmbcPayInfoConfig(cmbcPayInfoConfig)
                .build();

        TransResult transResult = payGatewayAdaptor.sendMsg(ThirdPartyChannel.CMBCPAY.name(), BizTypeEnumV2.valueOf(cmbcPayInfoConfig.getApiQuery()), JSONObject.toJSONString(cmbcMerchPayQueryReq), TransResult.class);

        if (transResult == null) {
            transResult = new TransResult();
            buildUnknownTransResult(transResult);
            return transResult;
        }

        if (transResult.getResult() == TransResultStatus.NOT_FOUND) {
            buildNotFoundTransResult(transResult, paymentTrans);
        }

        if (transResult.getResult() == TransResultStatus.UNKNOWN
                && configs.getChannelTradeUnknownHoldTime().containsKey(ThirdPartyChannel.CMBCPAY.name())
                && TimeUtils.overtimeByHour(paymentTrans.getCreatedAt(), configs.getChannelTradeUnknownHoldTime().get(ThirdPartyChannel.CMBCPAY.name()))) {
            // 超时时间是安全估计值，无业务含义
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setMessage("查询严重超时置失败");
        }

        if (PayUtils.isFinalStatus(transResult.getResult())
                && !transResult.getResult().name().equals(paymentTrans.getResult())) {
            updateDirectTransResultV2(paymentTrans.getOrderNo(), transResult);
        }

        return transResult;
    }

    /**
     * 构建 not_found 时transResult
     *
     * @param transResult
     * @param paymentTrans
     */
    public void buildNotFoundTransResult(TransResult transResult, PaymentTrans paymentTrans) {
        transResult.setResult(TransResultStatus.UNKNOWN);
        transResult.setMessage(transResult.getMessage());

        String bizCodeNotFoundTimeKey = StringUtils.join(ThirdPartyChannel.CMBCPAY.name(), "_", paymentTrans.getBizCode());
        if (configs.getChannelTradeNotFoundTime().containsKey(bizCodeNotFoundTimeKey)) {
            if (TimeUtils.overtimeByMinute(paymentTrans.getCreatedAt(), configs.getChannelTradeNotFoundTime().get(bizCodeNotFoundTimeKey))) {
                // by 渠道 下bizCode 配置的的 not found 时间

                transResult.setResult(TransResultStatus.FAILED);
                transResult.setCode(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_CODE);
                if (StringUtils.isBlank(transResult.getMessage())) {
                    transResult.setMessage(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_MESSAGE);
                }
            }
        } else {
            if (configs.getChannelTradeNotFoundTime().containsKey(ThirdPartyChannel.CMBCPAY.name())
                    && TimeUtils.overtimeByMinute(paymentTrans.getCreatedAt(), configs.getChannelTradeNotFoundTime().get(ThirdPartyChannel.CMBCPAY.name()))) {
                // by 渠道 not found 时间
                
                // 超时时间是安全估计值，无业务含义
                transResult.setResult(TransResultStatus.FAILED);
                transResult.setCode(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_CODE);
                if (StringUtils.isBlank(transResult.getMessage())) {
                    transResult.setMessage(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_MESSAGE);
                }
            }
        }
    }

    private TransResult doPayResultDirectPay(PaymentTrans paymentTrans, PaymentCMBCPayInfoVo cmbcPayInfoConfig) {
        DirectPayResultReq req = DirectPayResultReq.builder()
                .cmbcDirectPayConfig(buildBaseConfig(cmbcPayInfoConfig))
                .bizSerial(paymentTrans.getThirdPartyMerchSerial())
                .exceptDateTime(LocalDateTime.ofInstant(paymentTrans.getCreatedAt().toInstant(), ZoneId.systemDefault()))
                .build();
        DirectPayResultResp resp = cmbcPayClient.doDirectPayResult(req);
        TransResult transResult = buildTransResult(resp, String.valueOf(paymentTrans.getOrderNo()), paymentTrans.getCreatedAt());
        if (transResult.getResult() == TransResultStatus.UNKNOWN && TimeUtils.overtimeByDay(paymentTrans.getCreatedAt(), 7)) {
            // 超时时间是安全估计值，无业务含义
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setMessage("查询严重超时置失败");
        }
        if (StringUtils.isEmpty(paymentTrans.getResult()) || !paymentTrans.getResult().equals(transResult.getResult().name())) {
            updateDirectTransResult(paymentTrans.getOrderNo(), transResult, paymentTrans.getThirdPartyMerchSerial(), paymentTrans.getThirdPartyMerchId());
        }
        return transResult;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateDirectTransResult(String orderNo, TransResult transResult, String merchSerial, String merchId) {
        paymentTransService.updatePaymentTrans(orderNo, transResult.getMessage(), transResult.getResult(), transResult.getCode());
        // 更新 trans_log
        TransLog transLog = new TransLog();
        transLog.setTransSerial(orderNo);
        transLogService.updateTransLog(transLog, transResult.getMessage(), transResult.getResult(), transResult.getCode(), null, merchId, merchSerial);
    }

    public void updateDirectTransResultV2(String orderNo, TransResult transResult) {
        paymentTransService.updateUnknownPaymentTrans(orderNo, transResult.getMessage(), transResult.getResult(), transResult.getCode());

        // 同时更新落水表
        TransLog transLog = new TransLog();
        transLog.setTransSerial(orderNo);
        transLogService.updateUnknownTransLog(transLog, transResult.getMessage(), transResult.getResult(), transResult.getCode());
    }

    private TransResult buildTransResult(DirectPayResultResp resp, String transSerial, Date transCreatedAt) {
        TransResult result = new TransResult();
        result.setTransSerial(transSerial);
        result.setMessage(resp.getRespMsg());
        switch (resp.getStatus()) {
            case SUCCESS:
                buildSuccessTransResult(result);
                break;
            case FAILED:
                buildFailedTransResult(result);
                break;
            case UNKNOWN:
                buildUnknownTransResult(result);
                break;
            case NOT_FOUND:
                buildNotFoundTransResult(result, transCreatedAt);
                break;
            default:
                throw new IllegalArgumentException("发现银企直联不支持的返回状态");

        }
        return result;
    }

    private void buildFailedTransResult(TransResult result) {
        result.setResult(TransResultStatus.FAILED);
        result.setCode(ErrorResponseConstants.TRANS_FAILED_CODE);
    }

    private void buildUnknownTransResult(TransResult result) {
        result.setResult(TransResultStatus.UNKNOWN);
        result.setCode(ErrorResponseConstants.PROCESSING_CODE);
    }

    private void buildNotFoundTransResult(TransResult result, Date transCreatedAt) {
        // 未超时，UNKNOWN 状态
        buildUnknownTransResult(result);

        if (configs.getChannelTradeNotFoundTime().containsKey(ThirdPartyChannel.CMBCPAY.name())) {
            if (TimeUtils.overtimeByMinute(transCreatedAt, configs.getChannelTradeNotFoundTime().get(ThirdPartyChannel.CMBCPAY.name()))) {
                // not found 超时失败
                buildFailedTransResult(result);
                result.setCode(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_CODE);
                result.setMessage(ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_MESSAGE);
            }
        }
    }

    private void buildSuccessTransResult(TransResult result) {
        result.setResult(TransResultStatus.SUCCESS);
        result.setCode(0);
    }

    private CmbcDirectPayConfig buildBaseConfig(PaymentCMBCPayInfoVo cmbcPayInfoConfig) {
        return CmbcDirectPayConfig.builder()
                .debitAccount(cmbcPayInfoConfig.getPayAccountNo())
                .debitBank(cmbcPayInfoConfig.getDebitBank())
                .loginName(cmbcPayInfoConfig.getLgnnam())
                .receiveAccount(cmbcPayInfoConfig.getAccountNo())
                .receiveAccountName(cmbcPayInfoConfig.getAccountName())
                .receiveBankName(cmbcPayInfoConfig.getBankName())
                .receiveBankAddress(cmbcPayInfoConfig.getBankAddress())
                .receiveBankNo(cmbcPayInfoConfig.getBankNo())
                .build();
    }

    /**
     * 该方法已不可维护，如有新需求则需要重构
     */
    @SuppressWarnings("Duplicates")
    private TransResult doPayResultOld(PaymentTrans paymentTrans, PaymentCMBCPayInfoVo paymentCMBCPayInfo) {
        TransResult result = new TransResult();
        String message = ErrorResponseConstants.PROCESSING_MESSAGE;
        TransResultStatus transState = TransResultStatus.UNKNOWN;
        Integer code = ErrorResponseConstants.PROCESSING_CODE;
        String tradeMsg;
        String reqXml = getQueryResultData(paymentCMBCPayInfo, paymentTrans);
        try {
            PAY_LOG.info(LogPayLoad.of("银企直联网银贷记结果查询请求", reqXml));
            String resp = payGwClient.doPostCmbcPayXml(CmbcPayGwApi.CMBCPAY_PAY_RESULT, reqXml);
            PAY_LOG.info(LogPayLoad.of("银企直联网银贷记结果查询响应", resp));

            CMBCQueryRespBo cmbcQueryRespBo = fromXML(CMBCQueryRespBo.class, resp);
            CMBCRespInfoBo respInfoBo = cmbcQueryRespBo.getRespInfoBo();
            if (respInfoBo.getReturnCode() == CmbcPayConstants.RET_COD_SUCCESS) {
                String respStatus = "";
                String returnFlag = "";
                CMBCQueryRespBodyBo cmbcQueryRespBodyBo = cmbcQueryRespBo.getCmbcQueryRespBodyBo();
                if (cmbcQueryRespBodyBo != null) {
                    // 请求状态
                    respStatus = cmbcQueryRespBodyBo.getReqStatus();
                    // 业务处理结果
                    returnFlag = cmbcQueryRespBodyBo.getReturnFlag();
                }
                if (CmbcPayConstants.RESP_STATE_FINISH.equals(respStatus) && CmbcPayConstants.HANDLE_RESULT_SUCCESS.equals(returnFlag)) {
                    code = 0;
                    transState = TransResultStatus.SUCCESS;
                    message = "成功";
                } else {
                    for (PayResultCodeEnum e : PayResultCodeEnum.values()) {
                        if (e.getCode().equals(returnFlag)) {
                            transState = TransResultStatus.FAILED;
                            code = ErrorResponseConstants.TRANS_FAILED_CODE;
                            message = e.getMsg();
                        }
                    }
                }

                if (configSmartFunctions.isSwitchOn(FunSwitchCode.CMBC_PAY_RESULT_QUERY_RESULT_DEAL_SWITCH)) {
                    // 添加 cmbcQueryRespBodyBo(NTWAUEBPZ) == null 处理逻辑
                    if (cmbcQueryRespBodyBo == null
                            && PayUtils.isUnknownStatus(transState)) {
                        log.info("doDirectPayResult NTSTLLSTZ is null req={}, resp={}", reqXml, resp);

                        transState = TransResultStatus.NOT_FOUND;
                        code = ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_CODE;
                        message = ErrorResponseConstants.CMBC_TRANS_NOT_FOUND_MESSAGE;
                    }
                }
            }
            tradeMsg = respInfoBo.getErrorMsg();
        } catch (CjjClientException e) {
            payGwFunctions.printLog(e, "招商银行银企直联「网银贷记」MerchPayResult 普通异常");
            throw e;
        } catch (Exception e) {
            PAY_LOG.error(e, "招商银行银企直联「网银贷记」MerchPayResult 系统异常");
            throw e;
        }

        if (transState.equals(TransResultStatus.NOT_FOUND)) {
            if (configs.getChannelTradeNotFoundTime().containsKey(ThirdPartyChannel.CMBCPAY.name())
                    && TimeUtils.overtimeByMinute(paymentTrans.getCreatedAt(), configs.getChannelTradeNotFoundTime().get(ThirdPartyChannel.CMBCPAY.name()))) {
                // not_found 超时
                transState = TransResultStatus.FAILED;
            } else {
                transState = TransResultStatus.UNKNOWN;
            }
        }

        if (transState == TransResultStatus.UNKNOWN && TimeUtils.overtimeByDay(paymentTrans.getCreatedAt(), 7)) {
            // 超时时间是安全估计值，无业务含义
            transState = TransResultStatus.FAILED;
            tradeMsg = "查询严重超时置失败";
        }
        if (StringUtils.isEmpty(paymentTrans.getResult()) || !paymentTrans.getResult().equals(transState.toString())) {
            // 更新 订单表 及 流水表交易状态
            updatePayResultOld(paymentTrans.getOrderNo(), tradeMsg, transState, code);
        }

        result.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
        result.setCode(code);
        result.setMessage(message);
        result.setResult(transState);
        return result;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updatePayResultOld(String orderNo, String tradeMsg, TransResultStatus transState, Integer code) {
        paymentTransService.updatePaymentTrans(orderNo, tradeMsg, transState, code);

        TransLog transLog = new TransLog();
        transLog.setTransSerial(orderNo);
        transLogService.updateTransLog(transLog, tradeMsg, transState, code);
    }

    public InfoBo getInfoVo (String funName, String lgnam){
        InfoBo infoBo = InfoBo.builder()
                .funName(funName)
                .lgnName(lgnam)
                .dateType(2)
                .build();
        return infoBo;
    }

    public Token getToken() {
        return rateLimiterClient.acquireToken(RATE_LIMIT_KEY);
    }

    public String calcRateLimiterStatus(Token token) {
        if (token.isAccessRedisFail()) {
            return "redis异常重试";
        }
        if (token.isFusing()) {
            return "令牌获取失败「熔断」";
        }
        if (token.isNoConfig()) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.EVENT_RATE_LIMITER_NO_CONFIG, "key:" + RATE_LIMIT_KEY);
        }
        throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.EVENT_RATE_LIMITER_NO_CONFIG, "key:" + RATE_LIMIT_KEY);
    }

    @SuppressWarnings("Duplicates")
    public boolean overtime(PaymentTrans paymentTrans, MerchPayBo merchPayBo) {
        PaymentCMBCPayInfoVo cmbcPayInfoConfig = configs.getPaymentCMBCPayInfo().get(merchPayBo.getMerchPayForm().getBizCode());
        if (StringUtils.isBlank(cmbcPayInfoConfig.getNextDayDeadline())) {
            return false;
        }
        LocalTime deadTime = DATE_TIME_FORMATTER.parse(cmbcPayInfoConfig.getNextDayDeadline(), LocalTime::from);
        ZonedDateTime createdAt = ZonedDateTime.ofInstant(paymentTrans.getCreatedAt().toInstant(), ZoneId.systemDefault());
        ZonedDateTime deadDateTime = createdAt.toLocalDate().plusDays(1).atStartOfDay(ZoneId.systemDefault()).withHour(deadTime.getHour()).withMinute(deadTime.getMinute());
        return deadDateTime.isBefore(ZonedDateTime.now());
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {

    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return false;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.CMBCPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return null;
    }
}
