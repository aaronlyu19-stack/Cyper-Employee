package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-08-01 10:40
 * @Description:
 */

@Service
public class LightPreLoanCacheService {

    private static final String LIGHT_PRELOAN_CHANNEL_KEY = "light_preloan_channel_%s";

    @Autowired
    private CacheService cacheService;

    @Autowired
    private Configs configs;



    // 获取缓存的一键贷渠道列表
    public List<String> getLightChannels(String uid) {
        String lightPreLoanChannelStr = cacheService.get(String.format(LIGHT_PRELOAN_CHANNEL_KEY, uid));
        if (StringUtils.isEmpty(lightPreLoanChannelStr)) {
            return Lists.newArrayList();
        }
        return JSON.parseArray(lightPreLoanChannelStr, String.class);
    }

    // 获取缓存的一键贷资方列表
    public List<String> getLightBanks(String uid) {
        List<String> lightChannels = getLightChannels(uid);
        Map<String, String> mappingBank = configs.getMappingBank();
        return lightChannels.stream().map(mappingBank::get).collect(Collectors.toList());
    }

}
