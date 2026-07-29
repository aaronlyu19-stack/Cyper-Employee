package cn.caijiajia.lendengine.service.event.route;

import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

@Component
@Slf4j
public class LendRouteV3Listener<T> implements ApplicationListener<LendV3RouteEvent<T>> {

    @Autowired
    LendRouteV3Service lendRouteV3Service;

    @Autowired
    private LightLendRouteService lightLendRouteService;

    @Override
    public void onApplicationEvent(@NonNull LendV3RouteEvent<T> event) {
        if (ObjectUtils.isEmpty(event)) {
            return;
        }

        try {
            if (event.getSource() instanceof TrialInput) {
                TrialInput input = (TrialInput) event.getSource();
                lendRouteV3Service.lendRoute(LendRouteV3Utils.transV1toV3(input));
            } else if (event.getSource() instanceof LendRouteV2Bo) {
                lightLendRouteService.lendRoute(LendRouteV3Utils.transV1toV3((LendRouteV2Bo) event.getSource()));
            }
        } catch (Exception e) {
            log.warn("v3 event deal failed ", e);
        }
    }
}
