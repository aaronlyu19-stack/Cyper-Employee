package cn.caijiajia.channelcore.components.common;

import cn.caijiajia.channelcore.components.domain.common.SecurityBo;
import cn.caijiajia.channelcore.constants.channelfront.ParamTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 安全服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@lombok.extern.slf4j.Slf4j
@Component
@Slf4j
public class SecurityService {

    @Autowired
    private EncryptDecryptService encryptDecryptService;

    /**
     * 验签
     *
     * @param channelRequest 请求
     * @param securityBo     验签业务对象
     */
    public void checkSign(ChannelRequest channelRequest, SecurityBo securityBo) {

    }

    /**
     * 解秘
     *
     * @param channelRequest channelRequest
     * @param channel        channel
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
            throw new CjjServerException(ChannelBusinessErrorEnum.DECRYPT_ERROR.getInnerCode(), e.getMessage());
        }
    }

    /**
     * 解秘
     *
     * @param channelRequest channelRequest
     * @param channel        channel
     * @return String
     */
    public <T> String decryptAll(T channelRequest, String channel) {
        try {
            return encryptDecryptService.decrypt(JSON.toJSONString(channelRequest), channel, ParamTypeEnum.REQUEST);
        } catch (Exception e) {
            throw new CjjServerException(ChannelBusinessErrorEnum.DECRYPT_ERROR.getInnerCode(), e.getMessage());
        }
    }

    /**
     * 加密
     *
     * @param channelResp channelResp
     * @param channel     channel
     * @param clz         clz
     * @param <T>         T
     * @param <K>         K
     * @return T
     */
    public <T, K> T encrypt(K channelResp, String channel, Class<T> clz) {
        try {
            String textRes = JSON.toJSONString(channelResp);
            String encrypt = encryptDecryptService.encrypt(textRes, channel, ParamTypeEnum.RESPONSE);
            return JSON.parseObject(encrypt, clz);
        } catch (Exception e) {
            throw new CjjServerException(ChannelBusinessErrorEnum.ENCRYPT_ERROR.getInnerCode(), e.getMessage());
        }
    }

    /**
     * 签名
     *
     * @param data       业务数据
     * @param securityBo 安全业务对象
     * @return String
     */
    public String sign(String data, SecurityBo securityBo) {
        return null;
    }

    /**
     * 获取安全业务对象
     *
     * @param channel 渠道
     * @return SecurityBo
     */
    public SecurityBo getSecurityBo(String channel) {
        return null;
    }
}
