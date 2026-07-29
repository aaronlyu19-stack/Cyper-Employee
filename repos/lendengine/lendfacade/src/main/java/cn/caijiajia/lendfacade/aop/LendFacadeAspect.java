//package cn.caijiajia.lendfacade.aop;
//
//import cn.caijiajia.lendengine.lendcommonservice.util.ProductConfigService;
//import cn.caijiajia.lendfacade.common.constans.ErrorCode;
//import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
//import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
//import cn.caijiajia.lendfacade.common.req.LendSubmitRequest;
//import cn.caijiajia.lendfacade.common.util.LendExceptionUtils;
//import com.google.common.base.Strings;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.Optional;
//
//
//@Slf4j
//@Component
//@Aspect
//public class LendFacadeAspect {
//
//    @Autowired
//    private ProductConfigService productConfigService;
//
//
//    @Around("execution(* cn.caijiajia.lendfacade.controller.*.*(..))")
//    public Object lendRouteV3Controller(ProceedingJoinPoint joinPoint) throws Throwable {
//        //获取方法参数值数组
//        Object[] args = joinPoint.getArgs();
//
//        if (args == null) {
//            return joinPoint.proceed();
//        }
//
//        if (args[0] instanceof LendMatchRequest) {
//            LendMatchRequest lendMatchRequest = (LendMatchRequest) args[0];
//            if (Strings.isNullOrEmpty(lendMatchRequest.getBizType()) && !Strings.isNullOrEmpty(lendMatchRequest.getProductCd())) {
//                lendMatchRequest.setBizType(productConfigService.getBizTypeByProductCd(lendMatchRequest.getProductCd()));
//            }
//        } else if (args[0] instanceof LendSubmitRequest) {
//            LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) args[0];
//            if (Strings.isNullOrEmpty(lendSubmitRequest.getBizType()) && !Strings.isNullOrEmpty(lendSubmitRequest.getProductCd())) {
//                lendSubmitRequest.setBizType(productConfigService.getBizTypeByProductCd(lendSubmitRequest.getProductCd()));
//            }
//        } else if (args[0] instanceof LendConfirmRequest) {
//            LendConfirmRequest lendConfirmRequest = (LendConfirmRequest) args[0];
//            if (Strings.isNullOrEmpty(lendConfirmRequest.getBizType()) && !Strings.isNullOrEmpty(lendConfirmRequest.getProductCd())) {
//                lendConfirmRequest.setBizType(productConfigService.getBizTypeByProductCd(lendConfirmRequest.getProductCd()));
//                lendConfirmRequest.setProduct(productConfigService.getProductByProductCd(lendConfirmRequest.getProductCd()));
//                lendConfirmRequest.setBizTypeTag(productConfigService.getTagByProductCd(lendConfirmRequest.getProductCd()));
//            }
//        }
//        return joinPoint.proceed(args);
//    }
//
//
//}
//
