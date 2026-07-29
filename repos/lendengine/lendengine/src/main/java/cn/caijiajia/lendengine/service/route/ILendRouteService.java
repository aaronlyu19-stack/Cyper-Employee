package cn.caijiajia.lendengine.service.route;

import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;

import java.util.Map;

/**
 * @author jiangweifeng
 * @date
 * @description 借款路由接口类
 */
public interface ILendRouteService {

    /**
     * lend路由
     *
     * @param input
     * @return
     */
    String doRoute(LendRouteInput input);

    /**
     * 还享花路由构建facts
     *
     * @param input 路由输入
     * @return facts
     */
    Map<String, Object> getRouteFacts(LendRouteInput input);

}
