package cn.caijiajia.channelcore.openapi.controller;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.constants.SystemConstant;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;


/**
 * 你我贷渠道业务主入口
 *
 * @author wangtaotao
 */
@Controller
@ResponseBody
@RequestMapping(value = "/openapi/NWD")
public class OpenApiNwdMainController extends OpenApiBusinessMainController {

    private static final Map<String,String> urlRouteKeyMap = Maps.newHashMap();

    static {
        urlRouteKeyMap.put("/std/v1/entry",RouteKey.ACCESS);
        urlRouteKeyMap.put("/std/v1/apply",RouteKey.CREDIT_APPLY);
        urlRouteKeyMap.put("/std/v1/apply-result",RouteKey.QUERY_CREDIT);
        urlRouteKeyMap.put("/std/v1/queryRemainAmount",RouteKey.CREDIT_LIMIT);
        urlRouteKeyMap.put("/std/v1/bank-list",RouteKey.QUERY_BANK);
        urlRouteKeyMap.put("/std/v1/bind-result",RouteKey.QUERY_CARD);
        urlRouteKeyMap.put("/std/v1/pre-bindcard",RouteKey.BIND_CARD);
        urlRouteKeyMap.put("/std/v1/bindcard",RouteKey.SIGNING_CARD);
        urlRouteKeyMap.put("/std/v1/confirmSms/check",RouteKey.TRADE_SMS);
        urlRouteKeyMap.put("/std/v1/confirmSms/submit",RouteKey.TRADE_SMS_VERIFY);
        urlRouteKeyMap.put("/std/v1/contract",RouteKey.SCENE_AGREE);
        urlRouteKeyMap.put("/std/v1/trial",RouteKey.LEND_TRIAL);
        urlRouteKeyMap.put("/std/v1/confirm",RouteKey.LEND_SUBMIT);
        urlRouteKeyMap.put("/std/v1/repayment-result",RouteKey.LEND_QUERY);
        urlRouteKeyMap.put("/std/v1/repay/queryPlan",RouteKey.REPAY_PLAN);
        urlRouteKeyMap.put("/std/v1/repay/trial",RouteKey.REPAY_TRIAL);
        urlRouteKeyMap.put("/std/v1/repay/submit",RouteKey.REPAY_SUBMIT);
        urlRouteKeyMap.put("/std/v1/repay/queryResult",RouteKey.REPAY_QUERY);
        urlRouteKeyMap.put("/std/v1/url",RouteKey.GET_EQUITY_USER_URL);
        urlRouteKeyMap.put("/std/v1/benefit/bill",RouteKey.QUERY_EQUITY_ORDER);
    }

    /**
     * 你我贷请求路由
     * @param request request
     * @param headers headers
     * @param req req
     * @return Object
     */
    @PostMapping(value = "/std/v1/**")
    public Object nwdHandle(@RequestBody Object request, @RequestHeader HttpHeaders headers, HttpServletRequest req) {
        String url = req.getRequestURI();
        String apiUrl = StringUtils.substringAfter(url,"/NWD");
        String routeKey = urlRouteKeyMap.get(apiUrl);
        return super.handle(SystemConstant.NWD_ROUTENAME, routeKey, request, headers);
    }


    /**
     * 测试请求路由
     * @param request request
     * @param headers headers
     * @param req req
     * @return Object
     */
    @PostMapping(value = "/test/**")
    public Object test(@RequestBody JSONObject request, @RequestHeader HttpHeaders headers, HttpServletRequest req) {
        String url = req.getRequestURI();
        String apiUrl = StringUtils.substringAfter(url,"/test");
        String routeKey = urlRouteKeyMap.get(apiUrl);
        request.put("profile", "test");
        return this.handle(SystemConstant.NWD_ROUTENAME, routeKey, request, headers);
    }
}
