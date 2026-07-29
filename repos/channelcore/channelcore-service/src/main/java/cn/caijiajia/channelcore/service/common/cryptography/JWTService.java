package cn.caijiajia.channelcore.service.common.cryptography;

import cn.caijiajia.channelcore.entity.config.ContractAuthConfig;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.JWTValidator;
import cn.hutool.jwt.RegisteredPayload;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * <pre>
 * token验证服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/23
 */
@Service
public class JWTService {

    @Resource
    private Configs configs;

    /**
     * 生成token
     *
     * @param channel 渠道
     * @param data    业务数据
     * @return token
     */
    public String generateToken(String channel, Map<String, Object> data) {
        final Map<String, ContractAuthConfig> contractAuthConfigMap = configs.getContractAuthConfig();
        final ContractAuthConfig contractAuthConfig = contractAuthConfigMap.get(channel);
        // 增加验签时间
        data.put(RegisteredPayload.ISSUED_AT, DateUtil.date());
        data.put(RegisteredPayload.EXPIRES_AT, DateUtils.addMinutes(DateUtil.date(), contractAuthConfig.getExpireInterval()));
        data.put(RegisteredPayload.NOT_BEFORE, DateUtil.date());
        return JWTUtil.createToken(data, contractAuthConfig.getSecret().getBytes());
    }

    /**
     * 验签并获取业务数据
     *
     * @param channel 渠道
     * @param token   token
     * @return 业务数据
     */
    public Map<String, Object> verifyToken(String channel, String token) {
        // 验证token
        final Map<String, ContractAuthConfig> contractAuthConfigMap = configs.getContractAuthConfig();
        final ContractAuthConfig contractAuthConfig = contractAuthConfigMap.get(channel);
        final boolean verify = JWTUtil.verify(token, contractAuthConfig.getSecret().getBytes());
        if (!verify) {
            throw new ValidateException("verify token not pass");
        }
        // 验证过期时间
        final JWT jwt = JWTUtil.parseToken(token);
        JWTValidator.of(jwt).validateDate();
        return jwt.getPayloads();
    }

}
