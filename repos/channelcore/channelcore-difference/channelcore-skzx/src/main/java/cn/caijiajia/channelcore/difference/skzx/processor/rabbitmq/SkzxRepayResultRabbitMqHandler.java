package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayTypeEnum;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayResultNotify;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxRepayPlanService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayNoticeService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.SERVICE_FEE_REPAY_NON;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】360入账结果消息")
public class SkzxRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private SkzxRepayPlanService skzxRepayPlanService;
    @Resource
    private CommonService commonService;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private RepayengineDelegator repayengineDelegator;
    @Autowired
    private IRepayNoticeService repayNoticeService;

    @Override
    public void verifyParameter(RepayApplyResultMsg request) throws BizException {
//        if (CollectionUtils.isEmpty(request.getRepayDetailList())) {
//            logger.warn("不存在还款入账明细列表，无需处理....");
//            throw new BizException("不存在还款入账明细列表，无需处理....");
//        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        logger.info("360接收入账结果结果消息 : {}", JSON.toJSON(request));

        repayNoticeService.rebackNotice(request);
        Map<String, String> params = new HashMap<>();
        params.put("bizSerial", request.getBizSerial());
        RepayApplyResultResp repayApplyResultResp = repayengineDelegator.queryApplyResult(params);

        //仅仅获取还款入账明细列表
        String channel = HttpReqContextLocal.getChannel();
        List<String> orderNos = request.getStageOrderNoList();
        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(orderNo, channel);
                if (lendOrder == null) {
                    logger.warn("{}非本渠道入账订单，忽略", orderNo);
                    continue;
                }
                //根据订单号获取还款计划信息
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null) {
                    //结清更新为结清状态
                    if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name()) &&
                            !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                        lendBasicService.payOffByOrderNo(orderNo, request.getFinishedTime());
                    }
                    //还款结果通知
                    repayResultNotify(lendOrder, orderInfoResp, request, repayApplyResultResp);
                }
            }
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private void repayResultNotify(LendOrder lendOrder, OrderInfoResp orderInfoResp, RepayApplyResultMsg request,
                                   RepayApplyResultResp repayApplyResultResp) {

        List<PlanRepayDetail> planRepayDetails = CollectionUtils.isNotEmpty(request.getRepayDetailList()) ?
                request.getRepayDetailList().stream()
                        .filter(e -> lendOrder.getOrderNo().equals(e.getOrderNo()))
                        .collect(Collectors.toList()) : Lists.newArrayList();

        List<StagePlanItemVo> stagePlanItemVos = CollectionUtils.isNotEmpty(repayApplyResultResp.getStagePlanItemList()) ?
                repayApplyResultResp.getStagePlanItemList()
                        .stream().filter(e -> lendOrder.getOrderNo().equals(e.getStageOrderNo()))
                        .collect(Collectors.toList()) : Lists.newArrayList();

        RepayOrder repayOrder = repayBasicService.queryByInnerSerial(request.getBizSerial());

        SkzxRepayResultNotify skzxRepayResultNotify = SkzxRepayResultNotify.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .repayApplyNo(RepayWay.MANUAL_REPAY.equals(request.getRepayWay()) && Objects.nonNull(repayOrder) ? repayOrder.getSerial() : null)
                .partnerLoanNo(lendOrder.getSerial())
                .partnerRepayNo(request.getBizSerial())
                .repayTime(DateUtil.convert2Str(request.getFinishedTime(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .repayType(Objects.nonNull(repayOrder) ? skzxRepayPlanService.converRepayType(repayOrder.getRepayType()) : RepayTypeEnum.BY_AMOUNT.getCode())
                .loanInfo(skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp))
                .planInfoList(skzxRepayPlanService.buildPlanInfoList(orderInfoResp))
                .serviceFeeRpyFlag(SERVICE_FEE_REPAY_NON)
                .build();

        List<PlanRepayDetail> successPlanRepayDetails = planRepayDetails.stream()
                .filter(e -> DeductStatus.DEDUCT_SUCCESS.equals(e.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(e.getDeductStatus()))
                .collect(Collectors.toList());

        Integer totalAmtDue = CollectionUtils.isNotEmpty(stagePlanItemVos) ?
                stagePlanItemVos.stream()
                        .mapToInt(StagePlanItemVo::getAmount).sum() : 0;
        skzxRepayResultNotify.setTotalAmtDue(NumberUtil.fen2Yuan(totalAmtDue));

        if (CollectionUtils.isNotEmpty(successPlanRepayDetails)) {
            Integer prinAmt = 0;
            Integer intAmt = 0;
            Integer ointAmt = 0;
            Integer lateFeeAmt = 0;
            Integer feeAmt = 0;
            Integer guaranteeAmt = 0;
            Integer totalAmt = 0;
            for (PlanRepayDetail planRepayDetail : successPlanRepayDetails) {
                prinAmt += planRepayDetail.getPrinciple();
                intAmt += planRepayDetail.getFee();
                ointAmt += planRepayDetail.getInterest();
                lateFeeAmt += planRepayDetail.getLateFee();
                feeAmt += planRepayDetail.getEarlySettleFee();
                guaranteeAmt += planRepayDetail.getWarrantyFee();
                totalAmt += planRepayDetail.getRepayAmount();
            }

            skzxRepayResultNotify.setTotalAmt(NumberUtil.fen2Yuan(totalAmt));
            skzxRepayResultNotify.setPrinAmt(NumberUtil.fen2Yuan(prinAmt));
            skzxRepayResultNotify.setIntAmt(NumberUtil.fen2Yuan(intAmt));
            skzxRepayResultNotify.setOintAmt(NumberUtil.fen2Yuan(ointAmt));
            skzxRepayResultNotify.setFeeAmt(NumberUtil.fen2Yuan(feeAmt));
            skzxRepayResultNotify.setLateFeeAmt(NumberUtil.fen2Yuan(lateFeeAmt));
            skzxRepayResultNotify.setGuaranteeAmt(NumberUtil.fen2Yuan(guaranteeAmt));
            skzxRepayResultNotify.setRepayStatus(totalAmtDue > totalAmt ? RepayStatusEnum.PART_SUCCESS.getCode() : RepayStatusEnum.SUCCESS.getCode());
        } else {
            skzxRepayResultNotify.setRepayStatus(RepayStatusEnum.FAIL.getCode());
            skzxRepayResultNotify.setReasonCode(ReasonCodeEnum.FAIL.getCode());
            skzxRepayResultNotify.setReasonMsg(request.getMessage());
        }


        //推送还款结果
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "noticeRepayment");
        commonService.egressPost(lendOrder.getChannel(), "repayResultNotify", skzxRepayResultNotify, null, null);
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
