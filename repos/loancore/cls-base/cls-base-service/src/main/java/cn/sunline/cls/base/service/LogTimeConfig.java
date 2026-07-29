//package cn.sunline.cls.base.service;
//
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Pointcut;
//import org.aspectj.lang.reflect.MethodSignature;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.core.annotation.Order;
//import org.springframework.stereotype.Component;
//import org.springframework.util.StopWatch;
//
///**
// * @author zzq
// * @date 2020/6/17
// *
// * process 打印运行时间
// */
//@Aspect
//@Component("clsBaseServiceLogTimeConfig")
//@Order(-10000)
//public class LogTimeConfig
//{
//
//    private Logger logger = LoggerFactory.getLogger(getClass());
//
//    @Pointcut("execution(public * cn.sunline.cls.base.service..*.process(..))")
//    public void timeLog(){}
//
//
//    @Around("timeLog()")
//    public Object around(ProceedingJoinPoint point) throws Throwable {
//        Object object;
//        // 类名
//        String className = point.getSignature().getDeclaringTypeName();
//        // 获取方法名
//        String methodName = ((MethodSignature)point.getSignature()).getMethod().getName();
//        //采用StopWatch计算方法执行时间
//        StopWatch watch = new StopWatch();
//        watch.start();
//        object = point.proceed();
//        watch.stop();
//        logger.info("类[{}]方法[{}]执行耗时[{}]ms", className, methodName, watch.getTotalTimeMillis());
//        return object;
//    }
//
//
//
//
//}
