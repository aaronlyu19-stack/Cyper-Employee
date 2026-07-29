package cn.caijiajia.user.aop;

import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class VirtualMobileAspect {

    @Autowired
    private UserService userService;

    @Autowired
    private Configs configs;

    @Pointcut("execution(* cn.caijiajia.user.mapper.UserMapper.save(..))")
    public void saveUserPointCut() {

    }

    /**
     * User创建时进行虚拟号验证
     * @param joinPoint
     */
    @Before(value = "saveUserPointCut()")
    public void virtualMobileIntercept(JoinPoint joinPoint) {
        if (configs.getVirtualMobileSwitch() == 0){
            log.info("虚拟号验证功能关闭!");
            return;
        }
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length == 1 && args[0] instanceof User){
            User user = (User) args[0];
            String mobile = user.getMobile();
            if (StringUtils.isNotBlank(mobile)){
                userService.isVirtualMobileWithException(mobile);
                try {
                    if (userService.contactIncrementStart()) {
                        userService.saveToContactService(user);
                    }else{
                        log.info("保存联系人信息尚未开始");
                    }
                }catch (Exception e){
                    log.info("保存到号码服务失败" + e.getMessage());
                }
            }
        }
    }
}
