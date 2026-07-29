package cn.sunline.loancoreopr.confplus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;


/**
 * @author zzq
 * @date 2020/4/29
 * 在所有的Bean互相注入和Properties参数设置之后，批量导入数据到confplus
 */
@Component
public class FullExport implements InitializingBean {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OprConf oprConf;

    /**
        本地开发不会向confplus 推送参数
     */
    @Value("${spring.profiles.active:dev}")
    private String  activeProfile ;

    private final  String  LOCAL = "local";

    @Autowired
    FullExportService fullExportService;

    @Override
    public void afterPropertiesSet() throws Exception {
        logger.info("Push product {} {}",activeProfile,oprConf.getPushProductFlag());
        if (!LOCAL.equals(activeProfile) && oprConf.getPushProductFlag()) {
    		KC.threadLocal.setCurrentOrg(Constants.ORG);
            fullExportService.run();
        }
    }

}
