package cn.caijiajia.user.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.service.userBasicV2.UserServiceV2;
import cn.caijiajia.user.utils.DataSourceUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by maoxiaofeng on 2020/2/27.
 */
@RestController
public class UserV2Controller {


    @Resource
    private UserServiceV2 userServiceV2;

    /**
     * 验证token（需要验证用户是否已注销）
     * @param uid uid
     * @param userToken token
     */
    @RequestMapping(value = "/verifyToken/{uid}", method = RequestMethod.GET)
    public void verifyToken(@PathVariable String uid, @RequestParam("userToken") String userToken) {
        DataSourceUtil.setDataSourceByUserId(uid);
        userServiceV2.verifyToken(uid, userToken, true);
    }


    /**
     * 验证tokenV2（不验证用户是否已经注销）
     * @param uid uid
     * @param userToken token
     */
    @RequestMapping(value = "/verifyTokenV2/{uid}", method = RequestMethod.GET)
    public void verifyTokenV2(@PathVariable("uid") String uid, @RequestParam("userToken") String userToken) {
        userServiceV2.verifyToken(uid, userToken, false);
    }


    /**
     * 获取用户基本信息V2
     *
     * @return
     */
    @RequestMapping(value = "/users/v2/{uid}", method = RequestMethod.GET)
    public Map<String, Object> getUserBasicV2(@PathVariable String uid, @RequestParam("userToken") String userToken) {
        DataSourceUtil.setDataSourceByUserId(uid);
        ParameterThreadLocal.setUid(uid);
        ParameterThreadLocal.setToken(userToken);
        return userServiceV2.getUserBasicV2();
    }
}
