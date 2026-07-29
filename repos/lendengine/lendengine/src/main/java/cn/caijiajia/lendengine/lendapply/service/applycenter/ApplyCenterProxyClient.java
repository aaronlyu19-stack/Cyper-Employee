package cn.caijiajia.lendengine.lendapply.service.applycenter;

import cn.caijiajia.applycenter.common.constant.cutline.CutLineExeMode;
import cn.caijiajia.applycenter.common.constant.cutline.CutLineModeEnum;
import cn.caijiajia.applycenter.common.constant.cutline.CutLineRouterModeEnum;
import cn.caijiajia.applycenter.common.resp.CutLineModeResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * AC 请求代理
 *
 * @author 付晓飞
 * @date 2022/12/2 5:45 下午
 */
@Slf4j
@Service
public class ApplyCenterProxyClient {

    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;

    /**
     * 获取断直连模式（路由）
     *
     * @param uid 用户
     * @return 断直连模式
     */
    public CutLineModeResp cutLineModeRouterRoute(String uid) {
        return this.cutLineModeRouter(uid, CutLineRouterModeEnum.LOCAL.name());
    }

    /**
     * 获取断直连模式(借款)
     *
     * @param uid 用户
     * @return 断直连模式
     */
    public CutLineModeResp cutLineModeRouterLend(String uid) {
        return this.cutLineModeRouter(uid, CutLineRouterModeEnum.ROUTER.name());
    }

    /**
     * 获取断直连模式
     *
     * @param uid        用户
     * @param routerMode 路由模式
     * @return 断直连模式
     */
    private CutLineModeResp cutLineModeRouter(String uid, String routerMode) {
        try {
            CutLineModeResp cutLineModeResp = applycenterFeignClient.cutLineModeRouter(uid, CutLineExeMode.NORMAL.name(), routerMode);
            String cutLineMode = CutLineModeEnum.valueOf(cutLineModeResp.getCutLineMode()).name();
            // 资方校验
            if (CutLineModeEnumUtil.isCutLineMode(cutLineMode)) {
                Args.notBlank(cutLineModeResp.getBankCode(), "cutLineBank");
                Args.notBlank(cutLineModeResp.getAssetId(), "cutLineAsset");
            }
            return cutLineModeResp;
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("断直连模式获取异常", uid));
            return CutLineModeResp.builder().cutLineMode(CutLineModeEnum.NORMAL_MODE.name()).build();
        }
    }

}
