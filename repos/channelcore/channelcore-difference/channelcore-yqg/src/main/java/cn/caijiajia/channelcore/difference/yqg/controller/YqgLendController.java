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
public class YqgLendController extends YqgBusinessMainController {

    @RequestMapping(value = "/yqg/api/v2/loan/trial", method = RequestMethod.POST)
    @ResponseBody
    public Object loanTrial(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.LOAN_TRIAL.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.LOAN_TRIAL.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v2/loan/confirm", method = RequestMethod.POST)
    @ResponseBody
    public Object loanConfirm(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.LOAN_CONFIRM.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.LOAN_CONFIRM.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v1/order/getOrderStatus", method = RequestMethod.POST)
    @ResponseBody
    public Object lendQuery(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.LEND_QUERY.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.LEND_QUERY.getMethod(), request, headers);
    }

    /**
     * 放款成功订单列表查询
     *
     * @param requestBody 请求体
     * @param headers     请求头
     * @return 响应
     */
    @RequestMapping(value = "/yqg/api/v2/loan/successList", method = RequestMethod.POST)
    @ResponseBody
    public Object loanSuccessList(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.LEND_LIST_QUERY.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.LEND_LIST_QUERY.getMethod(), request, headers);
    }

    @RequestMapping(value = "/yqg/api/v2/loan/right/detail", method = RequestMethod.POST)
    @ResponseBody
    public Object rightQuery(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.RIGHT_QUERY.getMethod());
        request.setData(JSON.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.RIGHT_QUERY.getMethod(), request, headers);
    }
}
