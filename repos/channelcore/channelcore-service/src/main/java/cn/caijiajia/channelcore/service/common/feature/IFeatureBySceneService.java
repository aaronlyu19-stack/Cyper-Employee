package cn.caijiajia.channelcore.service.common.feature;

import com.alibaba.fastjson.JSON;

public interface IFeatureBySceneService {
    String getScene();

    JSON getFeature(String uid,String channel,String key);
}
