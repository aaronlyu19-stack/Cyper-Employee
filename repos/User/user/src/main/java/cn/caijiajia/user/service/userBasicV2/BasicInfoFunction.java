package cn.caijiajia.user.service.userBasicV2;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.utils.parallel.ParallelExecuteUtil;
import cn.caijiajia.user.utils.parallel.ParameterThreadLocalUtils;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by maoxiaofeng on 2020/2/26.
 */
@Service
public class BasicInfoFunction extends ParallelExecuteUtil<Map,Void> {

    @Autowired
    private UserDao userDao;

    @Resource(name = "userRedisClient")
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    @Override
    public Map function(Void param){

        Map allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        String uid = String.valueOf(allParamsMap.get(ParameterThreadLocalUtils.PARAM_UID));
        // redis key
        //String basicInfoKey = CommonConstants.REDIS_KEY_USER_BASIC_INFO + uid;
        //String redisBasicInfo = redisClient.get(basicInfoKey);
        //if (StringUtils.isBlank(redisBasicInfo)) {

            //UserBasicInfoCacheConfig userBasicInfoCacheConfig = configs.getUserBasicInfoCacheConfig();
            //redis不存在,则数据库获取
            User user = userDao.getUserBasic(uid);

            if (user == null) {
                //redisClient.getRedisOps().opsForValue().set(basicInfoKey, "{}", userBasicInfoCacheConfig.getBreakdownCacheTime(), TimeUnit.SECONDS);
                return null;
            }

            Map userBasicMap = Maps.newHashMap();
            userBasicMap.put("uid", user.getUid());
            userBasicMap.put("mobile", user.getMobile());
            userBasicMap.put("nickname", user.getNickname());
            userBasicMap.put("avatar", user.getAvatar());
            userBasicMap.put("signature", user.getSignature());

            // redis缓存
            //redisClient.getRedisOps().opsForValue().set(basicInfoKey, JSON.toJSONString(userBasicMap), userBasicInfoCacheConfig.getBasicInfoCacheTime(), TimeUnit.HOURS);
            return userBasicMap;
        //}
        //return JSON.parseObject(redisBasicInfo,Map.class);
    }
}
