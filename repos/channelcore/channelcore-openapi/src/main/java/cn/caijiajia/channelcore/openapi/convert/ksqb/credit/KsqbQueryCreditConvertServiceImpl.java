package cn.caijiajia.channelcore.openapi.convert.ksqb.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditApplyState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCreditResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;



/**
 * 授信结果查询
 */
@Service
public class KsqbQueryCreditConvertServiceImpl implements IConvertService {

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
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            JSONPath.set(resp, "$.data.rate_list", null);
        }
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        QueryCreditRequest queryCreditRequest = null;
        if (request instanceof QueryCreditRequest) {
            queryCreditRequest = (QueryCreditRequest) request;
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();

            KsqbQueryCreditResponse ksqbQueryCreditResponse = new KsqbQueryCreditResponse()
                    .setCode(KsqbRespCode.SYSTEM_ERROR_RETRY_LATER.name())
                    .setMsg(ex.getErrorMessage());

            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(errorCode)) {
                ksqbQueryCreditResponse.setCode(KsqbRespCode.SUCCESS.name())
                        .setCreditApplyState(KsqbCreditApplyState.PROCESSING.name())
                        .setCreditApplyResultRemark(KsqbCreditApplyState.PROCESSING.getDesc());
                if (queryCreditRequest != null) {
                    ksqbQueryCreditResponse.setInstitutionCreditApplyNo(queryCreditRequest.getApplyNo());
                }
            }
            if (ChannelBusinessErrorEnum.CREDIT_FAILED.getCode().equals(errorCode)) {
                ksqbQueryCreditResponse.setCode(KsqbRespCode.SUCCESS.name())
                        .setCreditApplyState(KsqbCreditApplyState.FAIL.name())
                        .setCreditApplyResultRemark(KsqbCreditApplyState.FAIL.getDesc());
                if (queryCreditRequest != null) {
                    ksqbQueryCreditResponse.setInstitutionCreditApplyNo(queryCreditRequest.getApplyNo());
                }
            }
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(errorCode)) {
                ksqbQueryCreditResponse.setCode(KsqbRespCode.RECORD_NOT_EXISTS.name());
            }
            if (ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode().equals(errorCode)) {
                ksqbQueryCreditResponse.setCode(KsqbRespCode.RECORD_NOT_EXISTS.name());
            }
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(errorCode)) {
                ksqbQueryCreditResponse.setCode(KsqbRespCode.INVALID_PARAM.name());
            }
            return KsqbResponse.builder()
                    .data(ksqbQueryCreditResponse)
                    .build();
        }
        return null;
    }


    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
