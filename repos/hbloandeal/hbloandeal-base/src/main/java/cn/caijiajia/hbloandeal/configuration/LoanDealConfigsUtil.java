package cn.caijiajia.hbloandeal.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoanDealConfigsUtil {

    public static <T> T queryConfiguration(T request, Class<T> tClass) {
        try {
            if (null == request) {
                log.error("获取confPlus配置异常:对应class-{}", tClass);
                return tClass.newInstance();
            }
        } catch (Exception e) {
            log.warn("queryConfiguration error exception", e);
        }
        return request;
    }
}
