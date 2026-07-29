package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendQueryRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendQueryResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "lendQuery")
public class TcfqLendQueryConvert extends TcfqGroovyHttpConvertor {

    @Autowired
    private ILendBasicService lendBasicServiceImpl;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object obj) {
        TcfqLendQueryRequest yzfLendQuery = JSONObject.parseObject(obj.toString(), TcfqLendQueryRequest.class);
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(yzfLendQuery.getThirdOrderNo(), SystemConstant.TCFQ_ROUTENAME);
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
        LendOrderExt lendOrderExt = lendBasicServiceImpl.queryExtBySerialAndChannel(resp.getThirdOrderNo(),HttpReqContextLocal.getChannel());
        String assetBank = Optional.ofNullable(lendOrderExt).map(LendOrderExt::getBank).map(bank -> "HUANBEI_" + bank).orElse(null);
        return TcfqLendQueryResponse.tcfqLendQueryResponseBuilder()
                .userId(resp.getUserId())
                .thirdOrderNo(resp.getThirdOrderNo())
                .assetBank(assetBank)
                .amount(Optional.ofNullable(lendOrder.getAmount()).map(Long::intValue).orElse(0))
                .annulFeeRate(Optional.ofNullable(ordersInfo).map(OrdersInfo::getAnnualFeeRate).map(rate -> rate.setScale(2, RoundingMode.DOWN)).orElse(null))
                .resultTime(resp.getResultTime())
                .result(resp.getResult())
                .reasonCode(resp.getReasonCode())
                .reasonMsg(resp.getReasonMsg())
                .build();
    }


}
