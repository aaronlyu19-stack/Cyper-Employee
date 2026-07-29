package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayTrialRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;


/**
 * @author lizhongbao
 * @description RepayTrialConvert
 * @date 2020/9/21 11:00
 */
@Slf4j
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class PPdRepayTrialConvert extends PPdGroovyHttpConvertor {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;


    @Override
    public Request convertorToRequest(Object obj) {
        PPdRepayTrialRequest ppdRepayTrialRequest = JSON.parseObject(obj.toString(), PPdRepayTrialRequest.class);
        ValidateUtil.validate(ppdRepayTrialRequest);

        RepayTrialRequest repayTrialRequest = convertRepayTrialRequest(ppdRepayTrialRequest);
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdRepayTrialResponse ppdRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return ppdRepayTrialResponse;
    }

    private RepayTrialRequest convertRepayTrialRequest(PPdRepayTrialRequest request) {
        String periodNos = request.getPeriodNos();
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(userApply.getCuid())
                .thirdOrderNo(request.getLoanNo())
                .periodNos(periodNos)
                .build();

        return repayTrialRequest;
    }

    private PPdRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            return PPdRepayTrialResponse.builder()
                    .amount(response.getAmount())
                    .remark("含本金" + response.getPrincipal() / 100.0 + "元，利息&手续费" + (response.getFee() + response.getInterest() + response.getLateFee() + response.getPrepaymentFee() + response.getWarrantyFee()) / 100.0 + "元")
                    .build();

        } else {
            throw new ServiceException(response.getReasonMsg());
        }
    }

}
