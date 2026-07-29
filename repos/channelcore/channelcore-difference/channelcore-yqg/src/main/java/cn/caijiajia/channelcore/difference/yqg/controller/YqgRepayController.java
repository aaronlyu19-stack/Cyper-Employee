package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgRequest;
import com.alibaba.fastjson.JSON;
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
public class YqgRepayController extends YqgBusinessMainController {

    @RequestMapping(value = "/yqg/api/v1/repayment/getRepayPlan", method = RequestMethod.POST)
    @ResponseBody
    public Object repayPlan(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.REPAY_PLAN.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.REPAY_PLAN.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v1/repayment/getRepayDetail", method = RequestMethod.POST)
    @ResponseBody
    public Object repayTrial(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.REPAY_TRIAL.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.REPAY_TRIAL.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v2/repay", method = RequestMethod.POST)
    @ResponseBody
    public Object repaySubmit(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.REPAY_SUBMIT.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.REPAY_SUBMIT.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v2/repay/result", method = RequestMethod.POST)
    @ResponseBody
    public Object repayResult(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.REPAY_RESULT.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.REPAY_RESULT.getMethod(), request, headers);
    }

}
