package cn.caijiajia.channelcore.difference.aqy.conver.user;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.user.AqyQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.user.AqyQueryUserInfoResponse;
import cn.caijiajia.channelcore.difference.aqy.mapstruct.AqyExtendInfoReqMapping;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.FeeRateOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "queryUserInfo")
public class AqyQueryUserInfoConvert extends AqyGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        AqyQueryUserInfoRequest queryUserInfoRequest = JSONObject.parseObject(obj.toString(), AqyQueryUserInfoRequest.class);
        ValidateUtil.validate(queryUserInfoRequest);
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(queryUserInfoRequest.getUserId());
        qcr.setApplyNo(queryUserInfoRequest.getApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        AqyQueryUserInfoResponse aqyQueryUserInfoResponse = new AqyQueryUserInfoResponse();
        aqyQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        aqyQueryUserInfoResponse.setReasonCode(queryUserInfoResponse.getReasonCode());
        aqyQueryUserInfoResponse.setReasonMsg(queryUserInfoResponse.getReasonMsg());
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        if (creditResponse != null) {
            final String result = creditResponse.getResult();
            aqyQueryUserInfoResponse.setResult(result);
            aqyQueryUserInfoResponse.setReasonCode(creditResponse.getReasonCode());
            aqyQueryUserInfoResponse.setReasonMsg(creditResponse.getReasonMsg());
            aqyQueryUserInfoResponse.setUserId(queryUserInfoResponse.getUserId());
            if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
                String status = Optional.ofNullable(queryUserInfoResponse.getAccountStatus()).map(AccountStatusEnum::name).orElse(null);
                aqyQueryUserInfoResponse.setAmount(creditResponse.getLimit());
                aqyQueryUserInfoResponse.setAvailableAmount(creditResponse.getMaxAmount());
                aqyQueryUserInfoResponse.setAccountStatus(status);
                aqyQueryUserInfoResponse.setLoanTerm(creditResponse.getLoanTerm());
                // 费率信息列表
                boolean exists = HttpReqContextLocal.getArgs().containsKey("userApiAccountOutBo");
                if(exists){
                    UserApiAccountOutBo userApiAccountOutBo = (UserApiAccountOutBo) HttpReqContextLocal.getArgs().get("userApiAccountOutBo");
                    final List<FeeRateOutBo> aclFeeRates = userApiAccountOutBo.getAclFeeRates();
                    if(CollectionUtils.isNotEmpty(aclFeeRates)){
                        // 过滤期数
                        List<AqyFeeRateInfo> aqyFeeRateInfos = aclFeeRates.stream()
                                .filter(v -> CollectionUtils.isNotEmpty(creditResponse.getLoanTerm())
                                        && creditResponse.getLoanTerm().contains(v.getStage()))
                                .map(AqyExtendInfoReqMapping.INSTANCE::convertAqyFeeRateInfo)
                                .collect(Collectors.toList());
                        aqyQueryUserInfoResponse.setFeeRateInfoList(aqyFeeRateInfos);
                    }
                }
            }
        }
        return aqyQueryUserInfoResponse;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        AqyQueryUserInfoResponse aqyQueryUserInfoResponse = new AqyQueryUserInfoResponse();
        aqyQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_U.getCode());
        aqyQueryUserInfoResponse.setReasonCode(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        aqyQueryUserInfoResponse.setReasonMsg(ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            aqyQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            aqyQueryUserInfoResponse.setReasonCode(se.getErrorCode());
            aqyQueryUserInfoResponse.setReasonMsg(se.getErrorMessage());
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            aqyQueryUserInfoResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            aqyQueryUserInfoResponse.setReasonCode(se.getErrorCode());
            aqyQueryUserInfoResponse.setReasonMsg(se.getErrorMessage());
            return aqyQueryUserInfoResponse;
        }
        return aqyQueryUserInfoResponse;
    }


}
