package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayQueryRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;


@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "repayQuery")
public class BairongRepayQueryConvert extends BairongGroovyHttpConvertor {

    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongRepayQueryRequest bairongRepayQueryRequest = JSON.parseObject(obj.toString(), BairongRepayQueryRequest.class);
        ValidateUtil.validate(bairongRepayQueryRequest);
        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(bairongRepayQueryRequest.getSwiftNumber());
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        RepayQueryRequest repayQueryRequest = RepayQueryRequest.builder().userId(repayOrder.getCuid()).repaymentId(repayOrder.getSerial()).build();
        return repayQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof RepayQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) obj;
        BairongRepayQueryResponse bairongRepayQueryResponse = BairongRepayQueryResponse.builder().build();
        if (RespChannelCoreCode.STATUS_P.getCode().equals(repayQueryResponse.getResult())) {
            bairongRepayQueryResponse.setStatus(8004);
            bairongRepayQueryResponse.setRemark(RespChannelCoreCode.STATUS_P.getMsg());
        } else if (RespChannelCoreCode.STATUS_S.getCode().equals(repayQueryResponse.getResult())) {
            bairongRepayQueryResponse.setStatus(8001);
            bairongRepayQueryResponse.setAmount(repayQueryResponse.getAmount());
            bairongRepayQueryResponse.setRemark(RespChannelCoreCode.STATUS_S.getMsg());
            bairongRepayQueryResponse.setSuccessTime(repayQueryResponse.getResultTime());
        } else {
            bairongRepayQueryResponse.setStatus(8003);
            bairongRepayQueryResponse.setRemark(repayQueryResponse.getReasonMsg());
        }
        return bairongRepayQueryResponse;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException e = (ServiceException) throwable;
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode())) {
                return BairongRepayQueryResponse.builder().status(8006).build();
            }

            return BairongRepayQueryResponse.builder().status(8003).remark(e.getErrorMessage()).build();
        }
        return super.exceptionConvert(throwable);
    }
}
