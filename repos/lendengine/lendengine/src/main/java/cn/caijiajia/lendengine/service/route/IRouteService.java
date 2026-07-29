package cn.caijiajia.lendengine.service.route;

import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;

/**
 * @Auther: houjun
 * @Date: 2018/6/7 16:05
 * @Description:
 */
public interface IRouteService {

    /**
     * seamless路由
     *
     * @param input
     * @return
     */
    AssetBankBo seamlessRoute(SeamlessRouteInput input);

    /**
     * lend路由，依赖防腐层不改
     *
     * @param input
     * @return 放款方产品ID(assetProductId)
     */
    String lendRoute(LendRouteInput input);

}
