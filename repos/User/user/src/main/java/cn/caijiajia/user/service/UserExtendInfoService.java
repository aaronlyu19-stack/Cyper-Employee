package cn.caijiajia.user.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserExtendInfoDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserExtendInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * UserExtendInfoService
 *
 * @author huangchengkang
 * @date 2021/8/20 11:42
 */
@Service
public class UserExtendInfoService {

    @Autowired
    private UserDao userDao;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private UserExtendInfoDao userExtendInfoDao;

    /**
     * 保存或者更新用户扩展信息
     * @param user
     */
    public void saveOrUpdateUserExtendInfo(User user){
        if (StringUtils.isBlank(user.getUid())){
            return;
        }
        if (Objects.nonNull(user.getBrPaySetFlag()) || StringUtils.isNotBlank(user.getEmail()) || StringUtils.isNotBlank(user.getRecommendSwitch())){
            String lockKey = String.format("saveOrUpdateUserExtendInfo:%s", user.getUid());
            try {
                distributedLock.lock(lockKey);
                if (userDao.countUserExtendInfo(user.getUid()) > 0){
                    userDao.updateUserExtendInfo(user);
                } else {
                    userDao.saveUserExtendInfo(user);
                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 获取用户推荐开关
     * @param uid 用户id
     * @return 用户推荐开关
     */
    public String getRecommendSwitch(String uid) {
        UserExtendInfo byUid = userExtendInfoDao.findByUid(uid);
        return byUid == null ? null : byUid.getRecommendSwitch();
    }

}
