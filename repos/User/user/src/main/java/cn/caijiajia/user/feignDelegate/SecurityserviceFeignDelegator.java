package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.securityservice.common.req.*;
import cn.caijiajia.securityservice.common.resp.DecryptedResp;
import cn.caijiajia.securityservice.common.resp.GenerateOtpResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.Map;

/**
 * @author zhangjiwei
 * @date 2019/8/1
 */
@FeignClient(value = "securityservice", path = "/securityservice")
public interface SecurityserviceFeignDelegator {

    @RequestMapping(value = "/verifySign", method = RequestMethod.POST)
    void verifySign(@RequestBody Map<String, Object> params);


    /**
     * 设置登录密码（服务端设置默认登录密码专用）
     *
     * @param form
     */
    @RequestMapping(value = "/setPlainLoginPwd", method = RequestMethod.POST)
    void setPlainLoginPassword(@Valid @RequestBody PlainLoginPasswordReq form);

    @RequestMapping(value = "/loginPwdLockedInfo", method = RequestMethod.GET)
    Map<String, Object> getLoginPwdLockedInfo(@RequestParam("uid") String uid);

    /**
     * 设置登录密码
     *
     * @param form
     */
    @RequestMapping(value = "/setLoginPwd", method = RequestMethod.POST)
    void setLoginPassword(@Valid @RequestBody LoginPasswordReq form);


    /**
     * 验证登录密码
     *
     * @param form
     */
    @RequestMapping(value = "/verifyLoginPwd", method = RequestMethod.POST)
    void verifyLoginPassword(@Valid @RequestBody LoginPasswordReq form);

    @RequestMapping(value = "/decrypt", method = RequestMethod.POST)
    DecryptedResp decrypt(@Valid @RequestBody DecryptReq form);


    @RequestMapping(value = "/otp/generate", method = RequestMethod.POST)
    GenerateOtpResp generate(@Valid @RequestBody GenerateOtpReq generateOtpReq);

    @RequestMapping(value = "/otp/verify", method = RequestMethod.POST)
    void verify(@Valid @RequestBody VerifyOtpReq verifyOtpReq);

}
