package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;

import java.util.function.Supplier;

/**
 * feignclient 代理处理工具类
 *
 * @author: 黄昊
 * @date: 2025/3/3 5:33 PM
 */
public class FeignProxyHelper {


    /**
     * 请求前记录开始时间，请求后记录结束时间
     *
     * @param feignRequest 业务请求
     * @param bizSerial    当前请求的流水号
     * @param lendNodeName 当前请求的节点
     * @param params       当前请求记录的请求参数
     * @param <T>          业务请求的返回
     */
    public static <T> T requestWithTimeCost(Supplier<T> feignRequest, String bizSerial, String lendNodeName, Object params) {

        // 记录请求开始时间
        KafkaTrackUtil.startNode(bizSerial, lendNodeName);

        // 执行请求
        T result = feignRequest.get();

        // 记录请求结束时间
        KafkaTrackUtil.sendCostTimeNode(bizSerial, lendNodeName, params);
        return result;
    }
}
