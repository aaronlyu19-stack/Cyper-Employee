package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.RepayStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayResultNotify;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.SERVICE_FEE_REPAY_NON;

/**
 * 360数科智信还款结果相关服务
 *
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class SkzxRepayResultServiceImpl implements IRepayResultService {
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private SkzxRepayPlanService skzxRepayPlanService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.SKZX_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        HttpReqContextLocal.creation();
        String channel = repayOrder.getChannel();
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());

        if (Objects.isNull(orderInfoResp)) {
            log.warn("未获取订单详情 ,orderNo: {}", repayOrder.getOrderNo());
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);

        //结清更新为结清状态
        if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())
                && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
        }

        SkzxRepaySubmitRequest skzxRepaySubmitRequest = JSON.parseObject(repayOrder.getExtInfo(), SkzxRepaySubmitRequest.class);

        SkzxRepayResultNotify skzxRepayResultNotify = SkzxRepayResultNotify.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .repayApplyNo(repayOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .partnerRepayNo(repayOrder.getSerial())
                .repayTime(DateUtil.convert2Str(repayOrder.getUpdatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE))
                .repayType(skzxRepayPlanService.converRepayType(repayOrder.getRepayType()))
                .bankCardInfo(skzxRepaySubmitRequest.getBankCardInfo())
                .loanInfo(skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp))
                .planInfoList(skzxRepayPlanService.buildPlanInfoList(orderInfoResp))
                .serviceFeeRpyFlag(SERVICE_FEE_REPAY_NON)
                .build();
        converRepayStatus(skzxRepayResultNotify, repayOrder);
        //推送还款结果
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "noticeRepayment");
        commonService.egressPost(channel, "repayResultNotify", skzxRepayResultNotify, null, null);
    }

    private void converRepayStatus(SkzxRepayResultNotify skzxRepayResultNotify, RepayOrder repayOrder) {
        RepayApplyResultResp repayApplyResultResp = StringUtils.isNotBlank(repayOrder.getResultInfo()) ?
                JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class) : null;
        RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
        switch (repayOrderStatus) {
            case REPAY_SUCCESS:
                buildSuccessResponse(skzxRepayResultNotify, repayApplyResultResp);
                break;
            case SUBMIT_FAIL:
            case REPAY_FAIL:
                if (Objects.nonNull(repayApplyResultResp) && repayApplyResultResp.getSuccessAmount() > 0) {
                    buildSuccessResponse(skzxRepayResultNotify, repayApplyResultResp);
                } else {
                    skzxRepayResultNotify.setRepayStatus(RepayStatusEnum.FAIL.getCode());
                    skzxRepayResultNotify.setReasonCode(ReasonCodeEnum.REJECT.getCode());
                    skzxRepayResultNotify.setReasonMsg(repayOrder.getMessage());
                }
                break;
            default:
                skzxRepayResultNotify.setRepayStatus(RepayStatusEnum.PROCESSING.getCode());
                break;
        }
    }

    private void buildSuccessResponse(SkzxRepayResultNotify skzxRepayResultNotify, RepayApplyResultResp repayApplyResultResp) {
        Integer prinAmt = 0;
        Integer intAmt = 0;
        Integer ointAmt = 0;
        Integer lateFeeAmt = 0;
        Integer feeAmt = 0;
        Integer guaranteeAmt = 0;
        Integer otherAmt = 0;

        if (Objects.nonNull(repayApplyResultResp)) {
            for (StagePlanVo stagePlanVo : repayApplyResultResp.getRepayDetailList()) {
                if (DeductStatus.DEDUCT_SUCCESS.equals(stagePlanVo.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus())) {
                    prinAmt += stagePlanVo.getPrinciple();
                    intAmt += stagePlanVo.getFee();
                    ointAmt += stagePlanVo.getInterest();
                    lateFeeAmt += stagePlanVo.getLateFee();
                    feeAmt += stagePlanVo.getEarlySettleFee();
                    guaranteeAmt += stagePlanVo.getWarrantyFee();
                    otherAmt += stagePlanVo.getAmcFee();
                }
            }
            skzxRepayResultNotify.setTotalAmtDue(NumberUtil.fen2Yuan(repayApplyResultResp.getRepayAmount()));
            skzxRepayResultNotify.setTotalAmt(NumberUtil.fen2Yuan(repayApplyResultResp.getSuccessAmount()));
        }

        skzxRepayResultNotify.setPrinAmt(NumberUtil.fen2Yuan(prinAmt));
        skzxRepayResultNotify.setIntAmt(NumberUtil.fen2Yuan(intAmt));
        skzxRepayResultNotify.setOintAmt(NumberUtil.fen2Yuan(ointAmt));
        skzxRepayResultNotify.setFeeAmt(NumberUtil.fen2Yuan(feeAmt));
        skzxRepayResultNotify.setLateFeeAmt(NumberUtil.fen2Yuan(lateFeeAmt));
        skzxRepayResultNotify.setGuaranteeAmt(NumberUtil.fen2Yuan(guaranteeAmt));
        skzxRepayResultNotify.setOtherAmt(NumberUtil.fen2Yuan(otherAmt));

        skzxRepayResultNotify.setRepayStatus(Objects.nonNull(repayApplyResultResp) && repayApplyResultResp.getRepayAmount() > repayApplyResultResp.getSuccessAmount() ?
                RepayStatusEnum.PART_SUCCESS.getCode() : RepayStatusEnum.SUCCESS.getCode());
    }


    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrdersByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(repayOrderList)) {
                for (RepayOrder repayOrder : repayOrderList) {
                    dealResult(repayOrder);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<RepayOrder> repayOrderList = repayBasicService.queryRepayOrders(params.getChannel(),
                RepayOrderStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(repayOrderList)) {
            for (RepayOrder repayOrder : repayOrderList) {
                dealResult(repayOrder);
            }
            queryAndDeal(params, repayOrderList.get(repayOrderList.size() - 1).getId(), startTime, endTime);
        }
    }

    private void dealResult(RepayOrder repayOrder) {
        try {
            Map<String, Object> facts = Maps.newHashMap();
            facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
            facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "JOB");
            bizFlowExeService.callBackBizFlow(repayOrder.getInnerSerial(), facts);
        } catch (Exception e) {
            log.warn("RepayResultHandleJob erro {}", e.getMessage());
        }
    }

}
