package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.req.WeixinRegisterReq;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.common.resp.WeixinUserInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 微信登陆相关
 * @author luzhenyu
 * @date 2020/02/11
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface WeixinUserFeignClient {

    /**
     * unionId获取微信绑定相关信息，unionId,uid至少传1个
     * @param unionId
     * @param uid
     * @return 查不到返回null
     */
    @RequestMapping(value = "/weixin/info", method = RequestMethod.GET)
    WeixinUserInfoResp getWeixinUserInfo(@RequestParam(value = "unionId", required = false) String unionId, @RequestParam(value = "uid", required = false) String uid);

    /**
     * unionId获取用户信息
     * @param unionId
     * @return 查不到返回null
     */
    @RequestMapping(value = "/weixin/{unionId}/user", method = RequestMethod.GET)
    UserVo getUserInfo(@PathVariable("unionId") String unionId);

    /**
     * 通过uid查询微信绑定列表
     */
    @GetMapping("/weixin/infos/{uid}")
    List<WeixinUserInfoResp> getWeixinUserInfos(@PathVariable("uid") String uid);

    /**
     * 微信注册新用户
     * @param weixinRegisterReq
     * @return
     */
    @RequestMapping(value = "/weixin/register", method = RequestMethod.POST)
    UserVo registerWeixinUser(@RequestBody WeixinRegisterReq weixinRegisterReq);

    /**
     * 手机号获取绑定信息
     * @param mobile
     * @return
     */
    @RequestMapping(value = "/weixin/{mobile}/info", method = RequestMethod.GET)
    WeixinUserInfoResp getWeixinUserInfoByMobile(@PathVariable("mobile") String mobile);

    /**
     * 微信登陆解绑
     */
    @RequestMapping(value = "/weixin/login/unbind", method = RequestMethod.GET)
    void unbind();

    /**
     * 微信登陆解绑
     */
    @RequestMapping(value = "/weixin/login/inner/unbind", method = RequestMethod.GET)
    void innerUnbind(@RequestParam(value = "uid", required = false) String uid,
                     @RequestParam(value = "verifySession", required = false, defaultValue = "true") Boolean verifySession);


    /**
     * 第三方平台用户ids保存或更新接口(微信，百度，支付宝，抖音小程序)
     * @param req
     */
    @PostMapping("/saveOrUpdateThirdPartyPlatformUser")
    void saveOrUpdateThirdPartyPlatformUser(@RequestBody @Valid ThirdIdsSaveOrUpdateReq req);

    /**
     * 根据uid查询绑定的第三方用户
     * @param thirdPartyPlatform
     * @param uid
     */
    @GetMapping("/getThirdPartyPlatformUserByUid")
    List<ThirdIdsGetResp> getThirdPartyPlatformUserByUid(@RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid);


    /**
     * 根据uid查询最新绑定的第三方用户
     * @param thirdPartyPlatform
     * @param uid
     * @return
     */
    @GetMapping("/getLastedThirdPartyPlatformUserByUid")
    ThirdIdsGetResp getLastedThirdPartyPlatformUserByUid(@RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid);


    /**
     * 根据uid/appId/thirdPartyPlatform查询绑定的第三方用户
     */
    @GetMapping("/getThirdPartyPlatformUserByUidAppId")
    ThirdIdsGetResp getThirdPartyPlatformUserByUidAppId(@RequestParam("appId")String appId , @RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid);

    @GetMapping(value = "/weixin/getFollowInfoByOpenidAndAppId")
    Boolean getFollowInfoByOpenidAndAppId(@RequestParam("openId") String openId,@RequestParam("appId")String appId);

    /**
     * 根据openid，获取绑定的用户信息
     *
     * @param openId openId
     * @return 绑定的用户信息
     */
    @GetMapping("/getUserInfoByOpenId")
    UserVo getUserInfoByOpenId(@RequestParam("openId") String openId);

    /**
     * 小程序登录自动绑定
     *
     * @param req req
     */
    @PostMapping("/miniAppLoginAutoBindThirdPartyPlatformUser")
    void miniAppLoginAutoBindThirdPartyPlatformUser(@RequestBody @Valid ThirdIdsSaveOrUpdateReq req);
}
