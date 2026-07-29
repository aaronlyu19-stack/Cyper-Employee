package cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public interface ILendBizFlowClient {

    /**
     * 简单开启一个新的bizFlow流程
     */
    <T> BizflowResp<T> simpleRun(BizFlowKeyEnum bizFlowKeyEnum, String uid, String bizSerial, T context);

    /**
     * 简单开启一个新的bizFlow流程
     */
    <T> BizflowResp<T> simpleRun(BizFlowKeyEnum bizFlowKeyEnum, String uid, String bizSerial, T context, Map<String, Object> facts);

    /**
     * 恢复执行指定的bizFlow流程
     */
    <T> BizflowResp<T> resumeRun(BizFlowKeyEnum bizFlowKeyEnum, String bizSerial, Map<String, Object> facts);

    /**
     * 简单开启一个新的bizFlow流程「无状态」
     */
    <T> BizflowResp<T> simpleRunStateless(BizFlowKeyEnum bizFlowKeyEnum, String bizSerial, T context, Map<String, Object> facts);

    /**
     * 简单开启一个新的bizFlow流程「无状态」
     */
    <T> BizflowResp<T> runStatelessBizFlow(BizFlowReq<T> bizFlowReq);
}
