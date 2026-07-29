package cn.caijiajia.channelcoreapi.integration.repay.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.feignclient.api.RepayApplyApiFeignClient;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapBuilder;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 还呗还款引擎接口
 *
 * @author: wuqingwu
 * @create: 2025/02/14 14:49
 */
@Slf4j
@Component
public class ZhxRepayEngineDelegator extends BaseZhxDelegator implements IRepayEngineDelegator {
    @Autowired
    private RepayApplyApiFeignClient repayApplyApiFeignClient;

    @Override
    public RepayQueryResultBO queryApplyResult(String repaySerial) {
        return null;
    }
    
    @Override
    public RepayApplyResultBO repaySubmit(RepaySubmitBO repaySubmitBO, RepayTrialOrderBO repayTrialOrderBO,
            CardBO cardBO) {
        return null;
    }
    
    @Override
    public RepayTrialOrderBO repayTrial(String bizSerial, StageOrderBO stageOrderBO, List<Integer> stages) {
        return null;
    }
    
    @Override
    public RepayApplyResultBO synApplySubmit(RepayMultipleSubmitBO repayMultipleSubmitBO) {
        RepaySubmitResp resp = super.apply(() -> {
            MapBuilder<String, String> builder = 
                    MapUtil.builder("channelRepaySerial", repayMultipleSubmitBO.getChannelRepaySerial())
                    .put("channel", repayMultipleSubmitBO.getChannel());
            //分期明细
            List<SynRepaySubmitReq.StagePlanItem> stagePlanItems = 
                    repayMultipleSubmitBO.getRepayMultipleOrder().stream()
                    .map(repay -> 
                        SynRepaySubmitReq.StagePlanItem.builder()
                        .amount(NumberUtil.add(repay.getPaidPrincipal(),repay.getPaidInterest(),repay.getPaidGuaranteeFee()
                                ,repay.getPaidPen(),repay.getPaidPreFee()
                                ).intValue())
                        .stageOrderNo(repay.getOrderNo())
                        .repayPrincipal(repay.getPaidPrincipal())
                        .repayInterest(repay.getPaidInterest())
                        .repayGuaranteeFee(repay.getPaidGuaranteeFee())
                        .repayPen(repay.getPaidPen())
                        .productCd(repayMultipleSubmitBO.getProductCode())
                        .repayPreFee(repay.getPaidPreFee())
                    .build()).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(stagePlanItems)) {
                builder.put("writeoffDt", repayMultipleSubmitBO.getRepayMultipleOrder().stream().findFirst()
                        .map(order -> {
                            LocalDateTime writeoffDt = order.getWriteoffDt();
                            if (writeoffDt != null) {
                                return DateUtil.format(writeoffDt, DatePattern.NORM_DATETIME_PATTERN);
                            }
                            return null;
                        }).orElse(null));
            }
            //请求对象
            SynRepaySubmitReq applySubmitReq = SynRepaySubmitReq.builder()
                    .uid(repayMultipleSubmitBO.getUid())
                    .requestSource("zhxchannelcore")
                    .bizSerial(repayMultipleSubmitBO.getRepaySerial())
                    .repayWay(RepayWay.valueOf(repayMultipleSubmitBO.getRepayWay().name()))
                    .repayAmount(repayMultipleSubmitBO.getRepayAmount())
                    .recoverLimit(repayMultipleSubmitBO.getRecoverLimit())
                    .extInfoMap(builder.build())
                    .build();
            applySubmitReq.setStagePlanItemList(stagePlanItems);
            try {
                return repayApplyApiFeignClient.synApplySubmit(applySubmitReq);
            } catch (Exception e) {
                log.error("协议回灌调用异常",e);
                throw e;
            }
        });
        // RepayStatus != SUCCESS 重试
        String repayStatus = Optional.ofNullable(resp)
                .map(RepaySubmitResp::getRepayStatus).orElse(null);
        ValidateUtil.checkArgument(RepayStatus.SUCCESS.name().equals(repayStatus),ResponseEnum.CALL_EXTERNAL_ERROR,
                "还款失败");
        return new RepayApplyResultBO()
                .setRepayStatus(RepayStatusEnum.valueOf(repayStatus))
                .setBizSeries(resp.getBizSerial());
    }
    
    @Override
    protected String callError() {
        return CallError.CALL_REPAY_ERROR.getMsg();
    }
}
