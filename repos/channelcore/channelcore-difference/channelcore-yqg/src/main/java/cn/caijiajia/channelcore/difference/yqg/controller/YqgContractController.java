
package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgRequest;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


/**
 * <strong>协议业务主入口</strong>
 *
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/api_yqg/gateway")
public class YqgContractController extends YqgBusinessMainController {

    @RequestMapping(value = "/yqg/api/v2/contract", method = RequestMethod.POST)
    @ResponseBody
    public Object access(@RequestBody String requestBody, @RequestHeader HttpHeaders headers) {
        YqgRequest request = new YqgRequest();
        super.setPublicParam(request);
        request.setMethod(YqgMethods.SCENE_AGREE.getMethod());
        request.setData(JSONObject.parseObject(requestBody, Feature.OrderedField));
        return super.handle(YqgMethods.SCENE_AGREE.getMethod(), request, headers);
    }


}
