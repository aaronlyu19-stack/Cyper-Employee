package cn.caijiajia.channelcoreapi.service;

import cn.caijiajia.channelcoreapi.config.ContractConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.RegisteredPayload;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * token服务类
 *
 * @author 黄士民
 * @date 2025/2/27 16:09
 */
@Service("apiJwtTokenService")
public class JwtTokenService {

    @Autowired
    protected ChannelConfigService channelConfigService;

    /**
     * 生成token
     *
     * @param channel 渠道
     * @param data    业务数据
     * @return token
     */
    public String generateToken(String channel, Map<String, Object> data) {
        ContractConfig contractConfig = channelConfigService.getContractConfig(channel);
        // 增加验签时间
        data.put(RegisteredPayload.ISSUED_AT, DateUtil.date());
        data.put(RegisteredPayload.EXPIRES_AT, DateUtils.addMinutes(DateUtil.date(), contractConfig.getContractAuthExpireInterval()));
        data.put(RegisteredPayload.NOT_BEFORE, DateUtil.date());
        return JWTUtil.createToken(data, contractConfig.getContractAuthSecret().getBytes());
    }

    /**
     * 验签并获取业务数据
     *
     * @param channel 渠道
     * @param token   token
     * @return 业务数据
     */
    public Map<String, Object> verifyToken(String channel, String token) {
        ContractConfig contractConfig = channelConfigService.getContractConfig(channel);
        // 验证token
        final boolean verify = JWTUtil.verify(token, contractConfig.getContractAuthSecret().getBytes());
        if (!verify) {
            throw new ValidateException("verify token not pass");
        }
        // 验证过期时间
        final JWT jwt = JWTUtil.parseToken(token);
        JWTValidator.of(jwt).validateDate();
        return jwt.getPayloads();
    }
}
