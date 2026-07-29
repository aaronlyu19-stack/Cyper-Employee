package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback.resolve;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 默认实现类
 *
 * @Author admin
 * @Date 2022-05-13 09:17
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultBuyBackFileResolveService implements IBuyBackFileResolveService {

    private static final String SPLIT_SYMBOL = "#";


    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<String> getBuyBackPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt).withTimeAtStartOfDay();
        List<StagePlan> buyBackPlanList = new ArrayList<>();
        StagePlanCondition condition = StagePlanCondition.builder()
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeGreaterOrEqual(compensateEndDate.toDate())
                .hbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate())
                .fundPreStatus(ClearingRepayLabelEnum.BUYBACK.name())
                .build();

        buyBackPlanList.addAll(stagePlanService.listByCondition(condition));

        return buyBackPlanList.stream().map(stagePlan ->
                stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo())
                .collect(toList());
    }

}
