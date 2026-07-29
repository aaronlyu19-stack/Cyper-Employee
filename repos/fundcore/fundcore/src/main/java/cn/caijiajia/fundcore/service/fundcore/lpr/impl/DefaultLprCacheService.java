package cn.caijiajia.fundcore.service.fundcore.lpr.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lpr.ILprCacheService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 获取LPR利率信息
 *
 * @Author wangjingyuan
 * @Date 2019-12-19 11:26
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultLprCacheService implements ILprCacheService {

    // LPRkey值
    private static final String LPR_KEY = "fundcore:%s:lpr";
    // LPRkey值有效日期
    private static final String LPR_KEY_EFF_DATE = "fundcore:%s:lpr:eff";
    // LRP利率失效时长
    private static final Long LPR_KEY_EXPIRE = 60 * 60 * 1000L;
    @Resource(name = "fundcore")
    private RedisClient redisClient;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public String getLpr(String bank, Map<String, Object> params) {
        String lprKey = String.format(LPR_KEY, bank);
        String lprKeyEffDate = String.format(LPR_KEY_EFF_DATE, bank);
        // 获取redis中的LPR信息
        String lpr = redisClient.getRedisOps().opsForValue().get(lprKey);
        // 如果redis中LPR不为空，则使用；否则通过接口查询
        if (!Strings.isNullOrEmpty(lpr)) {
            return lpr;
        } else {
            Tuple<String, Date> lprByFundGw = getLprByFundGw(bank, params);
            saveLpr(lprKey, lprByFundGw.getLeft());
            if (lprByFundGw.getRight() != null) {
                saveLpr(lprKeyEffDate, DateUtils.dateToString(lprByFundGw.getRight(), DateStyle.YYYYMMDD));
            }
            return lprByFundGw.getLeft();
        }
    }

    @Override
    public Date getLprEffDate(String bank, Map<String, Object> params) {
        String lprKeyEffDate = String.format(LPR_KEY_EFF_DATE, bank);
        // 获取redis中的LPR信息
        String lpr = redisClient.getRedisOps().opsForValue().get(lprKeyEffDate);
        // 如果redis中LPR不为空，则使用；否则通过接口查询
        if (!Strings.isNullOrEmpty(lpr)) {
            return DateUtils.stringToDate(lpr, DateStyle.YYYYMMDD);
        } else {
            throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE, "查询资方利率有效日期失败");
        }
    }

    /**
     * 将LPR存入到Redis中
     *
     * @param lprKey
     * @param lpr
     */
    private void saveLpr(String lprKey, String lpr) {
        try {
            // 查询到对应的LPR后存储到redis备用
            if (!Strings.isNullOrEmpty(lpr)) {
                redisClient.getRedisOps().opsForValue().set(lprKey, lpr, LPR_KEY_EXPIRE, TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
            log.warn("存储LPR利率失败", e);
        }
    }

    /**
     * 通过接口查询新的LPR利率
     *
     * @param bank
     * @param params
     * @return
     */
    private Tuple<String, Date> getLprByFundGw(String bank, Map<String, Object> params) {
        LprQueryResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_LPR, JSONObject.toJSONString(params), LprQueryResult.class);
        if (result != null && result.getStatus() == StatusEnum.SUCCESS) {
            return new Tuple<>(result.getBaseRate(), result.getEffDate());
        } else {
            throw new CjjClientException(ErrorResponse.LPR_QUERY_ERROR_CODE, "查询资方利率失败");
        }
    }
}
