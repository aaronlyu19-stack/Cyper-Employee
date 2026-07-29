package cn.caijiajia.channelcoreapi.common.encrypt;

import cn.caijiajia.channelcoreapi.api.controller.ChannelRequest;
import cn.caijiajia.channelcoreapi.common.encrypt.bean.ParamTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 安全加密解密服务
 * <p>负责渠道请求和响应的加密解密处理</p>
 *
 * @author wangtaotao
 * @date 2025-11-27
 */
@Slf4j
@Component
public class SecurityService {

    @Autowired
    private EncryptDecryptService encryptDecryptService;

    /**
     * 解秘
     * @param channelRequest channelRequest
     * @param channel channel
     * @return String
     */
    public String decrypt(ChannelRequest channelRequest, String channel) {
        try {
            String decrypt = encryptDecryptService.decrypt(JSON.toJSONString(channelRequest), channel, ParamTypeEnum.REQUEST);
            log.info("解密请求参数：{}", decrypt);
            return Optional.ofNullable(decrypt)
                    .map(channelRequestStr -> JSON.parseObject(channelRequestStr, ChannelRequest.class))
                    .map(ChannelRequest::getData).orElse(null);
        } catch (Exception e) {
            log.error("请求解密失败 - channel: {}", channel, e);
            throw new ApiBizException(ResponseEnum.DECRYPT_ERROR);
        }
    }

    /**
     * 加密
     * @param channelResp  channelResp
     * @param channel  channel
     * @param clz clz
     * @return
     * @param <T> T
     * @param <K> K
     */
    public <T, K> T encrypt(K channelResp, String channel, Class<T> clz) {
        try {
            String textRes = JSON.toJSONString(channelResp);
            log.info("加密响应参数：{}", textRes);
            String encrypt = encryptDecryptService.encrypt(textRes, channel, ParamTypeEnum.RESPONSE);
            return JSON.parseObject(encrypt, clz);
        } catch (Exception e) {
            log.error("响应加密失败 - channel: {}", channel, e);
            throw new ApiBizException(ResponseEnum.ENCRYPT_ERROR);
        }
    }

}
