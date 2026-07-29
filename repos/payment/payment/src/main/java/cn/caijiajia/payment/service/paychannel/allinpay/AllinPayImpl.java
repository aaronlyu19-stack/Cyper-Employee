package cn.caijiajia.payment.service.paychannel.allinpay;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.constant.AllinpayConstant;
import cn.caijiajia.allinpay.constant.TrxCodeEnum;
import cn.caijiajia.allinpay.service.AllinpayService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.bo.UserPayQueryBo;
import cn.caijiajia.payment.bo.allinpay.AllinPayUserPayQueryBo;
import cn.caijiajia.payment.bo.allinpay.AllinPayValidationBo;
import cn.caijiajia.payment.common.configuration.entity.AllinPayRepayLimit;
import cn.caijiajia.payment.common.configuration.entity.PaymentAllinpayTradeStatus;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.global.TransOperateConstants;
import cn.caijiajia.payment.global.bo.CardVerifyFourElements;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TradeOperateLog;
import cn.caijiajia.payment.repository.dto.TradeOperateLogExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TradeOperateLogMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.allinpay.service.AllinPayShareService;
import cn.caijiajia.payment.service.repository.signlog.ISignLogRepository;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Panyuanyuan
 * @date 17/9/8
 */
@Slf4j
@Service
public class AllinPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    /** 签约返回的key */
    private static final String VALIDRET = "VALIDRET";
    private static final String INFO = "INFO";
    private static final String REQ_SN = "REQ_SN";

    /** 单笔实时代收key */
    private static final String TRANSRET = "TRANSRET";

    /** 查询key */
    private static final String QTRANSRSP = "QTRANSRSP";
    private static final String QTDETAIL = "QTDETAIL";

    /** 卡类型:00储蓄卡 02信用卡 */
    private static final String DEBIT_ACCOUNT_TYPE = "00";
    private static final String CREDIT_ACCOUNT_TYPE = "02";

    /** 获取返回code和返回message key */
    private static final String RESPONSE_CODE = "responseCode";
    private static final String RESPONSE_MESSAGE = "responseMsg";

    private static final String ALLINPAY_QUERY = "ALLINPAY_QUERY";

    private static final String TRANS = "TRANS";

    @Autowired
    private AllinpayService allinpayService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private TradeOperateLogMapper tradeOperateLogMapper;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private AllinPayShareService allinPayShareService;

    @Autowired
    private ISignLogRepository signLogRepository;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    /**
     * 交易结果查询
     */
    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {

        //查询限制
        if (isLimitQuery(paymentTrans)) {
            return buildUnknownTransResult();
        }

        //初始化查询参数
        AllinpayRequestBo requestBo = initUserPayQueryParam(paymentTrans);

        //2.发起查询
        Map<String, Object> response = executeUserPayQuery(requestBo);

        if (response.isEmpty()) {
            return buildUnknownTransResult();
        }

        //解析查询结果
        UserPayQueryBo userPayQueryBo = UserPayQueryBo.builder()
                .paymentTrans(paymentTrans)
                .isShare(false)
                .transResult(new TransResult())
                .response(response)
                .build();
        convertAllinQueryBizFlowResponse(userPayQueryBo);

        //记录查询日志
        insertQueryBizFlowLog(userPayQueryBo);

        //返回查询结果
        return userPayQueryBo.getTransResult();
    }

    public TransResult buildUnknownTransResult() {
        TransResult transResult = new TransResult();
        transResult.setResult(TransResultStatus.UNKNOWN);
        transResult.setCode(ErrorResponseConstants.PROCESSING_CODE);
        transResult.setMessage(ErrorResponseConstants.PROCESSING_MESSAGE);
        return transResult;
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(transLog.getMerchId() + "-" + allinPayTransService.querySerialNo());
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.ALLINPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.ALLINPAY;
    }

    /**
     * 通联对账户扣款限制
     *
     * @param form
     * @return
     */
    @Override
    @SuppressWarnings("Duplicates")
    public boolean isSupportV2(UserPayForm form) {
        AllinPayRepayLimit allinPayRepayLimit = configs.getAllinPayRepayLimit();
        if (allinPayRepayLimit != null) {
            String merchantId = allinPayTransService.merchantIdInitialize(
                    form.getBizCode(), BizTypeEnum.WITHHOLD);
            //如果有签约失败次数达到限制则放弃此渠道
            Integer signFailedCountLimit = allinPayRepayLimit.getSignFailedCountLimit();
            if (signFailedCountLimit != null) {
                // 订单表
                long failedSignCount = signLogRepository.countSignLogPaymentTrans(
                        form.getUid(),
                        form.getCardNo(),
                        TransResultStatus.FAILED,
                        ThirdPartyChannel.ALLINPAY,
                        merchantId,
                        form.getCertificateNo(),
                        queryMobileV2(form.getUid(), form.getCardNo())
                );
                if (failedSignCount >= signFailedCountLimit) {
                    PAY_LOG.info("「跳过通联渠道」签约失败次数超出限额", form.getUid());
                    return false;
                }
            }

            // 每日余额不足次数限制,不区分商户号
            Integer dayMoneyLackCountLimit = allinPayRepayLimit.getDayMoneyLackCountLimit();
            if (dayMoneyLackCountLimit != null) {
                TransLogExample moneyLackExample = new TransLogExample();
                moneyLackExample.createCriteria()
                        .andUidEqualTo(form.getUid())
                        .andCardNoEqualTo(form.getCardNo())
                        .andMerchDateEqualTo(DateUtil.getNow())
                        .andResultEqualTo(TransResultStatus.FAILED.toString())
                        .andMessageEqualTo(allinPayRepayLimit.getMoneyLackMessage())
                        .andThirdPartyChannelEqualTo(ThirdPartyChannel.ALLINPAY.toString());
                Integer moneyLackCount = transLogMapper.countByExample(moneyLackExample);
                if (moneyLackCount >= dayMoneyLackCountLimit) {
                    PAY_LOG.info("「跳过通联渠道」扣款失败次数超出限额", form.getUid());
                    return false;
                }
            }

            // 每日成功交易次数限制
            Integer daySuccessCountLimit = allinPayRepayLimit.getDaySuccessCountLimit();
            if (daySuccessCountLimit != null) {
                TransLogExample example = new TransLogExample();
                example.createCriteria()
                        .andUidEqualTo(form.getUid())
                        .andMerchIdEqualTo(merchantId)
                        .andCardNoEqualTo(form.getCardNo())
                        .andMerchDateEqualTo(DateUtil.getNow())
                        .andResultEqualTo(ReconResultStatus.SUCCESS.toString())
                        .andThirdPartyChannelEqualTo(ThirdPartyChannel.ALLINPAY.toString());
                Integer successTransCount = transLogMapper.countByExample(example);
                if (successTransCount >= daySuccessCountLimit) {
                    PAY_LOG.info("「跳过通联渠道」成功交易次数超出限额", form.getUid());
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 用户签约
     */
    private Map<String, Object> userSign(CardVerifyFourElements fourElements, AllinpayRequestBo requestBo) {

        List<Object> list = Lists.newArrayList();
        AllinpayInfo info = requestBo.getAllinpayInfo();
        info.setTrxCode(TrxCodeEnum.SIGN.getCode());
        info.setVersion(TrxCodeEnum.SIGN.getVersion());
        info.setReqSn(requestBo.getMerchantId() + "-" + allinPayTransService.querySerialNo());
        AllinPayValidationBo validationBo = buildSignValidationBo(fourElements, requestBo.getMerchantId());

        list.add(validationBo);
        requestBo.setDatas(list);

        Map<String, Object> response = null;
        try {
            response = allinpayService.callAllinpay(requestBo);
        } catch (Exception e) {
            PAY_LOG.warn(e, "通联支付签约异常, 交易流水号是:" + info.getReqSn() + ", 签约数据:" + JSON.toJSONString(validationBo));
        }
        return response;
    }

    /**
     * 处理签约结果,并判断是否签约成功:签约成功或者不需要签约返回true, 否则返回false
     */
    public Pair<Boolean, Object> doUserPaySignV2(String merchantId, CardVerifyFourElements fourElements, String uid, String bizCode) {
        AllinpayRequestBo signRequestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.WITHHOLD, merchantId);
        if (isSignV2(fourElements, uid, merchantId)) {
            return Pair.of(true, null);
        }

        Map<String, Object> response = userSign(fourElements, signRequestBo);
        Map<String, String> info = parseResponseInfo(response, INFO);
        Map<String, String> responseInfo = parseResponseInfo(response, VALIDRET);
        if (responseInfo != null && StringUtils.equals(responseInfo.get(RESPONSE_CODE), AllinpayConstant.SUCCESS_CODE)) {

            insertPaymentTrans(fourElements, uid, bizCode, response, TransResultStatus.SUCCESS.toString(), merchantId);
            return Pair.of(true, null);
        } else {
            PAY_LOG.info("通联签约失败, 失败信息:" + JSON.toJSONString(response), uid);

            insertPaymentTrans(fourElements, uid, bizCode, response, TransResultStatus.FAILED.toString(), merchantId);

            Map<String, String> thirdPartyResult = responseInfo == null ? info : responseInfo;
            return Pair.of(false, thirdPartyResult);
        }
    }

    /**
     * 初始化代扣查询参数
     *
     * @param transLog
     * @return
     */
    private AllinpayRequestBo initUserPayQueryParam(TransLog transLog) {
        String transSerial = transLog.getMerchSerial();

        AllinpayRequestBo requestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.WITHHOLD, transLog.getMerchId());
        String merchantId = requestBo.getMerchantId();
        AllinpayInfo info = requestBo.getAllinpayInfo();
        info.setTrxCode(TrxCodeEnum.WITHHOLD_QUERY.getCode());
        info.setVersion(TrxCodeEnum.WITHHOLD_QUERY.getVersion());
        info.setReqSn(requestBo.getMerchantId() + "-" + allinPayTransService.querySerialNo());

        AllinPayUserPayQueryBo queryBo = new AllinPayUserPayQueryBo();
        queryBo.setQuerySn(transSerial);
        queryBo.setMerchantId(merchantId);
        List<Object> list = Lists.newArrayList();
        list.add(queryBo);

        requestBo.setDatas(list);
        return requestBo;
    }

    /**
     * 初始化代扣查询参数
     *
     * @param paymentTrans
     * @return
     */
    private AllinpayRequestBo initUserPayQueryParam(PaymentTrans paymentTrans) {
        String transSerial = paymentTrans.getThirdPartyMerchSerial();

        AllinpayRequestBo requestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.WITHHOLD, paymentTrans.getThirdPartyMerchId());
        String merchantId = requestBo.getMerchantId();
        AllinpayInfo info = requestBo.getAllinpayInfo();
        info.setTrxCode(TrxCodeEnum.WITHHOLD_QUERY.getCode());
        info.setVersion(TrxCodeEnum.WITHHOLD_QUERY.getVersion());
        info.setReqSn(requestBo.getMerchantId() + "-" + allinPayTransService.querySerialNo());

        AllinPayUserPayQueryBo queryBo = new AllinPayUserPayQueryBo();
        queryBo.setQuerySn(transSerial);
        queryBo.setMerchantId(merchantId);
        List<Object> list = Lists.newArrayList();
        list.add(queryBo);

        requestBo.setDatas(list);
        return requestBo;
    }

    /**
     * 执行查询代扣
     *
     */
    private Map<String, Object> executeUserPayQuery(AllinpayRequestBo requestBo) {
        Map<String, Object> response;
        try {
            response = allinpayService.callAllinpay(requestBo);
            return response;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstants.ALLINPAY_USERPAY_QUERY_ERROR_CODE,
                ErrorResponseConstants.ALLINPAY_USERPAY_QUERY_MSG, e);
        }
    }

    public void convertAllinQueryResponse(UserPayQueryBo userPayQueryBo) {
        Integer code;
        String tradeMsg = "";
        String thirdPartyResult;
        TransResultStatus resultStatus;
        TransLog transLog = userPayQueryBo.getTransLog();
        TransResult transResult = userPayQueryBo.getTransResult();
        Map<String, Object> response = userPayQueryBo.getResponse();
        if (!CollectionUtils.isEmpty(response)) {
            Map<String, String> infoMap = parseResponseInfo(response, INFO);
            String infoCode = infoMap.get(RESPONSE_CODE);

            Object qtRansrsp = response.get(QTRANSRSP);
            Map<String, String> transretMap = null;
            if(qtRansrsp != null && !Objects.equals(qtRansrsp,"")){
                JSONObject qtDetail = (JSONObject) JSON.toJSON(qtRansrsp);
                transretMap = parseResponseInfo(qtDetail, QTDETAIL);
            }

            String transCode = transretMap != null?transretMap.get(RESPONSE_CODE):null;

            //解析
            transResult = convertResult(infoCode,transCode,transResult,transLog);

            code = transResult.getCode();
            tradeMsg = transResult.getMessage();
            resultStatus = transResult.getResult();

            thirdPartyResult = transretMap != null ? transretMap.toString() : infoMap.toString();
            transLog.setThirdPartyResult(thirdPartyResult);

            if (!StringUtils.equals(resultStatus.toString(), transLog.getResult())) {
                transLogService.updateTransLog(transLog, tradeMsg, resultStatus, code, thirdPartyResult);
            }

            transResult.setTransSerial(transLog.getTransSerial());

            //更新分账结果
            if (TransType.USER_PAY.toString().equals(transLog.getTransType())) {
                allinPayShareService.updateShareLogStatusIfShared(userPayQueryBo.getIsShare(), transLog.getTransSerial(), resultStatus);
            }
        }
    }

    public void convertAllinQueryBizFlowResponse(UserPayQueryBo userPayQueryBo) {
        Integer code;
        String tradeMsg;
        TransResultStatus resultStatus;
        PaymentTrans paymentTrans = userPayQueryBo.getPaymentTrans();
        TransResult transResult = userPayQueryBo.getTransResult();
        Map<String, Object> response = userPayQueryBo.getResponse();
        if (!CollectionUtils.isEmpty(response)) {
            Map<String, String> infoMap = parseResponseInfo(response, INFO);
            String infoCode = infoMap.get(RESPONSE_CODE);

            Object qtRansrsp = response.get(QTRANSRSP);
            Map<String, String> transretMap = null;
            if(qtRansrsp != null && !Objects.equals(qtRansrsp,"")){
                JSONObject qtDetail = (JSONObject) JSON.toJSON(qtRansrsp);
                transretMap = parseResponseInfo(qtDetail, QTDETAIL);
            }

            String transCode = transretMap != null?transretMap.get(RESPONSE_CODE):null;

            //解析
            transResult = convertResult(infoCode,transCode,transResult,paymentTrans);

            code = transResult.getCode();
            tradeMsg = transResult.getMessage();
            resultStatus = transResult.getResult();

            if (!StringUtils.equals(resultStatus.toString(), paymentTrans.getResult())) {
                paymentTransService.updatePaymentTrans(paymentTrans.getOrderNo(), tradeMsg, resultStatus, code);

                if (TransType.MERCH_PAY.toString().equals(paymentTrans.getTransType())) {
                    // todo-gzz: 代付同步更新交易流水表
                    TransLog transLog = new TransLog();
                    transLog.setTransSerial(paymentTrans.getOrderNo());
                    transLogService.updateTransLog(transLog, tradeMsg, resultStatus, code);
                }
            }

            transResult.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));

            //更新分账结果
            if (TransType.USER_PAY.toString().equals(paymentTrans.getTransType())) {
                allinPayShareService.updateShareLogStatusIfShared(userPayQueryBo.getIsShare(), String.valueOf(paymentTrans.getOrderNo()), resultStatus);
            }
        }
    }

    /**
     * 解析结果
     * 1.成功的结果  retcode1 和 retcode2 同时为 0000。
     *   infoCode 为 0000，retcode2 为 4000 表示付款跨行交易已发到银行处理，如果交易没 有退票则黙认成功
     * 2.处理中，待查
     *   infoCode 为 2000、2001、2003、2005、2007、2008 、1000、1001中任意一个值时
     * 3.失败的
     *   infoCode 0001、0002、1002、1999、2002、2004、2006 中的任意一个
     *   retcode1 和 retcode2 相等，并且为“通联反馈码”列表中的值
     *   retcode1 为 0000，并且 retcode2 为“通联反馈码”列表中的值
     *   1002 为未查询到交易，需要hold一段时间
     * @param infoCode
     * @param transCode
     * @param result
     */
    protected TransResult convertResult(String infoCode, String transCode, TransResult result, TransLog transLog){
        if (StringUtils.equals("4000", infoCode)) {
            PAY_LOG.warn(null, "「ChannelConfig优化」通联交易结果查询时，出现了info状态码为4000");
        }
        TransResultStatus transState;
        Integer code = null;
        String message = "";
        String resultCode = transCode != null ? transCode : infoCode;

        Map<String, Map<String, PaymentAllinpayTradeStatus>> responseStatus = configs.getAllinPayResponseStatus();
        Map<String, PaymentAllinpayTradeStatus> infoStatus = responseStatus.get(INFO);
        Map<String, PaymentAllinpayTradeStatus> transStatus = responseStatus.get(TRANS);
        PaymentAllinpayTradeStatus info = infoStatus.get(infoCode);
        PaymentAllinpayTradeStatus trans = transStatus.get(transCode);
        if(info != null && TransResultStatus.SUCCESS.toString().equals(info.getStatus())
                && trans != null
                && TransResultStatus.SUCCESS.toString().equals(trans.getStatus())){
            //交易成功
            transState = TransResultStatus.SUCCESS;
            message = info.getMsg();
        }else if(info != null &&  TransResultStatus.UNKNOWN.toString().equals(info.getStatus())){
            transState = TransResultStatus.UNKNOWN;
            code = ErrorResponseConstants.PROCESSING_CODE;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }else if(isFailedResult(infoCode, transCode, info, trans)){
            if("1002".equals(infoCode) && retryNotFound(transLog)){
                //未查到交易
                transState = TransResultStatus.UNKNOWN;
                code = ErrorResponseConstants.PROCESSING_CODE;
                message = ErrorResponseConstants.PROCESSING_MESSAGE;
            }else{
                transState = TransResultStatus.FAILED;
                code = ErrorResponseConstants.TRANS_FAILED_CODE;
                message = trans != null ?trans.getMsg():info.getMsg();
            }
        }else{
            transState = TransResultStatus.UNKNOWN;
            code = ErrorResponseConstants.PROCESSING_CODE;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }

        result.setCode(code);
        result.setMessage(message);
        result.setResult(transState);
        result.setTransResultCode(resultCode);
        return result;
    }

    /**
     * 解析结果
     * 1.成功的结果  retcode1 和 retcode2 同时为 0000。
     *   infoCode 为 0000，retcode2 为 4000 表示付款跨行交易已发到银行处理，如果交易没 有退票则黙认成功
     * 2.处理中，待查
     *   infoCode 为 2000、2001、2003、2005、2007、2008 、1000、1001中任意一个值时
     * 3.失败的
     *   infoCode 0001、0002、1002、1999、2002、2004、2006 中的任意一个
     *   retcode1 和 retcode2 相等，并且为“通联反馈码”列表中的值
     *   retcode1 为 0000，并且 retcode2 为“通联反馈码”列表中的值
     *   1002 为未查询到交易，需要hold一段时间
     * @param infoCode
     * @param transCode
     * @param result
     */
    protected TransResult convertResult(String infoCode, String transCode, TransResult result, PaymentTrans paymentTrans){
        if (StringUtils.equals("4000", infoCode)) {
            PAY_LOG.warn(null, "「ChannelConfig优化」通联交易结果查询时，出现了info状态码为4000");
        }
        TransResultStatus transState;
        Integer code = null;
        String message = "";
        String resultCode = transCode != null ? transCode : infoCode;

        Map<String, Map<String, PaymentAllinpayTradeStatus>> responseStatus = configs.getAllinPayResponseStatus();
        Map<String, PaymentAllinpayTradeStatus> infoStatus = responseStatus.get(INFO);
        Map<String, PaymentAllinpayTradeStatus> transStatus = responseStatus.get(TRANS);
        PaymentAllinpayTradeStatus info = infoStatus.get(infoCode);
        PaymentAllinpayTradeStatus trans = transStatus.get(transCode);
        if(info != null && TransResultStatus.SUCCESS.toString().equals(info.getStatus())
                && trans != null
                && TransResultStatus.SUCCESS.toString().equals(trans.getStatus())){
            //交易成功
            transState = TransResultStatus.SUCCESS;
            message = info.getMsg();
        }else if(info != null &&  TransResultStatus.UNKNOWN.toString().equals(info.getStatus())){
            transState = TransResultStatus.UNKNOWN;
            code = ErrorResponseConstants.PROCESSING_CODE;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }else if(isFailedResult(infoCode, transCode, info, trans)){
            if("1002".equals(infoCode) && retryNotFound(paymentTrans)){
                //未查到交易
                transState = TransResultStatus.UNKNOWN;
                code = ErrorResponseConstants.PROCESSING_CODE;
                message = ErrorResponseConstants.PROCESSING_MESSAGE;
            }else{
                transState = TransResultStatus.FAILED;
                code = ErrorResponseConstants.TRANS_FAILED_CODE;
                message = trans != null ?trans.getMsg():info.getMsg();
            }
        }else{
            transState = TransResultStatus.UNKNOWN;
            code = ErrorResponseConstants.PROCESSING_CODE;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }

        result.setCode(code);
        result.setMessage(message);
        result.setResult(transState);
        result.setTransResultCode(resultCode);
        return result;
    }

    private boolean isFailedResult(String infoCode, String transCode, PaymentAllinpayTradeStatus info, PaymentAllinpayTradeStatus trans) {
        return (infoCode != null && infoCode.equals(transCode) && trans != null
                && TransResultStatus.FAILED.toString().equals(trans.getStatus()))
                || ("0000".equals(infoCode)
                        && trans != null
                        && TransResultStatus.FAILED.toString().equals(trans.getStatus()))
                || info != null && TransResultStatus.FAILED.toString().equals(info.getStatus());
    }

    /**
     * 保存查询日志
     */
    public void insertQueryLog(UserPayQueryBo userPayQueryBo) {
        TransLog transLog = userPayQueryBo.getTransLog();
        TradeOperateLog record = new TradeOperateLog();

        record.setCreatedAt(new Date());
        record.setUid(transLog.getUid());
        record.setTransLogId(transLog.getTransSerial());
        record.setOperateStatus(TransOperateConstants.INIT);
        record.setTradeType(ALLINPAY_QUERY);

        tradeOperateLogMapper.insertSelective(record);
    }

    /**
     * 保存查询日志
     */
    public void insertQueryBizFlowLog(UserPayQueryBo userPayQueryBo) {
        PaymentTrans paymentTrans = userPayQueryBo.getPaymentTrans();
        TradeOperateLog record = new TradeOperateLog();

        record.setCreatedAt(new Date());
        record.setUid(paymentTrans.getUid());
        record.setTransLogId(String.valueOf(paymentTrans.getOrderNo()));
        record.setOperateStatus(TransOperateConstants.INIT);
        record.setTradeType(ALLINPAY_QUERY);

        tradeOperateLogMapper.insertSelective(record);
    }

    /**
     * 组装签约Data
     */
    private AllinPayValidationBo buildSignValidationBo(CardVerifyFourElements fourElements, String merchantId) {
        AllinPayValidationBo validationBo = new AllinPayValidationBo();
        String bankName = queryBankName(fourElements.getCardNo(), CardTypeEnum.DEBIT);

        validationBo.setIdType(AllinpayConstant.DEFAULT_CERT_ID_TYPE);
        validationBo.setAccountProp(AllinpayConstant.DEFAULT_CERT_ACCOUNT_PROP);
        validationBo.setAccountNo(fourElements.getCardNo());
        validationBo.setAccountName(fourElements.getName());
        validationBo.setId(fourElements.getIdNo());
        validationBo.setAccountType(DEBIT_ACCOUNT_TYPE);
        validationBo.setMerchantId(merchantId);
        validationBo.setTel(fourElements.getMobile());
        validationBo.setBankCode(allinPayTransService.queryBankCode(bankName));
        validationBo.setSubmitTime(DateFormatUtils.format(new Date(), DateUtil.PATTERN));

        return validationBo;
    }

    /**
     * 判断用户是否签约成功
     */
    public boolean isSignV2(CardVerifyFourElements fourElements, String uid, String merchId) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andCardNoEqualTo(fourElements.getCardNo())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andThirdPartyChannelEqualTo(ThirdPartyChannel.ALLINPAY.toString())
                .andThirdPartyMerchIdEqualTo(merchId)
                .andCertificateNoEqualTo(fourElements.getIdNo())
                .andMobileEqualTo(fourElements.getMobile())
                .andTransTypeEqualTo(TransType.SIGN.toString());

        return paymentTransMapper.countByExample(example) > 0;
    }

    /**
     * 保存签约信息到签约log表中
     */
    private void insertPaymentTrans(CardVerifyFourElements fourElements, String uid, String bizCode, Map<String, Object> response, String status, String merchantId) {

        //只需要记录验证结果
        Object validateInfo = (response == null) ? null : response.get(VALIDRET);
        JSONObject info = (JSONObject) JSON.toJSON((response == null) ? null : response.get(INFO));
        Map<String, String> responseInfo = parseResponseInfo(response, INFO);
        Object thirdPartyResult = validateInfo == null ? responseInfo : validateInfo;
        String transSerial = (info == null) ? null : info.getString(REQ_SN);

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        String paymentTransSerialNo = paymentSequenceService.getPaymentTransSerialNo();
        paymentTransBo.setOrderNo(paymentTransSerialNo);
        paymentTransBo.setResult(status);
        paymentTransBo.setUid(uid);
        paymentTransBo.setCardNo(fourElements.getCardNo());
        paymentTransBo.setCardType(CardTypeEnum.DEBIT.name());
        paymentTransBo.setName(fourElements.getName());
        paymentTransBo.setBizCode(bizCode);
        paymentTransBo.setCertificateNo(fourElements.getIdNo());
        paymentTransBo.setCertificateType(CertificateType.ID_CARD.name());
        paymentTransBo.setThirdPartyMerchId(merchantId);
        paymentTransBo.setThirdPartyChannel(ThirdPartyChannel.ALLINPAY.toString());
        paymentTransBo.setThirdPartyMerchSerial(transSerial);
        paymentTransBo.setMobile(fourElements.getMobile());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignLog signLog = new PaymentTransInfo.SignLog();
        extend.setSignLog(signLog);

        paymentTransRepository.insert(paymentTransBo, TransType.SIGN, AsyncFlag.SYNC);
    }

    /**
     * 判断是否需要限制查询,通联查询时间限制规则:
     * 1.对于某笔超时的实时交易需要查询结果，超时后3分钟内，相邻查询时间间隔不应短于20秒
     * 2.在超时后3-10分钟内，相邻查询时间间隔不应短于1分钟
     * 3.在超时后10分钟以上的，相邻查询时间间隔不应短于5分钟
     * 4.在超过30分钟以上的从配置中心获取限制时间
     */
    public Boolean isLimitQuery(TransLog transLog) {
        TradeOperateLogExample example = new TradeOperateLogExample();
        example.createCriteria()
            .andTransLogIdEqualTo(transLog.getTransSerial())
            .andTradeTypeEqualTo(ALLINPAY_QUERY);
        example.setOrderByClause("created_at desc");
        List<TradeOperateLog> tradeOperateLogs = tradeOperateLogMapper.selectByExample(example);
        TransLog existTransLog = transLogMapper.selectByPrimaryKey(transLog.getTransSerial());

        if (!CollectionUtils.isEmpty(tradeOperateLogs) && existTransLog != null) {
            Date tradeAt = existTransLog.getCreatedAt();
            Date lastQueryAt = tradeOperateLogs.get(0).getCreatedAt();
            Integer limitTime = configs.getAllinPayQueryLimit();

            Long passTime = (new Date().getTime() - tradeAt.getTime()) / 60000;
            Long lastQueryTime = (new Date().getTime() - lastQueryAt.getTime()) / 1000;
            //对于某笔超时的实时交易需要查询结果，超时后3分钟内，相邻查询时间间隔不应短于20秒
            if (passTime < 3 && lastQueryTime < 20) {
                return true;
            }
            //在超时后3-10分钟内，相邻查询时间间隔不应短于1分钟
            if (3 <= passTime && passTime < 10 && lastQueryTime < 60) {
                return true;
            }
            //在超时后10分钟以上的，相邻查询时间间隔不应短于5分钟
            if (10 <= passTime && passTime <= 30 && lastQueryTime < 5 * 60) {
                return true;
            }
            //在超过30分钟以上的从配置中心获取限制时间
            if (30 < passTime && lastQueryTime < limitTime * 60) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断是否需要限制查询,通联查询时间限制规则:
     * 1.对于某笔超时的实时交易需要查询结果，超时后3分钟内，相邻查询时间间隔不应短于20秒
     * 2.在超时后3-10分钟内，相邻查询时间间隔不应短于1分钟
     * 3.在超时后10分钟以上的，相邻查询时间间隔不应短于5分钟
     * 4.在超过30分钟以上的从配置中心获取限制时间
     */
    public Boolean isLimitQuery(PaymentTrans paymentTrans) {
        TradeOperateLogExample example = new TradeOperateLogExample();
        example.createCriteria()
                .andTransLogIdEqualTo(String.valueOf(paymentTrans.getOrderNo()))
                .andTradeTypeEqualTo(ALLINPAY_QUERY);
        example.setOrderByClause("created_at desc");
        List<TradeOperateLog> tradeOperateLogs = tradeOperateLogMapper.selectByExample(example);
        PaymentTrans dbPaymentTrans = paymentTransMapper.selectByPrimaryKey(paymentTrans.getOrderNo());

        if (!CollectionUtils.isEmpty(tradeOperateLogs) && dbPaymentTrans != null) {
            Date tradeAt = dbPaymentTrans.getCreatedAt();
            Date lastQueryAt = tradeOperateLogs.get(0).getCreatedAt();
            Integer limitTime = configs.getAllinPayQueryLimit();

            Long passTime = (new Date().getTime() - tradeAt.getTime()) / 60000;
            Long lastQueryTime = (new Date().getTime() - lastQueryAt.getTime()) / 1000;
            //对于某笔超时的实时交易需要查询结果，超时后3分钟内，相邻查询时间间隔不应短于20秒
            if (passTime < 3 && lastQueryTime < 20) {
                return true;
            }
            //在超时后3-10分钟内，相邻查询时间间隔不应短于1分钟
            if (3 <= passTime && passTime < 10 && lastQueryTime < 60) {
                return true;
            }
            //在超时后10分钟以上的，相邻查询时间间隔不应短于5分钟
            if (10 <= passTime && passTime <= 30 && lastQueryTime < 5 * 60) {
                return true;
            }
            //在超过30分钟以上的从配置中心获取限制时间
            if (30 < passTime && lastQueryTime < limitTime * 60) {
                return true;
            }
        }

        return false;
    }

    /**
     * 解析返回的Info
     */
    private Map<String, String> parseResponseInfo(Map<String, Object> response, String key) {
        JSONObject responseInfo = response != null ? JSON.parseObject(JSON.toJSONString(response.get(key))) : null;
        if (responseInfo != null) {
            String resultCode = responseInfo.getString(AllinpayConstant.RET_CODE);
            String tradeMsg = responseInfo.getString(AllinpayConstant.ERR_MSG) == null ? ""
                : responseInfo.getString(AllinpayConstant.ERR_MSG);

            Map<String, String> info = Maps.newHashMap();
            info.put(RESPONSE_CODE, resultCode);
            info.put(RESPONSE_MESSAGE, tradeMsg);
            return info;
        }

        return null;
    }

    private boolean retryNotFound(TransLog transLog) {
        DateTime createdTime = new DateTime(transLog.getCreatedAt());
        if(configs.getAllinTradeNotFoundTime() != null){
            return createdTime.plusMinutes(configs.getAllinTradeNotFoundTime()).isAfterNow();
        }else{
            return false;
        }
    }

    private boolean retryNotFound(PaymentTrans paymentTrans) {
        DateTime createdTime = new DateTime(paymentTrans.getCreatedAt());
        if(configs.getAllinTradeNotFoundTime() != null){
            return createdTime.plusMinutes(configs.getAllinTradeNotFoundTime()).isAfterNow();
        }else{
            return false;
        }
    }

}
