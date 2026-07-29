package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgRequest;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


/**
 * <strong>绑卡业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/api_yqg/gateway")
public class YqgCardController extends YqgBusinessMainController {

    /**
     * 支持的银行列表查询
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/bank/support", method = RequestMethod.POST)
    @ResponseBody
    public Object queryBank(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.QUERY_BANK.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.QUERY_BANK.getMethod(), request, headers);
    }

    /**
     * 获取用户已绑银行卡列表
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/bank/cardList", method = RequestMethod.POST)
    @ResponseBody
    public Object queryCard(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.QUERY_CARD.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.QUERY_CARD.getMethod(), request, headers);
    }

    /**
     * 绑卡发送短信验证码
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/bank/bind", method = RequestMethod.POST)
    @ResponseBody
    public Object bindCard(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.BIND_CARD.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.BIND_CARD.getMethod(), request, headers);
    }

    /**
     * 短信验证码校验
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/code/verify", method = RequestMethod.POST)
    @ResponseBody
    public Object signingCard(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.SIGNING_CARD_SYNC.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.SIGNING_CARD_SYNC.getMethod(), request, headers);
    }


}
