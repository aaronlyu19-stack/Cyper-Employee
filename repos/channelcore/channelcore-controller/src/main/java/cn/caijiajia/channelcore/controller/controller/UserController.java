package cn.caijiajia.channelcore.controller.controller;


import cn.caijiajia.channelcore.components.api.CreditApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.components.service.user.UserConverter;
import cn.caijiajia.channelcore.components.service.user.UserIntegrationService;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.req.UserChangeRegisterRequest;
import cn.caijiajia.channelcore.req.UserCloseRegisterRequest;
import cn.caijiajia.channelcore.req.UserRegisterRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.UserRegisterResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * @Author: Xia Yu
 * @Description: 用户
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "用户")
@RestController
public class UserController {

    @Autowired
    private UserIntegrationService userIntegrationService;

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;


    @Autowired
    private UserConverter userConverter;



    /**
     * 用户注册
     */

    @ApiOperation(value = "用户注册")
    @RequestMapping(value = "/user/register", method = RequestMethod.POST)
    public ChannelResp register(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, UserRegisterRequest.class,
                (bizRequest) -> userConverter.convertReq(bizRequest),
                (bizBo) -> userIntegrationService.register(bizBo),
                (bizBo) -> userConverter.convertUserRegisterRes(bizBo));
    }

    /**
     * 用户更改手机号
     */
    @ApiOperation(value = "用户更改手机号")
    @RequestMapping(value = "/user/changeRegisterInfo", method = RequestMethod.POST)
    public ChannelResp changeRegisterInfo(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, UserChangeRegisterRequest.class,
                (bizRequest) -> userConverter.convertReq(bizRequest),
                (bizBo) -> userIntegrationService.changeRegisterInfo(bizBo),
                (bizBo) -> userConverter.convertRes(bizBo));
    }

    /**
     * 用户注销
     */
    @ApiOperation(value = "用户注销")
    @RequestMapping(value = "/user/close", method = RequestMethod.POST)
    public ChannelResp closeRegister(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, UserCloseRegisterRequest.class,
                (bizRequest) -> userConverter.convertUserCloseBo(bizRequest),
                (bizBo) -> userIntegrationService.closeRegister(bizBo),
                (bizBo) -> userConverter.convertRes(bizBo));
    }


}
