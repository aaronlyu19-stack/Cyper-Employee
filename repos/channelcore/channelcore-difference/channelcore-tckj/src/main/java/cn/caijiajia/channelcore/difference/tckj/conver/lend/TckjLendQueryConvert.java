package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.tckj.service.lend.TckjLendResultService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/3 16:15
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "lendQuery")
public class TckjLendQueryConvert extends TckjGroovyHttpConvertor {

    @Autowired
    private TckjLendResultService tckjLendResultService;

    @Override
    public Request convertorToRequest(Object obj) {
        TckjLendQueryRequest tckjLendQueryRequest = JSON
                .parseObject(obj.toString(), TckjLendQueryRequest.class);
        ValidateUtil.validate(tckjLendQueryRequest);
        return LendQueryRequest.builder()
                .userId(tckjLendQueryRequest.getOpenId())
                .thirdOrderNo(String.valueOf(tckjLendQueryRequest.getOrderId()))
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        Object serviceDataOrder = HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        Object serviceData = HttpReqContextLocal.getArgs().get("serviceData");
        PreconditionUtil.checkArgument(serviceDataOrder != null && serviceData != null, () -> new ParamConvertException("orderId Illegal"));
        OrdersInfo orderInfoResp = (OrdersInfo) serviceData;
        LendOrder lendOrder = (LendOrder) serviceDataOrder;
        return TckjLendQueryResponse.builder()
                .annualInterestRateValue(String.format("%.4f", orderInfoResp.getAnnualFeeRate().doubleValue())+"%")
                .desc(lendOrder.getMessage())
                .updateTime(Objects.nonNull(lendOrder.getLentTime())?lendOrder.getLentTime().getTime():lendOrder.getUpdatedAt().getTime())
                .status(tckjLendResultService.convertStatus(lendOrder))
                .build();
    }
}
