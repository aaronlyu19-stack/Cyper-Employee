package cn.caijiajia.user.service.doublewrite;

import cn.caijiajia.user.utils.ApplicationContextProvider;
import org.springframework.context.ApplicationContext;

/**
 * @author luzhenyu
 * @date 2020/05/28
 */
public class DoubleWriteFactory {
    public static IDoubleWrite getInstance(String beanName) {
        ApplicationContext applicationContext = ApplicationContextProvider.getApplicationContext();
        return applicationContext.getBean(beanName, IDoubleWrite.class);
    }
}
