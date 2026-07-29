package cn.caijiajia.channelcore.difference.fql.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.lend.OrderStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "lendOrderList", describe = "【接口】订单列表")
public class FqlLendOrderListHandler extends AbsRestFulHandlerService<FqlLendOrderListRequest, FqlLendOrderListResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public void verifyParameter(FqlLendOrderListRequest request) throws BizException {
        return;
    }

    @Override
    public FqlLendOrderListResponse handle(FqlLendOrderListRequest request) throws ServiceException {
        List<String> lendOrderStatus = Lists.newArrayList();
        if (StringUtils.isNotBlank(request.getOrderStateList())) {
            JSON.parseArray(request.getOrderStateList(),Integer.class).forEach(e -> {
                switch (e) {
                    case 20:
                        lendOrderStatus.add(LendOrderStatusEnum.LEND_FAIL.name());
                        lendOrderStatus.add(LendOrderStatusEnum.SUBMIT_FAIL.name());
                        break;
                    case 350:
                        lendOrderStatus.add(LendOrderStatusEnum.PROCESSING.name());
                        lendOrderStatus.add(LendOrderStatusEnum.CREATED.name());
                        break;
                    case 360:
                        lendOrderStatus.add(LendOrderStatusEnum.LEND_SUCCESS.name());
                        lendOrderStatus.add(LendOrderStatusEnum.EXCEED.name());
                        break;
                    case 430:
                        lendOrderStatus.add(LendOrderStatusEnum.PAY_OFF.name());
                        break;
                    default:
                        break;
                }
            });
        }
        PageInfo<LendOrder> lendOrderPageInfo = lendBasicService.queryPageListByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME, lendOrderStatus, request.getPage(), request.getPageSize());
        List<FqlLendOrderListResponse.OrderInfo> orderList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(lendOrderPageInfo.getList())) {
            List<LendOrder> lendOrderList = lendOrderPageInfo.getList();
            StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrderList.get(0).getUid(), null,
                    lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList()), true);
            lendOrderList.forEach(e -> {
                FqlLendOrderListResponse.OrderInfo orderInfo = FqlLendOrderListResponse.OrderInfo.builder()
                        .fqlOrderId(e.getSerial())
                        .partnerOrderId("H"+e.getSerial())
                        .capitalAmount(NumberUtil.fen2YuanDouble(e.getAmount().intValue()))
                        .fqNum(e.getStage())
                        .createOrderTime(DateUtil.convert2Str(e.getCreatedAt(), STANDARD_DATE_TIME_FORMAT))
                        .monPay((double) 0)
                        .build();
                LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(e.getLoanStatus());
                switch (lendOrderStatusEnum) {
                    case PAY_OFF:
                        orderInfo.setOrderState(OrderStateEnum.PAYOFF.getCode());
                        break;
                    case LEND_SUCCESS:
                    case EXCEED:
                        orderInfo.setOrderState(OrderStateEnum.SUCCESS.getCode());
                        break;
                    case PROCESSING:
                    case CREATED:
                        orderInfo.setOrderState(OrderStateEnum.APPROVING.getCode());
                        break;
                    case LEND_FAIL:
                    case SUBMIT_FAIL:
                        orderInfo.setOrderState(OrderStateEnum.FAIL.getCode());
                        break;
                }
                List<LendOrderStatusEnum> successList = Lists.newArrayList(LendOrderStatusEnum.LEND_SUCCESS,
                        LendOrderStatusEnum.PAY_OFF, LendOrderStatusEnum.EXCEED);
                if (successList.contains(lendOrderStatusEnum)) {
                    stageOrderInfoResp.getOrdersInfoList().forEach(ordersInfo -> {
                        if (e.getOrderNo().equals(ordersInfo.getOrderNo())) {
                            orderInfo.setMonPay(NumberUtil.fen2YuanDouble(ordersInfo.getPlanInfoList().get(0).getAmount()));
                        }
                    });
                }
                orderList.add(orderInfo);
            });
        }
        return FqlLendOrderListResponse.builder()
                .page(request.getPage())
                .pageSize(request.getPageSize())
                .total((int) lendOrderPageInfo.getTotal())
                .orderList(orderList)
                .build();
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
