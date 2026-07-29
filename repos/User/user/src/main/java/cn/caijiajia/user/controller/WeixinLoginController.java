package cn.caijiajia.user.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.req.WeixinRegisterReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.service.WeixinUserLoginService;
import cn.caijiajia.user.service.WeixinUserLoginThirdPartyService;
import cn.caijiajia.user.utils.MobileUtil;
import cn.caijiajia.user.utils.doubleWriter.DoubleReaderUtils;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 微信联合登陆相关接口
 * @author luzhenyu
 * @date 2020/02/11
 */
@Api("微信联合登陆相关接口")
@RestController
public class WeixinLoginController {

    @Resource
    private WeixinUserLoginService weixinUserLoginService;
    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;
    @Resource
    private UserService userService;
    @Autowired
    private SwitchConfig switchConfig;

    @ApiOperation("unionId查询绑定信息")
    @RequestMapping(value = "/weixin/info", method = RequestMethod.GET)
    public WeixinUserInfoResp getWeixinUserInfo(@RequestParam(value = "unionId", required = false) String unionId, @RequestParam(value = "uid", required = false) String uid) {
        return weixinUserLoginService.getWeixinUserInfoProxy(unionId, uid);
    }

    @ApiOperation("通过uid查询微信绑定列表")
    @RequestMapping(value = "/weixin/infos/{uid}", method = RequestMethod.GET)
    public List<WeixinUserInfoResp> getWeixinUserInfos(@PathVariable("uid") String uid) {
        // userauth，用来判断每个uid只能绑定5个unionid。
        return DoubleReaderUtils.doubleReaderReturnListObject(
                "WeixinLoginController.getWeixinUserInfos"
                , switchConfig.getUserThirdUserAppBindLoginCheck()
                , ()->weixinUserLoginService.getWeixinUserInfos(uid)
                , ()->weixinUserLoginThirdPartyService.getWeixinUserInfos(uid)
                , "unionId"
                , Arrays.asList("openId","unionId","bindStatus"));
    }

    @ApiOperation("unionId查询用户信息")
    @RequestMapping(value = "/weixin/{unionId}/user", method = RequestMethod.GET)
    public UserVo getHbUserInfo(@PathVariable("unionId") String unionId) {
        UserVo hbUserInfo = weixinUserLoginService.getHbUserInfo(unionId);
        if (hbUserInfo != null) {
            hbUserInfo.setMobile(MobileUtil.mobileRemoveSuffix(hbUserInfo.getMobile()));
        }
        return hbUserInfo;
    }

    @ApiOperation("微信注册")
    @RequestMapping(value = "/weixin/register", method = RequestMethod.POST)
    public UserVo registerWeixinUser(@RequestBody @Valid WeixinRegisterReq weixinRegisterReq) throws GeneralSecurityException {
        UserVo userVo = weixinUserLoginService.registerWeixinUser(weixinRegisterReq);
        if (userVo != null) {
            userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
        }
        return userVo;
    }

    @ApiOperation("unionId查询绑定信息")
    @RequestMapping(value = "/weixin/{mobile}/info", method = RequestMethod.GET)
    public WeixinUserInfoResp getWeixinUserInfoByMobile(@PathVariable("mobile") String mobile) {
        return weixinUserLoginService.getWeixinUserInfoByMobile(mobile);
    }

    @ApiOperation("微信登陆解除绑定接口")
    @RequestMapping(value = "/weixin/login/unbind", method = RequestMethod.GET)
    public void unbind() {
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();
        userService.verifySession(uid, sessionId);

        DoubleWriterUtils.doubleWriterNoReturn(
                "WeixinLoginController.unbind"
                , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                , ()-> weixinUserLoginService.unbind(uid)
                , ()-> weixinUserLoginThirdPartyService.unbind(uid)
        );


    }

    @ApiOperation("微信登陆内部解除绑定接口")
    @RequestMapping(value = "/weixin/login/inner/unbind", method = RequestMethod.GET)
    public void innerUnbind(@RequestParam(value = "uid", required = false) String uid,
                       @RequestParam(value = "verifySession", required = false, defaultValue = "true") Boolean verifySession) {
        if (StringUtils.isBlank(uid)){
            uid = ParameterThreadLocal.getUid();
        }
        if (Objects.equals(verifySession, Boolean.TRUE)){
            String sessionId = ParameterThreadLocal.getSessionId();
            userService.verifySession(uid, sessionId);
        }
        String finalUid = uid;
        DoubleWriterUtils.doubleWriterNoReturn(
                "WeixinLoginController.innerUnbind"
                , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                , ()-> weixinUserLoginService.unbind(finalUid)
                , ()-> weixinUserLoginThirdPartyService.unbind(finalUid)
        );
    }

    @ApiOperation("微信登陆解除绑定接口")
    @RequestMapping(value = "/weixin/{unionId}/login", method = RequestMethod.POST)
    public UserVo weixinLogin(@PathVariable("unionId") String unionId, @RequestBody DeviceInfo deviceInfo) throws GeneralSecurityException {
        UserVo userVo = weixinUserLoginService.weixinLogin(unionId, deviceInfo, deviceInfo.getTraceBo());
        if (userVo != null) {
            userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
        }
        return userVo;
    }

}
