package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;


@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "repaySubmit")
public class PPdRepaySubmitConvert extends PPdGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdRepaySubmitRequest ppdRepaySubmitRequest = JSON.parseObject(obj.toString(), PPdRepaySubmitRequest.class);
        ValidateUtil.validate(ppdRepaySubmitRequest);

        RepaySubmitRequest repaySubmitRequest = convertRepaySubmitRequest(ppdRepaySubmitRequest);
        return repaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof DefaultResponseBody)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        return PPdOutDTO.builder().build();
    }

    private RepaySubmitRequest convertRepaySubmitRequest(PPdRepaySubmitRequest request) {
        String periodNos = request.getPeriodNos();
        JSONObject extInfo = new JSONObject();
        extInfo.put("creditType", request.getCreditType());
        extInfo.put("repayReturnUrl", request.getRepayReturnUrl());
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                .userId(userApply.getCuid())
                .thirdOrderNo(request.getLoanNo())
                .repaymentId(UuidUtil.uuid())
                .cardNo(request.getBankCard())
                .periodNos(periodNos)
                .extInfo(JSON.toJSONString(extInfo))
                .build();

        return repaySubmitRequest;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String errMsg = "服务异常";
        PPdOutDTO out = PPdOutDTO.builder().build();
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getMessage();
            if (ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode().equals(se.getErrorCode()) || ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode().equals(se.getErrorCode())) {
                out.setCode(401);
                out.setMsg(errMsg);
                return out;
            }

            if (ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode().equals(se.getErrorCode()) || ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode().equals(se.getErrorCode())) {
                out.setCode(402);
                out.setMsg(errMsg);
                return out;
            }
        }
        out.setCode(RespPPdSysCode.ERROR_400.getCode());
        out.setMsg(errMsg);
        return out;
    }
}
