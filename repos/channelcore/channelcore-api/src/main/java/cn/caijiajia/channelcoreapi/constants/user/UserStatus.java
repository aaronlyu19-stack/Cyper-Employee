package cn.caijiajia.channelcoreapi.constants.user;

/**
 * <pre>
 * 用户状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
public enum UserStatus {
    /**
     * 正常
     */
    NORMAL,
    /**
     * 未设置密码
     */
    NO_PASSWORD,
    /**
     * 注销
     */
    CLOSED,
    /**
     * 已修改手机号-修改手机号状态（在修改手机号场景中，手机号被抢占）
     * <strong>认为注销</strong>
     */
    CHANGE_MOBILE,
    /**
     * API修改手机号状态（在API修改手机号场景中，手机号被抢占）
     * <strong>认为注销</strong>
     */
    API_REPLACE,
    /**
     * 手机号异常状态（手机号被二次放号）
     * <strong>认为注销</strong>
     */
    MOBILE_INVALID,

    ;

    /**
     * 判断用户是否注销
     * 方法已过时，请勿使用
     *
     * @param userStatus 用户状态
     * @return 是否注销
     */
    @Deprecated
    public static boolean isClosed(UserStatus userStatus) {
        return CLOSED.equals(userStatus) || CHANGE_MOBILE.equals(userStatus);
    }


}
