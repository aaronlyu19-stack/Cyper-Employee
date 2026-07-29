package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.customercenter.customer.feignclient.UserFeignForCustomerCenterClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.ChannelUserFeignClient;
import cn.caijiajia.user.feignclient.UserFeignClient;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static cn.caijiajia.customercenter.base.constants.CustomerCenterToBConstants.SHUSER_NAME;
import static cn.caijiajia.customercenter.base.constants.CustomerCenterToBConstants.ZHXUSER_NAME;

/**
 * 校验用户是否存在
 *
 * @author 付晓飞
 * @date 2024/6/3 2:53 下午
 */
@Component
public class UserExistVerifyItem {

    @Value("${feign.user.name:user}")
    private String feignName;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private UserFeignForCustomerCenterClient userFeignForCustomerCenterClient;

    @Autowired
    private ChannelUserFeignClient channelUserFeignClient;

    @Autowired
    private CustomerSwitchConfigs customerSwitchConfigs;

    /**
     * 校验用户是否存在
     *
     * @param uid     用户id
     * @param channel 渠道
     * @throws CjjClientException 校验未通过时，抛出 CjjClientException
     */
    public void verify(String uid, String channel) {
        if (feignName.equalsIgnoreCase(SHUSER_NAME)) {
            try {
                UserVo userInfo = userFeignClient.getUserInfo(uid);
                if (userInfo == null) {
                    ExceptionUtil.throwVerifyException(CodeEnum.USER_NOT_EXIST, uid);
                }
                if (customerSwitchConfigs.getUserStatusVerify() == 1) {
                    if (BooleanUtils.isFalse(userInfo.getUserAvailable())) {
                        ExceptionUtil.throwVerifyException(CodeEnum.USER_CLOSE_ERROR, uid);
                    }
                } else {
                    if (Meta.Status.CLOSED.equals(userInfo.getStatus()) || Meta.Status.CHANGE_MOBILE.equals(userInfo.getStatus())) {
                        ExceptionUtil.throwVerifyException(CodeEnum.USER_CLOSE_ERROR, uid);
                    }
                }
            } catch (Exception e) {
                LogUtil.warn("用户校验异常", "userVerify", e, uid);
                ExceptionUtil.throwVerifyException(CodeEnum.USER_VERIFY_ERROR, uid);
            }
            return;
        }
        verifyToB(uid, channel);

    }

    /**
     * 对主体用户进行校验
     *
     * @param uid     用户ID
     * @param channel 渠道
     */
    private void verifyToB(String uid, String channel) {
        try {
            // 当 feignName 为 zhxuser 时 并在灰度内时，使用 ChannelUserFeignClient
            if (feignName.equalsIgnoreCase(ZHXUSER_NAME) && customerSwitchConfigs.getUserQueryByChannelSwitch() == 1) {
                ChannelUserResp userInfo = channelUserFeignClient.getUserByUidAndChannel(uid, channel);
                if (userInfo == null) {
                    ExceptionUtil.throwVerifyException(CodeEnum.USER_NOT_EXIST, uid);
                }
                if ("CLOSED".equals(userInfo.getStatus())) {
                    ExceptionUtil.throwVerifyException(CodeEnum.USER_CLOSE_ERROR, uid);
                }
            } else {
                // 其他主体使用 UserFeignForCustomerCenterClient
                UserRegistryResp userInfo = userFeignForCustomerCenterClient.getUserRegistry(uid);
                if (userInfo == null) {
                    ExceptionUtil.throwVerifyException(CodeEnum.USER_NOT_EXIST, uid);
                }
                if ("CLOSED".equalsIgnoreCase(userInfo.getStatus())) {
                    ExceptionUtil.throwVerifyException(CodeEnum.USER_CLOSE_ERROR, uid);
                }
            }
        } catch (Exception e) {
            LogUtil.warn("用户校验异常", "userVerify", e, uid);
            ExceptionUtil.throwVerifyException(CodeEnum.USER_VERIFY_ERROR, uid);
        }
    }
}
