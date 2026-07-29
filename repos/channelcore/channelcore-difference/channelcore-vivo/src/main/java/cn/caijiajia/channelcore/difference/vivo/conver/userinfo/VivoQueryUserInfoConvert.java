package cn.caijiajia.channelcore.difference.vivo.conver.userinfo;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.userinfo.VivoQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.userinfo.VivoQueryUserInfoResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.difference.vivo.util.VivoCreditUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import java.util.Date;
import java.util.List;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "queryUserInfo")
public class VivoQueryUserInfoConvert extends VivoGroovyHttpConvertor {
    public static final String VALIDATE_TIME = "20990101 000000";

    @Override
    public Request convertorToRequest(Object obj) {
        VivoQueryUserInfoRequest vivoAccessRequest = JSONObject.parseObject(obj.toString(), VivoQueryUserInfoRequest.class);
        ValidateUtil.validate(vivoAccessRequest);

        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(vivoAccessRequest.getOpenId());
        qcr.setApplyNo(vivoAccessRequest.getCreditRefNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        VivoResponseBody response = VivoResponseBody.builder().build();
        VivoQueryUserInfoResponse data = VivoQueryUserInfoResponse.builder().build();
        VivoQueryUserInfoResponse.LimitInfo limitInfo = new VivoQueryUserInfoResponse.LimitInfo();
        response.setData(data);
        data.setAccountStatus(convertAccountStatus(queryUserInfoResponse.getAccountStatus(),limitInfo));
        List<Float> loanRates = creditResponse.getLoanRate();
        if (!CollectionUtils.isEmpty(loanRates)) {
            data.setDayInterest(String.format("%.6f",loanRates.get(loanRates.size() - 1)/360));
            data.setMonthInterest(String.format("%.6f",loanRates.get(loanRates.size() - 1)/12));
            data.setYearInterest(String.format("%.6f",loanRates.get(loanRates.size() - 1)));
        }
        data.setLimitType("1");
        data.setLimitInfo(limitInfo);
//        limitInfo.setLimitStatus("1");
        limitInfo.setTotalLimit(creditResponse.getLimit());
        limitInfo.setRemainLimit(creditResponse.getMaxAmount());
        limitInfo.setLimitType("1");
        limitInfo.setExpireDate(VivoCreditUtil.getCreditExpireDate(creditResponse.getExpiryTime()));
        if (creditResponse.getExpiryTime() != null && creditResponse.getExpiryTime().before(new Date()) && queryUserInfoResponse.getAccountStatus() != AccountStatusEnum.BLOCKED) {
            limitInfo.setLimitStatus("2");
        }
        limitInfo.setUpdateDate(DateUtil.convert2Str(new Date(creditResponse.getApprovalTime()), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        return response;
    }

    private Integer convertAccountStatus(AccountStatusEnum accoutStatus,VivoQueryUserInfoResponse.LimitInfo limitInfo ) {
        if (AccountStatusEnum.NORMAL == accoutStatus) {
            limitInfo.setLimitStatus("1");
            return 2;
        }
        if (AccountStatusEnum.CANCELLATION == accoutStatus) {
            limitInfo.setLimitStatus("1");
            return 3;
        }
        if (AccountStatusEnum.BLOCKED == accoutStatus) {
            limitInfo.setLimitStatus("3");
            return 2;
        }
        if (AccountStatusEnum.FROZEN == accoutStatus) {
            limitInfo.setLimitStatus("3");
            return 6;
        }
        if (AccountStatusEnum.EXCEED == accoutStatus) {
            limitInfo.setLimitStatus("1");
            return 1;
        }
        limitInfo.setLimitStatus("1");
        return 2;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO授信查询异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
