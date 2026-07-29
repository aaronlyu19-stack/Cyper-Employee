package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SdictktrustRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    public final static List<String> HINT_PAYMENT_ASSET_ID = new ArrayList<>();

    static {
        HINT_PAYMENT_ASSET_ID.add("SDICTKTRUST");
        HINT_PAYMENT_ASSET_ID.add("SDICTKTRUST_1");
    }

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {

        if (isHintPayment(preRepayReq.getStagePlans().get(0).getStageOrderNo())) {
            return RepayChannelEnum.PAYMENT;
        }

        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(preRepayReq.getStagePlans().get(0).getStageOrderNo());
        List<StagePlan> targetStagePlans = Optional.of(stagePlans.stream().filter(x -> StagePlanStatusEnum.LENDING.name().equalsIgnoreCase(x.getHbStatus()) && BuybackTagEnum.BUYBACK.name().equalsIgnoreCase(x.getFundPreStatus()))
                .collect(Collectors.toList())).orElse(Lists.newArrayList());
        if (CollectionUtils.isEmpty(targetStagePlans)) {
            return RepayChannelEnum.SDICTKTRUST;
        }

        return RepayChannelEnum.PAYMENT;
    }


    /**
     * 是否强制走payment，对于信托而言，存在某个时间点之后的某个信托计划，全部切为payment扣款
     * @param stageOrderNo
     * @return
     */
    private boolean isHintPayment(String stageOrderNo){

        try {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (HINT_PAYMENT_ASSET_ID.contains(order.getAssetId()) && DateUtils.compareDate(new Date(),DateUtils.parseDate("2021-05-10"))>0) {
                return true;
            }
            return false;
        } catch (ParseException e) {
            log.warn("日期转换异常，{}",stageOrderNo);
            return false;
        }

    }

    @Override
    public BankEnum getBank() {

        return BankEnum.SDICTKTRUST;
    }
}
