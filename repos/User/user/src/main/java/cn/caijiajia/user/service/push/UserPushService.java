package cn.caijiajia.user.service.push;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.common.req.UpdateUserPushSwitchReq;
import cn.caijiajia.user.common.resp.PushMessageManageConfigResp;
import cn.caijiajia.user.common.resp.UserPushSwitchResp;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserExtendInfoDao;
import cn.caijiajia.user.domain.PushUserConfig;
import cn.caijiajia.user.domain.UserExtendInfo;
import cn.caijiajia.user.utils.DataSourceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * UserService
 *
 * @author huangchengkang
 * @date 2023/8/4 12:49
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserPushService {
    private final UserExtendInfoDao userExtendInfoDao;
    private final DistributedLock distributedLock;
    private final Configs configs;

    public boolean getUserPushSwitch(String uid, String type) {
        if (isJxdUser(uid)){
            // 排除急现贷
            return true;
        }

        PushUserConfig pushUserConfig = userExtendInfoDao.findPushUserConfigByUid(uid);
        if (Objects.isNull(pushUserConfig)){
            // 默认返回开启
            return true;
        }
        String pushSwitchConfig = pushUserConfig.getPushSwitchConfig();
        JSONObject jsonObject = JSON.parseObject(pushSwitchConfig);
        Boolean open = jsonObject.getBoolean(type);
        if (Objects.isNull(open)){
            // 默认返回开启
            return true;
        }
        return open;
    }
    public UserPushSwitchResp getUserPushSwitch(String uid) {
        if (isJxdUser(uid)){
            // 排除急现贷
            return getDefaultUserPushSwitchResp();
        }
        PushUserConfig pushUserConfig = userExtendInfoDao.findPushUserConfigByUid(uid);
        if (Objects.isNull(pushUserConfig)){
            return getDefaultUserPushSwitchResp();
        }

        UserPushSwitchResp resp = new UserPushSwitchResp();
        String pushSwitchConfig = pushUserConfig.getPushSwitchConfig();
        JSONObject jsonObject = JSON.parseObject(pushSwitchConfig);
        if (Objects.nonNull(jsonObject)){
            jsonObject.remove("createdAt");
            jsonObject.remove("updatedAt");
            resp.putAll(jsonObject);
        }

        PushMessageManageConfigResp pushMessageManageConfig = configs.getPushMessageManageConfig();
        List<PushMessageManageConfigResp.Item> items = pushMessageManageConfig.getItems();
        for (PushMessageManageConfigResp.Item item : items) {
            // 新增开关项，默认为开启
            resp.putIfAbsent(item.getCode(), true);
        }
        return resp;
    }

    public void saveOrUpdateUserPushSwitch(UpdateUserPushSwitchReq req) {
        if (isJxdUser(req.getUid())){
            // 排除急现贷
            return;
        }

        String lockKey = String.format("saveOrUpdateUserPushSwitchByUser:%s", req.getUid());

        try {
            distributedLock.lock(lockKey);
            UserExtendInfo userExtendInfo = userExtendInfoDao.findByUid(req.getUid());

            Date now = new Date();
            if (Objects.isNull(userExtendInfo)){
                // 新增
                UserExtendInfo info = new UserExtendInfo();
                info.setUid(req.getUid());

                JSONObject pushUserConfigJson = new JSONObject();
                pushUserConfigJson.putAll(req.getSwitchs());
                pushUserConfigJson.putIfAbsent("updatedAt",now);
                pushUserConfigJson.putIfAbsent("createdAt",now);
                info.setPushSwitchConfig(JSON.toJSONString(pushUserConfigJson));
                userExtendInfoDao.save(info);
            } else {
                // 更新
                JSONObject pushUserConfigJson
                        = JSON.parseObject(StringUtils.defaultString(userExtendInfo.getPushSwitchConfig(), "{}"));

                // 比较数据更新时间
                Date oldUpdatedAt = pushUserConfigJson.getDate("updatedAt");
                Date newUpdatedAt = req.getSwitchs().getDate("updatedAt");
                if (Objects.isNull(newUpdatedAt)){
                    newUpdatedAt = now;
                }
                if (Objects.isNull(oldUpdatedAt) || oldUpdatedAt.before(newUpdatedAt)){
                    // 当前请求数据更新，执行更新逻辑
                    pushUserConfigJson.putAll(req.getSwitchs());
                    pushUserConfigJson.putIfAbsent("updatedAt", now);
                    pushUserConfigJson.putIfAbsent("createdAt", now);

                    UserExtendInfo update = new UserExtendInfo();
                    update.setId(userExtendInfo.getId());
                    update.setPushSwitchConfig(JSON.toJSONString(pushUserConfigJson));
                    userExtendInfoDao.updateByPrimaryKey(update);
                }
            }

        }finally {
            distributedLock.unlock(lockKey);
        }
    }

    public PushMessageManageConfigResp getPushMessageManageConfig(String uid) {
        PushMessageManageConfigResp pushMessageManageConfig = configs.getPushMessageManageConfig();
        if (StringUtils.isNotBlank(uid)){
            UserPushSwitchResp userPushSwitch = getUserPushSwitch(uid);
            List<PushMessageManageConfigResp.Item> items = pushMessageManageConfig.getItems();
            for (PushMessageManageConfigResp.Item item : items) {
                Boolean open = userPushSwitch.getBoolean(item.getCode());
                if (Objects.isNull(open)){
                    // 默认为打开
                    open = true;
                }
                item.setOpen(open);
            }
        }
        return pushMessageManageConfig;
    }

    /**
     * 获取违约用户推switch返回
     *
     * @return {@link UserPushSwitchResp }
     */
    private UserPushSwitchResp getDefaultUserPushSwitchResp() {
        // 默认返回开启
        UserPushSwitchResp resp = new UserPushSwitchResp();
        PushMessageManageConfigResp pushMessageManageConfig = configs.getPushMessageManageConfig();
        List<PushMessageManageConfigResp.Item> items = pushMessageManageConfig.getItems();
        for (PushMessageManageConfigResp.Item item : items) {
            resp.put(item.getCode(), true);
        }
        return resp;
    }

    private boolean isJxdUser(String uid) {
        return StringUtils.startsWith(uid, DataSourceUtil.JXD_PREFIX);
    }
}
