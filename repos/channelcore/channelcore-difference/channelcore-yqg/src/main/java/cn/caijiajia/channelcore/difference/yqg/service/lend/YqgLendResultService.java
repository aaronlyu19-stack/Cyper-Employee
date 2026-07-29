package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.yqg.constants.lend.LendOrderStatus;
import cn.caijiajia.channelcore.difference.yqg.constants.lend.StageStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.lend.YqgLoanStatusNotify;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayPlanResponse;
import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class YqgLendResultService implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Autowired
    private YqgNotifyService yqgNotifyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info("接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }

        Map<String, String> req = new HashMap<>();
        //此处用le的bizSerial获取状态
        req.put("bizSerial", request.getBizSerial());
        req.put("submitBizSerial", request.getBizSerial());
        GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
        if (null == getLendResultResp) {
            log.warn("没有借款提交记录,innerSerial: {}", request.getInnerSerial());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }
        notify(lendOrder);
    }


    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExtsByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
                for (LendOrderExt lendOrderExt : lendOrderExtList) {
                    dealResult(lendOrderExt);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    private void dealResult(LendOrderExt lendOrderExt) {
        bizFlowExeService.dealLendByBizFlow(lendOrderExt);
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExts(params.getChannel(),
                LendOrderExtStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
            for (LendOrderExt lendOrderExt : lendOrderExtList) {
                dealResult(lendOrderExt);
            }
            queryAndDeal(params, lendOrderExtList.get(lendOrderExtList.size() - 1).getId(), startTime, endTime);
        }
    }

    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);
        notify(lendOrder);
    }

    public void notify(LendOrder lendOrder) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());

//        YqgLendConfirmNotify yqgLendConfirmNotify = YqgLendConfirmNotify.builder()
//                .creditNo(lendOrder.getCuid())
//                .agencyOrderNo(lendOrder.getSerial())
//                .amount(lendOrder.getAmount().intValue())
//                .period(lendOrder.getStage())
//                .processTime(lendOrder.getCreatedAt().getTime())
//                .remark(lendOrder.getMessage())
//                .build();
//        yqgNotifyService.notify(channelConfig.getChannelBaseConfig().getEgressAlias(),channelConfig.getLendConfig().getLendResultNotify(), channelConfig.getChannelBaseConfig().getAppId(), JSON.toJSONString(yqgLendConfirmNotify));

        // 订单状态通知
        convertLoanStatusNotify(lendOrder, channelConfig);

        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())) {
            //还款计划通知
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            convertRepayPlanNotify(orderInfoResp, lendOrder, channelConfig);
        }
    }

    public void convertRepayPlanNotify(OrderInfoResp orderInfoResp, LendOrder lendOrder, ChannelConfig channelConfig) {
        if (LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.LEND_FAIL.name().equals(lendOrder.getLoanStatus())) {
            return;
        }
        List<YqgRepayPlanResponse.StagePlan> detailPlans = Lists.newArrayList();
        orderInfoResp.getPlans().forEach(e -> {
            // 应还资产管理咨询费
            Integer amcFee = Optional.ofNullable(e.getAmcFee()).orElse(0);
            // 剩余待还资产管理咨询费
            Integer leftAmcFee = Optional.ofNullable(e.getLeftAmcFee()).orElse(0);
            detailPlans.add(YqgRepayPlanResponse.StagePlan.builder()
                    .periodNo(e.getStageNo())
                    .canRepayTime(e.getRepaymentDate().getTime())
                    .dueTime(e.getRepaymentDate().getTime())
                    .amount(e.getAmount())
                    .principal(e.getPrincipal())
                    .interest(e.getFee())
                    .serviceFee(e.getWarrantyFee())
                    .overdueInterest(e.getInterest())
                    .otherFee(e.getLateFee() + e.getPrepaymentFee() + amcFee)
                    .paidAmount(e.getAmount() - e.getLeftAmount())
                    .paidPrincipal(e.getPrincipal() - e.getLeftPrincipal())
                    .paidInterest(e.getFee() - e.getLeftFee())
                    .paidServiceFee(e.getWarrantyFee() - e.getLeftWarrantyFee())
                    .paidOverdueInterest(e.getInterest() - e.getLeftInterest())
                    .paidOtherFee(e.getLateFee() - e.getLeftLateFee() + e.getPrepaymentFee() - e.getLeftPrepaymentFee() + amcFee - leftAmcFee)
                    .billStatus(convertBillStatus(e.getLendStatus(), e.getExceedStatus()))
                    .successTime(Objects.nonNull(e.getRepaidAt()) ? e.getRepaidAt().getTime() : null)
                    .build());
        });

        YqgRepayPlanResponse yqgRepayPlanNotify = YqgRepayPlanResponse.builder()
                .orderNo(lendOrder.getSerial())
                .canPrepay(1 == channelConfig.getRepayConfig().getCanPrepay() ? 0 : 1)
                .detailPlans(detailPlans)
                .build();

        yqgNotifyService.notify(channelConfig.getChannelBaseConfig().getEgressAlias(), channelConfig.getRepayConfig().getRepayPlanNotify(), channelConfig.getChannelBaseConfig().getAppId(), JSON.toJSONString(yqgRepayPlanNotify));
    }

    public void convertLoanStatusNotify(LendOrder lendOrder, ChannelConfig channelConfig) {
        YqgLoanStatusNotify yqgLoanStatusNotify = YqgLoanStatusNotify.builder()
                .orderNo(lendOrder.getSerial())
                .reason(lendOrder.getMessage())
                .status(convertStatus(lendOrder.getLoanStatus()))
                .updateTime(lendOrder.getUpdatedAt().getTime())
                .build();
        yqgNotifyService.notify(channelConfig.getChannelBaseConfig().getEgressAlias(), channelConfig.getLendConfig().getLoanStatusNotify(), channelConfig.getChannelBaseConfig().getAppId(), JSON.toJSONString(yqgLoanStatusNotify));
    }

    public Integer convertBillStatus(String lendStatus, String exceedStatus) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(lendStatus);
        switch (stagePlanStatus) {
            case PAY_OFF:
                return StageStatus.PAY_OFF.getCode();
            case THIRD_PAYING:
                return StageStatus.PAYING.getCode();
            default:
                if (ObjectUtils.notEqual("M0", exceedStatus)) {
                    return StageStatus.EXCEED.getCode();
                } else {
                    return StageStatus.LENDING.getCode();
                }

        }
    }

    public Integer convertStatus(String loanStatus) {
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(loanStatus);
        switch (lendOrderStatusEnum) {
            case SUBMIT_FAIL:
                return LendOrderStatus.LEND_FAIL.getCode();
            case LEND_FAIL:
                return LendOrderStatus.LOAN_FAIL.getCode();
            case PAY_OFF:
                return LendOrderStatus.PAY_OFF.getCode();
            case PROCESSING:
            case CREATED:
                return LendOrderStatus.LENDING.getCode();
            default:
                return LendOrderStatus.LEND_SUCCESS.getCode();
        }

    }


}
