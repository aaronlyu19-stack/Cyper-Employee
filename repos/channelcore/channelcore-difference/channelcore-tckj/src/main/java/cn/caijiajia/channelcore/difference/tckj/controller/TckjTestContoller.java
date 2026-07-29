package cn.caijiajia.channelcore.difference.tckj.controller;

import cn.caijiajia.channelcore.difference.tckj.service.credit.TckjUserImageService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/api_tckj")
public class TckjTestContoller extends BaseController {

    @Autowired
    private TckjUserImageService tckjUserImageService;

    @RequestMapping(value = "/test/openapi/v2/pic/trans", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public String picTrans(@RequestBody String url) {
        Map<String, ImageInfoReq> userImages = tckjUserImageService.getUserImages(url, url, url);
        // 执行方法
        return JSONUtil.toJsonStr(userImages);
    }

}
