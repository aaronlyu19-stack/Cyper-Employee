package cn.caijiajia.channelcore.difference.aqy.service.web;

import cn.caijiajia.channelcore.difference.aqy.constants.ResCode;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.defaults.impl.DefaultCryptServiceImpl;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 爱奇艺小芽贷出参加密处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Slf4j
@Service
public class AqyCryptRequestServiceImpl implements ICryptRequestService, CryptServiceUtils {

    @Autowired
    private DefaultCryptServiceImpl defaultCryptService;

    @Override
    public String channel() {
        return SystemChannel.AQY.getChannel();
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
            final RequestWrapper requestWrapper = defaultCryptService.decrypt(this.channel(), requestBody);
            return requestWrapper.getBizContent();
        } catch (Exception e) {
            log.error("aqy decrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_500.getCode())
                    .msg(ResCode.DECRPT_ERROR.getMsg())
                    .build());
        }
    }

    @Override
    public String encrypt(String respBody) {
        try {
            log.info("爱奇艺小芽贷响应明文: {}", respBody);
            final ResponseWrapper responseWrapper = defaultCryptService.encrypt(this.channel(), respBody);
            return JSONUtil.toJsonStr(responseWrapper);
        } catch (Exception e) {
            log.error("aqy encrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_500.getCode())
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
            return defaultCryptService.notificationEncrypt(channel, request);
        } catch (Exception e) {
            log.error("aqy notificationEncrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_500.getCode())
                    .msg(ResCode.ENCRPT_ERROR.getMsg())
                    .build());
        }
    }

    @Override
    public String notificationDecrypt(String channel, String responseString) {
        try {
            return defaultCryptService.notificationDecrypt(channel, responseString);
        } catch (Exception e) {
            log.error("aqy notificationDecrypt error", e);
            throw new TerminationException(e, ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_500.getCode())
                    .msg(ResCode.DECRPT_ERROR.getMsg())
                    .build());
        }
    }

    @Override
    public String setGrouplingValue() {
        return SystemChannel.AQY.getChannel();
    }

}
