package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.common.bo.ChannelInfo;
import cn.caijiajia.hbloandeal.common.bo.MainPageInfo;
import cn.caijiajia.hbloandeal.common.resp.HugeLoanJumpUrlResp;
import cn.caijiajia.hbloandeal.service.MainPageInfoService;
import cn.caijiajia.hbloandeal.service.mainpage.AppMainPageInfoService;
import cn.caijiajia.hbloandeal.service.mainpage.HugeAndLargeLoanUrlHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author shehong
 * @date 2019/2/18
 */

@RestController
@Api(description = "首页")
public class MainPageController {


    @Autowired
    private MainPageInfoService mainPageInfoService;

    @Autowired
    private AppMainPageInfoService appMainPageInfoService;

    @Autowired
    private HugeAndLargeLoanUrlHandler urlHandler;

    /**
     * H5首页
     *
     * @return
     */
    @RequestMapping(value = "/mainPageInfo", method = RequestMethod.GET)
    @ApiOperation("H5首页主要信息")
    public MainPageInfo getMainPage() {
        return mainPageInfoService.getMainPage();
    }

    /**
     * H5首页渠道信息
     *
     * @return
     */
    @RequestMapping(value = "/getMainPageChannelInfo", method = RequestMethod.GET)
    @ApiOperation("H5首页渠道信息")
    public ChannelInfo getChannelInfo() {
        return mainPageInfoService.getChannelInfo();
    }

    /**
     * 还呗app首页
     *
     * @return
     */
    @RequestMapping(value = "/appMainPage", method = RequestMethod.GET)
    @ApiOperation("app首页主要信息")
    public AppMainPageInfo getAppMainPage() {
        return appMainPageInfoService.getMainPageV6();
    }

    /**
     * 大额贷首页卡片跳转链接
     *
     * @return
     */
    @RequestMapping(value = "/getHugeLoanUrl", method = RequestMethod.GET)
    @ApiOperation("app首页大额贷首页卡片跳转链接")
    public HugeLoanJumpUrlResp getHugeLoanUrl() {
        String uid = ParameterThreadLocal.getUid();
        return urlHandler.getHugeAndLargeLoanUrl(uid);
    }
}
