package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayTrialHandlerService;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.PayTypeEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "fqlRepayQuery", describe = "【接口】还款结果查询")
public class FqlRepayQueryHandler extends AbsRestFulHandlerService<RepayQueryRequest, FqlRepayQueryResponse> {

    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private LoanDelegator loanDelegator;
    @Override
    public void verifyParameter(RepayQueryRequest request) throws BizException {
        return;
    }

    @Override
    public FqlRepayQueryResponse handle(RepayQueryRequest request) throws ServiceException {
        List<RepayOrder> repayOrderList = repayBasicService.queryListBySerialAndChannel(request.getRepaymentId(), FQL_ROUTENAME);
        if (CollectionUtils.isEmpty(repayOrderList)) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }

        Map<String, RepayOrder> repayOrderMap = repayOrderList.stream().collect(Collectors.toMap(RepayOrder::getOrderNo, Function.identity()));

        List<String> orderNoList = Lists.newArrayList();
        List<String> messageList = Lists.newArrayList();
        List<RepayOrderStatusEnum> repayStatusList = Lists.newArrayList();
        repayOrderList.forEach(e -> {
            orderNoList.add(e.getOrderNo());
            if (StringUtils.isNotBlank(e.getMessage())) {
                messageList.add(e.getMessage());
            }
            repayStatusList.add(RepayOrderStatusEnum.valueOf(e.getStatus()));

        });

        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(repayOrderList.get(0).getUid(), null,
                orderNoList, true);

        Integer amount = 0;
        Integer successAmount = 0;
        for (OrdersInfo ordersInfo : stageOrderInfoResp.getOrdersInfoList()) {
            RepayOrder repayOrder = repayOrderMap.get(ordersInfo.getOrderNo());
            if (RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
                RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
                successAmount += repayApplyResultResp.getSuccessAmount();
                amount += repayApplyResultResp.getRepayAmount();
            }
        }

        if(0==amount){
            JSONObject jsonObject = JSON.parseObject(repayOrderList.get(0).getExtInfo());
            if(jsonObject.containsKey("repayAmount")){
                amount = NumberUtil.yuan2Fen(jsonObject.getDouble("repayAmount"));
            }
        }

        FqlRepayQueryResponse repayQueryResponse = FqlRepayQueryResponse.builder()
                .partnerTransId("H" + request.getRepaymentId())
                .payStateDesc(CollectionUtils.isNotEmpty(messageList) ? StringUtils.join(messageList, ",") : "")
                .repayDate(DateUtil.convert2Str(repayOrderList.get(0).getCreatedAt(), STANDARD_DATE_TIME_FORMAT))
                .payType(PayTypeEnum.MANUAL.getCode())
                .build();
        convertPayState(repayQueryResponse, repayStatusList, successAmount, amount);
        return repayQueryResponse;
    }

    private void convertPayState(FqlRepayQueryResponse repayQueryResponse, List<RepayOrderStatusEnum> repayStatusList, Integer successAmount, Integer amount) {
        if (repayStatusList.contains(RepayOrderStatusEnum.CREATED) || repayStatusList.contains(RepayOrderStatusEnum.PROCESSING)) {
            repayQueryResponse.setAmount(NumberUtil.fen2YuanDouble(amount));
            repayQueryResponse.setPayState(PayStateEnum.PAYING.getCode());
            repayQueryResponse.setPayStateDesc(PayStateEnum.PAYING.getMsg());
            return;
        }

        if (successAmount > 0) {
            repayQueryResponse.setAmount(NumberUtil.fen2YuanDouble(successAmount));
            repayQueryResponse.setPayState(PayStateEnum.SUCCESS.getCode());
            repayQueryResponse.setPayStateDesc(PayStateEnum.SUCCESS.getMsg());
            return;
        }

        repayQueryResponse.setAmount(NumberUtil.fen2YuanDouble(amount));
        repayQueryResponse.setPayState(PayStateEnum.FAIL.getCode());
        return;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
