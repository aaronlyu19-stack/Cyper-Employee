package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * @author by LZB
 * @Classname LendQueryHandlerService
 * @Description 借款查询处理类
 * @Date 2020/7/14 14:22
 */
@RestFulHandler(name = "lendQuery", describe = "【接口】借款查询服务")
public class LendQueryHandlerService extends AbsRestFulHandlerService<LendQueryRequest, LendQueryResponse> {
	private static final String CONTEXT_LENDORDER = "serviceDataOrder";
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private ILendQueryService lendQueryService;
    @Resource
    private EquityServiceProxy equityServiceProxy;

    @Override
    public void verifyParameter (LendQueryRequest request) {
    	LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), HttpReqContextLocal.getChannel());
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(lendOrder).map(LendOrder::getUid).orElse(""));
        HttpReqContextLocal.get().refreshArgument(CONTEXT_LENDORDER, lendOrder);
    }

    @Override
    public LendQueryResponse handle(LendQueryRequest request) {
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get(CONTEXT_LENDORDER);

        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getThirdOrderNo(), HttpReqContextLocal.getChannel());

        LendQueryResponse lendQueryResponse =new  LendQueryResponse();
        lendQueryResponse.setUserId(request.getUserId());
        lendQueryResponse.setThirdOrderNo(request.getThirdOrderNo());
        lendQueryResponse.setFundsOrderNo(lendOrder.getOrderNo());
        convertResult(lendOrder, lendQueryResponse);
        lendQueryResponse.setResultTime(lendOrder.getUpdatedAt().getTime());
        lendQueryResponse.setLoanStatus(lendOrder.getLoanStatus());
        lendQueryResponse.setAuditStatus(lendOrder.getAuditStatus());
        lendQueryResponse.setMessage(lendOrder.getMessage());
        lendQueryResponse.setAmount(lendOrder.getAmount().intValue());
        lendQueryResponse.setLendSuccessTime(Objects.nonNull(lendOrder.getLentTime())?lendOrder.getLentTime().getTime():null);
        lendQueryResponse.setUid(lendOrder.getUid());
        if(Objects.nonNull(lendOrderExt)){
            lendQueryResponse.setAssetBank(lendOrderExt.getBank());
        }

        if(StringUtils.isNotBlank(lendOrder.getOrderNo())){
            //调用公共查询订单逻辑
            OrdersInfo ordersInfo = null;
            try {
                LendQueryReq lendQueryReq = new LendQueryReq();
                lendQueryReq.setUid(lendOrder.getUid());
                lendQueryReq.setOrderNo(lendOrder.getOrderNo());
                ordersInfo = lendQueryService.lendQuery(lendQueryReq);
                lendQueryResponse.setAnnualFeeRate(ordersInfo.getAnnualFeeRate());
                lendQueryResponse.setOrderAmcFee(ordersInfo.getOrderAmcFee());
                lendQueryResponse.setAmcCompany(ordersInfo.getAmcCompany());
                lendQueryResponse.setWhetherAmc(ordersInfo.getWhetherAmc());
                lendQueryResponse.setOrderLeftAmcFee(ordersInfo.getOrderLeftAmcFee());
                if(CollectionUtils.isNotEmpty(ordersInfo.getPlanInfoList())){
                    lendQueryResponse.setRepaymentDate(ordersInfo.getPlanInfoList().get(0).getRepaymentDate());
                    String soldPayoff = null;
                    Date soldPayoffTime = null;
                    for (OrdersInfo.PlanInfo stagePlanBo : ordersInfo.getPlanInfoList()) {
                        if(Objects.equals(stagePlanBo.getStageNo(), ordersInfo.getStage())){
                            soldPayoff = stagePlanBo.getSoldPayoff();
                            soldPayoffTime = stagePlanBo.getSoldPayoffTime();
                        }
                    }
                    if(StringUtils.isNotBlank(soldPayoff)){
                        lendQueryResponse.setLoanStatus(LendOrderStatusEnum.PAY_OFF.name());
                        lendQueryResponse.setMessage(LendOrderStatusEnum.PAY_OFF.getDescribe());
                    }
                    if(soldPayoffTime != null){
                        lendQueryResponse.setResultTime(soldPayoffTime.getTime());
                    }
                }
                if (lendOrderExt != null && StringUtils.isNotBlank(lendOrderExt.getChannelEquityOrderNo())) {
                    EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);
                    lendQueryResponse.setEquityOrderInfo(equityOrderInfoVO);
                }
                //将公共service响应放入threadLocal方便convert层取值
                HttpReqContextLocal.get().getArguments().put("serviceData", ordersInfo);
            } catch (Exception e) {
                logger.warn("借款订单查询失败", e);
            }
        }
        return lendQueryResponse;
    }

    private void convertResult(LendOrder lendOrder, LendQueryResponse response) {
        LendOrderStatusEnum status = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (status) {
            case SUBMIT_FAIL:
                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                response.setReasonCode(ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode());
                response.setReasonMsg(ChannelBusinessErrorEnum.SUBMIT_FAIL.getMsg());
                break;
            case LEND_FAIL: {
                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                response.setReasonCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
                response.setReasonMsg(ChannelBusinessErrorEnum.LEND_FAIL.getMsg());
                break;
            }
            case LEND_SUCCESS:
            case PAY_OFF:
                response.setResult(RespChannelCoreCode.STATUS_S.getCode());
                break;
            case PROCESSING:
                response.setResult(RespChannelCoreCode.STATUS_P.getCode());
                break;
                //借款异步返回处理中，防止上层空指针
            case CREATED:
                response.setResult(RespChannelCoreCode.STATUS_P.getCode());
                break;
            default:
                response.setResult(RespChannelCoreCode.STATUS_U.getCode());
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
