package cn.caijiajia.payment.service.common.paychannel.nowpay;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.TransLogsExtendKey;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.NowPayChannel;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.common.paychannel.ThirdAppPay;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.NowPayDelegator;
import cn.caijiajia.payment.service.common.paychannel.nowpay.service.NowPayProperties;
import cn.caijiajia.payment.service.common.paychannel.nowpay.service.NowPayV3Service;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.util.TransLogUtils;
import cn.caijiajia.payment.util.MD5;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by roderickWang on 3/6/17.
 */
@Slf4j
@Component
public class NowPayImpl extends BaseChannelService implements ThirdAppPay {

    @Autowired
    private NowPayProperties nowPayProperties;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private NowPayDelegator nowPayDelegator;

    @Autowired
    private NowPayV3Service nowPayV3Service;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    // merch_serial 流水号前缀
    public static final String NOWPAY_MERCH_SERIAL_PRE = "nowpay";

    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {

        if (nowPayV3Service.osVersionV3()) {
            return nowPayV3Service.getPayParams(paramsForm);
        }

        if (useNowPayV2()) {
            return getPayParamsV2(paramsForm);
        }

        Map<String, String> params = new LinkedHashMap<>();
        params.put("appId", nowPayProperties.getAppId());
        params.put("mhtOrderNo", paramsForm.getOutTradeNo());
        params.put("mhtOrderName", paramsForm.getSubject());
        params.put("mhtOrderType", PaymentConstants.NOW_PAY_ORDER_TYPE);
        params.put("mhtOrderTimeOut", String.valueOf(paymentConfigs.getNowPayTimeout()));
        params.put("mhtCurrencyType", PaymentConstants.NOW_PAY_RMB_CODE);
        params.put("mhtOrderAmt", String.valueOf((new BigDecimal(paramsForm.getTotalAmount()).multiply(new BigDecimal(100))).intValue()));
        if (paymentConfigs.getNowPayMock() == 1) {
            params.put("mhtOrderAmt", "1");
        }
        params.put("mhtOrderDetail", paramsForm.getBody());
        SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
        params.put("mhtOrderStartTime", sf.format(new Date()));
        String notifyUrlStr = nowPayProperties.calcNotifyUrl();
        params.put("notifyUrl", notifyUrlStr);
        params.put("mhtCharset", GlobalConstants.UTF_8);
        if (StringUtils.isNotBlank(paramsForm.getNowPayChannelType())) {
            params.put("payChannelType", paramsForm.getNowPayChannelType());
        } else {
            params.put("payChannelType", NowPayChannel.ALI_PAY.getType());
        }

        params.put("mhtReserved", paramsForm.getPassbackParams());

        String param = Md5Facade.assembleToForm(params).toString();

        String md5 = null;
        String text = null;
        try {
            text = param + MD5.md5(nowPayProperties.getSecretKey(), GlobalConstants.UTF_8);
            md5 = MD5.md5(text, GlobalConstants.UTF_8);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
        StringBuilder sb = new StringBuilder(nowPayProperties.calcParamsEncoded(params));
        sb.append("mhtSignature=")
                .append(md5)
                .append("&mhtSignType=")
                .append(PaymentConstants.NOW_PAY_SIGN_TYPE);

        Map<String, String> result = new HashMap<>();
        result.put("param", sb.toString());
        return result;
    }

    @Override
    public Map<String, String> getPayParamsCGV2(ThirdPayParamsForm paramsForm) {
        return getPayParams(paramsForm);
    }

    /**
     * 升级版本获取支付参数
     */
    private Map<String, String> getPayParamsV2(ThirdPayParamsForm paramsForm) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("funcode", PaymentConstants.NOW_PAY_FUN_CODE);
        params.put("version", PaymentConstants.NOW_PAY_VERSION);
        params.put("deviceType", PaymentConstants.NOW_PAY_DEVICE_TYPE);
        params.put("appId", nowPayProperties.getAppId());
        params.put("mhtOrderNo", paramsForm.getOutTradeNo());
        params.put("mhtOrderName", paramsForm.getSubject());
        params.put("mhtOrderType", PaymentConstants.NOW_PAY_ORDER_TYPE);
        params.put("mhtOrderTimeOut", String.valueOf(paymentConfigs.getNowPayTimeout()));
        params.put("mhtCurrencyType", PaymentConstants.NOW_PAY_RMB_CODE);
        params.put("mhtOrderAmt", String.valueOf((new BigDecimal(paramsForm.getTotalAmount()).multiply(new BigDecimal(100))).intValue()));
        if (paymentConfigs.getNowPayMock() == 1) {
            params.put("mhtOrderAmt", "1");
        }
        params.put("mhtOrderDetail", paramsForm.getBody());
        SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
        params.put("mhtOrderStartTime", sf.format(new Date()));
        String notifyUrlStr = nowPayProperties.calcNotifyUrl();
        params.put("notifyUrl", notifyUrlStr);
        params.put("mhtCharset", GlobalConstants.UTF_8);
        if (StringUtils.isNotBlank(paramsForm.getNowPayChannelType())) {
            params.put("payChannelType", paramsForm.getNowPayChannelType());
        } else {
            params.put("payChannelType", NowPayChannel.ALI_PAY.getType());
        }

        params.put("mhtReserved", paramsForm.getPassbackParams());
        params.put("mhtSignType", PaymentConstants.NOW_PAY_SIGN_TYPE);
        String param = Md5Facade.assembleToForm(params).toString();

        String md5 = null;
        String text = null;
        try {
            text = param + MD5.md5(nowPayProperties.getSecretKey(), GlobalConstants.UTF_8);
            md5 = MD5.md5(text, GlobalConstants.UTF_8);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
        StringBuilder sb = new StringBuilder(nowPayProperties.calcParamsEncoded(params));
        sb.append("mhtSignature=")
            .append(md5);

        Map<String, String> result = new HashMap<>();
        result.put("param", sb.toString());
        return result;
    }

    @Override
    public AppPayTransResult syncTrans(TransLog transLog) {
        if (PaymentConstants.NOW_PAY_REFUND_BIZ_CODE.equals(transLog.getBizCode())) {
            return nowPayDelegator.syncRefundOrder(transLog.getTransSerial());
        }
        boolean paused = isPausedQuery(transLog);
        if (paused) {
            return returnUnknownForPaused();
        }

        if (nowPayV3Service.containFlagFromExtend(transLog.getExtend())) {
            return nowPayV3Service.getSyncResult(transLog.getTransSerial(), transLog.getCreatedAt());
        }
        return nowPayDelegator.getSyncResult(transLog.getTransSerial(), transLog.getCreatedAt());
    }

    @Override
    public TransResult syncMerchPayTransResult(PaymentTrans paymentTrans) {
        AppPayTransResult appPayTransResult = nowPayDelegator.syncRefundOrder(paymentTrans.getThirdPartyMerchSerial());

        return convertAppSyncResult(appPayTransResult);
    }

    @Override
    public TransResult syncPaymentTrans(PaymentTrans paymentTrans) {
        log.info("NowPayImpl syncPaymentTrans paymentTrans={}", paymentTrans);
        boolean paused = isPausedQuery(paymentTrans);
        if (paused) {
            return returnUnknownResult();
        }

        PaymentTransInfo paymentTransInfo = mapToPaymentTransBo(paymentTrans);
        PaymentTransInfo.Extend paymentTransExtend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.TransLog extTransLog = paymentTransExtend.getTransLog();

        if (extTransLog != null
                && nowPayV3Service.containFlagFromExtend(extTransLog.getTransLogExtend())) {
            AppPayTransResult appSyncResult = nowPayV3Service.getSyncResult(paymentTrans.getThirdPartyMerchSerial(), paymentTrans.getCreatedAt());

            return convertAppSyncResult(appSyncResult);
        }

        log.info("NowPayImpl syncPaymentTrans  paymentTrans={}", paymentTrans);

        AppPayTransResult appSyncResult = nowPayDelegator.getSyncResult(paymentTrans.getThirdPartyMerchSerial(), paymentTrans.getCreatedAt());
        return convertAppSyncResult(appSyncResult);
    }

    private TransResult convertAppSyncResult(AppPayTransResult appPayTransResult) {
        TransResult transResult = new TransResult();
        BeanUtils.copyProperties(appPayTransResult, transResult);
        transResult.setResult(appPayTransResult.getTransResultStatus());
        return transResult;
    }

    private TransResult returnUnknownResult() {
        return TransResult.builder()
                .result(TransResultStatus.UNKNOWN)
                .message("等待用户支付，保险起见等待半小时")
                .build();
    }

    private AppPayTransResult returnUnknownForPaused() {
        return AppPayTransResult.builder()
            .transResultStatus(TransResultStatus.UNKNOWN)
            .message("等待用户支付，保险起见等待半小时")
            .build();
    }

    private boolean isPausedQuery(TransLog transLog) {
        LocalDateTime createdAt = LocalDateTime.ofInstant(transLog.getCreatedAt().toInstant(), ZoneId.systemDefault());
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        return duration.toMinutes() < 30;
    }

    private boolean isPausedQuery(PaymentTrans paymentTrans) {
        LocalDateTime createdAt = LocalDateTime.ofInstant(paymentTrans.getCreatedAt().toInstant(), ZoneId.systemDefault());
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        return duration.toMinutes() < 30;
    }

    @Override
    public TransResultStatus refund(String originBizSerial, String amount, String reason, String refundTransSerial, Date merchDate) {
        updateTransRefundType(refundTransSerial, PaymentConstants.NOW_PAY_REFUND_BIZ_CODE);
        AppPayTransResult transResult = nowPayDelegator.refundOrder(originBizSerial, amount, reason, refundTransSerial);

        TransLog updateTransLog = new TransLog();
        updateTransLog.setTransSerial(refundTransSerial);
        updateTransLog.setThirdPartySerial(transResult.getThirdPartySerial());
        if (updateTransLog.getThirdPartySerial() != null) {
            transLogMapper.updateByPrimaryKeySelective(updateTransLog);
        }

        return transResult.getTransResultStatus();
    }

    @Override
    public AppPayTransResult refundV2(String orgMerchSerial, String amount, String reason, String refundMerchSerial, Date merchDate) {
        return nowPayDelegator.refundOrder(orgMerchSerial, amount, reason, refundMerchSerial);
    }

    @Override
    public String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form) {

        Optional<String> transSerialOpt = checkTransExist(form.getBizSerial(), ThirdPartyChannel.NowPay, TransType.USER_PAY, null);
        if (transSerialOpt.isPresent()) {
            // 某段时间内当前流水号对应交易已存在

            return transSerialOpt.get();
        }

        // insert 交易数据，返回和支付机构交互流水号
        return insertUnknownTransInfo(form);
    }

    @Override
    public String buildOutTradeNoPaymentTransV2(ThirdPayParamsForm form) {
        return buildOutTradeNoPaymentTrans(form);
    }

    /**
     * 落payment_trans 及 trans_log
     *
     * @param form
     * @return 订单号
     */
    public String insertUnknownTransInfo(ThirdPayParamsForm form) {
        // 落payment_trans 及 trans_log
        Date merchDay = new Date();
        // 订单号
        String orderNo = paymentSequenceService.getPaymentTransSerialNo();
        // 和渠道方交互流水号
        String merchSerial = querySerialNo(form.getEntityTypeEnum());

        // insert unknown payment_trans

        insertUnknownPaymentTrans(form, merchDay, orderNo, merchSerial);

        // insert trans_log
        insertUnknownTransLog(form, orderNo, merchDay, merchSerial);

        // insert extend info
        transLogService.saveExtendInfo(orderNo, TransLogsExtendKey.KEY_NOWPAY_ORDER_NAME, form.getSubject());

        return merchSerial;
    }

    /**
     * insert unknown trans_log
     *
     * @param form
     * @param orderNo
     */
    public String insertUnknownTransLog(ThirdPayParamsForm form, String orderNo, Date merchDay, String merchSerial) {
        TransLog transLog = new TransLog();
        transLog.setOrderNo(orderNo);
        transLog.setBizSerial(form.getBizSerial());
        transLog.setMerchSerial(merchSerial);
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setAmount((new BigDecimal(form.getTotalAmount()).multiply(new BigDecimal(100))).intValue());
        JSONObject jsonObject = JSON.parseObject(form.getPassbackParams());
        transLog.setBizCode(jsonObject.getString("bizCode"));
        transLog.setMerchDate(merchDay);
        transLog.setThirdPartyChannel(ThirdAppPayEnum.NowPay.toString());
        String transSerial = UUID.randomUUID().toString();
        transLog.setTransSerial(transSerial);
        transLog.setUid(jsonObject.getString("uid"));
        transLog.setTransType(TransType.USER_PAY.toString());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            transLog.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        JSONObject extendJson = Optional.ofNullable(transLog.getExtend()).map(JSON::parseObject).orElse(new JSONObject());

        nowPayV3Service.putFlagIfV3Version(transLog);

        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);

        mulEntityDataShardingTableService.insertSelective(form.getEntityTypeEnum(), transLogInfo);
        return transLog.getTransSerial();
    }

    /**
     * insert unknown payment_trans
     *
     * @param form
     * @param merchDay
     * @return
     */
    private void insertUnknownPaymentTrans(ThirdPayParamsForm form, Date merchDay, String orderNo, String merchSerial) {
        PaymentTransInfo initPaymentTransBo = new PaymentTransInfo();
        initPaymentTransBo.setOrderNo(orderNo);
        initPaymentTransBo.setThirdPartyMerchSerial(merchSerial);
        initPaymentTransBo.setResult(TransResultStatus.UNKNOWN.name());

        initPaymentTransBo.setBizSerial(form.getBizSerial());
        initPaymentTransBo.setAmount((new BigDecimal(form.getTotalAmount()).multiply(new BigDecimal(100))).longValue());
        JSONObject jsonObject = JSON.parseObject(form.getPassbackParams());
        initPaymentTransBo.setUid(jsonObject.getString("uid"));
        initPaymentTransBo.setBizCode(jsonObject.getString("bizCode"));

        initPaymentTransBo.setThirdPartyMerchDay(merchDay);
        initPaymentTransBo.setThirdPartyChannel(ThirdAppPayEnum.NowPay.toString());
        initPaymentTransBo.setTransType(TransType.USER_PAY.toString());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            initPaymentTransBo.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        nowPayV3Service.putFlagIfV3Version(initPaymentTransBo);
        // paymentTransRepository.insert(initPaymentTransBo, TransType.USER_PAY, AsyncFlag.SYNC);
        initPaymentTransBo.setAsyncFlag(AsyncFlag.SYNC);
        mulEntityDataShardingTableService.insert(form.getEntityTypeEnum(), initPaymentTransBo);
    }

    private void updateTransRefundType(String refundTransSerial, String type) {
        TransLog updateTranslog = new TransLog();
        updateTranslog.setTransSerial(refundTransSerial);
        updateTranslog.setBizCode(type);
        transLogMapper.updateByPrimaryKeySelective(updateTranslog);
    }

    private boolean useNowPayV2() {
        String os = ParameterThreadLocal.getOs();
        Integer iv = ParameterThreadLocal.getIv();
        Map<String, Integer> supportOsAndVersion = paymentConfigs.getSupportNewNowpayOSAndVersion();
        if (MapUtils.isEmpty(supportOsAndVersion)) {
            return false;
        }
        return supportOsAndVersion.get(os) != null && supportOsAndVersion.get(os) <= iv;
    }

    /**
     * 获取商户流水号
     * @param entityTypeEnum 实体类型
     * @return String 流水号
     */
    public String querySerialNo(EntityTypeEnum entityTypeEnum) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.NOWPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = NOWPAY_MERCH_SERIAL_PRE + DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%07d", merchSerial);

        if (!EnvUtil.isProd()) {
            serialStr = "s" + serialStr;
        }
        return entityTypeEnum.name() + "_" + serialStr;
    }

    public PaymentTransInfo mapToPaymentTransBo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTrans, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));
        return paymentTransBo;
    }
}
