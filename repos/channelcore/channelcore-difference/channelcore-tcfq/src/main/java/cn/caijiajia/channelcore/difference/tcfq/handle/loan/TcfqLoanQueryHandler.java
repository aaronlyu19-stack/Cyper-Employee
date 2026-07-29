package cn.caijiajia.channelcore.difference.tcfq.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tcfq.constants.loan.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan.TcfqLoanQueryRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan.TcfqLoanQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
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
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;


@RestFulHandler(name = "tcfqLoanQuery", describe = "【接口】订单查询")
public class TcfqLoanQueryHandler extends AbsRestFulHandlerService<TcfqLoanQueryRequest, TcfqLoanQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public void verifyParameter(TcfqLoanQueryRequest request) throws BizException {

    }

    @Override
    public TcfqLoanQueryResponse handle(TcfqLoanQueryRequest request) throws ServiceException {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(request.getThirdOrderNo()),
                HttpReqContextLocal.getChannel());

        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        return TcfqLoanQueryResponse.tcfqLoanQueryResponseBuilder()
                .result(RespChannelCoreCode.STATUS_S.getCode())
                .userId(lendOrder.getUid())
                .thirdOrderNo(request.getThirdOrderNo())
                .orderStatus(convertStatus(lendOrder))
                .build();
    }

    /**
     * 状态转换
     *
     * @param lendOrder
     * @return
     */
    private String convertStatus(LendOrder lendOrder) {
        String loanStatus = lendOrder.getLoanStatus();
        String auditStatus = lendOrder.getAuditStatus();
        logger.info("订单号 = {}, loanStatus = {}, auditStatus = {}", lendOrder.getOrderNo(), loanStatus, auditStatus);
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(loanStatus);
        if (LendAuditStatusEnum.AUDITED.getCode().equals(lendOrder.getAuditStatus())) {
            return getStatus(lendOrder, lendOrderStatusEnum);
        } else if (LendAuditStatusEnum.REJECTED.getCode().equals(lendOrder.getAuditStatus())) {
            return LoanStatusEnum.AUDIT_REJECT.name();
        } else {
            if(StringUtils.isBlank(auditStatus)){
                return getStatus(lendOrder, lendOrderStatusEnum);
            }
            return LoanStatusEnum.AUDITING.name();
        }
    }

    private String getStatus(LendOrder lendOrder, LendOrderStatusEnum lendOrderStatusEnum){
        switch (lendOrderStatusEnum){
            case LEND_FAIL:
            case SUBMIT_FAIL:
                return LoanStatusEnum.LOAN_FAILED.name();
            case PAY_OFF:
            case LEND_SUCCESS:
            case EXCEED:
                return getOrdersInfoStatus(lendOrder.getUid(), lendOrder.getOrderNo());
            default:
                return LoanStatusEnum.CREATED.name();
        }
    }

    /**
     * 查询订单状态
     * @param uid
     * @param orderNo
     * @return
     */
    private String getOrdersInfoStatus(String uid, String orderNo) {
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(uid, null, Lists.newArrayList(orderNo), false);
        if (Objects.isNull(stageOrderInfoResp) || CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        OrdersInfo ordersInfo = stageOrderInfoResp.getOrdersInfoList().get(0);
        StageOrderStatus stageOrderStatus = StageOrderStatus.valueOf(ordersInfo.getLendStatus());
        switch (stageOrderStatus) {
            case PAY_OFF:
            case LENDING:
            case EXCEED:
                return stageOrderStatus.name();
            default:
                return LoanStatusEnum.CLOSE.name();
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
