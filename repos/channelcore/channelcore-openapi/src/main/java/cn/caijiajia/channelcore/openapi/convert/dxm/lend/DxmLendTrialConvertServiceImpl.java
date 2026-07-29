package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class DxmLendTrialConvertServiceImpl extends DxmBaseConvertService implements IConvertService {
    @Override
    public String scene() {
        return "dxmLendTrial";
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        JSONPath.set(requestBody,"$.stages",JSONPath.read(req.toString(), "$.data.bizMsg.loanTrialSheets.periods"));
        JSONPath.set(requestBody,"$.stage",3);
        Integer usePrime = (Integer) JSONPath.read(req.toString(), "$.data.bizMsg.usePrime");
        if (usePrime != null && 1 == usePrime) {
            JSONPath.set(requestBody,"$.channelSupportEquityLend", Indicator.Y);
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return super.success(responseBody);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = null;
        String errorCode;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode().equals(errorCode)) {
                resCode = DxmResCode.WRONG_ERROR;
                if (errorMessage.contains("请选择")) {
                    resCode = DxmResCode.F21005;
                }
                if (errorMessage.contains("额度") || errorMessage.contains("单笔最多可借")) {
                    resCode = DxmResCode.F21003;
                }
                if(errorMessage.contains("还款方式")){
                    resCode = DxmResCode.F21004;
                }
            }
        }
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
