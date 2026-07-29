package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRepayFailCode;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRepayStatusEnum;
import cn.caijiajia.channelcore.openapi.entity.htjr.*;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款结果查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "htjrRepayQuery", describe = "【接口】还款结果查询")
public class HtjrRepayQueryHandler extends AbsRestFulHandlerService<HtjrRepayQueryRequest, HtjrRepayQueryResponse> {

    @Autowired
    private IRepayBasicService repayBasicService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Resource
    private ILendBasicService lendBasicService;

    /**
     * 校验还款查询请求的合法性。
     * <p>
     * 该方法旨在对传入的还款查询请求进行合法性验证，确保请求中的参数符合业务规则和约束条件。
     * 通过验证可以避免不合法的请求导致的错误或异常，保障业务流程的正常进行。
     *
     * @param htjrRepayQueryRequest 还款查询请求对象，包含需要验证的参数。
     * @throws BizException 如果验证失败，抛出业务异常。
     */
    @Override
    public void verifyParameter(HtjrRepayQueryRequest htjrRepayQueryRequest) throws BizException {

    }

    /**
     * 处理还款查询请求。
     * 根据传入的交易号和渠道名称查询还款订单列表，进一步查询还款状态和详情，最终组装并返回还款查询响应。
     *
     * @param htjrRepayQueryRequest 还款查询请求对象，包含交易号等信息。
     * @return 还款查询响应对象，包含还款结果和详情。
     * @throws ServiceException 如果还款订单不存在或查询过程中发生错误。
     */
    @Override
    public HtjrRepayQueryResponse handle(HtjrRepayQueryRequest htjrRepayQueryRequest) throws ServiceException {
        // 根据交易号和渠道名称查询还款订单列表
        List<RepayOrder> repayOrderList = repayBasicService.queryListBySerialAndChannel(htjrRepayQueryRequest.getTransNo(), SystemConstant.HTJR_ROUTENAME);

        // 检查还款订单是否存在，若不存在则抛出异常
        if (CollectionUtils.isEmpty(repayOrderList)) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }

        // 将还款订单列表转换为Map，以订单号为键，方便后续根据订单号快速查找还款订单
        Map<String, RepayOrder> repayOrderMap = repayOrderList.stream().collect(Collectors.toMap(RepayOrder::getOrderNo, Function.identity()));

        // 初始化订单号列表、消息列表和还款状态列表，用于后续处理和查询
        List<String> orderNoList = Lists.newArrayList();
        List<String> messageList = Lists.newArrayList();
        List<RepayOrderStatusEnum> repayStatusList = Lists.newArrayList();

        // 遍历还款订单列表，收集订单号、消息和还款状态
        repayOrderList.forEach(e -> {
            orderNoList.add(e.getOrderNo());
            if (StringUtils.isNotBlank(e.getMessage())) {
                messageList.add(e.getMessage());
            }
            repayStatusList.add(RepayOrderStatusEnum.valueOf(e.getStatus()));
        });

        // 根据用户ID和订单号列表查询阶段还款信息
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(repayOrderList.get(0).getUid(), null, orderNoList, true);

        // 初始化还款查询响应对象
        HtjrRepayQueryResponse repayQueryResponse = new HtjrRepayQueryResponse();
        // 初始化还款结果列表
        List<HtjrRepayQueryResponse.RepayResult> repayResultList = Lists.newArrayList();

        // 从第一个还款订单中解析出前端提交的还款请求信息
        HtjrRepaySubmitRequest htjrRepaySubmitRequest = JSON.parseObject(repayOrderList.get(0).getExtInfo(), HtjrRepaySubmitRequest.class);
        // 初始化还款总额和成功还款金额
        Integer amount = 0;
        Integer successAmount = 0;

        // 遍历阶段还款信息列表，处理每个订单的还款详情
        for (OrdersInfo ordersInfo : stageOrderInfoResp.getOrdersInfoList()) {
            // 根据阶段还款信息中的订单
            RepayOrder repayOrder = repayOrderMap.get(ordersInfo.getOrderNo());
            LendOrder lendOrder = lendBasicService.queryByOrderNo(repayOrder.getOrderNo());

            Map<String, OrdersInfo.PlanInfo> planInfoMap = ordersInfo.getPlanInfoList().stream().collect(Collectors.toMap(OrdersInfo.PlanInfo::getStagePlanNo, Function.identity()));


            HtjrRepayQueryResponse.RepayResult repayResult = new HtjrRepayQueryResponse.RepayResult();
            repayResult.setOutOrderNo(lendOrder.getSerial());

            RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
            if (RepayOrderStatusEnum.REPAY_SUCCESS.equals(repayOrderStatus) || RepayOrderStatusEnum.REPAY_FAIL.equals(repayOrderStatus)) {
                RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
                successAmount += repayApplyResultResp.getSuccessAmount();
                amount += repayApplyResultResp.getRepayAmount();

                if(repayApplyResultResp.getSuccessAmount() > 0){
                    List<HtjrRepayPlanItem> repayItems =  repayApplyResultResp.getRepayDetailList().stream()
                            .filter(e-> (DeductStatus.DEDUCT_SUCCESS.equals(e.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(e.getDeductStatus()))
                                    && e.getOrderNo().equals(lendOrder.getOrderNo()))
                            .map(e->{
                                OrdersInfo.PlanInfo stagePlanInfo = planInfoMap.get(e.getStagePlanNo());
                                HtjrRepayPlanItem htjrRepayPlanItem = HtjrRepayPlanItem.builder()
                                        .termNo(stagePlanInfo.getStageNo())
                                        .termAmount(e.getRepayAmount())
                                        .termPrincipal(e.getPrinciple())
                                        .termInterest(e.getFee())
                                        .termPrinPenalty(e.getInterest() + e.getLateFee())
                                        .termInterPenalty(0)
                                        .termFee(e.getEarlySettleFee())
                                        .termInsuranceAmount(0)
                                        .termGuaranteeAmount(e.getWarrantyFee())
                                        .termGuaranteeConsultAmount(0)
                                        .termReductionAmount(0)
                                        .shouldRepayDate(DateUtil.convert2Str(stagePlanInfo.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT))
                                        .build();
                                if(StagePlanStatus.PAY_OFF.name().equals(stagePlanInfo.getLendStatus())){
                                    htjrRepayPlanItem.setOverdueDays(Math.max(DateUtil.getDiffDays(stagePlanInfo.getRepaymentDate(), stagePlanInfo.getRepaidAt()), 0));
                                }else {
                                    htjrRepayPlanItem.setOverdueDays(Math.max(DateUtil.getDiffDays(stagePlanInfo.getRepaymentDate(), new Date()), 0));
                                }
                                return htjrRepayPlanItem;
                            })
                            .collect(Collectors.toList());
                    repayResult.setRepayItems(repayItems);
                }

                repayResult.setResult(repayOrder.getMessage());
                if (successAmount > 0) {
                    if (successAmount >= amount) {
                        repayResult.setStatus(HtjrRepayStatusEnum.SUCCESS.name());
                        repayResult.setAmount(repayApplyResultResp.getSuccessAmount());
                        repayResult.setResult("success");
                    } else {
                        repayResult.setStatus(HtjrRepayStatusEnum.PART.name());
                        repayResult.setAmount(repayApplyResultResp.getSuccessAmount());
                    }
                } else {
                    repayResult.setStatus(HtjrRepayStatusEnum.FAIL.name());
                    repayResult.setAmount(repayApplyResultResp.getRepayAmount());
                }
            } else {
                if (RepayOrderStatusEnum.SUBMIT_FAIL.equals(repayOrderStatus)) {
                    repayResult.setStatus(HtjrRepayStatusEnum.FAIL.name());
                } else {
                    repayResult.setStatus(HtjrRepayStatusEnum.REPAYING.name());
                }
                repayResult.setAmount(htjrRepaySubmitRequest.getRepayList().stream().filter(repayInfo -> repayInfo.getOutOrderNo().equals(lendOrder.getSerial())).mapToInt(HtjrRepayInfo::getPayAmount).sum());
            }
            repayResultList.add(repayResult);
        }
        repayQueryResponse.setRepayResultList(repayResultList);
        if (0 == amount) {
            amount = htjrRepaySubmitRequest.getTotalAmount();
        }
        repayQueryResponse.setOutOrderNo(htjrRepayQueryRequest.getTransNo());
        repayQueryResponse.setRepayAmount(amount);
        repayQueryResponse.setRepayWay(RepayWay.MANUAL_REPAY.name());
        repayQueryResponse.setTransNo(htjrRepayQueryRequest.getTransNo());
        repayQueryResponse.setUserId(htjrRepayQueryRequest.getUserId());
        convertRepayState(repayQueryResponse, repayStatusList, successAmount, amount, messageList);
        return repayQueryResponse;
    }

    private void convertRepayState(HtjrRepayQueryResponse repayQueryResponse, List<RepayOrderStatusEnum> repayStatusList, Integer successAmount, Integer amount, List<String> messageList) {
        repayQueryResponse.setRepayAmount(amount);
        if (repayStatusList.contains(RepayOrderStatusEnum.CREATED) || repayStatusList.contains(RepayOrderStatusEnum.PROCESSING)) {
            repayQueryResponse.setRepayStatus(HtjrRepayStatusEnum.REPAYING.name());
            repayQueryResponse.setRepayResult(HtjrRepayStatusEnum.REPAYING.getDesc());
            return;
        }

        if (successAmount > 0) {
            if (successAmount.equals(amount)) {
                repayQueryResponse.setRepayStatus(HtjrRepayStatusEnum.SUCCESS.name());
                repayQueryResponse.setRepayResult("success");
            } else {
                repayQueryResponse.setRepayStatus(HtjrRepayStatusEnum.PART.name());
                repayQueryResponse.setRepayResult(HtjrRepayStatusEnum.PART.getDesc());
            }
        } else {
            repayQueryResponse.setRepayStatus(HtjrRepayStatusEnum.FAIL.name());
            repayQueryResponse.setRepayResult(HtjrRepayStatusEnum.FAIL.getDesc());
            repayQueryResponse.setFailCode(convertFailCode(messageList));
        }
    }

    private String convertFailCode(List<String> messageList) {
        String message = CollectionUtils.isEmpty(messageList) ? StringUtils.join(messageList, ",") : "";
        if (message.contains("余额不足")) {
            return HtjrRepayFailCode.FAIL_1.getCode();
        }
        if (message.contains("限额") || message.contains("金额超限")) {
            return HtjrRepayFailCode.FAIL_4.getCode();
        }
        if (message.contains("状态异常") || message.contains("详情请咨询您的发卡行")) {
            return HtjrRepayFailCode.FAIL_12.getCode();
        }
        return HtjrRepayFailCode.FAIL_00.getCode();
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
