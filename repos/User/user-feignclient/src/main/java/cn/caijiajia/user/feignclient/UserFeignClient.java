package cn.caijiajia.user.feignclient;


import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.req.*;
import cn.caijiajia.user.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhangjiwei
 * @date 2019/8/1
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface UserFeignClient {

    /**
     * 手机号检查
     * @param mobile 手机号
     */
    @GetMapping("/mobileCheck/{mobile}")
    void mobileCheck(@PathVariable("mobile") String mobile);

    /**
     * 是否是虚拟手机号
     *
     * @param mobile 手机号
     */
    @GetMapping("/isVirtualMobile/{mobile}")
    boolean isVirtualMobile(@PathVariable("mobile") String mobile);
    /**
     * 是否是虚拟手机号(为虚拟手机号时，抛出异常)
     *
     * @param mobile 手机号
     */
    @GetMapping("/isVirtualMobileWithException/{mobile}")
    void isVirtualMobileWithException(@PathVariable("mobile") String mobile);

    /**
     * 获取用户基本信息
     *
     * @return
     */
    @RequestMapping(value = "/users/{uid}", method = RequestMethod.GET)
    UserBasic getUserBasic(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken);

    /**
     * token校验
     * @param uid
     * @param userToken
     * @return
     */
    @RequestMapping(value = "/verifyToken/{uid}", method = RequestMethod.GET)
    void verifyToken(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken);

    /**
     * 验证tokenV2（不验证用户是否已经注销）
     *
     * @param uid       uid
     * @param userToken token
     */
    @RequestMapping(value = "/verifyTokenV2/{uid}", method = RequestMethod.GET)
    void verifyTokenV2(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken);

    /**
     * 获取用户基本信息
     *
     * @return
     */
    @RequestMapping(value = "/users/v2/{uid}", method = RequestMethod.GET)
    UserBasic getUserBasicV2(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken);

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param mobile
     */
    @RequestMapping(value = "/getUserInfoByMobile", method = RequestMethod.GET)
    UserVo getUserInfoByMobile(@RequestParam("mobile") String mobile);

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param mobile
     */
    @RequestMapping(value = "/getUserInfoByMobileWithAllStatus", method = RequestMethod.GET)
    UserVo getUserInfoByMobileWithAllStatus(@RequestParam("mobile") String mobile);

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param uid
     */
    @RequestMapping(value = "/getUserInfo", method = RequestMethod.GET)
    UserVo getUserInfo(@RequestParam("uid") String uid);

    @RequestMapping(value = "/weixin/getUserInfoByOpenId", method = RequestMethod.GET)
    Map<String, Object> getUserInfoByOpenId(@RequestParam("openId") String openId);

    /**
     * 根据手机号获取 uids，内部调用
     *
     * @param mobiles
     * @return
     */
    @RequestMapping(value = "/queryUidsByMobiles", method = RequestMethod.POST)
    List<String> getUidsByMobiles(@RequestBody List<String> mobiles);

    /**
     * 设置登录密码
     *
     * @param setLoginPwdReq
     * @return
     */
    @RequestMapping(value = "/setLoginPwd", method = RequestMethod.POST)
    SessionResp setLoginPwd(@RequestBody SetLoginPwdReq setLoginPwdReq);

    @GetMapping("/setUnionLoginPwd/{uid}")
    void setUnionLoginPwd(@PathVariable("uid") String uid);

    /**
     * 校验session
     * 前端主动校验时调用 (comment by machoa at 2018/10/30)
     *
     * @param sessionForm
     */
    @RequestMapping(value = "/verifySession", method = RequestMethod.POST)
    void verifySession(@RequestBody VerifySessionReq sessionForm);

    /**
     * 登录，供新设备验证成功后内部调用
     *
     * @return
     */
    @RequestMapping(value = "/inner/login", method = RequestMethod.POST)
    UserVo userInnerLogin(@RequestBody InnerLoginReq innerLoginForm);

    /**
     * 请求注册／密码更改重置等的验证动码 (POST)
     *
     * @param params
     * @param type
     * @return
     */
    @RequestMapping(value = "/vcode/{type}", method = RequestMethod.POST)
    VcodeResp requestVcodeV1Post(@RequestBody Map<String, Object> params, @PathVariable("type") String type);

    @RequestMapping(value = "/internalVerifyVcode", method = RequestMethod.POST)
    SessionResp verifyVcode(@RequestBody InternalVerifyVcodeReq req);

    @RequestMapping(value = "/getUidByMobileHash", method = RequestMethod.GET)
    String getUidByMobileHash(@RequestParam("mobileHash") String mobileHash);

    /**
     * 更换手机号审核禁止用户加锁
     *
     * @param lockUserReq
     */
    @RequestMapping(value = "/user/lock", method = RequestMethod.POST)
    void lockUserRegister(@RequestBody LockUserReq lockUserReq);

    /**
     * 更换手机号审核用户注册解锁
     *
     * @param lockUserReq
     */
    @RequestMapping(value = "/user/unlock", method = RequestMethod.POST)
    void unlockUserRegister(@RequestBody LockUserReq lockUserReq);


    @RequestMapping(value = "/weixin/getOpenId", method = RequestMethod.POST)
    Map<String, Object> getOpenId(@RequestBody WeiXinReq weiXinReq);

    /**
     * 获取用户 APP 的激活渠道信息
     *
     * @param uid
     * @param cjjId
     * @return
     */
    @RequestMapping(value = "/v2/appChannel", method = RequestMethod.GET)
    GetAppChannelResp getAppChannelV2(@RequestParam("uid") String uid, @RequestParam("cjjId") String cjjId);

    /**
     * 用户渠道登记
     *
     * @param userChannelReq
     */
    @RequestMapping(value = "/channel/registered", method = RequestMethod.POST)
    void registered(@RequestBody UserChannelReq userChannelReq);

    @RequestMapping(value = "/channel/{uid}", method = RequestMethod.GET)
    UserChannelResp getUserChannelByUid(@PathVariable("uid") String uid);

    /**
     * 根据用户首次登陆信息获取用户激活渠道信息
     *
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/firstlogin/appChannel", method = RequestMethod.GET)
    AppChannelResp getAppChannelByLoginRecord(@RequestParam("uid") String uid, @RequestParam("appName") String appName);

    /**
     * 根据uid和appName获取用户首次登陆的信息
     *
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/login/first/record", method = RequestMethod.GET)
    UserLoginRecordResp getFirstLoginRecord(@RequestParam("uid") String uid, @RequestParam("appName") String appName);

    /**
     * 根据uid和appName列表精确获取用户首次登陆的信息
     *
     * @param uid
     * @param appNames
     * @return
     */
    @RequestMapping(value = "/exact/login/first/record", method = RequestMethod.GET)
    UserLoginRecordResp getExactFirstLoginRecord(@RequestParam("uid") String uid, @RequestParam("appNames") String appNames);

    @RequestMapping(value = "/weixin/isBindHbPublicAccount", method = RequestMethod.GET)
    IsBindHbPublicAccountResp isBindHbPublicAccount(@RequestParam(value = "uid") String uid);

    /**
     * 保存用户设备可信任信息
     *
     * @param userAuthorizedDevicesReq
     */
    @RequestMapping(value = "/user/saveUserAuthorizedDevices", method = RequestMethod.POST)
    void saveUserAuthorizedDevices(@RequestBody UserAuthorizedDevicesReq userAuthorizedDevicesReq);


    /**
     * 根据mobile查询不同数据源下的所有uid
     *
     * @param mobile
     * @return
     */
    @RequestMapping(value = "/queryUidsByMobileFromDiffDs", method = RequestMethod.GET)
    List<String> getUidsByMobileFromDiffDs(@RequestParam("mobile") String mobile);

    @RequestMapping(value = "/weixin/getOpenidByUid", method = RequestMethod.GET)
    List<String> getOpenidByUid(@RequestParam(name = "uid") String uid);

    /**
     * 注册NO_PASSWORD用户
     */
    @RequestMapping(value = "/openLogin/{mobile}", method = RequestMethod.POST)
    UserVo openLogin(@PathVariable("mobile") String mobile);

    /**
     * 注册
     */
    @RequestMapping(value = "/register/{mobile}", method = RequestMethod.POST)
    UserVo register(@PathVariable("mobile") String mobile, @RequestBody DeviceInfo deviceInfo);

    /**
     * 修改用户信息
     */
    @RequestMapping(value = "/users/{uid}", method = RequestMethod.PUT)
    void userOperPutUserProfile(@RequestBody UserProfileReq userProfileForm, @PathVariable("uid") String uid);

    /**
     * 修改用户信息，内部调用
     * @param userProfileForm
     */
    @RequestMapping(value = "/users/{uid}/internal", method = RequestMethod.PUT)
    void userOperPutUserProfileInternal(@RequestBody UserProfileReq userProfileForm, @PathVariable("uid") String uid);

    @RequestMapping(value = "/register/{mobile}/lock", method = RequestMethod.GET)
    Boolean isUserLockRegister(@PathVariable("mobile") String mobile);

    /**
     * 设置登陆密码
     * @param req
     * @return
     */
    @RequestMapping(value = "/setLoginPwdWithOTP", method = RequestMethod.POST)
    UserVo setLoginPwdWithOTP(@Valid @RequestBody SetLoginPwdWithOTPReq req);

    /**
     * uid获取登陆信息
     * @param uid
     * @param deviceInfo
     * @return
     */
    @RequestMapping(value = "/{uid}/login", method = RequestMethod.POST)
    UserVo loginByUid(@PathVariable("uid") String uid, @RequestBody DeviceInfo deviceInfo);

    /**
     * uid获取登陆信息 (可传登录方式)
     * @param uid
     * @param req
     * @return
     */
    @RequestMapping(value = "/{uid}/login", method = RequestMethod.POST)
    UserVo loginByUid(@PathVariable("uid") String uid, @RequestBody LoginByUidReq req);


    /**
     * 给饿了么h5用的，
     * 如果手机号未注册，就注册。
     * 并登录。
     * @param mobile
     * @param req
     * @return
     */
    @RequestMapping(value = "/registAndLogin/{mobile}", method = RequestMethod.POST)
    UserVo registAndLoginByMobile(@PathVariable("mobile") String mobile, @RequestBody LoginByUidReq req);

    /**
     * 查询deviceId
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/deviceid/query", method = RequestMethod.GET)
    String queryDeviceId(@RequestParam("uid") String uid, @RequestParam("appName") String appName);

    /**
     * 是否有注销历史
     *
     * @param mobile 手机号
     */
    @RequestMapping(value = "/user/cancel/{mobile}", method = RequestMethod.GET)
    boolean hasCancelHistory(@PathVariable("mobile") String mobile);

    /**
     * 获取用户注销详情
     *
     * @param mobile 手机号
     */
    @GetMapping("/cancel/detail")
    UserCancelDetailInfo getUserCancelDetail(@RequestParam(value = "mobile", required = false) String mobile, @RequestParam(value = "uid", required = false) String uid);

    /**
     * 登出
     *
     * @param uid
     */
    @RequestMapping(value = "/api/logout/{uid}", method = RequestMethod.GET)
    void userApiLogout(@PathVariable("uid") String uid);

    @GetMapping("/getFirstLoginChannel")
    String getFirstLoginChannel(@RequestParam("uid") String uid);

    @GetMapping("/queryLastestCjjIdIsSame/{uid}")
    Integer queryLastestCjjIdIsSame(@PathVariable("uid") String uid);

    @PostMapping("/mini/ChangeMobile")
    void miniChangeMobile(@RequestBody Map<String,Object> miniChangeMobileInfo);

    /**
     * 获取最新的session更新时间
     */
    @RequestMapping(value = "/getLatestSessionUpdatedAt", method = RequestMethod.GET)
    Date getLatestSessionUpdatedAt(@RequestParam("uid") String uid);

    /**
     * 用户注册
     * @param userRegistryReq 请求体
     * @return 响应
     */
    @PostMapping("/userRegistry")
    UserRegistryResp userRegistry(@RequestBody @Valid UserRegistryReq userRegistryReq);
    /**
     * 根据手机号获取用户注册信息
     * @param mobile 手机号
     * @return 用户注册信息
     */
    @GetMapping("/getUserRegistryByMobile")
    UserRegistryResp getUserRegistryByMobile(@RequestParam("mobile") String mobile);
    /**
     * 根据uid获取用户注册信息
     * @param uid uid
     * @return 用户注册信息
     */
    @GetMapping("/getUserRegistry")
    UserRegistryResp getUserRegistry(@RequestParam("uid") String uid);

    /**
     * 根据uid、手机号查询用户信息（保持和老接口的逻辑一致）
     * @param queryUserRegistryReq 请求体
     * @return 用户注册信息
     */
    @PostMapping("queryUserRegistry")
    UserRegistryResp queryUserRegistry(@RequestBody QueryUserRegistryReq queryUserRegistryReq);

    /**
     * 根据uid、手机号批量查询用户信息（保持和老接口的逻辑一致）
     * @param batchQueryUserRegistryReq 请求体
     * @return 用户注册信息
     */
    @PostMapping("queryUserRegistryList")
    List<UserRegistryResp> queryUserRegistryList(@RequestBody BatchQueryUserRegistryReq batchQueryUserRegistryReq);


    /**
     * 根据手机号查询用户注册表中的所有信息
     * @param mobile 手机号
     * @return 用户注册信息列表
     */
    @GetMapping("/getAllUserRegistryByMobile")
    List<UserRegistryInfoResp> getAllUserRegistryByMobile(@RequestParam("mobile") String mobile);

    /**
     * 根据手机号查询所有用户信息
     * @param mobile 手机号
     * @return 响应
     */
    @GetMapping("/getALLUserByMobileLike")
    List<UserV2> getALLUserByMobileLike(@RequestParam("mobile") String mobile);


    /**
     * 二次放号，释放手机号
     *
     * @param releaseMobileReq 要释放手机号的uid
     * @return 响应
     */
    @PostMapping("/releaseMobile")
    UserResponseData<Object> releaseMobile(@RequestBody ReleaseMobileReq releaseMobileReq);


    /**
     * 用户注销接口
     *
     * @param closeReq 注销请求
     */
    @PostMapping("/closeUser")
    void closeUser(@RequestBody @Valid CloseReq closeReq);

    /**
     * 打开推荐位开关
     *
     * @param req req
     * @return 响应
     */
    @PostMapping("/recommend/switch")
    void recommendSwitch(@Valid @RequestBody RecommendSwitchReq req);

    /**
     * 获取推荐位开关的值
     *
     * @param uid uid
     * @return 推荐开关的值 ON:打开|OFF:关闭
     */
    @GetMapping("/get/recommend/switch")
    String getRecommendSwitch(@RequestParam("uid") String uid);

}
