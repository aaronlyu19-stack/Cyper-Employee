package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户校验服务
 *
 * @author liuchenglong
 * @date 2025-02-25 14:19
 */
@Service("apiUserCheckService")
public class UserCheckService {

    @Autowired
    private UserService userService;

    /**
     * 用户状态是否关闭
     *
     * @param uid 用户id
     * @param channel 渠道
     * @return Y-关闭 N-开启
     */
    public Indicator userStatusIsClosed(String uid, String channel) {
        UserBO userBO = userService.getUserInfoUidAndChannel(uid, channel);
        return userBO == null || userService.isUserUnavailable(userBO) ? Indicator.Y : Indicator.N;
    }
}
