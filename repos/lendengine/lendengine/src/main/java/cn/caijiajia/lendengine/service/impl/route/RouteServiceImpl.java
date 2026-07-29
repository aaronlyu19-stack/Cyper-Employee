package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.service.route.ILendRouteService;
import cn.caijiajia.lendengine.service.route.IRouteService;
import cn.caijiajia.lendengine.service.route.ISeamlessRouteService;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.service.route.bo.SeamlessRouteInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auther: houjun
 * @Date: 2018/6/7 16:17
 * @Description:
 */
@Service
@Slf4j
public class RouteServiceImpl implements IRouteService {

    @Autowired
    private ISeamlessRouteService seamlessRouteService;

    @Autowired
    private ILendRouteService lendRouteService;

    @Override
    public AssetBankBo seamlessRoute(SeamlessRouteInput input) {
        try {
            return seamlessRouteService.doRoute(input);
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "用户借款无缝路由异常");
        }
        return null;
    }

    @Override
    public String lendRoute(LendRouteInput input) {
        try {
            // 开始执行借款路由
            return lendRouteService.doRoute(input);
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "lendRoute用户借款路由异常，uid: %s", input.getUserInfo().getUid());
        }

        return null;
    }
}
