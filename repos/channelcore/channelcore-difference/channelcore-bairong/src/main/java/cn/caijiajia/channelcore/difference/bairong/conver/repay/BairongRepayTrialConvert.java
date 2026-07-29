package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayTrialRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@Slf4j
@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "repayTrial")
public class BairongRepayTrialConvert extends BairongGroovyHttpConvertor {
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongRepayTrialRequest bairongRepayTrialRequest = JSON.parseObject(obj.toString(), BairongRepayTrialRequest.class);
        ValidateUtil.validate(bairongRepayTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(bairongRepayTrialRequest.getLoanId()), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayTrialRequest repayTrialRequest = RepayTrialRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(String.valueOf(bairongRepayTrialRequest.getLoanId()))
                .periodNos(bairongRepayTrialRequest.getRepayType() == 5 ? "all" : bairongRepayTrialRequest.getPeriods())
                .build();
        return repayTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayTrialResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        BairongRepayTrialResponse bairongRepayTrialResponse = convertRepayTrialResponse((RepayTrialResponse) obj);
        return bairongRepayTrialResponse;
    }

    private BairongRepayTrialResponse convertRepayTrialResponse(RepayTrialResponse response) {
        BairongRepayTrialResponse bairongResponse = new BairongRepayTrialResponse();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            bairongResponse.setStatus(5004);
            bairongResponse.setRemark(response.getRemark());
            bairongResponse.setRepayAmount(response.getAmount());
            bairongResponse.setRepayPrincipal(response.getPrincipal());
            bairongResponse.setRepayInterest(response.getFee());
            bairongResponse.setRepayPenaltyInt(response.getInterest() + response.getLateFee());
            bairongResponse.setRepayBreakFee(response.getPrepaymentFee());
            bairongResponse.setRepayGuaranteeFee(response.getWarrantyFee());
        } else {
            bairongResponse.setStatus(5005);
            bairongResponse.setRemark(response.getRemark());
        }
        return bairongResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("百融还款试算异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            return BairongRepayTrialResponse.builder()
                    .status(5005)
                    .remark(se.getErrorMessage())
                    .build();
        } else {
            return BairongRepayTrialResponse.builder()
                    .status(5005)
                    .remark(throwable.toString())
                    .build();
        }
    }

}
