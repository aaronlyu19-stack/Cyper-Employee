package cn.caijiajia.user.zhx.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.zhx.ZhxUserInfoResp;
import cn.caijiajia.user.zhx.dao.ZhxUserDao;
import cn.caijiajia.user.zhx.dao.ZhxUserRegistryDao;
import cn.caijiajia.user.zhx.domain.ZhxUser;
import cn.caijiajia.user.zhx.domain.ZhxUserRegistry;
import cn.caijiajia.user.utils.StrUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 中禾信用户服务
 */
@Service
@RequiredArgsConstructor
public class ZhxUserService {
    private final ZhxUserDao zhxUserDao;
    private final ZhxUserRegistryDao zhxUserRegistryDao;

    /**
     * 根据uid查询中禾信用户信息
     *
     * @param uid 用户ID
     * @return 中禾信用户信息
     */
    public ZhxUserInfoResp getUserInfo(String uid) {
        ZhxUser user = zhxUserDao.findByUid(uid);
        ZhxUserRegistry userRegistry = zhxUserRegistryDao.findByUid(uid);
        if (user == null && userRegistry == null) {
            throw new CjjClientException(404, "用户不存在");
        }
        // 只有注册数据，用户信息还没有同步过去，仅返回注册数据
        if (user == null) {
            ZhxUserInfoResp userInfo = new ZhxUserInfoResp();
            BeanUtils.copyProperties(userRegistry, userInfo);
            userInfo.setMobile(StrUtils.getSafeMobile(userInfo.getMobile()));
            return userInfo;
        }
        // 存在用户信息，以用户信息为准
        ZhxUserInfoResp userInfo = new ZhxUserInfoResp();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setMobile(StrUtils.getSafeMobile(userInfo.getMobile()));
        return userInfo;
    }
}
