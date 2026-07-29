package cn.caijiajia.channelcore.difference.tckj.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.constants.http.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.TckjLoanQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.TckjLoanQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "loanQuery", describe = "【接口】订单查询")
public class TckjLoanQueryHandler extends AbsRestFulHandlerService<TckjLoanQueryRequest, TckjLoanQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public void verifyParameter(TckjLoanQueryRequest request) throws BizException {

    }

    @Override
    public TckjLoanQueryResponse handle(TckjLoanQueryRequest request) throws ServiceException {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(request.getOrderId()),
                HttpReqContextLocal.getChannel());

        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrder.getUid(), null, Lists.newArrayList(lendOrder.getOrderNo()), false);
        if(Objects.isNull(stageOrderInfoResp) || CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())){
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        return TckjLoanQueryResponse.builder()
                .status(convertStatus(stageOrderInfoResp.getOrdersInfoList().get(0)))
                .updateTime(lendOrder.getUpdatedAt().getTime())
                .desc(lendOrder.getMessage())
                .build();
    }
    private Integer convertStatus(OrdersInfo ordersInfo) {
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(ordersInfo.getLendStatus());
        switch (stageOrderStatus){
            case PAY_OFF:
                return LoanStatusEnum.PAY_OFF.getCode();
            case LENDING:
                return LoanStatusEnum.LENDING.getCode();
            case EXCEED:
                return LoanStatusEnum.EXCEED.getCode();
            default:
                return LoanStatusEnum.CLOSE.getCode();

        }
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
