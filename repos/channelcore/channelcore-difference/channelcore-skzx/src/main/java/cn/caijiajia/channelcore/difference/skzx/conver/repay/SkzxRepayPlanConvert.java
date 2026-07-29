package cn.caijiajia.channelcore.difference.skzx.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayPlanRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayPlanResponse;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxRepayPlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:30
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "repayPlan")
public class SkzxRepayPlanConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private SkzxRepayPlanService skzxRepayPlanService;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxRepayPlanRequest skzxRepayPlanRequest = JSON.parseObject(obj.toString(), SkzxRepayPlanRequest.class);
        ValidateUtil.validate(skzxRepayPlanRequest);
        return RepayPlanRequest.builder()
                .thirdOrderNo(skzxRepayPlanRequest.getLoanApplyNo())
                .userId(skzxRepayPlanRequest.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        RepayPlanResponse response = (RepayPlanResponse) obj;
        OrderInfoResp orderInfoResp = (OrderInfoResp) HttpReqContextLocal.get().getArguments().get("serviceData");
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        if (Objects.isNull(response) || Objects.isNull(orderInfoResp) || Objects.isNull(lendOrder)) {
            return SkzxRepayPlanResponse.builder()
                    .result(ResultStatusEnum.LOSS.getCode())
                    .build();
        }
        return SkzxRepayPlanResponse.builder()
                .result(ResultStatusEnum.SUCCESS.getCode())
                .loanInfo(skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp))
                .planInfoList(skzxRepayPlanService.buildPlanInfoList(orderInfoResp))
                .build();
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(se.getErrorCode()) ||
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(se.getErrorCode()) ||
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode().equals(se.getErrorCode())) {
                return SkzxRepayPlanResponse.builder()
                        .result(ResultStatusEnum.LOSS.getCode())
                        .build();
            } else {
                return SkzxRepayPlanResponse.builder()
                        .result(ResultStatusEnum.FAIL.getCode())
                        .build();
            }
        }
        return SkzxRepayPlanResponse.builder()
                .result(ResultStatusEnum.FAIL.getCode())
                .build();
    }

}
