package cn.caijiajia.channelcoreapi.integration.user.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.UserMapping;
import cn.caijiajia.channelcoreapi.domain.user.ApiChangeMobileBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserRegistryBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import cn.caijiajia.userauth.common.req.ApiChangeMobileReq;
import cn.caijiajia.userauth.feignclient.UserauthFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * <pre>
 * 调用用户应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class HbUserDelegator extends BaseHbDelegator implements IUserDelegator {

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private UserauthFeignClient userAuthFeignClient;


    /**
     * 用户注册
     *
     * @param channel 渠道
     * @param mobile  手机号
     * @param uid  uid
     * @return UserBO
     */
    @Override
    public UserBO userRegistry(String channel, String mobile, String uid) {
        return openLogin(channel, mobile);
    }

    /**
     * 用户注册
     *
     * @param mobile 手机号
     * @return 用户
     */
    @Override
    public UserBO openLogin(String channel, String mobile) {
        return this.apply(() -> {
            ParameterThreadLocal.setRequestChannel(channel);
            final UserVo userVo = userFeignClient.openLogin(mobile);
            return UserMapping.INSTANCE.convertUserBO(userVo);
        });
    }

    /**
     * 按手机号查询用户信息
     * 已注销不会返回
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    @Override
    public UserBO getUserByMobileAndChannel(String mobile, String channel) {
        return getUserInfoByMobile(mobile);
    }

    /**
     * 按手机号查询用户信息
     * 已注销不会返回
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoByMobile(String mobile) {
        return super.apply(() -> {
            try {
                final UserVo userVo = userFeignClient.getUserInfoByMobile(mobile);
                return UserMapping.INSTANCE.convertUserBO(userVo);
            } catch (Exception e) {
                log.warn("查询用户信息失败! mobile:{}, error {}", mobile, e.getMessage());
                return null;
            }
        });
    }

    /**
     * 按手机号查询用户信息
     * 返回全部用户状态
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoByMobileWithAllStatus(String mobile) {
        return super.apply(() -> {
            final UserVo userVo = userFeignClient.getUserInfoByMobileWithAllStatus(mobile);
            return UserMapping.INSTANCE.convertUserBO(userVo);
        });
    }

    /**
     * 按uid查询用户信息
     *
     * @param uid uid
     * @return UserBO
     */
    @Override
    public UserBO getUserByUidAndChannel(String uid, String channel){
        return getUserInfoUid(uid);
    }

    /**
     * 按uid查询用户信息
     * 返回全部用户状态
     *
     * @param uid uid
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoUid(String uid) {
        return super.apply(() -> {
            try {
                final UserVo userVo = userFeignClient.getUserInfo(uid);
                return UserMapping.INSTANCE.convertUserBO(userVo);
            } catch (Exception e) {
                log.warn("查询用户信息失败! uid:{}, error {}", uid, e.getMessage());
                return null;
            }
        });
    }

    @Override
    public UserBO initUser(String channel, String mobile, String uid) {
        return null;
    }

    @Override
    public void changeMobile(String mobile, String uid) {
    }

    @Override
    protected String callError() {
        return CallError.CALL_USER_ERROR.getMsg();
    }

    /**
     * 调用外部系统委托方法
     * 无入参
     *
     * @param supplier 执行函数
     * @param <R>      出参泛型
     * @return 返回值
     */
    @Override
    protected <R> R apply(Supplier<R> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            throw this.handleThrowable(e, ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), this.callError());
        }
    }

    protected ApiBizException handleThrowable(Throwable e, int errorCode, String errorMsg) {
        String clientMessage = e.getMessage();
        if (e instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e;
            String errorBody = httpClientException.getErrorBody();
            clientMessage = Optional.ofNullable(errorBody).map(JSON::parseObject)
                    .map(json -> json.getString("developerMessage"))
                    .orElse(e.getMessage());
        } else if (e instanceof CjjException) {
            clientMessage = ((CjjException) e).getDeveloperMessage();
        }
        try {
            Object code = JSONPath.read(clientMessage, "$.code");
            // 6074-该手机号注册次数超限，请更换号码后重试
            if (Objects.equals(code, 6074)) {
                return new ApiBizException(ResponseEnum.USER_MOBILE_REGISTER_TIME_OVER_LIMIT, errorMsg + "_" + clientMessage);
            }
        } catch (Exception ignore) {
            log.warn("HbUserDelegator parse clientMessage error:{}", clientMessage);
            return new ApiBizException(errorCode, errorMsg + "_" + clientMessage, e);
        }
        return new ApiBizException(errorCode, errorMsg + "_" + clientMessage, e);
    }

    @Override
    public UserRegistryBO getUserRegistryByMobile(String mobile) {
        return super.apply(() -> {
            final UserRegistryResp userRegistryResp = userFeignClient.getUserRegistryByMobile(mobile);
            return UserMapping.INSTANCE.convertToUserRegistryBO(userRegistryResp);
        });
    }

    @Override
    public void apiChangeMobile(ApiChangeMobileBO apiChangeMobileBO) {
        super.apply(() -> {
            ApiChangeMobileReq apiChangeMobileReq = UserMapping.INSTANCE.convertToApiChangeMobileReq(apiChangeMobileBO);
            userAuthFeignClient.apiChangeMobile(apiChangeMobileReq);
        });
    }

    @Override
    public void closeUser(String uid) {

    }
}
