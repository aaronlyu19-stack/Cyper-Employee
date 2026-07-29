package cn.caijiajia.user.zhx.controller;

import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordQueryReq;
import cn.caijiajia.user.common.resp.PagingResp;
import cn.caijiajia.user.common.zhx.ZhxUserSmsRecordResp;
import cn.caijiajia.user.common.zhx.ZhxUserInfoResp;
import cn.caijiajia.user.zhx.service.ZhxUserService;
import cn.caijiajia.user.zhx.service.ZhxUserSmsRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器，提供用户信息查询和用户发送短信记录查询功能。
 */
@RestController
@RequiredArgsConstructor
public class ZhxUserController {
    private final ZhxUserService zhxUserService;
    private final ZhxUserSmsRecordService zhxUserSmsRecordService;

    /**
     * 查询用户发送短信记录
     * @param uid 用户ID
     * @param req 短信记录查询请求对象
     * @return 分页响应对象，包含用户短信记录列表
     * @see ZhxUserSmsRecordQueryReq
     * @see PagingResp
     * @see ZhxUserSmsRecordResp
     */
    @GetMapping("/zhx/users/{uid}/sms-records")
    public PagingResp<ZhxUserSmsRecordResp> queryUserSmsRecords(@PathVariable String uid, ZhxUserSmsRecordQueryReq req) {
        return zhxUserSmsRecordService.queryUserSmsRecords(uid, req);
    }

    /**
     * 用户信息查询
     * @param uid 用户ID
     * @return 用户信息响应对象
     * @see ZhxUserInfoResp
     */
    @GetMapping("/zhx/users/{uid}/info")
    public ZhxUserInfoResp userInfo(@PathVariable String uid) {
        return zhxUserService.getUserInfo(uid);
    }
}
