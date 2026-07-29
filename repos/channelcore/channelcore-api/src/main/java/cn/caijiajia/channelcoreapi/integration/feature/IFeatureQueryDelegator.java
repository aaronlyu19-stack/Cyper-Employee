package cn.caijiajia.channelcoreapi.integration.feature;

import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 调用feature应用相关接口
 *
 * @author lianting
 * @date 2025-06-19 18:36
 */
public interface IFeatureQueryDelegator extends IDelegator {

    /**
     * 查询特征key
     * @param uid
     * @param key
     * @return
     */
    String featureQuery(String uid, String key);

}
