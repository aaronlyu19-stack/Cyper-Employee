package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmCreditStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryCreditNotify;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCreditApplyNotifyServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 度小满用户进件结果查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class DxmQueryCreditConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private DxmCreditApplyNotifyServiceImpl dxmCreditApplyNotifyService;

    @Override
    public String scene() {
        return RouteKey.QUERY_CREDIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) responseBody;
        DxmQueryCreditNotify dxmQueryCreditNotify = dxmCreditApplyNotifyService.buildDxmQueryCreditNotify(queryCreditResponse);
        return super.success(dxmQueryCreditNotify);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        String errorCode;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(errorCode)) {
                resCode = DxmResCode.APPLY_NO_NOT_EXIST_ERROR;
            }
            if(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode().equals(errorCode) ){
                resCode = DxmResCode.ACCOUNT_STATE_ERROR;
            }
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(errorCode)) {
                DxmQueryCreditNotify dxmQueryCreditNotify = DxmQueryCreditNotify.builder()
                        .creditStatus(DxmCreditStatus.AUDITING.getCode())
                        .build();
                return super.success(dxmQueryCreditNotify);
            }
            if (ChannelBusinessErrorEnum.CREDIT_FAILED.getCode().equals(errorCode)) {
                DxmQueryCreditNotify dxmQueryCreditNotify = DxmQueryCreditNotify.builder()
                        .creditStatus(DxmCreditStatus.REFUSE.getCode())
                        .build();
                return super.success(dxmQueryCreditNotify);
            }
        }

        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
