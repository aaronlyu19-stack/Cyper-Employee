package cn.caijiajia.fundcore.job.filter;

import cn.caijiajia.fundcore.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author MJC
 * @create 2022/3/8
 * @desc JOB 临时取消拦截
 **/
@Slf4j
@Service
public class JobTempCancelInterceptor {

    @Value("${spring.application.name}")
    private String applicationName;
    @Autowired
    private Configs configs;

    public boolean intercept() {
        try {
            if (configs.getTempCancelJobAppList().contains(applicationName)) {
                log.warn("该应用符合配置条件的JOB被拦截，请稍后重试");
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("JOB 拦截告警", e);
            return false;
        }
    }


}
