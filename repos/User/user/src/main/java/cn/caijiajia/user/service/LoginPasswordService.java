package cn.caijiajia.user.service;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.passplus.common.constants.CipherTypes;
import cn.caijiajia.passplus.common.constants.LockStatus;
import cn.caijiajia.passplus.common.req.ModifyPasswordReq;
import cn.caijiajia.passplus.common.req.PasswordReq;
import cn.caijiajia.passplus.common.resp.PasswordLockStatusResp;
import cn.caijiajia.passplus.common.resp.PasswordSetResp;
import cn.caijiajia.passplus.common.resp.PasswordVerificationResp;
import cn.caijiajia.passplus.feignclient.PassplusServiceFeignClient;
import cn.caijiajia.securityservice.common.constant.ErrorResponseConstants;
import cn.caijiajia.securityservice.common.req.LoginPasswordReq;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.feignDelegate.SecurityserviceFeignDelegator;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.securityservice.common.constant.ErrorResponseConstants.*;

/**
 * PasswordService
 *
 * @author kancy
 * @date 2020/12/1 19:34
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LoginPasswordService {

    private final PassplusServiceFeignClient passplusServiceFeignClient;
    private final SecurityserviceFeignDelegator securityserviceFeignDelegator;

    private final Configs configs;

    /**
     * passplus登录密码类型
     */
    private static final String LOGIN_PASSWORD_TYPE = "LOGIN";

    /**
     * 错误码的对照表
     * 考虑到错误message 映射的复杂性且意义不是很大，message直接取passplus的message
     * key: passplus的错误码 ， value：对应到 security service 的错误码
     */
    private static final Map<Integer, Integer> ERROR_CODE_MAPPINGS = new HashMap<>();
    {
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_NOT_EXISTS_ERROR_CODE, USER_NOT_EXISTS_ERROR_CODE);
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_ALREADY_EXISTS_ERROR_CODE, ErrorResponseConstants.LOGIN_PASSWORD_ALREADY_EXISTS_ERROR_CODE);
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_ERROR_CODE, LOGINPWD_ERROR_CODE);
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_LOCKED_CODE, ErrorResponseConstants.LOGINPWD_LOCKED_CODE);
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_NOT_VALID_ERROR_CODE, ErrorResponseConstants.LOGIN_PASSWORD_NOT_VALID_ERROR_CODE);
        ERROR_CODE_MAPPINGS.put(cn.caijiajia.passplus.common.constants.ErrorResponseConstants.PASSWORD_EXPIRED_ERROR_CODE, ErrorResponseConstants.LOGIN_PASSWORD_EXPIRED_ERROR_CODE);
    }

    /**
     * 验证登录密码
     * @param pwdReq
     */
    public void verifyLoginPassword(LoginPasswordReq pwdReq){
        if (useSecurityServicePwdService()){
            securityserviceFeignDelegator.verifyLoginPassword(pwdReq);
            return;
        }
        // 生产走这里
        try {
            log.info("走passplus服务verifyLoginPassword：{}", pwdReq.getUid());
            PasswordReq passwordReq = initLoginPasswordReq(pwdReq);
            PasswordVerificationResp resp = passplusServiceFeignClient.verifyPassword(passwordReq);

            //适配原来的返回结果
            adapterProcessResponse(resp.getCode(), resp.getMessage());
        } catch (HttpClientException e) {
            log.error("验证登录密码失败：{}", e.getMessage());
            adapterProcessResponse(e.getErrorBody());
        } catch (GeneralSecurityException e) {
            log.error("验证登录密码失败：{}", e.getMessage());
            throw new CjjServerException(e);
        }
    }

    /**
     * 设置登录密码
     * @param pwdReq
     */
    public void setLoginPassword(LoginPasswordReq pwdReq){
        if (useSecurityServicePwdService()){
            securityserviceFeignDelegator.setLoginPassword(pwdReq);
            return;
        }
        try {
            log.info("走passplus服务setLoginPassword：{}", pwdReq.getUid());
            PasswordReq passwordReq = initLoginPasswordReq(pwdReq);
            passplusServiceFeignClient.setPassword(passwordReq);
        } catch (HttpClientException e) {
            log.error("设置登录密码失败：{}", e.getMessage());
            adapterProcessResponse(e.getErrorBody());
        } catch (GeneralSecurityException e) {
            log.error("设置登录密码失败：{}", e.getMessage());
            throw new CjjServerException(e);
        }
    }

    /**
     * 重置登录密码
     * @param pwdReq
     */
    public void resetLoginPassword(LoginPasswordReq pwdReq){
        if (useSecurityServicePwdService()){
            securityserviceFeignDelegator.setLoginPassword(pwdReq);
            return;
        }
        try {
            log.info("走passplus服务resetLoginPassword：{}", pwdReq.getUid());
            PasswordReq passwordReq = initLoginPasswordReq(pwdReq);
            passplusServiceFeignClient.resetPassword(passwordReq);
        } catch (HttpClientException e) {
            log.error("重置登录密码失败：{}", e.getMessage());
            adapterProcessResponse(e.getErrorBody());
        } catch (GeneralSecurityException e) {
            log.error("重置登录密码失败：{}", e.getMessage());
            throw new CjjServerException(e);
        }
    }

    /**
     * 修改登录密码
     * @param originPassword
     * @param newPassword
     */
    public void modifyLoginPassword(LoginPasswordReq originPassword, LoginPasswordReq newPassword){
        if (useSecurityServicePwdService()){
            securityserviceFeignDelegator.verifyLoginPassword(originPassword);
            securityserviceFeignDelegator.setLoginPassword(newPassword);
            return;
        }

        try {
            log.info("走passplus服务modifyLoginPassword：{}", newPassword.getUid());
            ModifyPasswordReq modifyPasswordReq = new ModifyPasswordReq();
            modifyPasswordReq.setBizId(newPassword.getUid());
            modifyPasswordReq.setSkVersion(originPassword.getSkVersion());
            modifyPasswordReq.setOriginPassword(originPassword.getCipherLoginPwd());
            modifyPasswordReq.setNewPassword(newPassword.getCipherLoginPwd());
            modifyPasswordReq.setPasswordType(LOGIN_PASSWORD_TYPE);
            modifyPasswordReq.setCipherType(isBangcleVersion() ? CipherTypes.C_SECRET_BANG : CipherTypes.C_SECRET);
            passplusServiceFeignClient.modifyPassword(modifyPasswordReq);
        } catch (HttpClientException e) {
            log.error("修改登录密码失败：{}", e.getMessage());
            adapterProcessResponse(e.getErrorBody());
        } catch (GeneralSecurityException e) {
            log.error("修改登录密码失败：{}", e.getMessage());
            throw new CjjServerException(e);
        }
    }

    /**
     * 获取登录密码锁定信息
     * @param uid
     * @return
     */
    public Map<String, Object> getLoginPwdLockedInfo(String uid){
        if (useSecurityServicePwdService()){
            return securityserviceFeignDelegator.getLoginPwdLockedInfo(uid);
        }

        // 1.调用passplus服务
        log.info("走passplus服务getLoginPwdLockedInfo：{}", uid);
        Map<String, Object> info = Maps.newHashMap();
        PasswordLockStatusResp resp = null;
        try {
            resp = passplusServiceFeignClient.checkLockStatus(uid, LOGIN_PASSWORD_TYPE);
        } catch (HttpClientException e) {
            log.error("获取登录密码锁定信息失败：{}", e.getMessage());
            adapterProcessResponse(e.getErrorBody());
        }

        //2.适配结果
        if (resp != null) {
            info.put("lockStatus", adaptLockStatus(resp.getLockStatus()));
            if (resp.getLockTo() != null && resp.getLockStatus() == LockStatus.LOCKED) {
                info.put("lockMsg", String.format(ErrorResponseConstants.LOGINPWD_LOCKED_MESSAGE,
                        new DateTime(resp.getLockTo()).toString("HH:mm")));
            }
        }
        return info;
    }

    /**
     * 初始化登录密码请求对象
     * @param pwdReq
     * @return
     */
    private PasswordReq initLoginPasswordReq(LoginPasswordReq pwdReq) {
        PasswordReq passwordReq = new PasswordReq();
        passwordReq.setBizId(pwdReq.getUid());
        passwordReq.setSkVersion(pwdReq.getSkVersion());
        passwordReq.setPassword(pwdReq.getCipherLoginPwd());
        passwordReq.setPasswordType(LOGIN_PASSWORD_TYPE);
        passwordReq.setCipherType(isBangcleVersion() ? CipherTypes.C_SECRET_BANG : CipherTypes.C_SECRET);
        return passwordReq;
    }

    /**
     * 是否使用SecurityService服务的密码服务
     * @return
     */
    private boolean useSecurityServicePwdService() {
        return configs.getPwdServiceMovePassplusSwitch() != 1;
    }

    /**
     * 棒棒键盘
     * @return
     */
    private boolean isBangcleVersion() {
        if(Objects.isNull(ParameterThreadLocal.getIv())){
            return false;
        }
        return ParameterThreadLocal.getIv() > configs.getBangcleSecurityKeyboardAppVersion();
    }

    /**
     * 适配响应结果，passplus response ->  security service response
     *
     * @param errorBody    影响码
     */
    private void adapterProcessResponse(String errorBody) {
        //1.根据 passplus 的错误码映射到security service 错误码
        if (StringUtils.isEmpty(errorBody)) {
            return;
        }
        ErrorResponse errorResponse = JSON.parseObject(errorBody, ErrorResponse.class);
        adapterProcessResponse(errorResponse.getCode(), errorResponse.getMessage());
    }


    /**
     * 适配响应结果，passplus response ->  security service response
     *
     * @param code         响应code
     * @param message
     */
    private void adapterProcessResponse(Integer code, String message) {
        //1.根据 passplus 的错误码映射到security service 错误码
        if (code == ErrorResponseConstants.DEFAULT_SUCCESS_CODE) {
            return;
        }
        Integer errorCode = ERROR_CODE_MAPPINGS.get(code);
        errorCode = errorCode == null ? code : errorCode;
        throw new CjjClientException(errorCode, adaptMessageByErrorCode(errorCode, message));
    }

    /**
     * 适配message
     *
     * @param errorCode 错误code
     * @param message   pp 的message
     * @return
     */
    private String adaptMessageByErrorCode(Integer errorCode, String message) {
        switch (errorCode) {
            case USER_NOT_EXISTS_ERROR_CODE:
                return USER_NOT_EXISTS_ERROR_MESSAGE;
            case DECRYPT_ERROR_CODE:
                return DECRYPT_ERROR_MESSAGE;
            default:
                return message;
        }
    }

    /**
     * 根据枚举适配sc的结果
     *
     * @param lockStatus
     * @return
     */
    private int adaptLockStatus(LockStatus lockStatus) {
        if (lockStatus == LockStatus.NORMAL) {
            return 0;
        } else if (lockStatus == LockStatus.TO_BE_UNLOCK) {
            return 1;
        } else {
            return 2;
        }
    }


    /**
     * 判断用户是否设置过登录密码
     * @param uid uid
     * @return 是否设置过登录密码
     */
    // 测试点
    public boolean userIsSetLoginPassword(String uid) {
        PasswordSetResp passwordSetResp = passplusServiceFeignClient.checkIfSet(uid, LOGIN_PASSWORD_TYPE);
        if (passwordSetResp == null) {
            return false;
        }else{
            return passwordSetResp.isSet();
        }
    }

}
