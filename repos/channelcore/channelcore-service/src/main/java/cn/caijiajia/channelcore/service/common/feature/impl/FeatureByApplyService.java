package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Map;

@Service
public class FeatureByApplyService implements IFeatureBySceneService {
	protected final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private UserApplyLogMapper userApplyLogMapper;

    @Override
    public String getScene() {
        return SceneCodeEnum.APPLY_STEP.name();
    }
    @Resource
    private Configs configs;

    @Override
    public JSONObject getFeature(String uid, String channel, String key) {
        UserApplyLog record=new UserApplyLog();
        record.setUid(uid);
        record.setChannel(channel);
        UserApplyLog userApplyLog=userApplyLogMapper.selectSelective(record);
        Object keyValue="";
        if(userApplyLog!=null && StringUtils.isNotEmpty(userApplyLog.getApplyInfo())){
            keyValue=JsonPathBuildUtils.read(userApplyLog.getApplyInfo(),new StringBuilder("channelParams").append(".").append(key).toString(),"");
            if(null==keyValue || "".equals(keyValue)){
                Map<String, String> featureKeyMap=configs.getFeatureKeyMap();
                keyValue=JsonPathBuildUtils.read(userApplyLog.getApplyInfo(),new StringBuilder("extendData").append(".").append(featureKeyMap.get(key)).toString(),"");
            }

        }
        JSONObject jsonObject=new JSONObject();
        jsonObject.put(key,keyValue);
        return jsonObject;
    }

}
