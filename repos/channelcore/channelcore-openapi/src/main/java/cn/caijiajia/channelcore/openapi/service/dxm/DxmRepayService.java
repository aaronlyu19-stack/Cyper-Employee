package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRepaymentType;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.MathUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2023/8/9 21:02
 */
@Service
public class DxmRepayService {

    @Autowired
    private IRepayPlanService repayPlanService;

    @Autowired
    private DxmCallBackService dxmCallBackService;

    @Autowired
    private ConfigsUtil configsUtil;

    public String getRepayPeriodNos(Object req, String thirdOrderNo, String channel) {
        Integer code = (Integer) JSONPath.read(req.toString(), "$.data.bizMsg.repaymentType");
        DxmRepaymentType dxmRepaymentType = DxmRepaymentType.valueFromCode(code);
        PreconditionUtil.checkArgument(dxmRepaymentType != null, () -> new ParamCheckException("repaymentType非法"));
        Integer period = (Integer) JSONPath.read(req.toString(), "$.data.bizMsg.period");

        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder()
                .serial(thirdOrderNo)
                .channel(channel)
                .build());
        PreconditionUtil.checkArgument(orderInfoResp != null, () ->
                new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg()));

        Date currentDate = new Date();
        switch (dxmRepaymentType) {
            case OVERDUE_PAY:
                List<Integer> stageNoList = orderInfoResp.getPlans().stream()
                        .filter(e -> !StagePlanStatus.PAY_OFF.name().equals(e.getLendStatus()) && currentDate.after(DateUtil.getDateAddN(e.getRepaymentDate(),1)))
                        .map(OrderPlanResp::getStageNo)
                        .sorted(Comparator.comparing(Function.identity()))
                        .collect(Collectors.toList());
                PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(stageNoList), () ->
                        new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg()));
                return StringUtils.join(stageNoList, ",");
            case PAY_CURRENT:
            case EARLY_PAY_CURRENT:
                PreconditionUtil.checkArgument(period != null, () -> new ParamCheckException("还款期序period必传！"));
                return String.valueOf(period);
            case OVERDUE_PAY_FIRST:
                PreconditionUtil.checkArgument(period != null, () -> new ParamCheckException("还款期序period必传！"));
                OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                        .filter(e -> !StagePlanStatus.PAY_OFF.name().equals(e.getLendStatus()) &&
                                currentDate.after(DateUtil.getDateAddN(e.getRepaymentDate(), 1)) &&
                                MathUtils.equals(period, e.getStageNo()))
                        .findFirst().orElse(null);
                PreconditionUtil.checkArgument(Objects.nonNull(orderPlanResp), () ->
                        new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg()));
                return String.valueOf(period);
            case EARLY_PAY_OFF:
                return "all";
            case EARLY_PAY_PART:
            case OVERDUE_PAY_PART:
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
        }
        return null;
    }


    /**
     * 转换还款状态
     * 1-还款成功
     * 2-还款失败
     * 3-还款中
     * 4-部分还款
     * @param status
     * @param realRepaymentAmount 渠道申请金额
     * @param repayApplyResultResp
     * @return
     */
    public Integer convertRepayStatus(String status,Long realRepaymentAmount, RepayApplyResultResp repayApplyResultResp) {
        RepayOrderStatusEnum repayOrderStatusEnum = RepayOrderStatusEnum.valueOf(status);
        Long repayAmount = 0L;
        if (Objects.nonNull(repayApplyResultResp) && RepayStatus.isSuccess(repayApplyResultResp.getStatus())) {
            final List<StagePlanVo> repayDetailList = repayApplyResultResp.getRepayDetailList();
            if (CollectionUtils.isNotEmpty(repayDetailList)) {
                repayAmount = repayDetailList.stream().map(StagePlanVo::getRepayAmount).reduce(Integer::sum).map(Integer::longValue).orElse(0L);
            }
        }
        switch (repayOrderStatusEnum) {
            case SUBMIT_FAIL:
            case REPAY_FAIL:
                if (repayApplyResultResp != null && RepayStatus.isPartSuccess(repayApplyResultResp.getStatus())) {
                    return 4;
                }
                return 2;
            case REPAY_SUCCESS:
                if(realRepaymentAmount > 0 && realRepaymentAmount > repayAmount){
                    return 4;
                }
                return 1;
            default:
                return 3;
        }
    }

    public void repayResultNotify(String channel, DxmRepayQueryResponse dxmRepayQueryResponse) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        String repayResultNotify = channelConfig.getRepayConfig().getRepayResultNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                .data(
                        DxmRequest.RequestData.builder()
                                .reqSn(UuidUtil.uuid())
                                .timestamp(String.valueOf(System.currentTimeMillis()))
                                .bizMsg(dxmRepayQueryResponse)
                                .build()
                )
                .bizType("repaymentNotify")
                .build(), "repayResultNotify", repayResultNotify, egressAlias);
    }
}
