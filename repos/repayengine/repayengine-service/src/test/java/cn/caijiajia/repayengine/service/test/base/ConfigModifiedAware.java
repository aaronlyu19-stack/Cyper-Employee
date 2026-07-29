package cn.caijiajia.repayengine.service.test.base;

import cn.caijiajia.repayengine.service.test.entity.TestConfplusItem;
import cn.caijiajia.repayengine.service.test.utils.ConfplusReader;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/9/2
 */
@Component
public class ConfigModifiedAware implements ApplicationContextAware {

    @Autowired
    private ConfplusAspect testConfplusAspect;
    private ApplicationContext applicationContext;

    ConfigModifiedAware(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * @param fileName   修改后的配置文件名
     * @param configName 希望替换掉的配置的名称
     */
    public void updateConfigItem(String fileName, String configName) {
        TestConfplusItem confPlusTestConfplusItem = ConfplusReader.safetyDoReadConfplusByName(applicationContext, fileName);
        testConfplusAspect.put(configName, confPlusTestConfplusItem.getConfigValue());
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
