package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.difference.tcfq.constants.ActionCode;
import cn.caijiajia.channelcore.difference.tcfq.constants.ResCode;
import cn.caijiajia.channelcore.difference.tcfq.constants.TcfqCommonConstant;
import cn.caijiajia.channelcore.difference.tcfq.entity.TcfqRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.TcfqRequestHeader;
import cn.caijiajia.channelcore.difference.tcfq.entity.TcfqRequestWrapper;
import cn.caijiajia.channelcore.difference.tcfq.utils.SecretTools;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;


/**
 * <pre>
 * 甜橙分期出参加密处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Slf4j
@Service
public class TcfqCryptRequestServiceImpl implements ICryptRequestService, CryptServiceUtils {

    @Autowired
    private ConfigsUtil configsUtil;
    @Override
    public String channel() {
        return SystemChannel.TCFQ.getChannel();
    }

    /**
     * 请求解密
     *
     * @param requestBody
     * @return
     */
    @Override
    public String decrypt(String requestBody) {
        try {
            RequestWrapper requestWrapper = JSONUtil.toBean(requestBody, RequestWrapper.class);
            final String bizContent = requestWrapper.getBizContent();
            final JSONObject channelParam = configsUtil.getChannelParam(SystemChannel.TCFQ.getChannel());
            PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_KEY), () -> new ServiceException("merchantKey is null"));
            String params = SecretTools.getDesString(bizContent.getBytes(StandardCharsets.UTF_8), channelParam.getString(TcfqCommonConstant.MERCHANT_KEY));
            // openId处理
            if (StringUtils.isNotBlank(params) && StringUtils.isNotBlank(requestWrapper.getUserId())) {
                cn.hutool.json.JSONObject paramsObj = JSONUtil.parseObj(params);
                paramsObj.putOpt(CommonConsts.OPEN_ID_PARAM, requestWrapper.getUserId());
                params = JSONUtil.toJsonStr(paramsObj);
            }
            requestWrapper.setBizContent(params);
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshRequest(requestWrapper);
            return requestWrapper.getBizContent();
        } catch (Exception e) {
            log.error("tcfq decrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg(ResCode.DECRPT_ERROR.getMsg())
                    .build());
        }
    }

    @Override
    public String encrypt(String respBody) {
        try {
            log.info("甜橙分期响应明文: {}", respBody);
            ResponseWrapper responseWrapper = JSONUtil.toBean(respBody, ResponseWrapper.class);
            final String bizContent = responseWrapper.getBizContent();
            final JSONObject channelParam = configsUtil.getChannelParam(SystemChannel.TCFQ.getChannel());
            PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_KEY), () -> new ServiceException("merchantKey is null"));
            if (StringUtils.isNotBlank(bizContent)) {
                String params = SecretTools.getEncString(bizContent.getBytes(StandardCharsets.UTF_8), channelParam.getString(TcfqCommonConstant.MERCHANT_KEY));
                responseWrapper.setBizContent(params);
            }
            return JSONUtil.toJsonStr(responseWrapper);
        } catch (Exception e) {
            log.error("tcfq encrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg(ResCode.ENCRPT_ERROR.getMsg())
                    .build());
        }
    }

    @Override
    public Response encrypt(Response response) {
        return null;
    }

    @Override
    public Request decrypt(Request request) {
        return null;
    }

    @Override
    public Request notificationEncrypt(String channel, Request request) {
        try {
            HttpReqContextLocal.creation();
            Object activityCode = HttpReqContextLocal.getArgs().get(TcfqCommonConstant.ACTIVITY_CODE);
            PreconditionUtil.checkArgument(activityCode != null, () -> new ServiceException("activityCode is null"));
            final JSONObject channelParam = configsUtil.getChannelParam(channel);
            PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_KEY), () -> new ServiceException("merchantKey is null"));
            String body = SecretTools.getEncString(JSONUtil.toJsonStr(request).getBytes(StandardCharsets.UTF_8), channelParam.getString(TcfqCommonConstant.MERCHANT_KEY));
            return this.buildRequestWrapper(String.valueOf(activityCode), body);
        } catch (Exception e) {
            log.error("tcfq notificationEncrypt error", e);
            throw new TerminationException(e, this.getResponseWrapper(ResCode.ENCRPT_ERROR));
        }
    }

    @Override
    public String notificationDecrypt(String channel, String responseString) {
        try {
            TcfqRequestWrapper requestWrapper = JSONUtil.toBean(responseString, TcfqRequestWrapper.class);
            final String body = requestWrapper.getSspPay().getBody();
            final JSONObject channelParam = configsUtil.getChannelParam(channel);
            PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_KEY), () -> new ServiceException("merchantKey is null"));
            return SecretTools.getDesString(body.getBytes(StandardCharsets.UTF_8), channelParam.getString(TcfqCommonConstant.MERCHANT_KEY));
        } catch (Exception e) {
            log.error("tcfq notificationDecrypt error", e);
            throw new TerminationException(e, this.getResponseWrapper(ResCode.DECRPT_ERROR));
        }
    }

    @Override
    public String setGrouplingValue() {
        return SystemChannel.TCFQ.getChannel();
    }

    private TcfqRequestWrapper getResponseWrapper(ResCode resCode) {
        try {
            TcfqRequestWrapper requestWrapper = new TcfqRequestWrapper();
            HttpReqContextLocal.creation();
            final HashMap<String, Object> arguments = HttpReqContextLocal.get().getArguments();
            if (arguments.containsKey(TcfqCommonConstant.REQUEST_BODY)) {
                String requestBody = (String) arguments.get(TcfqCommonConstant.REQUEST_BODY);
                requestWrapper = JSONUtil.toBean(requestBody, TcfqRequestWrapper.class);
            }
            this.fillResponseWrapper(requestWrapper, resCode);
            return requestWrapper;
        } catch (Exception e) {
            log.error("getRequestWrapper error", e);
            return systemError();
        }
    }

    private TcfqRequestWrapper systemError() {
        TcfqRequestWrapper requestWrapper = new TcfqRequestWrapper();
        this.fillResponseWrapper(requestWrapper, ResCode.SYSTEM_ERROR);
        return requestWrapper;
    }

    private void fillResponseWrapper(TcfqRequestWrapper requestWrapper, ResCode resCode) {
        final TcfqRequest sspPay = requestWrapper.getSspPay();
        if (sspPay != null) {
            final TcfqRequestHeader header = sspPay.getHeader();
            if (header != null) {
                final JSONObject channelParam = configsUtil.getChannelParam(SystemChannel.TCFQ.getChannel());
                PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_ID), () -> new ServiceException("merchantId is null"));
                header.setRcvSys(channelParam.getString(TcfqCommonConstant.MERCHANT_ID));
                header.setRcvTransID(UuidUtil.randomUUID());
                header.setRcvDate(DateUtil.currentDate(DateUtil.NYR));
                header.setRcvDateTime(DateUtil.currentDate(DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
                header.setRspCode(resCode.getCode());
                header.setRspDesc(resCode.getMsg());
                header.setActionCode(ActionCode.RESPONSE.getCode());
            }
        }
    }

    private TcfqRequestWrapper buildRequestWrapper(String activityCode, String body) {
        final JSONObject channelParam = configsUtil.getChannelParam(SystemChannel.TCFQ.getChannel());
        PreconditionUtil.checkArgument(channelParam.containsKey(TcfqCommonConstant.MERCHANT_ID), () -> new ServiceException("merchantId is null"));
        TcfqRequestWrapper requestWrapper = new TcfqRequestWrapper();
        TcfqRequest sspPay = new TcfqRequest();
        TcfqRequestHeader header = new TcfqRequestHeader();
        header.setVersion("1.0");
        header.setTestFlag("1");
        header.setActivityCode(activityCode);
        header.setActionCode("0");
        header.setReqSys(channelParam.getString(TcfqCommonConstant.MERCHANT_ID));
        header.setReqChannel("04");
        header.setReqTransID(String.valueOf(System.currentTimeMillis()));
        header.setReqDate(DateUtil.currentDate(DateUtil.NYR));
        header.setReqDateTime(DateUtil.currentDate(DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        sspPay.setHeader(header);
        sspPay.setBody(body);
        requestWrapper.setSspPay(sspPay);
        return requestWrapper;
    }
}
