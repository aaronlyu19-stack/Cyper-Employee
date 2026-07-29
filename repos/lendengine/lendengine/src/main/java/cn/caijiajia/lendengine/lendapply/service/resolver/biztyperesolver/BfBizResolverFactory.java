package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BfBizResolverFactory implements InitializingBean, ApplicationContextAware {

    private final Map<BizTypeCode, IBfBizResolver> serviceMap = Maps.newHashMap();
    @Autowired
    private BfBizCommonResolver bfBizCommonResolver;
    private ApplicationContext applicationContext;

    public IBfBizResolver resolve(BizTypeCode bizType) {
        IBfBizResolver bfBizResolver = serviceMap.get(bizType);
        if (bfBizResolver == null) {
            return bfBizCommonResolver;
        }
        return bfBizResolver;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        List<IBfBizResolver> bizResolverList = Lists.newArrayList(
                bfBizCommonResolver,
                applicationContext.getBean(BfFlashPayResolver.class),
                applicationContext.getBean(BfEcomPayResolver.class),
                applicationContext.getBean(BfBtResolver.class),
                applicationContext.getBean(BfCashResolver.class)
        );
        bizResolverList.forEach(bfBizResolver -> {
            for (BizTypeCode bizTypeCode : bfBizResolver.bizTypeCodeSet()) {
                serviceMap.put(bizTypeCode, bfBizResolver);
            }
        });
    }
}
