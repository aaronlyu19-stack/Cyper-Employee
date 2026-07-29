package cn.caijiajia.channelcore.utils.flowNode;

import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.hutool.core.map.MapUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * 埋点服务类
 */
@Service
public class FlowNodeUtils {

    protected final Logger logger = LoggerFactory.getLogger(getClass());


    /**
     * 添加渠道信息到traceContext中
     * @param channel channel
     */
    public static void addChannelInfoTraceContext(String channel) {
        HashMap<String, String> map = MapUtil.newHashMap(1);
        map.put(ChannelParamConstants.CHANNEL, channel);
        FlowTraceContextThreadLocal.addBizData(map);
    }

    /**
     * 埋点context添加渠道和ctxNo参数
     * @param channel
     * @param ctxNo
     */
    public static void addChannelAndCtxNo(String channel,String ctxNo) {
        HashMap<String, String> map = MapUtil.newHashMap(4);
        map.put(ChannelParamConstants.CHANNEL, channel);
        FlowTraceContextThreadLocal.addBizData(map);
        FlowTraceContextThreadLocal.addNo(ctxNo);
    }

    /**
     * 添加渠道场景信息到traceContext中
     * @param scene scene
     */
    public static void addBizSceneInfoTraceContext(String scene) {
        HashMap<String, String> map = MapUtil.newHashMap(1);
        map.put(ChannelParamConstants.SCENE, scene);
        FlowTraceContextThreadLocal.addBizData(map);
    }


    /**
     * 撞库开始埋点撞库方式
     * @param bizNo
     * @param accessExtendRequest
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_START, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void accessStart(@FlowNodeBizData(type = ContextBizDataType.NO)String bizNo, AccessExtendRequest accessExtendRequest){
        FlowTraceContextThreadLocal.addBizData(ChannelParamConstants.ACCESS_WAY,accessExtendRequest.getAccessWay());
    }

   /**
     * <strong>标记申请单开始</strong>
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void accessCheck() {
    }


   /**
     * <strong>标记授信撞库开始</strong>
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_ACCESS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void creditAccessStart() {
    }

    /**
     * <strong>标记授信撞库开始</strong>
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_ACCESS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void creditAccessEnd() {
    }





    /**
     * 标记
     *
     * @param bizNo   bizNo
     * @param channel channel
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_HANDLE_RESULT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void creditHandleResult(@FlowNodeBizData(type = ContextBizDataType.NO)String bizNo, String channel,String creditStatus) {
        HashMap<String, String> map = MapUtil.newHashMap(4);
        map.put(ChannelParamConstants.CHANNEL, channel);
        map.put(ChannelParamConstants.CREDIT_STATUS, creditStatus);
        FlowTraceContextThreadLocal.addBizData(map);
    }

    /**
     * 上传影像件埋点
     * @param channel
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_ENHANCE_APPLY_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void uploadImgNode(String channel) {
        FlowTraceContextThreadLocal.addBizData(ChannelParamConstants.CHANNEL,channel);
    }


    /**
     * 授信校验失败埋点
     * @param bizNo
     * @param channel
     * @param msg
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_CHECK_INVALID, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void applyInvalid(@FlowNodeBizData(type = ContextBizDataType.NO)String bizNo,String channel,String msg) {
        FlowTraceContextThreadLocal.addBizData(ChannelParamConstants.CHANNEL,channel);
        FlowTraceContextThreadLocal.addBizData(ChannelParamConstants.ERROR_MSG,msg);
    }




}
