package cn.caijiajia.channelcore.difference.didi.conver.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.userinfo.DidiQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.userinfo.DidiQueryUserInfoResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "queryUserInfo")
public class DidiQueryUserInfoConvert extends DidiGroovyHttpConvertor {
    public static final String VALIDATE_TIME = "20990101";
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiQueryUserInfoRequest didiAccessRequest = JSONObject.parseObject(obj.toString(), DidiQueryUserInfoRequest.class);
        ValidateUtil.validate(didiAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiAccessRequest.getApplicationId(), channel);
        if (null == ua) {
            logger.warn("滴滴额度费率查询applyId:{}不存在..", didiAccessRequest.getApplicationId());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(didiAccessRequest.getApplicationId());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        DidiQueryUserInfoResponse response = new DidiQueryUserInfoResponse();
        response.setStatus(0);
        response.setCreditLimit(creditResponse.getLimit());
        response.setLimitType("CIRCLE");
        response.setRemainLimit(creditResponse.getMaxAmount());
        response.setUsedLimit(creditResponse.getLimit() - creditResponse.getMaxAmount());
        response.setLimitExpireDate(VALIDATE_TIME);
        List<DidiQueryUserInfoResponse.InterestRate> interestRateList = new ArrayList<>();
        response.setInterestRateList(interestRateList);
        List<Integer> loanTerms = creditResponse.getLoanTerm();
        List<Float> loanRates = creditResponse.getLoanRate();
        for (int i = 0; i < loanTerms.size(); i++) {
            DidiQueryUserInfoResponse.InterestRate interestRate = new DidiQueryUserInfoResponse.InterestRate();
            interestRate.setInterestType("2");
            interestRate.setTermNum(String.valueOf(loanTerms.get(i)));
            Integer yearRate = Math.round(loanRates.get(i) * 1000000);
            interestRate.setDayInterestRate(yearRate / 365);
            interestRate.setMonthInterestRate(yearRate / 12);
            interestRate.setAnnualInterestRate(yearRate);
            interestRate.setDayPenaltyRate(yearRate / 365);
            interestRate.setMonthPenaltyRate(yearRate / 12);
            interestRate.setAnnualPenaltyRate(yearRate);
            interestRateList.add(interestRate);
        }

        return response;
    }
}
