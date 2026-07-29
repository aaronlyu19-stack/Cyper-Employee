package cn.caijiajia.fundcore.multidb.aspect;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Job切面
 *
 * @Author wangjingyuan
 * @Date 2019-05-14 17:02
 * @Version 1.0
 **/
@Slf4j
//@Aspect
//@Component
public class JobAspect {

    @Pointcut("execution(* cn.caijiajia.fundcore..execute(..))")
    public void jobExecute() {
    }

    @Around("jobExecute()")
    public Object execute(ProceedingJoinPoint pjd) throws Throwable {
        try {
            String param = (String) pjd.getArgs()[0];
            if (Strings.isNullOrEmpty(param)) {
                log.warn("Job的请求参数为空");
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.SYSTEM_ERROR_MSG);
            }
            int idx = param.indexOf(",");
            if (idx >= 0) {
                DbKeyThreadlocalStore.setBankThreadLocal(param.substring(0, idx));
                return pjd.proceed(new Object[]{param.substring(idx + 1)});
            } else {
                DbKeyThreadlocalStore.setBankThreadLocal(param);
                return pjd.proceed(new Object[]{null});
            }
        } finally {
//            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

}
