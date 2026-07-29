package cn.caijiajia.lendengine.service.route;

import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;

import java.util.Map;

/**
 * @author jiangweifeng
 * @date
 * @description 无缝借款路由接口类
 */
public interface ISeamlessRouteService {

    /**
     * 无缝借款路由
     *
     * @param input
     * @return
     */
    AssetBankBo doRoute(SeamlessRouteInput input);

    Map<String, Object> getRouteFacts(SeamlessRouteInput input);

    AssetBankBo doSeamlessRoute(Map<String, Object> routeFacts);

}
