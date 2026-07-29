package cn.caijiajia.channelcore.service.common.user;

import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户信息处理辅助类
 *
 * <p>提供用户状态判断相关的辅助方法,支持通过灰度开关({@link CommonGraySwitch#USER_STATUS_ADAPTED})
 * 在新老用户状态逻辑之间切换。</p>
 *
 * <p>职责说明:</p>
 * <ul>
 *   <li>判断用户是否注销(支持灰度切换)</li>
 *   <li>封装用户状态相关的业务判断逻辑</li>
 * </ul>
 *
 * <p>使用场景:</p>
 * <ul>
 *   <li>在 channelcore-service 模块中判断用户状态</li>
 *   <li>灰度开关开启时使用 userAvailable 字段判断</li>
 *   <li>灰度开关关闭时使用原有 status 枚举判断</li>
 * </ul>
 *
 * @author liuchenglong
 * @date 2025-11-04 16:30
 */
@Component
public class UserInfoHelper {

    @Autowired
    private ConfigsUtil configsUtil;


    /**
     * 用户状态是否注销
     *
     * @param status        用户状态
     * @param userAvailable 用户是否可用
     * @return true-注销 false-非注销
     */
    public boolean isUserCancelled(Meta.Status status, Boolean userAvailable) {
        // 用户中心用户状态优化，channelcore进行适配
        if (configsUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null)) {
            return Boolean.FALSE.equals(userAvailable);
        }
        // 适配前的逻辑
        return Meta.Status.CLOSED.equals(status) || Meta.Status.CHANGE_MOBILE.equals(status);
    }

    /**
     * 用户状态是否注销
     *
     * @param userVo 用户信息
     * @return true-注销 false-非注销
     */
    public boolean isUserCancelled(UserVo userVo) {
        return userVo != null && isUserCancelled(userVo.getStatus(), userVo.getUserAvailable());
    }
}
