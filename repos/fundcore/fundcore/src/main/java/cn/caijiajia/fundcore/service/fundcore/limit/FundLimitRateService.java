package cn.caijiajia.fundcore.service.fundcore.limit;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.jasmine.RateLimiterClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author MJC
 * @create 2022/6/17
 * @desc 资方限流配置
 **/
@Slf4j
@Service
public class FundLimitRateService {

    private static final String ALL = "ALL";

    @Autowired
    private Configs configs;
    @Autowired
    private RateLimiterClient rateLimiterClient;

    public boolean ifLimit(String bank, BizSupportEnum bizSupportEnum) {

        try {

            String limitRateKey = null;
            if (bizSupportEnum != null) {
                limitRateKey = Optional.ofNullable(configs.getLimitRateByScene()).map(sceneMap -> sceneMap.get(bizSupportEnum != null ? bizSupportEnum.name() : null))
                        .map(limitMap -> limitMap.get(bank)).orElse(null);
            }
            if (StringUtils.isEmpty(limitRateKey)) {
                limitRateKey = Optional.ofNullable(configs.getLimitRateByScene()).map(sceneMap -> sceneMap.get(ALL))
                        .map(limitMap -> limitMap.get(bank)).orElse(null);
            }
            if (StringUtils.isEmpty(limitRateKey)) {
                return false;
            }
            log.info("当前限流key,{}", limitRateKey);
            return Optional.ofNullable(limitRateKey).map(key -> {
                if (!rateLimiterClient.acquire(key)) {
                    log.info("当前流程已被限流!!!");
                    return true;
                } else {
                    return false;
                }
            }).orElse(false);
        } catch (Exception e) {
            log.warn("限流异常,{},{}", bank, bizSupportEnum, e);
            return false;
        }
    }
}
