package cn.caijiajia.user.aop;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.service.doublewrite.DoubleWriteFactory;
import cn.caijiajia.user.service.doublewrite.IDoubleWrite;
import cn.caijiajia.user.utils.DataSourceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author luzhenyu
 * @date 2020/05/27
 */
@Slf4j
@Aspect
@Component
public class DoubleWriteAspect {

    private static final Map<String, String> HANDLE_MAPPER = new HashMap<>();

    static {
        HANDLE_MAPPER.put("cn.caijiajia.user.mapper.AppMapper", "appDoubleWriteImpl");
        HANDLE_MAPPER.put("cn.caijiajia.user.mapper.UserChannelMapper", "userChannelDoubleWriteImpl");
        HANDLE_MAPPER.put("cn.caijiajia.user.mapper.AppChannelMapper", "appChannelDoubleWriteImpl");
        HANDLE_MAPPER.put("cn.caijiajia.user.mapper.UserAuthorizedDeviceMapper", "userAuthorizedDeviceDoubleWriteImpl");
    }

    @Pointcut("execution(* cn.caijiajia.user.mapper.AppMapper.addApp(..)) || execution(* cn.caijiajia.user.mapper.AppMapper.updateApp(..)) || execution(* cn.caijiajia.user.mapper.UserChannelMapper.save(..)) || execution(* cn.caijiajia.user.mapper.AppChannelMapper.save(..)) || execution(* cn.caijiajia.user.mapper.UserAuthorizedDeviceMapper.deleteAuthorizedDevice(..)) || execution(* cn.caijiajia.user.mapper.UserAuthorizedDeviceMapper.saveUserAuthorizedDevices(..))")
    public void doubleWritePointCut() {

    }

    @AfterReturning(value = "doubleWritePointCut()")
    public void sendDoubleWriteMsg(JoinPoint joinPoint) {
        // 不处理急现贷的用户
        if (isJxdRequest()){
            return;
        }

        Signature signature = joinPoint.getSignature();
        String declaringTypeName = signature.getDeclaringTypeName();
        String methodName = signature.getName();
        try {
            String beanName = HANDLE_MAPPER.get(declaringTypeName);
            Object[] args = joinPoint.getArgs();
            IDoubleWrite instance = DoubleWriteFactory.getInstance(beanName);
            instance.sendDoubleWriteMsg(methodName, args);
        } catch (Exception e) {
            log.warn("用户客户系统拆分消息双写失败:{}", declaringTypeName, e);
        }
    }

    /**
     * 判断是否是急现贷的请求
     * @return
     */
    private boolean isJxdRequest() {
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        if (StringUtils.isNotBlank(requestChannel)) {
            String requestChannelLow = requestChannel.toLowerCase();
            if (requestChannelLow.startsWith(DataSourceUtil.JXD)) {
                return true;
            }
        }

        String uid = ParameterThreadLocal.getUid();
        if (StringUtils.isNotBlank(uid)) {
            if (uid.toLowerCase().startsWith(DataSourceUtil.JXD_PREFIX)) {
                return true;
            }
        }

        return false;
    }
}
