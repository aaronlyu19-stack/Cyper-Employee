package cn.caijiajia.user.aop;

import cn.caijiajia.user.utils.DataSourceUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * @author zhangjiwei
 * @date 2018/11/23
 */
@Aspect
@Component
public class DataSourceAspect {

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) or within(@org.springframework.stereotype.Controller *)")
    public void dataSourceWebPc() {

    }

    @Around("dataSourceWebPc()")
    public Object setDataSource(ProceedingJoinPoint pjp) throws Throwable {
        DataSourceUtil.setDataSource();
        try {
            return pjp.proceed();
        } finally {
            DataSourceUtil.clearDataSourceType();
        }
    }
}
