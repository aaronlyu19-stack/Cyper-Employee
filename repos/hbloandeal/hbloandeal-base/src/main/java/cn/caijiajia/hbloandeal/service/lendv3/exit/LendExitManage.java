package cn.caijiajia.hbloandeal.service.lendv3.exit;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.LendExitReq;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.Map;


/**
 *
 * @author: gyk
 * @describle: 借款退出管理服务
 **/
@Slf4j
@Service
public class LendExitManage implements ApplicationContextAware {

    @Autowired
    private Configs configs;

    private ApplicationContext applicationContext;
    
    public void resolveLendProcess(LendExitReq req) {
        Map<String, String> config = configs.getLendExitServiceConfig();
        String serviceName = config.get(req.getScene());
        if (StringUtil.isNullOrEmpty(serviceName)){
            return;
        }
        ILendExitService lendExitService = applicationContext.getBean(serviceName,ILendExitService.class);
        lendExitService.doHandle(req);
    }


    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
