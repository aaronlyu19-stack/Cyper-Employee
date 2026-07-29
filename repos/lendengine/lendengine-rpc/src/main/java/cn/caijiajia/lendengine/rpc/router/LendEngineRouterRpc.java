package cn.caijiajia.lendengine.rpc.router;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.lendengine.common.req.DecisionRouteReq;
import cn.caijiajia.lendengine.common.req.LendRouteReq;
import cn.caijiajia.lendengine.common.req.SeamlessRouteReq;
import cn.caijiajia.lendengine.common.resp.DecisionRouteResp;
import cn.caijiajia.lendengine.common.resp.SeamlessRouteResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.Valid;

@Service
public class LendEngineRouterRpc extends BaseRpc {


    @Value("${url.lendengine}")
    private String lendengineUrl;

    private static final String URL_SEAMLESS_LEND_ROUTE="/router/seamless_lend_route";

    private static final String URL_LEND_ROUTE="/router/lend_route";

    private static final String URL_DECISION_ROUTE="/router/decision_route";


    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    public SeamlessRouteResp seamlessLendRoute(@Valid SeamlessRouteReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_SEAMLESS_LEND_ROUTE,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, SeamlessRouteResp.class);
    }

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    public String lendRoute(@Valid LendRouteReq routeReq){
        return this.getHttpClient().doPost(lendengineUrl + URL_LEND_ROUTE,routeReq);
    }

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    public DecisionRouteResp decisionRoute(@Valid DecisionRouteReq decisionRouteReq){
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_DECISION_ROUTE,
                LendengineCommonUtils.toMap(JSON.toJSONString(decisionRouteReq)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, DecisionRouteResp.class);
    }

}
