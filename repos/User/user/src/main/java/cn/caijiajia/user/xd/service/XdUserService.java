package cn.caijiajia.user.xd.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.utils.StrUtils;
import cn.caijiajia.user.common.xd.XdUserInfoResp;
import cn.caijiajia.user.xd.dao.XdUserDao;
import cn.caijiajia.user.xd.dao.XdUserRegistryDao;
import cn.caijiajia.user.xd.domain.XdUser;
import cn.caijiajia.user.xd.domain.XdUserRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 中禾信用户服务
 */
@Service
@RequiredArgsConstructor
public class XdUserService {
    private final XdUserDao xdUserDao;
    private final XdUserRegistryDao xdUserRegistryDao;

    /**
     * 根据uid查询中禾信用户信息
     *
     * @param uid 用户ID
     * @return 中禾信用户信息
     */
    public XdUserInfoResp getUserInfo(String uid) {
        XdUser user = xdUserDao.findByUid(uid);
        XdUserRegistry userRegistry = xdUserRegistryDao.findByUid(uid);
        if (user == null && userRegistry == null) {
            throw new CjjClientException(404, "用户不存在");
        }
        // 只有注册数据，用户信息还没有同步过去，仅返回注册数据
        if (user == null) {
            XdUserInfoResp userInfo = new XdUserInfoResp();
            BeanUtils.copyProperties(userRegistry, userInfo);
            userInfo.setMobile(StrUtils.getSafeMobile(userInfo.getMobile()));
            return userInfo;
        }
        // 存在用户信息，以用户信息为准
        XdUserInfoResp userInfo = new XdUserInfoResp();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setMobile(StrUtils.getSafeMobile(userInfo.getMobile()));
        return userInfo;
    }
}
