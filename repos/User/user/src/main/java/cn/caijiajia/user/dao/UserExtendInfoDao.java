package cn.caijiajia.user.dao;

import cn.caijiajia.user.domain.PushUserConfig;
import cn.caijiajia.user.domain.UserExtendInfo;
import cn.caijiajia.user.mapper.UserExtendInfoMapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Objects;

/**
 * UserExtendInfoDao
 *
 * @author huangchengkang
 * @see 2025/3/24 11:09
 */
@Repository
public class UserExtendInfoDao extends BaseDao<UserExtendInfo, UserExtendInfoMapper>{

    public PushUserConfig findPushUserConfigByUid(String uid) {
        UserExtendInfo userExtendInfo = findByUid(uid);
        if (Objects.isNull(userExtendInfo) || StringUtils.isBlank(userExtendInfo.getPushSwitchConfig())){
            return null;
        }
        JSONObject jsonObject = JSON.parseObject(userExtendInfo.getPushSwitchConfig());
        PushUserConfig pushUserConfig = new PushUserConfig();
        pushUserConfig.setId(userExtendInfo.getId());
        pushUserConfig.setUid(userExtendInfo.getUid());
        pushUserConfig.setPushSwitchConfig(userExtendInfo.getPushSwitchConfig());
        pushUserConfig.setCreatedAt(ObjectUtils.defaultIfNull(jsonObject.getDate("createdAt"), userExtendInfo.getCreatedAt()));
        pushUserConfig.setUpdatedAt(ObjectUtils.defaultIfNull(jsonObject.getDate("updatedAt"), userExtendInfo.getUpdatedAt()));
        return pushUserConfig;
    }

    public UserExtendInfo findByUid(String uid) {
        UserExtendInfo query = new UserExtendInfo();
        query.setUid(uid);
        return findLastOneByEntity(query);
    }
}
