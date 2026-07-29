package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * 用户进件
 *
 */
@Service
public class MsxjCreditApplyConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }


    /**
     * 将内部请求转换为RestFul API请求。
     * 此方法主要用于处理信用申请请求，在请求发送到RestFul API之前，对请求数据进行必要的加工和格式化。
     *
     * @param req 内部请求对象，包含申请信用所需的信息。
     * @param requestBody 用于包装请求体的类，此处特指信用申请请求。
     * @return 返回加工后的信用申请请求对象，准备发送到RestFul API。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将请求体转换为特定的CreditApplyRequest类型，以便后续处理。
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;

        // 将请求对象转换为JSONObject，以便进行数据操作。
        JSONObject jsonObject = JSON.parseObject(req.toString());

        // 清空idCardOcrInfo中的正面和负面信息，以及faceImgInfo中的最佳图片信息。
        // 这可能是出于数据安全或接口调用策略的考虑。
        JSONPath.set(jsonObject,"$.data.idCardOcrInfo.positive","");
        JSONPath.set(jsonObject,"$.data.idCardOcrInfo.negative","");
        JSONPath.set(jsonObject,"$.data.faceImgInfo.bestImg","");

        // 初始化扩展数据字段，用于存储原始请求的JSON对象。
        // 扩展数据可以提供额外的上下文信息，供API处理使用。
        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", jsonObject);

        // 将扩展数据设置到信用申请请求中。
        creditApplyRequest.setExtendData(extendData);

        //序列号字段-客⼾分层+存量客群
        JSONObject channelParams = Objects.nonNull(creditApplyRequest.getChannelParams())?creditApplyRequest.getChannelParams():new JSONObject();
        channelParams.put("r_channelcore_r_msxj_userlevel_mark",JSONPath.read(req.toString(),"$.data.serialNo"));
        creditApplyRequest.setChannelParams(channelParams);

        // 返回加工后的信用申请请求对象。
        return creditApplyRequest;
    }


    /**
     * 将服务层返回的对象转换为DTO（数据传输对象）。
     * 本方法旨在提供一个自定义的转换逻辑，但在当前实现中，直接返回了原始响应对象。
     * 这种直接返回的做法适用于响应对象已经是预期DTO格式的情况，或者不需要额外的转换逻辑。
     *
     * @param responseBody 表示控制器返回的响应体，可能包含一些通用的响应信息。
     * @param resp 服务层返回的对象，需要转换为DTO以适应前端需求。
     * @param request 当前的请求对象，可能在转换过程中需要某些请求信息。
     * @return 转换后的DTO对象，直接返回原始响应对象。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    /**
     * 根据配置响应对象和响应数据，转换为DTO V2版本。
     * 此方法旨在处理特定的配置响应对象和响应数据的转换，以适应DTO的版本更新。
     * 在当前实现中，直接返回响应数据对象，表示无需转换或特定版本的DTO为空。
     *
     * @param configRespVo 配置响应对象，包含配置相关的响应信息。
     * @param resp 原始响应数据对象，需要根据配置转换为DTO V2版本。
     * @param request 请求对象，可能包含与转换相关的上下文信息（当前未使用）。
     * @return 转换后的DTO V2版本对象，如果不需要转换，则直接返回原始响应数据对象。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }
}
