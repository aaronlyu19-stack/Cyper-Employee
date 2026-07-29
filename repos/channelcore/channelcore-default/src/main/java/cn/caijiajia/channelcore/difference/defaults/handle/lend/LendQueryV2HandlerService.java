package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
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
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * 借款查询处理类
 * @author by LZB
 * @Classname LendQueryHandlerService
 * @Description 借款查询处理类
 * @Date 2020/7/14 14:22
 */
@RestFulHandler(name = "lendQueryV2", describe = "【接口】借款查询服务v2")
public class LendQueryV2HandlerService extends AbsRestFulHandlerService<LendQueryRequest, LendQueryResponse> {
	private static final String CONTEXT_LENDORDER = "serviceDataOrder";
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private IRepayPlanService repayPlanService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Resource
    private EquityServiceProxy equityServiceProxy;

    /**
     * 校验借阅查询参数的合法性。
     * 该方法用于在进行借阅查询操作前，验证请求中所包含的参数是否有效，特别是是否存在对应的借阅订单。
     * 如果订单不存在，则抛出服务异常，提示订单不存在。
     * 同时，该方法还会更新本地上下文中的用户追踪信息和借阅订单信息，以便后续操作使用。
     *
     * @param request 借阅查询请求，包含需要验证的参数。
     * @throws ServiceException 如果订单不存在，则抛出服务异常。
     */
    @Override
    public void verifyParameter(LendQueryRequest request) {
        PreconditionUtil.checkArgument(!StringUtils.isAllBlank(request.getChannelEquityOrderNo(), request.getThirdOrderNo()), () -> new ServiceException("订单号和权益订单号不能都为空"));
        LendOrderExt lendOrderExt = null;
        if (StringUtils.isNotBlank(request.getChannelEquityOrderNo())) {
            lendOrderExt = lendBasicService.queryExtByChannelEquityOrderNoAndChannel(request.getChannelEquityOrderNo(), HttpReqContextLocal.getChannel());
        } else {
            lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getThirdOrderNo(), HttpReqContextLocal.getChannel());

        }
        if (lendOrderExt == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        // 根据第三方订单号和渠道查询借阅订单
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(), HttpReqContextLocal.getChannel());
        // 如果订单不存在，则抛出服务异常
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        // 更新用户追踪信息到本地上下文
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(lendOrder).map(LendOrder::getUid).orElse(""));
        // 更新借阅订单信息到本地上下文
        HttpReqContextLocal.get().refreshArgument(CONTEXT_LENDORDER, lendOrder);
    }


    /**
     * 处理借贷查询请求。
     * 该方法负责根据传入的借贷查询请求，检索相关信息，并构建相应的借贷查询响应。
     * 它主要涉及借贷订单的基本信息、扩展信息以及可能的还款计划信息的查询和组装。
     *
     * @param request 借贷查询请求对象，包含用户ID、第三方订单号等信息。
     * @return 借贷查询响应对象，包含查询结果的相关信息。
     */
    @Override
    public LendQueryResponse handle(LendQueryRequest request) {
        // 从本地上下文中获取借贷订单对象
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get(CONTEXT_LENDORDER);

        // 根据第三方订单号和渠道查询借贷订单的扩展信息
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getThirdOrderNo(), lendOrder.getChannel());

        // 初始化借贷查询响应对象
        LendQueryResponse lendQueryResponse =new  LendQueryResponse();
        // 设置响应对象的基本信息，如用户ID、第三方订单号等
        lendQueryResponse.setUserId(request.getUserId());
        lendQueryResponse.setThirdOrderNo(request.getThirdOrderNo());
        lendQueryResponse.setFundsOrderNo(lendOrder.getOrderNo());
        // 将借贷订单的信息转换并填充到响应对象中
        convertResult(lendOrder, lendQueryResponse);
        // 设置更新时间、借贷状态、审核状态等信息
        lendQueryResponse.setResultTime(lendOrder.getUpdatedAt().getTime());
        lendQueryResponse.setApplyTime(lendOrder.getCreatedAt().getTime());
        lendQueryResponse.setLoanStatus(lendOrder.getLoanStatus());
        lendQueryResponse.setAuditStatus(lendOrder.getAuditStatus());
        lendQueryResponse.setMessage(lendOrder.getMessage());
        // 设置借贷金额、成功借贷的时间等信息
        lendQueryResponse.setAmount(lendOrder.getAmount().intValue());
        lendQueryResponse.setLendSuccessTime(Objects.nonNull(lendOrder.getLentTime())?lendOrder.getLentTime().getTime():null);
        lendQueryResponse.setUid(lendOrder.getUid());
        lendQueryResponse.setBankCardNo(lendOrder.getBankCardNo());
        lendQueryResponse.setBankName(lendOrder.getBankName());
        lendQueryResponse.setStage(lendOrder.getStage());
        // 如果存在扩展信息，则设置资产银行相关信息
        if(Objects.nonNull(lendOrderExt)){
            lendQueryResponse.setAssetBank(lendOrderExt.getBank());
        }
        // 如果借贷订单有对应的还款计划，则查询并设置还款计划信息
        if(StringUtils.isNotBlank(lendOrder.getOrderNo())){
            // 调用公共查询订单逻辑
            try {
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
                // 设置年化费率和还款计划信息
                lendQueryResponse.setAnnualFeeRate(orderInfoResp.getAnnualFeeRate());
                lendQueryResponse.setOrderInfo(orderInfoResp);
                // 如果存在还款计划，则设置首次还款日期
                if(CollectionUtils.isNotEmpty(orderInfoResp.getPlans())){
                    lendQueryResponse.setRepaymentDate(orderInfoResp.getPlans().get(0).getRepaymentDate());
                }
            } catch (Exception e) {
                logger.warn("借款订单查询失败", e);
            }
        }
        if (Objects.nonNull(lendOrderExt) && StringUtils.isNotBlank(lendOrderExt.getChannelEquityOrderNo())) {
            EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);
            lendQueryResponse.setEquityOrderInfo(equityOrderInfoVO);
        }
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(lendOrder.getUid(), lendOrder.getChannel());
        lendQueryResponse.setApplyNo(userApply.getSerial());

        // 返回借贷查询响应对象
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

    /**
     * 将请求转换为待办事项对象。
     *
     * 本方法旨在实现将一种特定的请求格式转换为应用程序内部使用的待办事项对象。
     * 由于当前实现返回null，这意味着要么该方法尚未完成实现，
     * 要么在实际应用中，待办事项的创建和处理逻辑被设计为在其他地方实现。
     *
     * @param request 表示待转换的请求对象。该参数的具体类型为Request，
     *                它应包含用于创建待办事项所需的所有信息。
     * @return 返回转换后的待办事项对象。当前实现中，由于某些原因（可能是未完成的实现），
     *         总是返回null。
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }


    /**
     * 将给定的值转换为DTO（数据传输对象）。
     * 此方法旨在将业务逻辑层或数据访问层的对象转换为前端可以使用的格式。
     * <p>
     * 该方法目前未实现，返回null。在实际应用中，根据需要实现此方法，将业务对象转换为相应的DTO。
     * 转换过程可能包括数据的筛选、格式化或加密等操作。
     *
     * @param value 需要转换的对象，可以是任何类型的对象。
     * @return 转换后的DTO对象。当前实现中，由于方法未具体实现，返回null。
     */
    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    /**
     * 处理借款查询请求。
     *
     * @param lendQueryRequest 表示借款查询请求的对象。
     * @param lendOrder        表示借款订单的对象。
     * @return 返回借款查询响应对象。
     */
    public LendQueryResponse handle(LendQueryRequest lendQueryRequest, LendOrder lendOrder) {
        // 更新借阅订单信息到本地上下文
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(CONTEXT_LENDORDER, lendOrder);
        return this.handle(lendQueryRequest);
    }
}
