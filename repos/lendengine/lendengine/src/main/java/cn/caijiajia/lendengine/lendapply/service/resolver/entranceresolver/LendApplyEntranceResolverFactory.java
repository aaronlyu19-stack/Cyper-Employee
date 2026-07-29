package cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.impl.LendApplyEntranceDcpResolver;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.impl.LendApplyEntranceHeavyAssetResolver;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.impl.LendApplyEntranceLightAssetResolver;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyEntranceResolverFactory implements InitializingBean {

    private final Map<BfLendApplyFlowEntranceEnum, ILendApplyEntranceResolver> serviceMap = Maps.newHashMap();
    @Autowired
    private ApplicationContext applicationContext;

    public ILendApplyEntranceResolver resolve(BfLendApplyFlowEntranceEnum entranceEnum) {
        ILendApplyEntranceResolver entranceResolver = serviceMap.get(entranceEnum);
        if (entranceResolver == null) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.TARGET_RESOLVER_NOT_FOUND.getMsg(), entranceEnum));
            throw ExceptionUtils.newClientException(ErrorRspCode.TARGET_RESOLVER_NOT_FOUND, entranceEnum);
        }
        return entranceResolver;
    }

    @Override
    public void afterPropertiesSet() {
        List<ILendApplyEntranceResolver> bizResolverList = Lists.newArrayList(
                applicationContext.getBean(LendApplyEntranceDcpResolver.class),
                applicationContext.getBean(LendApplyEntranceLightAssetResolver.class),
                applicationContext.getBean(LendApplyEntranceHeavyAssetResolver.class)
        );
        bizResolverList.forEach(entranceResolver -> {
            for (BfLendApplyFlowEntranceEnum entranceEnum : entranceResolver.entranceEnumSet()) {
                serviceMap.put(entranceEnum, entranceResolver);
            }
        });
    }
}
