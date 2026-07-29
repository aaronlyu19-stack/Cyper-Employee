package cn.caijiajia.user.channeluser.controller;

import cn.caijiajia.user.common.channeluser.req.ChannelChangeMobileReq;
import cn.caijiajia.user.common.channeluser.req.ChannelCloseReq;
import cn.caijiajia.user.common.channeluser.req.ChannelUserRegistryReq;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.channeluser.service.ChannelUserService;
import cn.caijiajia.user.utils.StringConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 渠道用户Controller
 * @author : claude
 * @date : 2025/10/29
 */
@RestController
@RequestMapping("/channelUser")
@Slf4j
public class ChannelUserController {

    @Autowired
    private ChannelUserService channelUserService;

    /**
     * 渠道用户注册
     * @param req 注册请求
     * @return 用户信息
     */
    @PostMapping("/userRegistry")
    public ChannelUserResp userRegistry(@RequestBody @Valid ChannelUserRegistryReq req) {
        log.info("渠道用户注册请求: channel={}, mobile={}, uid={}",
                req.getChannel(),
                StringConvertUtils.antiDesensitization(req.getMobile()),
                req.getUid());
        return channelUserService.userRegistry(req);
    }

    /**
     * 根据UID和渠道查询用户
     * @param uid 用户ID
     * @param channel 渠道
     * @return 用户信息
     */
    @GetMapping("/getUserByUidAndChannel")
    public ChannelUserResp getUserByUidAndChannel(@RequestParam("uid") String uid, @RequestParam("channel") String channel) {
        log.info("根据UID和渠道查询用户: uid={}, channel={}", uid, channel);
        return channelUserService.getUserByUidAndChannel(uid, channel);
    }

    /**
     * 根据手机号和渠道查询用户
     * @param mobile 手机号
     * @param channel 渠道
     * @return 用户信息
     */
    @GetMapping("/getUserByMobileAndChannel")
    public ChannelUserResp getUserByMobileAndChannel(@RequestParam("mobile") String mobile, @RequestParam("channel") String channel) {
        log.info("根据手机号和渠道查询用户: mobile={}, channel={}",
                StringConvertUtils.antiDesensitization(mobile),
                channel);
        return channelUserService.getUserByMobileAndChannel(mobile, channel);
    }

    /**
     * 根据UID查询用户列表(所有渠道)
     * @param uid 用户ID
     * @return 用户信息列表
     */
    @GetMapping("/getUserByUid")
    public List<ChannelUserResp> getUserByUid(@RequestParam("uid") String uid) {
        log.info("根据UID查询用户列表: uid={}", uid);
        return channelUserService.getUserByUid(uid);
    }

    /**
     * 修改手机号
     * @param req 修改手机号请求
     */
    @PostMapping("/changeMobile")
    public void changeMobile(@RequestBody @Valid ChannelChangeMobileReq req) {
        log.info("修改手机号请求: channel={}, uid={}, newMobile={}",
                req.getChannel(),
                req.getUid(),
                StringConvertUtils.antiDesensitization(req.getNewMobile()));
        channelUserService.changeMobile(req);
    }

    /**
     * 注销用户
     * @param req 注销请求
     */
    @PostMapping("/close")
    public void close(@RequestBody @Valid ChannelCloseReq req) {
        log.info("注销用户请求: channel={}, uid={}", req.getChannel(), req.getUid());
        channelUserService.close(req);
    }
}
