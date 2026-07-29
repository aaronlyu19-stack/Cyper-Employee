package cn.caijiajia.channelcoreapi.integration.user;

import cn.caijiajia.channelcoreapi.domain.user.ApiChangeMobileBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserRegistryBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 调用还款应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IUserDelegator extends IDelegator {

    /**
     * 用户注册
     *
     * @param channel 渠道
     * @param mobile  手机号
     * @param uid  uid
     * @return UserBO
     */
    UserBO userRegistry(String channel, String mobile, String uid);

    /**
     * 按uid和channel查询用户信息
     *
     * @param uid uid
     * @return UserBO
     */
    UserBO getUserByUidAndChannel(String uid, String channel);

    /**
     * 按手机号和渠道查询用户信息
     *
     * @param mobile 手机号
     * @param channel 渠道
     * @return UserBO
     */
    UserBO getUserByMobileAndChannel(String mobile, String channel);

    /**
     * 修改手机号
     *
     * @param uid uid
     * @param channel 渠道
     * @param newMobile 新手机号
     */
    default void changeMobile(String uid, String channel, String newMobile){
    }

    /**
     * 用户注销
     *
     * @param channel 渠道
     * @param uid  uid
     */
    default void close(String channel, String uid){

    }

    /**
     * 用户注册
     *
     * @param channel 渠道
     * @param mobile  手机号
     * @return 用户
     */
    UserBO openLogin(String channel, String mobile);

    /**
     * 按手机号查询用户信息
     * 已注销不会返回
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    UserBO getUserInfoByMobile(String mobile);

    /**
     * 按手机号查询用户信息
     * 返回全部用户状态
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    UserBO getUserInfoByMobileWithAllStatus(String mobile);

    /**
     * 按uid查询用户信息
     * 返回全部用户状态
     *
     * @param uid uid
     * @return UserBO
     */
    UserBO getUserInfoUid(String uid);

    /**
     * 用户初始化
     *
     * @param mobile 手机号
     * @return 用户
     */
    UserBO initUser(String channel, String mobile, String uid);

    /**
     * 修改手机号
     *
     * @param mobile 手机号
     * @param uid    uid
     */
    void changeMobile(String mobile, String uid);

    /**
     * 根据手机号获取用户注册信息
     *
     * @param mobile 手机号
     * @return 用户注册信息
     */
    default UserRegistryBO getUserRegistryByMobile(String mobile) {
        return null;
    }

    /**
     * api修改手机号
     *
     * @param apiChangeMobileBO API修改手机号请求对象
     */
    default void apiChangeMobile(ApiChangeMobileBO apiChangeMobileBO) {
        // do nothing
    }

    /**
     * 用户注销
     *
     * @param uid uid
     */
    void closeUser(String uid);
}
