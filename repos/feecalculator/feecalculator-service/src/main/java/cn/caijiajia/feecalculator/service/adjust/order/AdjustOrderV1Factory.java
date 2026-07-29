package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-15.
 */
@Service
public class AdjustOrderV1Factory implements InitializingBean {

    @Autowired
    private List<AdjustOrderV1Service> adjustOrderV1Services;

    //功能模块
    public static final HashMap<DirectionEnum, Object> adjustOrderV1FactoryMap = Maps.newHashMap();

    @Override
    public void afterPropertiesSet() throws Exception {
        for (AdjustOrderV1Service service : adjustOrderV1Services) {
            adjustOrderV1FactoryMap.put(service.getDirectionEnum(),service);
        }
    }

    public AdjustOrderV1Service getAdjustOrderV1Service(DirectionEnum directionEnum) {
        return (AdjustOrderV1Service)adjustOrderV1FactoryMap.get(directionEnum);
    }

}
