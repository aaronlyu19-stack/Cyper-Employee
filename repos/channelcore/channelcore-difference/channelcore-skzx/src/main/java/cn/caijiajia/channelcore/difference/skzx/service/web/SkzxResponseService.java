package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 360数科智信响应处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Service
public class SkzxResponseService {

    /**
     * 构建响应对象,无output
     *
     * @param resCode
     * @param message
     * @return
     */
    public SkzxResponseWrapper buildResponse(ResCode resCode, String message) {
        SkzxResponseWrapper skzxResponseWrapper = this.buildResponseWrapper();
        SkzxBizResponse skzxBizResponse = this.buildBizResponse(resCode, message);
        skzxResponseWrapper.setData(JSONUtil.toJsonStr(skzxBizResponse));
        return skzxResponseWrapper;
    }

    /**
     * 构建响应对象,有output
     *
     * @param resCode
     * @param message
     * @param output
     * @return
     */
    public SkzxResponseWrapper buildResponse(ResCode resCode, String message, String output, SkzxRequestWrapper requestWrapper) {
        SkzxResponseWrapper skzxResponseWrapper = this.buildResponseWrapper(requestWrapper);
        SkzxBizResponse skzxBizResponse = this.buildBizResponse(resCode, message, requestWrapper);
        skzxBizResponse.setOutput(output);
        skzxResponseWrapper.setData(JSONUtil.toJsonStr(skzxBizResponse));
        return skzxResponseWrapper;
    }

    /**
     * 构建响应对象,有output
     *
     * @param resCode
     * @param message
     * @param output
     * @return
     */
    public SkzxResponseWrapper buildResponse(ResCode resCode, String message, String output) {
        SkzxResponseWrapper skzxResponseWrapper = this.buildResponseWrapper();
        SkzxBizResponse skzxBizResponse = this.buildBizResponse(resCode, message);
        skzxBizResponse.setOutput(output);
        skzxResponseWrapper.setData(JSONUtil.toJsonStr(skzxBizResponse));
        return skzxResponseWrapper;
    }

    /**
     * 构建业务请求对象
     *
     * @param partner
     * @param input
     * @return
     */
    public SkzxBizRequest buildBizRequest(String partner, String input) {
        SkzxBizRequest skzxBizRequest = new SkzxBizRequest();
        skzxBizRequest.setRequestNo(UuidUtil.randomUUID());
        skzxBizRequest.setRequestTime(String.valueOf(System.currentTimeMillis()));
        skzxBizRequest.setPartner(partner);
        skzxBizRequest.setVersion(SkzxConstants.BIZ_REQUEST_VERSION);
        skzxBizRequest.setInput(input);
        return skzxBizRequest;
    }

    /**
     * 构建请求对象
     *
     * @param method
     * @param partner
     * @return
     */
    public SkzxRequestWrapper buildRequestWrapper(String method, String partner) {
        SkzxRequestWrapper skzxRequestWrapper = new SkzxRequestWrapper();
        skzxRequestWrapper.setMethod(method);
        skzxRequestWrapper.setPartner(partner);
        skzxRequestWrapper.setCt(String.valueOf(System.currentTimeMillis()));
        skzxRequestWrapper.setEncFlag(Indicator.Y.name());
        skzxRequestWrapper.setCmp(Indicator.N.name());
        return skzxRequestWrapper;
    }

    private SkzxBizResponse buildBizResponse(ResCode resCode, String message, SkzxRequestWrapper request) {
        String data = Optional.ofNullable(request).map(SkzxRequestWrapper::getData).orElse(null);
        SkzxBizResponse skzxBizResponse = new SkzxBizResponse();
        skzxBizResponse.setResponseTime(String.valueOf(System.currentTimeMillis()));
        skzxBizResponse.setCode(resCode.getCode());
        skzxBizResponse.setMsg(StringUtils.defaultIfBlank(message, resCode.getMsg()));
        if (StringUtils.isNotBlank(data) && JSONUtil.isJson(data)) {
            SkzxBizRequest skzxBizRequest = JSONUtil.toBean(data, SkzxBizRequest.class);
            skzxBizResponse.setResponseNo(skzxBizRequest.getRequestNo());
            skzxBizResponse.setPartner(skzxBizRequest.getPartner());
            skzxBizResponse.setVersion(skzxBizRequest.getVersion());
        }
        return skzxBizResponse;
    }

    private SkzxBizResponse buildBizResponse(ResCode resCode, String message) {
        SkzxRequestWrapper request = this.getSkzxRequestWrapper();
        return this.buildBizResponse(resCode, message, request);
    }

    private SkzxResponseWrapper buildResponseWrapper(SkzxRequestWrapper request) {
        SkzxResponseWrapper skzxResponseWrapper = new SkzxResponseWrapper();
        skzxResponseWrapper.setRett(String.valueOf(System.currentTimeMillis()));
        if (request != null) {
            skzxResponseWrapper.setMethod(request.getMethod());
            skzxResponseWrapper.setPartner(request.getPartner());
            skzxResponseWrapper.setRect(request.getCt());
            skzxResponseWrapper.setEncFlag(ObjectUtils.defaultIfNull(request.getEncFlag(), Indicator.Y.name()));
            skzxResponseWrapper.setCmp(ObjectUtils.defaultIfNull(request.getCmp(), Indicator.N.name()));
            skzxResponseWrapper.setEncType(request.getEncType());
        }
        return skzxResponseWrapper;
    }

    private SkzxResponseWrapper buildResponseWrapper() {
        SkzxRequestWrapper request = this.getSkzxRequestWrapper();
        return this.buildResponseWrapper(request);
    }

    private SkzxRequestWrapper getSkzxRequestWrapper() {
        HttpReqContextLocal.creation();
        SkzxRequestWrapper requestWrapper = (SkzxRequestWrapper) HttpReqContextLocal.get().getRequest();
        if (requestWrapper == null) {
            if (HttpReqContextLocal.getArgs().containsKey("requestBody")) {
                String requestBody = (String) HttpReqContextLocal.getArgs().get("requestBody");
                requestWrapper = JSONUtil.toBean(requestBody, SkzxRequestWrapper.class);
            }
        }
        return requestWrapper;
    }
}
