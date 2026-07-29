package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.UserChannelReq;
import cn.caijiajia.user.common.resp.UserChannelResp;
import cn.caijiajia.user.service.UserChannelService;
import cn.caijiajia.user.utils.DataSourceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * created by likun on 2018/6/21
 */
@RestController
public class UserChannelController {

    @Autowired
    UserChannelService userChannelService;

    /**
     * 用户渠道登记
     * @param userChannelReq
     */
    @RequestMapping(value = "/channel/registered", method = RequestMethod.POST)
    public void registered (@Valid @RequestBody UserChannelReq userChannelReq) {
        DataSourceUtil.setDataSourceByAppName(userChannelReq.getFromAppName(), false);
        DataSourceUtil.setDataSourceByUserId(userChannelReq.getUid());
        userChannelService.registered(userChannelReq);
    }

    @RequestMapping(value = "/channel/{uid}", method = RequestMethod.GET)
    public UserChannelResp getUserChannelByUid(@PathVariable String uid) {
        DataSourceUtil.setDataSourceByUserId(uid);
        return userChannelService.getUserChannelByUid(uid);
    }
}
