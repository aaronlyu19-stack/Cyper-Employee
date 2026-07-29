package cn.caijiajia.payment.service.common.paychannel;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.ReadOldTableDataStatisticsLog;
import cn.caijiajia.payment.common.constant.TransLogsExtendKey;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.common.resp.AppPayTransResp;
import cn.caijiajia.payment.domain.bo.common.decision.input.PayChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.PayChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayCallback;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayRefundForm;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.WeiXinPayResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.TransLogExtend;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.common.paychannel.wechat.WeChatImpl;
import cn.caijiajia.payment.service.common.paychannel.wechat.util.WeChatLegacyFunctions;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.TimeUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.assertj.core.util.Sets;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static cn.caijiajia.payment.common.constant.ReadOldTableDataStatisticsLog.BIZ_LOG_PRE;

/**
 * Created by roderickWang on 2/22/17.
 */
@Slf4j
@Service
public class AppPayService implements ApplicationContextAware {

    private static final String CLIENT_IP_EMPTY = "null";
    public static final String SHUHE_WECHAT_MERCHANT_ID = "1432244702";
    public static final String WE_CHAT_PAY_CHANNEL = ThirdPartyChannel.WeChatPay.name();
    private static final String WXPAY_SMB = "WXPAY_SMB";
    private static final String WXPAY_API = "WXPAY_API";
    private static final String NOW_PAY_CALLBACK_FAIL = "success=N";
    private static final String NOW_PAY_CALLBACK_RETURN = "success=Y";
    private static final Set<String> TRANS_FINISHED_STATUS_SET = Sets.newHashSet(Lists.newArrayList(
            TransResultStatus.SUCCESS.toString(),
            TransResultStatus.FAILED.toString()
    ));

    private static final Set<String> APP_PAY_CHANNELS = Sets.newHashSet(Lists.newArrayList(
            ThirdPartyChannel.NowPay.toString(),
            ThirdPartyChannel.WeChat.toString(),
            ThirdPartyChannel.WEIXINPAY.toString(),
            ThirdPartyChannel.WEIXINSMBPAY.toString()
    ));

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private PaymentProducer paymentProducer;

    @Autowired
    private WeChatImpl weChatImpl;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private WeChatLegacyFunctions legacyFunctions;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DecisionServiceFactory decisionServiceFactory;


    private static final String[] HEX_DIGITS = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    private ApplicationContext applicationContext;

    /**
     * 退款流水号前缀
     */
    private static final String REFUND_MERCH_SERIAL_PRE = "re";

    /**
     * 分割符
     */
    private static final String REFUND_MERCH_SERIAL_DELIMITER = "-";

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public String wxPayCallBack(String requestXml) {
        Map<String, String> resultMap = Maps.newHashMap();

        try {
            //微信支付签名失败
            boolean isSignValid = checkIsSignValidFromResponseString(requestXml);
            if (!isSignValid) {
                log.error("微信支付签名失败!" + requestXml);
                setReturnMap("FAIL", "签名失败", resultMap);
                return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
            }

            Map<String, Object> weXinResult = getMapFromXML(requestXml);
            //微信支付通信失败
            if ("FAIL".equals(weXinResult.get("return_code"))) {
                log.error("微信支付通信失败!" + weXinResult.get("return_msg"));
                setReturnMap("FAIL", "失败", resultMap);
                return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
            }

            //参数校验失败
            if (weXinResult.get("out_trade_no") == null) {
                log.error("参数校验失败!" + requestXml);
                setReturnMap("FAIL", "参数校验失败", resultMap);
                return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
            }

            // todo-gzz: 订单表逻辑，merchSerial 是 以 "wechat"
            if (weXinResult.get("out_trade_no").toString().startsWith(WeChatImpl.WECHAT_MERCH_SERIAL_PRE)) {
                // 订单表
                Optional<PaymentTransInfo> paymentTransInfoOpt = paymentTransRepository.getOneByThirdPartyMerchSerial(weXinResult.get("out_trade_no").toString(), cn.caijiajia.payment.common.constant.TransType.USER_PAY, ThirdPartyChannel.WeChat);
                if (paymentTransInfoOpt.isPresent()) {
                    // 走订单表逻辑
                    return wxPayCallBackPaymentTrans(weXinResult, paymentTransInfoOpt.get());
                } else {
                    log.error("订单信息不存在!" + requestXml);
                    return setXML("FAIL", "订单信息不存在");
                }
            }

            //订单信息不存在
            List<TransLog> transLogs = getTransLogs(weXinResult);
            if (CollectionUtils.isEmpty(transLogs)) {
                log.error("订单信息不存在!" + requestXml);
                setReturnMap("FAIL", "订单信息不存在", resultMap);
                return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
            }
            //成功的订单直接返回
            if ("SUCCESS".equals(transLogs.get(0).getResult())) {
                setReturnMap("SUCCESS", "成功", resultMap);
                return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
            }
            String message = "";
            TransResultStatus transResultStatus;
            WeiXinPayResult weiXinPayResult = new WeiXinPayResult();
            if (weXinResult.get("result_code").equals("FAIL")) {
                transResultStatus = TransResultStatus.FAILED;
                message = weXinResult.get("err_code_des").toString();
                setReturnMap("FAIL", "失败", resultMap);
            } else {
                transResultStatus = TransResultStatus.SUCCESS;
                weiXinPayResult.setMerchantId(weXinResult.get("transaction_id").toString());
                weiXinPayResult.setOrderId(weXinResult.get("out_trade_no").toString());
                weiXinPayResult.setPayPrice(Integer.valueOf(weXinResult.get("total_fee").toString()));
                weiXinPayResult.setPayTime(weXinResult.get("time_end").toString());
                weiXinPayResult.setOpenId(weXinResult.get("openid").toString());
                setReturnMap("SUCCESS", "成功", resultMap);
            }
            updateTransLog(weiXinPayResult, transResultStatus, message, transLogs.get(0));
        } catch (Exception e) {
            log.error("微信回调失败:", e);
            setReturnMap("FAIL", "远程接口调用失败", resultMap);
        }
        return setXML(resultMap.get("return_code"), resultMap.get("return_msg"));
    }

    private List<TransLog> getTransLogs(Map<String, Object> weXinResult) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(weXinResult.get("out_trade_no").toString());
        return transLogMapper.selectByExample(transLogExample);
    }


    public static String setXML(String return_code, String return_msg) {
        return "<xml><return_code><![CDATA[" + return_code
                + "]]></return_code><return_msg><![CDATA[" + return_msg
                + "]]></return_msg></xml>";
    }

    public String wxPayCallBackPaymentTrans(Map<String, Object> weXinResult, PaymentTransInfo paymentTransInfo) {
        String returnCode;
        String returnMsg;
        //成功的订单直接返回
        if ("SUCCESS".equals(paymentTransInfo.getResult())) {
            returnCode = "SUCCESS";
            returnMsg = "成功";
            return setXML(returnCode, returnMsg);
        }

        TransResult transResult = weChatConvertTransResult(weXinResult);

        // 更新数据表中交易信息
        updatePaymentTrans(transResult, ThirdPartyChannel.WeChat, paymentTransInfo.getThirdPartyMerchSerial());
        updateTransLog(transResult, ThirdPartyChannel.WeChat, paymentTransInfo.getThirdPartyMerchSerial());

        // 发送交易结果消息
        sendPayStatMsgPaymentTrans(ThirdAppPayEnum.WeChat.toString(), paymentTransInfo, transResult.getResult().name());

        if (TransResultStatus.SUCCESS.equals(transResult.getResult())) {
            returnCode = "SUCCESS";
            returnMsg = "成功";
        } else {
            returnCode = "FAIL";
            returnMsg = "失败";
        }

        return setXML(returnCode, returnMsg);
    }

    private void updateTransLog(WeiXinPayResult weiXinPayResult, TransResultStatus transResultStatus, String resultMessage, TransLog transLog) {
        transLog.setTransSerial(transLog.getTransSerial());
        transLog.setAmount(weiXinPayResult.getPayPrice());
        transLog.setMerchSerial(weiXinPayResult.getMerchantId());
        transLog.setThirdPartySerial(weiXinPayResult.getMerchantId());
        transLog.setMessage(resultMessage);
        transLog.setThirdPartyChannel(ThirdAppPayEnum.WeChat.toString());
        transLog.setBizSerial(weiXinPayResult.getOrderId());
        transLog.setTransType(TransType.USER_PAY.toString());

        transLog.setCertificateType(CertificateType.WECHAT_OPENID.toString());
        transLog.setCertificateNo(weiXinPayResult.getOpenId());

        sendWeChatPayMsg(transResultStatus, transLog);
        transLogMapper.updateByPrimaryKeySelective(transLog);
    }

    public void sendWeChatPayMsg(TransResultStatus transResultStatus, TransLog transLog) {
        transLog.setResult(transResultStatus.toString());
        sendPayStatMsg(ThirdAppPayEnum.WeChat.toString(), transLog, transResultStatus.toString());
    }

    private void setReturnMap(String returnCode, String returnMsg, Map<String, String> resultMap) {
        resultMap.put("return_code", returnCode);
        resultMap.put("return_msg", returnMsg);
    }

    private static Map<String, Object> getMapFromXML(String xmlString) throws ParserConfigurationException, IOException, SAXException {
        //这里用Dom的方式解析回包的最主要目的是防止API新增回包字段
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // 新增安全参数，防止XML外部实体注入漏洞(XML External Entity Injection，简称 XXE)
        // https://pay.weixin.qq.com/wiki/doc/api/jsapi.php?chapter=23_5
        String FEATURE = null;
        try {
            // This is the PRIMARY defense. If DTDs (doctypes) are disallowed, almost all XML entity attacks are prevented
            // Xerces 2 only - http://xerces.apache.org/xerces2-j/features.html#disallow-doctype-decl

            FEATURE = "http://apache.org/xml/features/disallow-doctype-decl";
            factory.setFeature(FEATURE, true);

            // If you can't completely disable DTDs, then at least do the following:
            // Xerces 1 - http://xerces.apache.org/xerces-j/features.html#external-general-entities
            // Xerces 2 - http://xerces.apache.org/xerces2-j/features.html#external-general-entities
            // JDK7+ - http://xml.org/sax/features/external-general-entities
            FEATURE = "http://xml.org/sax/features/external-general-entities";
            factory.setFeature(FEATURE, false);
            // Xerces 1 - http://xerces.apache.org/xerces-j/features.html#external-parameter-entities
            // Xerces 2 - http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities

            // JDK7+ - http://xml.org/sax/features/external-parameter-entities
            FEATURE = "http://xml.org/sax/features/external-parameter-entities";
            factory.setFeature(FEATURE, false);

            // Disable external DTDs as well
            FEATURE = "http://apache.org/xml/features/nonvalidating/load-external-dtd";
            factory.setFeature(FEATURE, false);

            // and these as well, per Timothy Morgan's 2014 paper: "XML Schema, DTD, and Entity Attacks"
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            // And, per Timothy Morgan: "If for some reason support for inline DOCTYPEs are a requirement, then
            // ensure the entity settings are disabled (as shown above) and beware that SSRF attacks
            // (http://cwe.mitre.org/data/definitions/918.html) and denial
            // of service attacks (such as billion laughs or decompression bombs via "jar:") are a risk."

            // remaining parser logic
        } catch (ParserConfigurationException e) {
            // This should catch a failed setFeature feature
            log.info("ParserConfigurationException was thrown. The feature '" +
                    FEATURE + "' is probably not supported by your XML processor.");
        } catch (Exception e) {
            // XXE that points to a file that doesn't exist
            log.error("IOException occurred, XXE may still possible: " + e.getMessage());
        }


        DocumentBuilder builder = factory.newDocumentBuilder();
        InputStream is = getStringStream(xmlString);
        Document document = builder.parse(is);

        //获取到document里面的全部结点
        NodeList allNodes = document.getFirstChild().getChildNodes();
        Node node;
        Map<String, Object> map = new HashMap<String, Object>();
        int i = 0;
        while (i < allNodes.getLength()) {
            node = allNodes.item(i);
            if (node instanceof Element) {
                map.put(node.getNodeName(), node.getTextContent());
            }
            i++;
        }
        return map;
    }

    private boolean checkIsSignValidFromResponseString(String responseString) throws ParserConfigurationException, IOException, SAXException, IllegalAccessException {

        Map<String, Object> map = getMapFromXML(responseString);

        String signFromAPIResponse = map.get("sign").toString();
        if (Objects.equals(signFromAPIResponse, "") || signFromAPIResponse == null) {
            return false;
        }
        //清掉返回数据对象里面的Sign数据（不能把这个数据也加进去进行签名），然后用签名算法进行签名
        map.put("sign", "");
        //将API返回的数据根据用签名算法进行计算新的签名，用来跟API返回的签名进行比较
        String signForAPIResponse = getSign(map);

        return signForAPIResponse.equals(signFromAPIResponse);
    }

    private String getSign(Map<String, Object> map) {
        ArrayList<String> list = new ArrayList<String>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!"".equals(entry.getValue())) {
                list.add(entry.getKey() + "=" + entry.getValue() + "&");
            }
        }
        int size = list.size();
        String[] arrayToSort = list.toArray(new String[size]);
        Arrays.sort(arrayToSort, String.CASE_INSENSITIVE_ORDER);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            sb.append(arrayToSort[i]);
        }

        String bizSerial = map.get("out_trade_no").toString();
        String signKey;
        if (bizSerial.startsWith(WeChatImpl.WECHAT_MERCH_SERIAL_PRE)) {
            // 订单表
            signKey = weChatImpl.getWeChatSignKeyPaymentTrans(bizSerial);
        } else {
            signKey = weChatImpl.getWeChatSignKey(bizSerial);
        }

        String result = sb.toString();
        result += "key=" + signKey;
        result = md5Encode(result).toUpperCase();
        return result;
    }

    private static String md5Encode(String origin) {
        String resultString = null;
        try {
            resultString = origin;
            MessageDigest md = MessageDigest.getInstance("MD5");
            resultString = byteArrayToHexString(md.digest(resultString.getBytes()));
        } catch (Exception e) {
            log.warn("md5Encode error", e);
        }
        return resultString;
    }

    private static String byteArrayToHexString(byte[] b) {
        StringBuilder resultSb = new StringBuilder();
        for (byte aB : b) {
            resultSb.append(byteToHexString(aB));
        }
        return resultSb.toString();
    }

    private static String byteToHexString(byte b) {
        int n = b;
        if (n < 0) {
            n = 256 + n;
        }
        int d1 = n / 16;
        int d2 = n % 16;
        return HEX_DIGITS[d1] + HEX_DIGITS[d2];
    }

    private static InputStream getStringStream(String sInputString) {
        ByteArrayInputStream tInputStringStream = null;
        if (sInputString != null && !sInputString.trim().equals("")) {
            tInputStringStream = new ByteArrayInputStream(sInputString.getBytes());
        }
        return tInputStringStream;
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public String callbackUserpay(Map<String, String> resultMap) {

        String transSerial = resultMap.get("mhtOrderNo");
        String lockSerial = "PAYMENT:NOW_PAY:" + transSerial;

        try {
            distributedLock.lock(lockSerial);
            // 幂等判断
            if (isNowPayFinishedTrans(transSerial)) {
                log.info("支付宝回调请求重复.transSerial:{}", transSerial);
                return NOW_PAY_CALLBACK_RETURN;
            }

            return nowPayCallback(resultMap);
        } catch (Exception e) {
            log.error("支付宝回调异常. nowPayMerchSerial:{}", transSerial, e);
            throw e;
        } finally {
            distributedLock.unlock(lockSerial);
        }
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public String callbackUserpayPaymentTrans(Map<String, String> resultMap) {

        String merchSerial = resultMap.get("mhtOrderNo");
        String lockSerial = "PAYMENT:NOW_PAY:" + merchSerial;

        try {
            distributedLock.lock(lockSerial);
            // 幂等判断
            if (isNowPayFinishedTransPaymentTrans(merchSerial)) {
                log.info("支付宝回调请求重复.merchSerial:{}", merchSerial);
                return NOW_PAY_CALLBACK_RETURN;
            }

            return nowPayCallbackPaymentTrans(resultMap);
        } catch (Exception e) {
            log.error("支付宝回调异常. nowPayMerchSerial:{}", merchSerial, e);
            throw e;
        } finally {
            distributedLock.unlock(lockSerial);
        }
    }

    private String nowPayCallback(Map<String, String> resultMap) {
        String tradeStatus = resultMap.get("tradeStatus");

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;

        if (PaymentConstants.NOW_PAY_SYNC_SUCCESS.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.SUCCESS;
        } else if (PaymentConstants.NOW_PAY_SYNC_FAILED.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.FAILED;
        }

        TransLog transLog = new TransLog();
        transLog.setAmount(Integer.parseInt(resultMap.get("mhtOrderAmt")));
        JSONObject jsonObject = JSONObject.parseObject(resultMap.get("mhtReserved"));
        transLog.setBizCode(jsonObject.getString("bizCode"));

        SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
        try {
            transLog.setMerchDate(sf.parse(resultMap.get("mhtOrderStartTime")));
        } catch (ParseException e) {
            throw new CjjServerException(e);
        }
        transLog.setThirdPartyChannel(ThirdAppPayEnum.NowPay.toString());
        transLog.setTransSerial(resultMap.get("mhtOrderNo"));
        transLog.setThirdPartySerial(resultMap.get("nowPayOrderNo"));
        transLog.setUid(jsonObject.getString("uid"));
        transLog.setBizSerial(jsonObject.getString("bizSerial"));
        transLog.setTransType(TransType.USER_PAY.toString());
        transLog.setResult(transResultStatus.toString());
        sendPayStatMsg(ThirdAppPayEnum.NowPay.toString(), transLog, transResultStatus.toString());
        transLogMapper.updateByPrimaryKeySelective(transLog);

        return NOW_PAY_CALLBACK_RETURN;
    }

    private String nowPayCallbackPaymentTrans(Map<String, String> resultMap) {
        // 获取交易结果
        TransResult transResult = nowPayConvertTransResult(resultMap);

        String merchSerial = resultMap.get("mhtOrderNo");
        // 更新数据表中交易信息
        updatePaymentTrans(transResult, ThirdPartyChannel.NowPay, merchSerial);
        updateTransLog(transResult, ThirdPartyChannel.NowPay, merchSerial);

        // 发送交易结果消息
        Optional<PaymentTransInfo> oneByThirdPartyMerchSerial = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, cn.caijiajia.payment.common.constant.TransType.USER_PAY, ThirdPartyChannel.NowPay);
        sendPayStatMsgPaymentTrans(ThirdAppPayEnum.NowPay.toString(), oneByThirdPartyMerchSerial.get(), transResult.getResult().name());

        return NOW_PAY_CALLBACK_RETURN;
    }

    private TransResult nowPayConvertTransResult(Map<String, String> resultMap) {
        TransResult transResult = new TransResult();

        transResult.setThirdPartySerial(resultMap.get("nowPayOrderNo"));
        transResult.setAmount(Integer.parseInt(resultMap.get("mhtOrderAmt")));
        String tradeStatus = resultMap.get("tradeStatus");
        Date mhtOrderStartTime;
        try {
            SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
            mhtOrderStartTime = sf.parse(resultMap.get("mhtOrderStartTime"));
            transResult.setOrderStartTime(mhtOrderStartTime);
        } catch (ParseException e) {
            throw new CjjServerException(e);
        }

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        if (PaymentConstants.NOW_PAY_SYNC_SUCCESS.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.SUCCESS;
        } else if (PaymentConstants.NOW_PAY_SYNC_FAILED.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.FAILED;
        } else {
            // 自己配置的unknown置失败时间不能小于支付时订单时效时间
            Map<String, Integer> channelTradeUnknownHoldTime = paymentConfigs.getChannelTradeUnknownHoldTime();
            Integer nowPayUnknownHoldConfigHour = channelTradeUnknownHoldTime.get(ThirdPartyChannel.NowPay.name());
            int nowPayUnknownHoldHour = (nowPayUnknownHoldConfigHour * 60 * 60) >= paymentConfigs.getNowPayTimeout() ? (nowPayUnknownHoldConfigHour  * 60 * 60) : paymentConfigs.getNowPayTimeout();
            if (TimeUtils.overtimeBySecond(mhtOrderStartTime, nowPayUnknownHoldHour)) {
                // 超过支付时间
                transResultStatus = TransResultStatus.FAILED;
            }
        }
        transResult.setResult(transResultStatus);

        return transResult;
    }

    private TransResult weChatConvertTransResult(Map<String, Object> weXinResult) {
        TransResult transResult = new TransResult();

        TransResultStatus transResultStatus;
        if (weXinResult.get("result_code").equals("FAIL")) {
            transResultStatus = TransResultStatus.FAILED;
            transResult.setMessage(weXinResult.get("err_code_des").toString());
        } else {
            transResultStatus = TransResultStatus.SUCCESS;
            transResult.setThirdPartySerial(weXinResult.get("transaction_id").toString());
            transResult.setMerchSerial(weXinResult.get("out_trade_no").toString());
            transResult.setAmount(Integer.valueOf(weXinResult.get("total_fee").toString()));
            transResult.setCertificateNo(weXinResult.get("openid").toString());
            transResult.setCertificateType(CertificateType.WECHAT_OPENID);
        }
        transResult.setResult(transResultStatus);

        return transResult;
    }

    private void updatePaymentTrans(TransResult transResult, ThirdPartyChannel thirdPartyChannel, String merchSerial) {
        PaymentTrans paymentTransRecord = new PaymentTrans();
        paymentTransRecord.setAmount(transResult.getAmount().longValue());
        paymentTransRecord.setThirdPartyMerchDay(transResult.getOrderStartTime());
        paymentTransRecord.setThirdPartySerial(transResult.getThirdPartySerial());
        paymentTransRecord.setResult(transResult.getResult().name());
        if (!StringUtils.isBlank(transResult.getCertificateNo())) {
            paymentTransRecord.setCertificateNo(transResult.getCertificateNo());
        }
        if (transResult.getCertificateType() != null) {
            paymentTransRecord.setCertificateType(transResult.getCertificateType().name());
        }

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andThirdPartyMerchSerialEqualTo(merchSerial)
                .andTransTypeEqualTo(TransType.USER_PAY.name())
                .andResultEqualTo(TransResultStatus.UNKNOWN.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name());

        paymentTransMapper.updateByExampleSelective(paymentTransRecord, example);
    }

    private void updateTransLog(TransResult transResult, ThirdPartyChannel thirdPartyChannel, String merchSerial) {
        TransLog transLogRecord = new TransLog();
        // 商户订单实付金额
        transLogRecord.setAmount(transResult.getAmount());
        transLogRecord.setMerchDate(transResult.getOrderStartTime());
        transLogRecord.setThirdPartySerial(transResult.getThirdPartySerial());
        transLogRecord.setResult(transResult.getResult().name());
        if (!StringUtils.isBlank(transResult.getCertificateNo())) {
            transLogRecord.setCertificateNo(transResult.getCertificateNo());
        }
        if (transResult.getCertificateType() != null) {
            transLogRecord.setCertificateType(transResult.getCertificateType().name());
        }

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andMerchSerialEqualTo(merchSerial)
                .andTransTypeEqualTo(TransType.USER_PAY.name())
                .andResultEqualTo(TransResultStatus.UNKNOWN.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name());

        transLogMapper.updateByExampleSelective(transLogRecord, example);
    }

    private boolean isNowPayFinishedTrans(String transSerial) {
        Preconditions.checkNotNull(transSerial);
        TransLog transLog = transLogMapper.selectByPrimaryKey(transSerial);
        if (transLog != null && TRANS_FINISHED_STATUS_SET.contains(transLog.getResult())) {
            return true;
        }
        return false;
    }

    private boolean isNowPayFinishedTransPaymentTrans(String merchSerial) {
        Preconditions.checkNotNull(merchSerial);

        Optional<PaymentTransInfo> paymentTransInfoOpt = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, cn.caijiajia.payment.common.constant.TransType.USER_PAY, ThirdPartyChannel.NowPay);

        if (paymentTransInfoOpt.isPresent()
                && TRANS_FINISHED_STATUS_SET.contains(paymentTransInfoOpt.get().getResult())) {
            return true;
        }
        return false;
    }

    private void sendPayStatMsg(String appPayChannel, TransLog transLog, String transResult) {
        AppPayCallback msgParam = new AppPayCallback();
        msgParam.setBizSerial(transLog.getBizSerial());
        msgParam.setTransResult(transResult);
        AppPayCallback.PayPassBack payPassBack = new AppPayCallback.PayPassBack();
        payPassBack.setBizCode(transLog.getBizCode());
        payPassBack.setUid(transLog.getUid());
        payPassBack.setAmount(transLog.getAmount());
        payPassBack.setAppPayChannel(appPayChannel);
        payPassBack.setSubAppPayChannel(getSubChannel(transLog));
        setOtherPassBackParam(transLog, payPassBack);
        msgParam.setPayPassBack(payPassBack);
        // 获取支付交易的流水号
        msgParam.setTransSerial(transLog.getTransSerial());

        paymentProducer.sendAppPayCallback(msgParam);
    }

    private void sendPayStatMsgPaymentTrans(String appPayChannel, PaymentTransInfo paymentTrans, String transResult) {
        TransLog transLog = transLogService.getTransLog(paymentTrans.getBizSerial(), ThirdPartyChannel.valueOf(paymentTrans.getThirdPartyChannel()), TransType.valueOf(paymentTrans.getTransType()));
        sendPayStatMsg(appPayChannel, transLog, transResult);
    }

    /**
     * WeChat：1432244702商户号规则－WeChat;其它商户号规则－WeChat_商户号.
     *
     * @param transLog
     * @return
     */
    private String getSubChannel(TransLog transLog) {
        String subAppPayChannel = null;
        if (ThirdAppPayEnum.WeChat.toString().equals(transLog.getThirdPartyChannel())) {
            if (SHUHE_WECHAT_MERCHANT_ID.equals(transLog.getMerchId())) {
                subAppPayChannel = WE_CHAT_PAY_CHANNEL;
            } else {
                subAppPayChannel = WE_CHAT_PAY_CHANNEL + "_" + transLog.getMerchId();
            }
        }

        return subAppPayChannel;
    }

    /**
     * WeChat：1432244702商户号规则－WeChat;其它商户号规则－WeChat_商户号.
     *
     * @param thirdPartyChannel 渠道
     * @param thirdPartyMerchId 商户号
     * @return 渠道编码
     */
    private String getSubChannel(String thirdPartyChannel, String thirdPartyMerchId) {
        String subAppPayChannel = null;
        if (ThirdAppPayEnum.WeChat.toString().equals(thirdPartyChannel)) {
            if (SHUHE_WECHAT_MERCHANT_ID.equals(thirdPartyMerchId)) {
                subAppPayChannel = WE_CHAT_PAY_CHANNEL;
            } else {
                subAppPayChannel = WE_CHAT_PAY_CHANNEL + "_" + thirdPartyMerchId;
            }
        }

        if (ThirdPartyChannel.WEIXINPAY.name().equals(thirdPartyChannel)) {
            subAppPayChannel = ThirdPartyChannel.WEIXINPAY.name();
        }

        if (ThirdPartyChannel.WEIXINSMBPAY.name().equals(thirdPartyChannel)) {
            subAppPayChannel = ThirdPartyChannel.WEIXINSMBPAY.name();
        }

        return subAppPayChannel;
    }

    private void setOtherPassBackParam(TransLog transLog, AppPayCallback.PayPassBack payPassBack) {
        TransLogExtend stagePlanNoListExtend = transLogService.getTransLogExtend(transLog, TransLogsExtendKey.KEY_PLAN_LIST);
        payPassBack.setStagePlanList(null == stagePlanNoListExtend ? null : stagePlanNoListExtend.getValue());
    }

    public TransResult appPayRefund(AppPayRefundForm form) {
        TransResult transResult = new TransResult();
        Optional<TransLog> transLogOpt = getTransLog(form.getOriginBizSerial());
        if (!transLogOpt.isPresent()) {
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setMessage(ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_MSG);
            transResult.setBizSerial(form.getBizSerial());
            return transResult;
        }
        TransLog transLog = transLogOpt.get();

        if (!StringUtils.isBlank(transLog.getMerchSerial())) {
            // 走订单表退款逻辑
            log.info("AppPayService appPayRefund bizSerial={}, merchSerial={}", transLog.getBizSerial(), transLog.getMerchSerial());

            TransResult transResultPaymentTrans = appPayRefundPaymentTrans(form);
            transResultPaymentTrans.setBizSerial(form.getBizSerial());
            return transResultPaymentTrans;
        }

        // todo-gzz: 后续根据此日志判断是否还有新请求进来 + 退款只支持退90天的正向交易
        log.info(BIZ_LOG_PRE + " AppPayService appPayRefund bizSerial={}, merchSerial={}", transLog.getBizSerial(), transLog.getMerchSerial());

        String refundTransSerial = saveRefundLog(form, transLog);
        ThirdAppPay thirdAppPay = getThirdAppPay(transLog.getThirdPartyChannel());
        TransResultStatus status = thirdAppPay.refund(transLog.getTransSerial(), form.getAmount(),
                form.getReason(), refundTransSerial, transLog.getMerchDate());
        transResult.setResult(status);
        transResult.setBizSerial(form.getBizSerial());
        return transResult;
    }

    public TransResult appPayRefundPaymentTrans(AppPayRefundForm form) {
        // 判断正向交易是否存在
        TransResult transResult = new TransResult();
        Optional<PaymentTrans> orgPaymentTransOpt = paymentTransRepository.getByBizSerial(form.getOriginBizSerial(), TransResultStatus.SUCCESS, cn.caijiajia.payment.common.constant.TransType.USER_PAY);
        if (!orgPaymentTransOpt.isPresent()) {
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setMessage(ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_MSG);
            return transResult;
        }

        // 落退款交易数据
        PaymentTrans orgPaymentTrans = orgPaymentTransOpt.get();
        PaymentTransInfo refundPaymentTrans = saveRefundTrans(form, orgPaymentTrans);

        // 发送退款申请
        ThirdAppPay thirdAppPay = getThirdAppPay(orgPaymentTrans.getThirdPartyChannel());
        AppPayTransResult nowPayTransResult = thirdAppPay.refundV2(orgPaymentTrans.getThirdPartyMerchSerial(), form.getAmount(),
                form.getReason(), refundPaymentTrans.getThirdPartyMerchSerial(), orgPaymentTrans.getThirdPartyMerchDay());

        transResult = convertAppSyncResult(nowPayTransResult);
        if (PayUtils.isFinalStatus(transResult.getResult())) {
            // 终态,更新交易结果
            paymentTransService.updateUnknownTransResult(ThirdPartyChannel.valueOf(refundPaymentTrans.getThirdPartyChannel()), refundPaymentTrans.getOrderNo(), transResult);
        }

        return transResult;
    }

    public Optional<TransLog> getTransLog(String originBizSerial) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andBizSerialEqualTo(originBizSerial)
                .andTransTypeEqualTo(TransType.USER_PAY.toString())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            return Optional.empty();
        }
        return Optional.ofNullable(transLogs.get(0));
    }

    /**
     * 目前只给支付宝退款调用
     *
     * @param transLog
     * @return
     */
    private String saveRefundLog(AppPayRefundForm form, TransLog transLog) {
        TransLog refundTransLog = new TransLog();
        // 内部调用方退款流水号
        refundTransLog.setMerchSerial(form.getBizSerial());
        refundTransLog.setAmount(Integer.valueOf(form.getAmount()));
        refundTransLog.setBizSerial(transLog.getTransSerial());
        refundTransLog.setMerchDate(new Date());
        refundTransLog.setResult(TransResultStatus.UNKNOWN.toString());
        refundTransLog.setThirdPartyChannel(transLog.getThirdPartyChannel());
        String transSerial = UUID.randomUUID().toString();
        refundTransLog.setTransSerial(transSerial);
        refundTransLog.setTransType(TransType.MERCH_PAY.toString());
        refundTransLog.setUid(transLog.getUid());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            refundTransLog.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        transLogMapper.insertSelective(refundTransLog);
        return transSerial;
    }

    /**
     * 目前只给支付宝退款调用
     *
     * @param form
     * @param orgPaymentTrans
     * @return
     */
    public PaymentTransInfo saveRefundTrans(AppPayRefundForm form, PaymentTrans orgPaymentTrans) {

        // insert refund payment_trans
        String orderNo = paymentSequenceService.getPaymentTransSerialNo();
        Date merchDay = new Date();
        orgPaymentTrans.setThirdPartyMerchDay(merchDay);
        // insert refund payment_trans
        PaymentTransInfo refundPaymentTrans = saveRefundPaymentTrans(form, orderNo, orgPaymentTrans);

        // insert refund trans_log
        saveRefundTransLog(form, orgPaymentTrans, orderNo, refundPaymentTrans.getThirdPartyMerchSerial());

        return refundPaymentTrans;
    }

    private PaymentTransInfo saveRefundPaymentTrans(AppPayRefundForm form, String orderNo, PaymentTrans orgPaymentTrans) {
        PaymentTransInfo refundPaymentTrans = new PaymentTransInfo();
        refundPaymentTrans.setOrderNo(orderNo);
        // 流水号
        refundPaymentTrans.setBizSerial(form.getBizSerial());
        // 交易类型为代付
        refundPaymentTrans.setTransType(TransType.MERCH_PAY.name());
        // 退款申请时和支付机构交互流水号
        String refundMerchSerial = StringUtils.join(REFUND_MERCH_SERIAL_PRE, orgPaymentTrans.getThirdPartyMerchSerial(), REFUND_MERCH_SERIAL_DELIMITER, orderNo);
        refundPaymentTrans.setThirdPartyMerchSerial(refundMerchSerial);

        refundPaymentTrans.setUid(orgPaymentTrans.getUid());
        refundPaymentTrans.setThirdPartyMerchDay(orgPaymentTrans.getThirdPartyMerchDay());
        refundPaymentTrans.setThirdPartyChannel(orgPaymentTrans.getThirdPartyChannel());
        refundPaymentTrans.setAmount(Long.valueOf(form.getAmount()));
        refundPaymentTrans.setResult(TransResultStatus.UNKNOWN.toString());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            refundPaymentTrans.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        refundPaymentTrans.setBizCode(PaymentConstants.REFUND_BIZ_CODE);

        paymentTransRepository.insert(refundPaymentTrans, TransType.MERCH_PAY, AsyncFlag.SYNC);
        return refundPaymentTrans;
    }

    private void saveRefundTransLog(AppPayRefundForm form, PaymentTrans orgPaymentTrans, String orderNo, String refundMerchSerial) {
        TransLog refundTransLog = new TransLog();
        refundTransLog.setOrderNo(orderNo);
        refundTransLog.setBizSerial(form.getBizSerial());
        refundTransLog.setMerchSerial(refundMerchSerial);
        refundTransLog.setTransType(TransType.MERCH_PAY.toString());
        String transSerial = UUID.randomUUID().toString();
        refundTransLog.setTransSerial(transSerial);

        refundTransLog.setUid(orgPaymentTrans.getUid());
        refundTransLog.setMerchDate(orgPaymentTrans.getThirdPartyMerchDay());
        refundTransLog.setThirdPartyChannel(orgPaymentTrans.getThirdPartyChannel());
        refundTransLog.setAmount(Integer.valueOf(form.getAmount()));
        refundTransLog.setResult(TransResultStatus.UNKNOWN.toString());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            refundTransLog.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        refundTransLog.setBizCode(PaymentConstants.REFUND_BIZ_CODE);

        transLogMapper.insertSelective(refundTransLog);
    }

    public Map<String, String> getPayParams(ThirdPayParamsForm form) {
        handleFormFieldValue(form);

        if (TransType.USER_PAY.equals(form.getTransTypeEnum())) {
            // 针对代扣的参数检查
            checkThirdPayParamsForm(form);
        }
        String thirdPayType = form.getThirdPayType();
        // 调用策略获取具体的支付渠道 目前只有微信需要走这个逻辑
        List<String> payChannelConfig = paymentConfigs.getBizSysChannelConfig();
        if (payChannelConfig.contains(thirdPayType)) {
            thirdPayType = getThirdAppPayFromBizSys(form);
        }
        ThirdAppPay thirdAppPay = getThirdAppPay(thirdPayType);
        form.setOutTradeNo(thirdAppPay.buildOutTradeNoPaymentTrans(form));

        return thirdAppPay.getPayParams(form);
    }

    /**
     * 获取代扣的支付渠道
     *
     * @param form 原始参数
     * @return 支付渠道
     */
    public String getThirdAppPayFromBizSys(ThirdPayParamsForm form) {
        try {
            PayChannelRouterInput input = new PayChannelRouterInput();
            JSONObject jsonObject = JSON.parseObject(form.getPassbackParams());
            input.setUid(jsonObject.getString("uid"));
            input.setBizCode(form.getBizCode());
            // 传WECHAT_API，标识当前的请求渠道
            input.setDesignatedChannel(WXPAY_API);
            // 获取请求方式
            // 用于区分App => 还呗: hb 、还享花: hb_pay、还享借: hb_cash、分众专享：hb_fzzx、禾享贷：hb_zhxloan、还呗小程序: weapp、禾享贷小程序：weapp_zhxloan、还享借小程序: weapp_cash、微信公众号: wechat
            String requestChannel = ParameterThreadLocal.getRequestChannel();
            input.setRequestChannel(requestChannel);

            PayChannelRouterOutput output = decisionServiceFactory.getPayChannelRouterDecisionService().execute(input);
            // 可用渠道
            String availableChannels = output.getAvailableChannels();
            ThirdAppPayEnum byValue = ThirdAppPayEnum.getByValue(availableChannels);
            if(StringUtils.isNotBlank(availableChannels) && byValue != null){
                return byValue.name();
            }
        } catch (Exception e) {
            log.warn("调用策略获取支付渠道失败");
        }
        return form.getThirdPayType();
    }


    public Map<String, String> getPayParamsV2(ThirdPayParamsForm form) {
        handleFormFieldValue(form);
        checkThirdPayParamsForm(form);
        ThirdAppPay thirdAppPay = getThirdAppPay(form.getThirdPayType());

        form.setOutTradeNo(thirdAppPay.buildOutTradeNoPaymentTransV2(form));

        return thirdAppPay.getPayParamsCGV2(form);
    }

    private void checkThirdPayParamsForm(ThirdPayParamsForm form) {
        Double amount = NumberUtils.createDouble(form.getTotalAmount());
        if (amount == null || amount < 0.01) {
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.GET_WECHAT_PARAM_REQUEST_AMOUNT_ERROR, JSON.toJSONString(form));
        }
        legacyFunctions.checkTransDetail(form.getTransDetail());
    }

    private void handleFormFieldValue(ThirdPayParamsForm form) {
        if (StringUtils.isBlank(form.getClientIp()) || CLIENT_IP_EMPTY.equals(form.getClientIp())) {
            form.setClientIp(ParameterThreadLocal.getRemoteAddr());
        }

        if (form.getTransTypeEnum() == null) {
            // 默认为
            form.setTransTypeEnum(TransType.USER_PAY);
        }
    }

    public ThirdAppPay getThirdAppPay(String thirdPayType) {
        ThirdAppPayEnum thirdAppPayEnum = ThirdAppPayEnum.valueOf(thirdPayType);
        return (ThirdAppPay) applicationContext.getBean(thirdAppPayEnum.getName());
    }

    public TransResult syncRefund(AppPayRefundForm form) {
        String bizSerial = form.getBizSerial();

        ObjectCheckUtils.requireNotNull(bizSerial, ErrorRspCodeEnum.BIZ_SERIAL_NOT_FOUND);

        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());

        List<TransLog> originalTransLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(originalTransLogs)) {
            throw new CjjClientException(ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_CODE,
                    ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_MSG, bizSerial);
        }

        TransLog originalTransLog = originalTransLogs.get(0);

        String orgMerchSerial = originalTransLog.getMerchSerial();
        if (!StringUtils.isBlank(orgMerchSerial)) {
            // 订单表退款交易
            log.info(ReadOldTableDataStatisticsLog.BIZ_PT_LOG + "AppPayService syncRefund orgMerchSerial={}", orgMerchSerial);
            TransResult transResult = syncRefundPaymentTrans(form);
            return transResult;
        }

        // todo-gzz: 后续根据此日志判断是否需要请求进来
        log.info(ReadOldTableDataStatisticsLog.OLD_BIZ_LOG_PRE + "AppPayService syncRefund orgMerchSerial={}", orgMerchSerial);

        example.clear();
        example.createCriteria()
                .andBizSerialEqualTo(originalTransLog.getTransSerial());
        example.setOrderByClause("updated_at desc");

        List<TransLog> transLogs = transLogMapper.selectByExample(example);

        TransResult transResult = new TransResult();
        if (transLogs.size() == 0) {
            transResult.setCode(ErrorResponseConstants.NO_TRANS_RECORD_CODE);
            transResult.setMessage(ErrorResponseConstants.NO_TRANS_RECORD_MSG);
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setBizSerial(bizSerial);
            return transResult;
        }

        TransLog transLog = transLogs.get(0);

        ThirdAppPay thirdAppPay = getThirdAppPay(transLog.getThirdPartyChannel());

        AppPayTransResult appPayTransResult = thirdAppPay.syncTrans(transLog);
        TransResultStatus transResultStatus = appPayTransResult.getTransResultStatus();
        transResult.setResult(transResultStatus);
        transResult.setMessage(appPayTransResult.getMessage());
        if (!TransResultStatus.UNKNOWN.equals(transResultStatus)) {
            TransLog updateTransLog = new TransLog();
            updateTransLog.setTransSerial(transLog.getTransSerial());
            updateTransLog.setResult(transResultStatus.toString());
            updateTransLog.setMessage(appPayTransResult.getMessage());
            updateTransLog.setThirdPartySerial(appPayTransResult.getThirdPartySerial());
            transLogMapper.updateByPrimaryKeySelective(updateTransLog);
        }
        transResult.setBizSerial(transLog.getBizSerial());
        return transResult;
    }

    public TransResult syncUserPayPaymentTrans(PaymentTrans paymentTrans) {
        // 同步交易结果
        ThirdAppPay thirdAppPay = getThirdAppPay(paymentTrans.getThirdPartyChannel());
        TransResult transResult = thirdAppPay.syncPaymentTrans(paymentTrans);

        if (PayUtils.isFinalStatus(transResult.getResult())) {
            // 终态，更新交易结果
            paymentTransService.updateUnknownTransResult(ThirdPartyChannel.valueOf(paymentTrans.getThirdPartyChannel()), paymentTrans.getOrderNo(), transResult);
            sendPayStatMsgPaymentTrans(paymentTrans.getThirdPartyChannel(), mapToPaymentTransBo(paymentTrans), transResult.getResult().name());
        }

        return transResult;
    }

    /**
     * 订单表同步退款结果
     *
     * @param form
     * @return
     */
    public TransResult syncRefundPaymentTrans(AppPayRefundForm form) {
        // 支付交易时交易流水号
        String orgBizSerial = form.getBizSerial();
        Optional<PaymentTrans> orgPaymentTransOpt = paymentTransRepository.getByBizSerial(orgBizSerial, TransResultStatus.SUCCESS, cn.caijiajia.payment.common.constant.TransType.USER_PAY);
        if (!orgPaymentTransOpt.isPresent()) {
            throw new CjjClientException(ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_CODE,
                    ErrorResponseConstants.APP_PAY_BIZ_SERIAL_ERROR_MSG, orgBizSerial);
        }

        PaymentTrans orgPaymentTrans = orgPaymentTransOpt.get();
        // 退款merchSerial
        String refundMerchSerial = StringUtils.join(REFUND_MERCH_SERIAL_PRE, orgPaymentTrans.getThirdPartyMerchSerial(), REFUND_MERCH_SERIAL_DELIMITER);
        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andThirdPartyMerchSerialLike(refundMerchSerial + "%")
                .andTransTypeEqualTo(TransType.MERCH_PAY.name())
                .andThirdPartyChannelEqualTo(orgPaymentTrans.getThirdPartyChannel());
        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);

        TransResult transResult = new TransResult();
        if (CollectionUtils.isEmpty(paymentTrans)) {
            // 无退款申请记录
            transResult.setCode(ErrorResponseConstants.NO_TRANS_RECORD_CODE);
            transResult.setMessage(ErrorResponseConstants.NO_TRANS_RECORD_MSG);
            transResult.setResult(TransResultStatus.FAILED);
            return transResult;
        }

        PaymentTransInfo paymentTransInfo = mapToPaymentTransBo(paymentTrans.get(0));
        transResult.setResult(Enum.valueOf(TransResultStatus.class, paymentTransInfo.getResult()));
        transResult.setMessage(paymentTransInfo.getThirdPartyMessage());
        transResult.setBizSerial(paymentTransInfo.getBizSerial());
        return transResult;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 是否是APP上的密码支付，目前只包括NowPay
     *
     * @param channel
     * @return
     */
    public boolean isAppPayChannel(String channel) {
        return APP_PAY_CHANNELS.contains(channel);
    }

    /**
     * 密码支付方式的交易信息
     *
     * @param paymentTrans
     * @return
     */
    public AppPayTransResp getAppPayInfo(PaymentTrans paymentTrans) {
        String payChannel = paymentTrans.getThirdPartyChannel();
        if (isAppPayChannel(payChannel)) {
            return AppPayTransResp.builder()
                    .uid(paymentTrans.getUid())
                    .amount(paymentTrans.getAmount().intValue())
                    .bizSerial(paymentTrans.getBizSerial())
                    .thirdPartyChannel(paymentTrans.getThirdPartyChannel())
                    .subAppPayChannel(getSubChannel(paymentTrans.getThirdPartyChannel(), paymentTrans.getThirdPartyMerchId()))
                    .transSerial(String.valueOf(paymentTrans.getOrderNo()))
                    .thirdPartySerial(paymentTrans.getThirdPartySerial())
                    .build();
        }

        return null;
    }

    /**
     * 密码支付方式的交易信息
     *
     * @param paymentTrans 交易信息
     * @return 交易信息
     */
    public AppPayTransResp getAppPayInfo(PaymentTransInfo paymentTrans) {
        String payChannel = paymentTrans.getThirdPartyChannel();
        if (isAppPayChannel(payChannel)) {
            return AppPayTransResp.builder()
                    .uid(paymentTrans.getUid())
                    .amount(paymentTrans.getAmount().intValue())
                    .bizSerial(paymentTrans.getBizSerial())
                    .thirdPartyChannel(paymentTrans.getThirdPartyChannel())
                    .subAppPayChannel(getSubChannel(paymentTrans.getThirdPartyChannel(), paymentTrans.getThirdPartyMerchId()))
                    .transSerial(String.valueOf(paymentTrans.getOrderNo()))
                    .thirdPartySerial(paymentTrans.getThirdPartySerial())
                    .build();
        }

        return null;
    }

    private TransResult convertAppSyncResult(AppPayTransResult appPayTransResult) {
        TransResult transResult = new TransResult();
        BeanUtils.copyProperties(appPayTransResult, transResult);
        transResult.setResult(appPayTransResult.getTransResultStatus());
        return transResult;
    }

    public PaymentTransInfo mapToPaymentTransBo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTrans, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));
        return paymentTransBo;
    }
}
