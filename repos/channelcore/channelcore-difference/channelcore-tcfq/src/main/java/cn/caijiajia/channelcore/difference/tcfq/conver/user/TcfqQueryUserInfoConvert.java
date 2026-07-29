package cn.caijiajia.channelcore.difference.tcfq.conver.user;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.user.TcfqQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.user.TcfqQueryUserInfoResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;


@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "queryUserInfo")
public class TcfqQueryUserInfoConvert extends TcfqGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqQueryUserInfoRequest queryUserInfoRequest = JSONObject.parseObject(obj.toString(), TcfqQueryUserInfoRequest.class);
        ValidateUtil.validate(queryUserInfoRequest);
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(queryUserInfoRequest.getUserId());
        qcr.setApplyNo(queryUserInfoRequest.getApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        TcfqQueryUserInfoResponse tcfqQueryUserInfoResponse = new TcfqQueryUserInfoResponse();
        tcfqQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        tcfqQueryUserInfoResponse.setReasonCode(queryUserInfoResponse.getReasonCode());
        tcfqQueryUserInfoResponse.setReasonMsg(queryUserInfoResponse.getReasonMsg());
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        if (creditResponse != null) {
            final String result = creditResponse.getResult();
            tcfqQueryUserInfoResponse.setResult(result);
            tcfqQueryUserInfoResponse.setReasonCode(creditResponse.getReasonCode());
            tcfqQueryUserInfoResponse.setReasonMsg(creditResponse.getReasonMsg());
            tcfqQueryUserInfoResponse.setUserId(queryUserInfoResponse.getUserId());
            if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
                tcfqQueryUserInfoResponse.setAmount(creditResponse.getLimit());
                tcfqQueryUserInfoResponse.setAvailableAmount(creditResponse.getMaxAmount());
                tcfqQueryUserInfoResponse.setAccountStatus(creditResponse.getAccountStatus());
            }
        }
        return tcfqQueryUserInfoResponse;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        TcfqQueryUserInfoResponse tcfqQueryUserInfoResponse = new TcfqQueryUserInfoResponse();
        tcfqQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_U.getCode());
        tcfqQueryUserInfoResponse.setReasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        tcfqQueryUserInfoResponse.setReasonMsg(ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            tcfqQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            tcfqQueryUserInfoResponse.setReasonCode(se.getErrorCode());
            tcfqQueryUserInfoResponse.setReasonMsg(se.getErrorMessage());
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            tcfqQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            tcfqQueryUserInfoResponse.setReasonCode(se.getErrorCode());
            tcfqQueryUserInfoResponse.setReasonMsg(se.getErrorMessage());
            return tcfqQueryUserInfoResponse;
        }
        return tcfqQueryUserInfoResponse;
    }

}
