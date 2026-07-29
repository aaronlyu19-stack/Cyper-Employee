package cn.caijiajia.channelcore.difference.aqy.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend.AqyLendQueryRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend.AqyLendQueryResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.util.Optional;

@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "lendQuery")
public class AqyLendQueryConvert extends AqyGroovyHttpConvertor {

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        AqyLendQueryRequest yzfLendQuery = JSON.parseObject(obj.toString(), AqyLendQueryRequest.class);
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(yzfLendQuery.getThirdOrderNo(), SystemConstant.AQY_ROUTENAME);
        PreconditionUtil.checkArgument(lendOrder != null, () -> new ParamConvertException("thirdOrderNo Illegal"));
        return LendQueryRequest.builder()
                .thirdOrderNo(yzfLendQuery.getThirdOrderNo())
                .userId(yzfLendQuery.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendQueryResponse resp = (LendQueryResponse) obj;
        OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.get().getArguments().get("serviceData");
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        return AqyLendQueryResponse.aqyLendQueryResponseBuilder()
                .userId(resp.getUserId())
                .thirdOrderNo(resp.getThirdOrderNo())
                .assetBank("还呗合作持牌机构")
                .amount(Optional.ofNullable(lendOrder.getAmount()).map(Long::intValue).orElse(0))
                .annulFeeRate(Optional.ofNullable(ordersInfo).map(OrdersInfo::getAnnualFeeRate).map(rate -> rate.setScale(2, RoundingMode.DOWN)).orElse(null))
                .resultTime(resp.getResultTime())
                .result(resp.getResult())
                .reasonCode(resp.getReasonCode())
                .reasonMsg(resp.getReasonMsg())
                .build();
    }


}
