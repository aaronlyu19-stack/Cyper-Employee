package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lianting
 * @date 2025/07/16 16:50
 */
@Component
public class DxmPrimeOrderApplyServiceImpl  extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private ParamHandleService paramHandleService;


    @Override
    public String scene() {
        return "dxmPrimeOrderApply";
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {

        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return super.success(responseBody);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = null;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        if (resCode != null) {
            return super.error(resCode,errorMessage);
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

}
