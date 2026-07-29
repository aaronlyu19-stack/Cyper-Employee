package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayTrialHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrOrderRepayStatus;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 待还款账单查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "htjrDueRerBilQuery", describe = "【接口】待还款账单查询")
public class HtjrDueRepayBillQueryHandler extends AbsRestFulHandlerService<HtjrDueRepayBillQueryRequest, HtjrDueRepayBillQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayTrialHandlerService repayTrialHandlerService;
    @Autowired
    private ConfigsUtil configsUtil;

    /**
     * 校验催收账单查询请求的合法性。
     * <p>
     * 本方法旨在对传入的催收账单查询请求进行参数合法性验证，确保请求中包含的所有必需参数都是有效且符合预期格式的。
     * 这样可以提前预防和避免因参数不合法而导致的错误或异常，提高系统的稳定性和可靠性。
     *
     * @param htjrDueRepayBillQueryRequest 催收账单查询请求对象，包含所有查询参数。
     * @throws BizException 如果参数校验失败，抛出业务异常。
     */
    @Override
    public void verifyParameter(HtjrDueRepayBillQueryRequest htjrDueRepayBillQueryRequest) throws BizException {

    }

    /**
     * 处理还本付息账单查询请求。
     * 根据请求信息查询相应的借款订单，并获取相应的还款计划，进而计算出待还款项的详细信息。
     *
     * @param htjrDueRepayBillQueryRequest 查询请求参数，包含用户ID和外部订单号等信息。
     * @return HtjrDueRepayBillQueryResponse 对应的查询响应，包含待还款订单的信息。
     * @throws ServiceException 如果处理过程中出现异常。
     */
    @Override
    public HtjrDueRepayBillQueryResponse handle(HtjrDueRepayBillQueryRequest htjrDueRepayBillQueryRequest) throws ServiceException {
        // 根据请求参数查询符合条件的借款订单
        List<LendOrder> lendOrderList = lendBasicService.queryBySerialsAndStatusAndChannel(
                htjrDueRepayBillQueryRequest.getUserId(),
                htjrDueRepayBillQueryRequest.getOutOrderNo(),
                Lists.newArrayList(LendOrderStatusEnum.EXCEED.name(), LendOrderStatusEnum.LEND_SUCCESS.name()),
                SystemConstant.HTJR_ROUTENAME);

        List<HtjrDueRepayBillQueryResponse.OrderInfo> orderInfos = Lists.newArrayList();
        // 遍历借款订单，针对每个订单获取并处理还款计划
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            // 获取渠道配置信息，包含还款配置
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME);
            RepayConfig repayConfig = channelConfig.getRepayConfig();

            for (LendOrder lendOrder : lendOrderList) {
                // 根据订单信息查询还款计划
                RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                        .orderNo(lendOrder.getOrderNo())
                        .build();
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);

                // 筛选出未还清的还款计划
                List<OrderPlanResp> unPayOffList = orderInfoResp.getPlans().stream()
                        .filter(orderPlanResp -> !StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus()))
                        .collect(Collectors.toList());

                if (CollectionUtils.isNotEmpty(unPayOffList)) {

                    unPayOffList.sort(Comparator.comparing(OrderPlanResp::getStageNo));

                    OrderPlanResp orderPlanResp = unPayOffList.get(0);

                    HtjrDueRepayBillQueryResponse.OrderInfo orderInfo = new HtjrDueRepayBillQueryResponse.OrderInfo();

                    List<OrderPlanResp> needPayOffList;

                    if (StagePlanStatus.THIRD_PAYING.name().equals(orderPlanResp.getLendStatus())) {
                        orderInfo.setStatus(HtjrOrderRepayStatus.REPAYING.name());
                        needPayOffList = unPayOffList.stream()
                                .filter(planResp -> StagePlanStatus.THIRD_PAYING.name().equals(planResp.getLendStatus()))
                                .collect(Collectors.toList());
                    } else {
                        needPayOffList = unPayOffList.stream()
                                .filter(planResp -> planResp.getRepaymentDate().before(new Date()))
                                .collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(needPayOffList)) {
                            needPayOffList = Lists.newArrayList(unPayOffList.get(0));
                            if(0 == repayConfig.getCanPrepay()){
                                orderInfo.setStatus(HtjrOrderRepayStatus.PRE_REPAY.name());
                            }else{
                                orderInfo.setStatus(HtjrOrderRepayStatus.BAN_REPAY.name());
                            }
                        } else {
                            if(0 == repayConfig.getCanPrepay()){
                                orderInfo.setStatus(HtjrOrderRepayStatus.REPAY.name());
                            }else{
                                orderInfo.setStatus(HtjrOrderRepayStatus.BAN_PRE_REPAY.name());
                            }
                        }
                    }

                    orderInfo.setOutOrderNo(lendOrder.getSerial());
                    orderInfo.setLoanTime(lendOrder.getLentTime().getTime());
                    orderInfo.setLoanAmount(lendOrder.getAmount());
                    orderInfo.setTermNum(lendOrder.getStage());
                    orderInfo.setCurrentTerm(orderPlanResp.getStageNo());
                    orderInfo.setRepayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(), DateUtil.SECOND_DATE_FORMAT));
                    orderInfo.setOverdueDays(orderPlanResp.getOverDueDays());
                    orderInfo.setCardNo(lendOrder.getBankCardNo());
                    orderInfo.setBankName(lendOrder.getBankName());

                    List<Integer> needPayOffStages = needPayOffList.stream().map(OrderPlanResp::getStageNo).collect(Collectors.toList());

                    RepayTrialRequest repayTrialRequest = new RepayTrialRequest();
                    repayTrialRequest.setPeriodNos(StringUtils.join(needPayOffStages, ","));
                    repayTrialRequest.setUserId(lendOrder.getCuid());
                    repayTrialRequest.setThirdOrderNo(lendOrder.getSerial());
                    RepayTrialResponse repayTrialResponse = this.getRepayTrialResponse(lendOrder, repayTrialRequest);
                    if (repayTrialResponse == null || !repayTrialResponse.getResult().equals(RespChannelCoreCode.STATUS_S.getCode())) {
                        logger.warn(String.format("渠道OPPO-订单%s:查询待还款账单试算异常,忽略当前订单", lendOrder.getSerial()));
                        continue;
                    }

                    //当前应还
                    orderInfo.setRepayAmount(repayTrialResponse.getAmount());
                    orderInfo.setRepayPrincipal(repayTrialResponse.getPrincipal());
                    orderInfo.setRepayInterest(repayTrialResponse.getFee());
                    orderInfo.setRepayFee(0);
                    orderInfo.setPrinPenalty(repayTrialResponse.getInterest() + repayTrialResponse.getLateFee());
                    orderInfo.setInterPenalty(0);
                    orderInfo.setInsuranceAmount(0);
                    orderInfo.setGuaranteeAmount(repayTrialResponse.getWarrantyFee());
                    orderInfo.setGuaranteeConsultAmount(0);

                    //还款计划列表
                    List<HtjrDueRepayBillQueryResponse.RepayPlanItem> repayPlanItems = Lists.newArrayList();
                    if(CollectionUtils.isNotEmpty(repayTrialResponse.getPlanRepayTrialList())){
                        repayTrialResponse.getPlanRepayTrialList().forEach(planRepayTrial -> {
                            HtjrDueRepayBillQueryResponse.RepayPlanItem repayPlanItem = new HtjrDueRepayBillQueryResponse.RepayPlanItem();
                            repayPlanItem.setTermNo(planRepayTrial.getStageNo());
                            repayPlanItem.setTermAmount(planRepayTrial.getPlanRepayAmount());
                            repayPlanItem.setTermPrincipal(planRepayTrial.getPrincipal());
                            repayPlanItem.setTermInterest(planRepayTrial.getFee());
                            repayPlanItem.setTermPrinPenalty(planRepayTrial.getInterest() + planRepayTrial.getLateFee());
                            repayPlanItem.setTermInterPenalty(0);
                            repayPlanItem.setTermFee(0);
                            repayPlanItem.setTermInsuranceAmount(0);
                            repayPlanItem.setTermGuaranteeAmount(planRepayTrial.getWarrantyFee());
                            repayPlanItem.setTermReductionAmount(0);
                            repayPlanItem.setShouldRepayDate(DateUtil.convert2Str(planRepayTrial.getPmtDueDate(), DateUtil.SECOND_DATE_FORMAT));
                            repayPlanItem.setOverdueDays(Math.max(DateUtil.getDiffDays(planRepayTrial.getPmtDueDate(), new Date()), 0));
                            repayPlanItems.add(repayPlanItem);
                        });
                    }
                    orderInfo.setRepayPlanItems(repayPlanItems);


                    orderInfo.setPreInsuranceAmount(0);
                    orderInfo.setPreGuaranteeConsultAmount(0);
                    orderInfo.setPreReductionAmount(0);
                    orderInfo.setPreRepayOvdInterPenalty(0);
                    orderInfo.setPrePenalty(0);

                    //存在逾期和未到期订单，不支持提前结清试算
                    List<OrderPlanResp> overDueAndDueList = unPayOffList.stream()
                            .filter(e -> e.getRepaymentDate().before(new DateTime(new Date()).withTimeAtStartOfDay().toDate()))
                            .collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(overDueAndDueList) && overDueAndDueList.size() >= 1 && overDueAndDueList.size() != unPayOffList.size()){
                        if(HtjrOrderRepayStatus.REPAY.name().equals(orderInfo.getStatus())){
                            orderInfo.setStatus(HtjrOrderRepayStatus.BAN_PRE_REPAY.name());
                        }

                        if(HtjrOrderRepayStatus.PRE_REPAY.name().equals(orderInfo.getStatus())){
                            orderInfo.setStatus(HtjrOrderRepayStatus.BAN_REPAY.name());
                        }

                        unPayOffList.forEach(e->{
                            orderInfo.setPreGuaranteeAmount(amountAdd(orderInfo.getPreGuaranteeAmount(),e.getLeftWarrantyFee()));
                            orderInfo.setPreRepayAmount(amountAdd(orderInfo.getPreRepayAmount(),e.getLeftAmount()));
                            orderInfo.setPreRepayPrincipal(amountAdd(orderInfo.getPreRepayPrincipal(),e.getLeftPrincipal()));
                            orderInfo.setPreRepayInterest(amountAdd(orderInfo.getPreRepayInterest(),e.getLeftFee()));
                            orderInfo.setPreRepayOvdPrinPenalty(amountAdd(orderInfo.getPreRepayOvdPrinPenalty(),e.getLeftInterest()+e.getLeftLateFee()));
                            orderInfo.setPreRepayFee(amountAdd(orderInfo.getPreRepayFee(),e.getLeftPrepaymentFee()));
                        });
                    }else{
                        //订单提前结清
                        RepayTrialRequest payOffRepayTrialRequest = new RepayTrialRequest();
                        payOffRepayTrialRequest.setPeriodNos("all");
                        payOffRepayTrialRequest.setUserId(lendOrder.getCuid());
                        payOffRepayTrialRequest.setThirdOrderNo(lendOrder.getSerial());
                        RepayTrialResponse payOffRepayTrialResponse = this.getRepayTrialResponse(lendOrder, payOffRepayTrialRequest);
                        if (payOffRepayTrialResponse == null || !payOffRepayTrialResponse.getResult().equals(RespChannelCoreCode.STATUS_S.getCode())) {
                            logger.warn(String.format("渠道OPPO-订单%s-提前结清场景:查询待还款账单试算异常,忽略当前订单", lendOrder.getSerial()));
                            continue;
                        }

                        orderInfo.setPreGuaranteeAmount(payOffRepayTrialResponse.getWarrantyFee());
                        orderInfo.setPreRepayAmount(payOffRepayTrialResponse.getAmount());
                        orderInfo.setPreRepayPrincipal(payOffRepayTrialResponse.getPrincipal());
                        orderInfo.setPreRepayInterest(payOffRepayTrialResponse.getFee());
                        orderInfo.setPreRepayOvdPrinPenalty(payOffRepayTrialResponse.getInterest() + payOffRepayTrialResponse.getLateFee());
                        orderInfo.setPreRepayFee(payOffRepayTrialResponse.getPrepaymentFee());
                    }

                    orderInfos.add(orderInfo);
                }
            }

        }
        HtjrDueRepayBillQueryResponse htjrDueRepayBillQueryResponse = new HtjrDueRepayBillQueryResponse();
        htjrDueRepayBillQueryResponse.setOrderInfos(orderInfos);
        return htjrDueRepayBillQueryResponse;
    }

    /**
     * 获取待还款试算结果
     *
     * @param lendOrder         订单
     * @param repayTrialRequest 还款试算请求
     * @return 还款试算结果
     */
    private RepayTrialResponse getRepayTrialResponse(LendOrder lendOrder, RepayTrialRequest repayTrialRequest) {
        RepayTrialResponse repayTrialResponse = null;
        try {
            repayTrialResponse = repayTrialHandlerService.handle(repayTrialRequest);
        } catch (Exception e) {
            logger.warn(String.format("渠道OPPO-订单%s:查询待还款账单试算异常", lendOrder.getSerial()), e);
        }
        return repayTrialResponse;
    }

    private Integer amountAdd(Integer amount1, Integer amount2) {
        return (Objects.nonNull(amount1) ? amount1 : 0) + (Objects.nonNull(amount2) ? amount2 : 0);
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
