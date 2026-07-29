package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.service.consts.ChannelExtendScene;
import cn.caijiajia.channelcore.service.defaults.IExtendInfoService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 线下场景补充信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/29
 */
@Service
public class FeatureByOfflineAddInfoServiceImpl implements IFeatureBySceneService {

    private static final String CREDIT_ADD_INFO = "credit_add_info";
    private static final String LEND_ADD_INFO = "lend_add_info";

    @Autowired
    private IExtendInfoService extendInfoService;

    @Override
    public String getScene() {
        return SceneCodeEnum.CHANNEL_ADD_INFO.name();
    }

    @Override
    public JSONObject getFeature(String uid, String channel, String key) {
        JSONObject future = new JSONObject();
        String orderNo = (String) HttpReqContextLocal.getArgs().get("orderNo");
        Object keyValue = null;
        if (StringUtils.isNotBlank(orderNo) && LEND_ADD_INFO.equals(key)) {
            keyValue = extendInfoService.fetchFuture(channel, orderNo, ChannelExtendScene.LEND.name());
        }
        if (StringUtils.isNotBlank(uid) && CREDIT_ADD_INFO.equals(key)) {
            keyValue = extendInfoService.fetchFuture(channel, uid, ChannelExtendScene.CREDIT.name());
        }
        if (keyValue == null) {
            future.put(key, StringUtils.EMPTY);
        } else {
            future.put(key, keyValue);
        }
        return future;
    }
}
