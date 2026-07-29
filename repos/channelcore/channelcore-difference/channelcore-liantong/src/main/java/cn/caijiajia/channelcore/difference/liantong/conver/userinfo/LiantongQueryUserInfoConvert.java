package cn.caijiajia.channelcore.difference.liantong.conver.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.userinfo.LiantongQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.userinfo.LiantongQueryUserInfoResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "queryUserInfo")
public class LiantongQueryUserInfoConvert extends LiantongGroovyHttpConvertor {
    public static final String VALIDATE_TIME = "20990101";
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongQueryUserInfoRequest liantongAccessRequest = JSONObject.parseObject(obj.toString(), LiantongQueryUserInfoRequest.class);
        ValidateUtil.validate(liantongAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(liantongAccessRequest.getCreditNo(), channel);
        if (null == ua) {
            logger.warn("联通授信查询applyId:{}不存在..", liantongAccessRequest.getCreditNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(liantongAccessRequest.getCreditNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        LiantongQueryUserInfoResponse response = new LiantongQueryUserInfoResponse();
        //用户额度信息
        List<Float> loanRates = creditResponse.getLoanRate();
        response.setCreditAmount(creditResponse.getLimit());
        response.setUsedAmount(creditResponse.getLimit() - creditResponse.getMaxAmount());
        response.setAvailableAmount(creditResponse.getMaxAmount());
        response.setStartLoanAmount(creditResponse.getMinAmount());
        response.setEffectiveDate(DateUtil.convert2Str(new Date(creditResponse.getApprovalTime()), DateUtil.SECOND_DATE_FORMAT));
        response.setExpireDate(VALIDATE_TIME);
        response.setStatus("S");
        response.setAccountStatus(convertAccountStatus(queryUserInfoResponse.getAccountStatus()));
        response.setInterestRate(String.format("%.4f", loanRates.get(loanRates.size() - 1)));
        response.setInterestType("1");
        response.setComInterestRate(String.format("%.4f", loanRates.get(loanRates.size() - 1)));
        response.setComInterestType("1");
        return response;
    }

    private String convertAccountStatus(AccountStatusEnum accountStatus) {
        if (accountStatus == AccountStatusEnum.FROZEN) {
            return "2";
        } else if (accountStatus == AccountStatusEnum.CANCELLATION) {
            return "3";
        } else {
            return "1";
        }
    }
}
