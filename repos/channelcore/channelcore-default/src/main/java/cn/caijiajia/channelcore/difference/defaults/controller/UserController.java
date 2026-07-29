package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.service.userinfo.UserInfoService;
import cn.caijiajia.productbase.common.resp.UserInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户相关接口
 *
 * @author wangtaotao
 */
@RestController
@Api("用户相关接口类")
public class UserController {

    @Autowired
    private UserInfoService userInfoService;

    /**
     * 查询是否API用户信息接口
     *
     * @param uid 用户id
     * @return 用户信息
     */
    @ApiOperation("查询是否API用户信息接口")
    @RequestMapping(value = "/getUserInfo", method = RequestMethod.GET)
    public UserInfoResp getUserInfo(@RequestParam("uid") String uid) {
        return userInfoService.getUserInfo(uid);
    }

    /**
     * 查询渠道用户信息接口
     *
     * @param uid 用户id
     * @return 用户信息
     */
    @ApiOperation("查询渠道用户信息接口")
    @RequestMapping(value = "/api/user/detail", method = RequestMethod.GET)
    public String apiUserDetail(@RequestParam("uid") String uid) {
        return userInfoService.apiUserDetail(uid);
    }

}
