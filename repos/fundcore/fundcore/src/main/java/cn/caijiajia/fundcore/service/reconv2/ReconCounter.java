package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

/**
 *  @desc  ：对账 计数器
 *  @auth  ：majc 
 *  @date  ：2024/4/25
 **/
@Slf4j
@Component
public class ReconCounter {

    @Autowired
    private RedisSerivce redisSerivce;

    private static final String COUNTER_KEY = "recon_counter:%s:%s:%s";
    private static final String ASSET_KEY = "recon_counter_asset:%s:%s";

    public void cacheCounterAssetId(String bank, Date date,String assetId) {
        String key = String.format(ASSET_KEY, bank, DateUtils.dateToString(date, DateStyle.YYYYMMDD));
        redisSerivce.setSetKeyValue(key, assetId);
        redisSerivce.expire(key);
    }

    public Set<String> getCounterAssetId(String bank, Date date) {
        String key = String.format(ASSET_KEY, bank, DateUtils.dateToString(date, DateStyle.YYYYMMDD));
        Set<String> assetIdSet = redisSerivce.getSet(key, 500l);
        return assetIdSet;
    }

    public void incr(String assetId, Date date, String subType) {

        String key = String.format(COUNTER_KEY, assetId, DateUtils.dateToString(date, DateStyle.YYYYMMDD), subType);
        redisSerivce.incr(key);
        redisSerivce.expire(key);
    }

    public Integer getCounter(String assetId, Date date, String subType) {
        String key = String.format(COUNTER_KEY, assetId, DateUtils.dateToString(date, DateStyle.YYYYMMDD), subType);
        String count = redisSerivce.get(key);
        return Integer.parseInt(Optional.ofNullable(count).orElse("0"));
    }


}
