package cn.sunline.cls.base.facility.aspect.methodlog;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.MethodLogConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.PropertyFilter;
import com.google.common.base.Joiner;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * 方法参数打印切面
 */
public class MethodLogAspect {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    /**
     * 方法参数打印切面-doAround
     *
     * @param pjp
     * @return
     * @throws Throwable
     */
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        final Method method = signature.getMethod();
        String methodName = method.getDeclaringClass().getName() + "." + method.getName();

        Object proceed = pjp.proceed();
        final Map<String, MethodLogConfig> methodLogConfigMap = loanCoreAppConfig.getMethodLogConfigMap();
        if (methodLogConfigMap != null && methodLogConfigMap.containsKey(methodName)) {
            final MethodLogConfig methodLogConfig = methodLogConfigMap.get(methodName);
            // 入参打印
            final List<String> inputLogFields = methodLogConfig.getInputLogFields();
            final Object[] args = pjp.getArgs();
            if (ArrayUtils.isNotEmpty(args) && CollectionUtils.isNotEmpty(inputLogFields)) {
                PropertyFilter filter = (object, name, value) -> inputLogFields.contains(name);
                String requestStr = JSON.toJSONString(args, filter);
                logger.info("Method: {} request : {}", methodName, requestStr);
            }
            // 出参打印
            final List<String> outputLogFields = methodLogConfig.getOutputLogFields();
            if (proceed != null && CollectionUtils.isNotEmpty(outputLogFields)) {
                PropertyFilter filter = (object, name, value) -> outputLogFields.contains(name);
                String responseStr = JSON.toJSONString(proceed, filter);
                logger.info("Method: {} response : {}", methodName, responseStr);
            }
        }
        return proceed;
    }
}