package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgRequest;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


/**
 * <strong>业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/api_yqg/gateway")
public class YqgCreditController extends YqgBusinessMainController {

    /**
     * 授信申请
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/credit/apply", method = RequestMethod.POST)
    @ResponseBody
    public Object creditApply(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.CREDIT_APPLY.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.CREDIT_APPLY.getMethod(), request, headers);
    }

    /**
     * 授信结果查询
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/credit/result", method = RequestMethod.POST)
    @ResponseBody
    public Object queryCredit(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.QUERY_CREDIT.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.QUERY_CREDIT.getMethod(), request, headers);
    }

    /**
     * 授信结果查询
     *
     * @param requestBody
     * @param headers
     * @return
     */
    @RequestMapping(value = "/yqg/api/v2/credit/limit", method = RequestMethod.POST)
    @ResponseBody
    public Object queryLimit(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.CREDIT_LIMIT.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.CREDIT_LIMIT.getMethod(), request, headers);
    }


}
