package cn.caijiajia.channelcore.difference.jingdong.conver.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.userinfo.JingdongQueryUserInfoRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.userinfo.JingdongQueryUserInfoResponse;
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
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "queryUserInfo")
public class JingdongQueryUserInfoConvert extends JingdongGroovyHttpConvertor {
    public static final String VALIDATE_TIME = "20990101";
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongQueryUserInfoRequest jingdongAccessRequest = JSONObject.parseObject(obj.toString(), JingdongQueryUserInfoRequest.class);
        ValidateUtil.validate(jingdongAccessRequest);
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(jingdongAccessRequest.getApplyNo(), channel);
        if (null == ua) {
            logger.warn("京东授信查询applyId:{}不存在..", jingdongAccessRequest.getApplyNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        QueryUserInfoRequest qcr = new QueryUserInfoRequest();
        qcr.setUserId(ua.getCuid());
        qcr.setApplyNo(jingdongAccessRequest.getApplyNo());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryUserInfoResponse queryUserInfoResponse = (QueryUserInfoResponse) obj;
        QueryCreditResponse creditResponse = queryUserInfoResponse.getCreditResponse();
        List<String> loanTerms = creditResponse.getLoanTerm().stream().map(loanTerm -> {
            return String.valueOf(loanTerm);
        }).collect(Collectors.toList());
        JingdongQueryUserInfoResponse response = JingdongQueryUserInfoResponse.builder()
                .type("AMOUNT_AND_RATE")
                .supportPeriod(String.join(",", loanTerms))
                .loanTotalAmountBefore(creditResponse.getLimit())
                .loanTotalAmount(creditResponse.getLimit())
                .loanSurplusAmount(creditResponse.getMaxAmount())
                .expiryTime(DateUtil.convert2Str(creditResponse.getExpiryTime(),DATE_TIME_FORMAT))
                .creditAmtStatus(convertAccountStatus(queryUserInfoResponse.getAccountStatus()))
                .annualRateBefore(String.format("%.6f", creditResponse.getLoanRate().get(0).doubleValue()))
                .annualRate(String.format("%.6f", creditResponse.getLoanRate().get(0).doubleValue()))
                .dailyInterestRateBefore(NumberUtil.yearRate2dayRate(creditResponse.getLoanRate().get(0),6).toString())
                .dailyInterestRate(NumberUtil.yearRate2dayRate(creditResponse.getLoanRate().get(0),6).toString())
                .overdueInterestRate("0.000000")
                .build();

        return response;
    }

    private String convertAccountStatus(AccountStatusEnum accountStatus) {
        if (accountStatus == AccountStatusEnum.FROZEN||accountStatus==AccountStatusEnum.BLOCKED) {
            return "FROZEN";
        } else if (accountStatus == AccountStatusEnum.CANCELLATION) {
            return "CANCEL_ACCOUNT";
        } else {
            return "NORMAL";
        }
    }
}
