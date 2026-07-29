package cn.caijiajia.hbloandeal.service.aviator;

import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.runtime.type.AviatorFunction;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wangtingting
 */

@Service
public class AviatorBootService implements InitializingBean {

    @Autowired
    private AviatorFunction[] functionList;

    @Override
    public void afterPropertiesSet() {
        for (Object functionObject : functionList) {
            AviatorFunction function = (AviatorFunction) functionObject;
            String name = function.getName();
            if (StringUtils.isBlank(name)) {
                continue;
            }

            AviatorEvaluator.addFunction(function);
        }
    }

}
