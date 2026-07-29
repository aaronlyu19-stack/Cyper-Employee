package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;


/**
 * 用于API相关标签处理获取
 *
 *  */
@Controller
@RequestMapping("/api")
public class FeatureController extends BaseController {

    @Resource
    private FeatureService featureService;


    /**
     * 用于API相关标签处理获取
     * uid
     * channel
     * scene
     * key
     *
     *  */
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.requestBody,HttpLogItem.responseBody})
    @RequestMapping(value = "/feature", method = RequestMethod.GET)
    @ResponseBody
    public JSON getFeature(@RequestParam(value = "uid",required = false) String uid,
                                 @RequestParam("channel") String channel,
                                 @RequestParam("scene") String scene,
                                 @RequestParam(value = "key",required = false) String key,
                                 @RequestParam(value = "orderNo",required = false) String orderNo) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("orderNo",orderNo);
        JSON result= featureService.getFeature(uid,channel,scene,key);
        HttpReqContextLocal.clear();
        return result;
    }



}
