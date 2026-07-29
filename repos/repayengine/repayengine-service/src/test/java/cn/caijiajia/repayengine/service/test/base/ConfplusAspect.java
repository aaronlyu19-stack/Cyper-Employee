package cn.caijiajia.repayengine.service.test.base;

import cn.caijiajia.repayengine.service.test.constants.CommonConstant;
import cn.caijiajia.repayengine.service.test.entity.TestConfplusItem;
import cn.caijiajia.repayengine.service.test.utils.ConfplusReader;
import cn.caijiajia.repayengine.service.test.utils.FileUtil;
import cn.caijiajia.repayengine.service.test.utils.LogUtil;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/22
 */
@Aspect
@Component
@Slf4j
public class ConfplusAspect implements ApplicationContextAware, InitializingBean, DisposableBean {

    private static final RELog RE_LOG = RELog.of(log);
    private final Set<String> configNameSet = Sets.newHashSet();
    private final Map<String, Object> MODIFIED_CONFPLUS_MAP = Maps.newHashMap();
    private ApplicationContext applicationContext;

    @Override
    public void afterPropertiesSet() throws Exception {
    }

    @Pointcut("execution(* cn.caijiajia.confplus.starter.manager.AppConfManager.getValue(..))")
    public void pointcutConfplus() {
        // confplus配置项加载切点
    }

    @Override
    public void destroy() throws Exception {
        RE_LOG.warn(null, "准备销毁confplus记录切面");
        if (!CommonConstant.confplusLocalSourceFileSystemPathBySpring().toFile().exists()) {
            return;
        }
        List<TestConfplusItem> localTestConfplusItemList = ConfplusReader.statConfplusInfo(applicationContext);
        Path idleIgnoreConfplusItemPath = CommonConstant.confplusLocalSourceFileSystemPathBySpring().resolve(CommonConstant.confplusFetchIdleIgnoreFileName());
        Set<String> idleIgnoreItemSet = FileUtil.fetchConfigNameSetFromFileSystem(idleIgnoreConfplusItemPath);

        Set<String> localConfplusSet = localTestConfplusItemList.stream().map(TestConfplusItem::getConfigName).collect(Collectors.toSet());
        LogUtil.doWriteLog(CommonConstant.confplusLocalSourceFileSystemPathBySpring(), "集成测试触发config", LogUtil.buildForTouchConfplus(configNameSet, localConfplusSet, idleIgnoreItemSet));
    }

    @Around(value = "pointcutConfplus()", argNames = "joinPoint")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        String configName = joinPoint.getArgs()[0].toString();
        configNameSet.add(configName);

        Object configItem = MODIFIED_CONFPLUS_MAP.get(configName);
        if (configItem != null) {
            return configItem;
        }
        return joinPoint.proceed();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public void put(String configName, Object configItem) {
        MODIFIED_CONFPLUS_MAP.put(configName, configItem);
    }

    public void clear() {
        MODIFIED_CONFPLUS_MAP.clear();
    }
}
