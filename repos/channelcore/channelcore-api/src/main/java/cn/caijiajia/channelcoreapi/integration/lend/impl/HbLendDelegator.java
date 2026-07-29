package cn.caijiajia.channelcoreapi.integration.lend.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.LendEngineMapping;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.lend.ILendDelegator;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * <pre>
 * 调用Lendengine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbLendDelegator extends BaseHbDelegator implements ILendDelegator {

    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;
    @Autowired
    private LendViewFeignClient lendViewFeignClient;

    /**
     * 借款路由-重资产
     *
     * @param lendRouteReqBO 借款路由请求
     * @return 借款路由结果
     */
    @Override
    public LendRouteInfoBO lendRoute(LendRouteReqBO lendRouteReqBO) {
        return super.apply(() -> {
            Map<String, String> lendRouteReq = JSON.parseObject(JSON.toJSONString(lendRouteReqBO),
                    new TypeReference<Map<String, String>>() {
                    });
            LendRouteV3Resp lendRouteV3Resp = lendEngineRouteFeignClient.lendRoute(lendRouteReq);
            if (lendRouteV3Resp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLendRouteInfo(lendRouteV3Resp);
        });
    }

    /**
     * 借款路由-轻资产
     *
     * @param lightLendRouteReq 借款路由请求
     * @return 借款路由结果
     */
    @Override
    public LendRouteV3Resp lendRoute(LightLendRouteReq lightLendRouteReq) {
        return super.apply(() -> lendEngineRouteFeignClient.lendRoute(lightLendRouteReq));
    }

    /**
     * 借款试算
     *
     * @param lendTrialBO 借款试算请求
     * @return 借款试算结果
     */
    @Override
    public LeLendSchemeTrailResultBO trailLendScheme(LendEngineLendTrialBO lendTrialBO) {
        return super.apply(() -> {
            Map<String, String> lendTrailReq = JSON.parseObject(JSON.toJSONString(lendTrialBO), new TypeReference<Map<String, String>>() {
            });
            LendSchemeTrailResp lendSchemeTrailResp = super.apply(lendTrailReq, lendFeignClient::trailLendScheme);
            if (lendSchemeTrailResp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLeLendSchemeTrailResultBO(lendSchemeTrailResp);
        });
    }

    /**
     * 借款申请提交
     *
     * @param leLendSubmitBO 借款申请请求
     * @return 借款申请结果
     */
    @Override
    public LeLendSubmitResultBO submitLend(LeLendSubmitBO leLendSubmitBO) {
        return super.apply(() -> {
            LendSubmitReq lendSubmitReq = LendEngineMapping.INSTANCE.convertToLendSubmitReq(leLendSubmitBO);
            LendSubmitResp lendSubmitResp = super.apply(lendSubmitReq, lendFeignClient::submitLend);
            if (lendSubmitResp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLeLendSubmitResultBO(lendSubmitResp);
        });
    }

    /**
     * 借款申请确认
     *
     * @param leLendConfirmBO 借款申请确认请求
     * @return 借款申请确认结果
     */
    @Override
    public LeLendConfirmResultBO confirmLend(LeLendConfirmBO leLendConfirmBO) {
        return super.apply(() -> {
            LendConfirmReq lendConfirmReq = LendEngineMapping.INSTANCE.convertToLendConfirmReq(leLendConfirmBO);
            LendConfirmResp lendConfirmResp = super.apply(lendConfirmReq, lendFeignClient::confirmLend);
            if (lendConfirmResp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLeLendConfirmResultBO(lendConfirmResp);
        });
    }

    /**
     * 查询订单信息
     *
     * @param leQueryOrderInfoBO 查询订单信息请求
     * @return 查询订单信息结果
     */
    @Override
    public LeQueryOrderInfoResultBO orderInfoQuery(LeQueryOrderInfoBO leQueryOrderInfoBO) {
        return super.apply(() -> {
            QueryOrderInfoReq queryOrderInfoReq = LendEngineMapping.INSTANCE.convertToQueryOrderInfoReq(leQueryOrderInfoBO);
            QueryOrderInfoResp queryOrderInfoResp = super.apply(queryOrderInfoReq, lendViewFeignClient::orderInfoQuery);
            if (queryOrderInfoResp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLeQueryOrderInfoResultBO(queryOrderInfoResp);
        });
    }

    /**
     * 查询借款结果
     *
     * @param lendResultQueryBO 查询借款结果请求
     * @return 查询借款结果结果
     */
    @Override
    public LeLendResultBO getLendResultV2(LeLendResultQueryBO lendResultQueryBO) {
        return super.apply(() -> {
            Map<String, String> params = JSON.parseObject(JSON.toJSONString(lendResultQueryBO),
                    new TypeReference<Map<String, String>>() {
                    });
            GetLendResultV2Resp getLendResultV2Resp = super.apply(params, lendFeignClient::getLendResultV2);
            if (getLendResultV2Resp == null) {
                return null;
            }
            return LendEngineMapping.INSTANCE.convertToLeLendResultBO(getLendResultV2Resp);
        });
    }

    @Override
    public SyncLendResultBO syncLendResult(SyncLendResultBO syncLendResultBO) {
        return null;
    }

    @Override
    public LeLendResultBO getLendAuditResult(LeLendResultQueryBO lendResultQueryBO) {
    	return null;
    }
    
    @Override
    public LeLendConfirmResultBO lendLoanedNotify(LendLoanedNotifyBO lendLoanedNotifyBO) {
    	return null;
    }
    
    @Override
    protected String callError() {
        return CallError.CALL_LEND_ERROR.getMsg();
    }
}
