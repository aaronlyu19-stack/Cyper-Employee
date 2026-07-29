package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppNewHomePageInfo;
import cn.caijiajia.hbloandeal.common.bo.QuickAction;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.EnjoyPayAppHomePageService;
import cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.EnjoyPayMainPageService;
import cn.caijiajia.hbloandeal.service.security.UserSecurityService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/enjoyPay/app")
public class EnjoyPayAppController {

    @Autowired
    private CcpBaseService ccpBaseService;

    @Autowired
    private EnjoyPayAppHomePageService enjoyPayAppHomePageService;

    @Autowired
    private EnjoyPayMainPageService enjoyPayMainPageService;

    @Autowired
    private UserSecurityService userSecurityService;

    /**
     * 还享花app首页
     */
    @RequestMapping(value = "/home", method = RequestMethod.GET)
    public EnjoyPayAppHomePageInfo getEnjoyPayAppMainPage(){
        String uid = ParameterThreadLocal.getUid();
        if (StringUtils.isNotEmpty(uid)) {
            userSecurityService.verifyToken();
        }
        return enjoyPayAppHomePageService.enjoyPayAppMainPage(uid);
    }

    /**
     * 还享花app二维码展示
     */
    @RequestMapping(value = "/display/qrCode", method = RequestMethod.GET)
    public QuickAction getQuickAction(){
        ccpBaseService.verifySession();
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayAppHomePageService.getQuickAction(uid);
    }

    /**
     * 还享花新版app首页
     */
    @RequestMapping(value = "/v2/home", method = RequestMethod.GET)
    public EnjoyPayAppNewHomePageInfo getEnjoyPayAppNewMainPage(){
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayMainPageService.getEnjoyPayAppMainPage(uid);
    }

    /**
     * 还享花新版app首页-公告栏
     */
    @RequestMapping(value = "/announcements/{type}", method = RequestMethod.GET)
    public Map<String, Object> getAnnouncements(@PathVariable String type){
        return enjoyPayMainPageService.getAnnouncements(ParameterThreadLocal.getUid(),type);
    }

}

