package cn.caijiajia.user.xd.controller;

import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.xd.XdUserInfoResp;
import cn.caijiajia.user.common.xd.XdUserSmsRecordQueryReq;
import cn.caijiajia.user.common.xd.XdUserSmsRecordResp;
import cn.caijiajia.user.xd.service.XdUserService;
import cn.caijiajia.user.xd.service.XdUserSmsRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器，提供用户信息查询和用户发送短信记录查询功能。
 */
@RestController
@RequiredArgsConstructor
public class XdUserController {
    private final XdUserService xdUserService;
    private final XdUserSmsRecordService xdUserSmsRecordService;

    /**
     * 查询用户发送短信记录
     * @param uid 用户ID
     * @param req 短信记录查询请求对象
     * @return 分页响应对象，包含用户短信记录列表
     * @see XdUserSmsRecordQueryReq
     * @see PagingResp
     * @see XdUserSmsRecordResp
     */
    @GetMapping("/xd/users/{uid}/sms-records")
    public PagingResp<XdUserSmsRecordResp> queryUserSmsRecords(@PathVariable String uid, XdUserSmsRecordQueryReq req) {
        return xdUserSmsRecordService.queryUserSmsRecords(uid, req);
    }

    /**
     * 用户信息查询
     * @param uid 用户ID
     * @return 用户信息响应对象
     * @see XdUserInfoResp
     */
    @GetMapping("/xd/users/{uid}/info")
    public XdUserInfoResp userInfo(@PathVariable String uid) {
        return xdUserService.getUserInfo(uid);
    }
}
