package cn.caijiajia.lendengine.service.event.route;

import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.lendcommonservice.event.publish.EventBo;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

@Component
@Slf4j
public class LEEventListener<T> implements ApplicationListener<EventBo<T>> {

    @Autowired
    private LightLendRouteService lightLendRouteService;

    @Override
    public void onApplicationEvent(EventBo<T> event) {
        if (ObjectUtils.isEmpty(event)) {
            return;
        }

        try {
            if (event.getSource() instanceof LendRouteV2Bo) {
                LendRouteV2Bo lendRouteV2Bo = (LendRouteV2Bo) event.getSource();
                LightLendRouteReq lightLendRouteReq = new LightLendRouteReq();
                lightLendRouteReq.setUid(lendRouteV2Bo.getUid());
                lightLendRouteReq.setBizType(lendRouteV2Bo.getBizType());
                lightLendRouteReq.setAssetType(lendRouteV2Bo.getAssetType());
                lightLendRouteReq.setBizSerial(lendRouteV2Bo.getBizSerial());
                lightLendRouteReq.setLendSource(lendRouteV2Bo.getLendSource());
                lightLendRouteReq.setRepayType(lendRouteV2Bo.getRepayType());
                lightLendRouteReq.setLendAmount(lendRouteV2Bo.getLendAmount());
                lightLendRouteReq.setStage(lendRouteV2Bo.getStage());

                log.info("from lendV2 use v3");
                lightLendRouteService.lendRoute(lightLendRouteReq);
            }
        } catch (Exception e) {
            log.warn("v3 event deal failed ", e);
        }
    }
}
