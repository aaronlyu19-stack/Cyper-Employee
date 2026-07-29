package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 通用的输入项标签，供风险审核时策略自动来调用
 * 输入项调用入参：渠道channel ，比如：PPD
 * 输入项输出参数：1:代表是API渠道客户， 0:代表非API渠道客户
 *
 * @author wangtaotao
 */
@Service
public class FeatureByChannelServiceImpl implements IFeatureBySceneService {
    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public String getScene() {
        return SceneCodeEnum.CHANNEL_CHECK.name();
    }

    @Resource
    private Configs configs;

    @Override
    public JSONObject getFeature(String uid, String channel, String key) {
        boolean check = StringUtils.isNotBlank(channel) &&
                (configs.getChannelParams().get(channel) != null || SystemChannel.contain(channel));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(key, check ? 1 : 0);
        return jsonObject;
    }

}
