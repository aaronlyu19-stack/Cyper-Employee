package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendCheckRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendCheckResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "lendCheck")
public class PPdLendCheckConvert extends PPdGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdLendCheckRequest ppdLendCheckRequest = JSON.parseObject(obj.toString(), PPdLendCheckRequest.class);
        ValidateUtil.validate(ppdLendCheckRequest);

        LendCheckRequest lendTrialRequest = convertLendCheckRequest(ppdLendCheckRequest);
        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendCheckResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdLendCheckResponse ppdLendCheckResponse = convertLendCheckResponse((LendCheckResponse) obj);
        return ppdLendCheckResponse;
    }

    private LendCheckRequest convertLendCheckRequest(PPdLendCheckRequest request) {
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        LendCheckRequest lendTrialRequest = LendCheckRequest.builder()
                .uid(userApply.getUid())
                .channel(userApply.getChannel())
                .build();

        return lendTrialRequest;
    }

    private PPdLendCheckResponse convertLendCheckResponse(LendCheckResponse response) {
        RejectReasonEnum reason=response.getReason();
        PPdLendCheckResponse pPdLendCheckResponse = PPdLendCheckResponse.builder()
                .canLoan(response.getCanLoan())
                .reason(null!=reason?reason.getCode():null)
                .periods(response.getPeriods())
                .totalAmount(response.getTotalAmount())
                .availableAmount(response.getAvailableAmount())
                .singleAmount(response.getMaxAmount())
                .build();
        return pPdLendCheckResponse;
    }

}
