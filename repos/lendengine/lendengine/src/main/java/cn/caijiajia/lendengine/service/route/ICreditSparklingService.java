package cn.caijiajia.lendengine.service.route;

import java.util.Map;

/**
 * 资信数据策略处理Service接口
 *
 * @author 付晓飞
 * @date 2022/11/15 11:19 上午
 */
public interface ICreditSparklingService {

    /**
     * 获取资信策略结果
     *
     * @param uid     uid
     * @param lock    是否需要加锁
     * @param channel 渠道
     * @param fuse    是否熔断
     * @return 资信策略结果
     */
    Map<String, Object> getCreditSparklingResult(String uid, boolean lock, String channel, boolean fuse);


    /**
     * 获取资信策略结果
     *
     * @param uid     uid
     * @param channel 渠道
     * @param fuse    是否熔断
     * @return 资信策略结果
     */
    Map<String, Object> getCreditSparklingResultByMagic(String uid, String channel, boolean fuse);

}