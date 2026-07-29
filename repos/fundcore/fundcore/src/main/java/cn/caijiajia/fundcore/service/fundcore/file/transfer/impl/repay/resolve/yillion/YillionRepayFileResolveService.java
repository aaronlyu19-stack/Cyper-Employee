package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.yillion;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.common.AbstractYillionRepaySearchService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

/**
 * 亿联银行还款解析文件
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 1:39 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.YILLION)
public class YillionRepayFileResolveService extends  AbstractYillionRepaySearchService
        implements IRepayFileResolveService {


    /**
     * 返回结果包括订单号和期号列表(extra_param字段)
     *
     * @param execDt
     * @return
     */
    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> totalStagePlans = Lists.newArrayList();
        List<StagePlan> normalRepayPlans = getNormalRepayPlan(execDt);
        totalStagePlans.addAll(normalRepayPlans);
        List<StagePlan> advanceRepayPlans = getAdvanceRepayPlan(execDt);
        totalStagePlans.addAll(advanceRepayPlans);
        Map<String, List<StagePlan>> orderAndMaps = totalStagePlans.stream()
                .map(stagePlan -> {
                    String orderNo = stagePlan.getStageOrderNo();
                    List<String> strs = Splitter.on(SplitAmountConstant.SPLIT_SYMBOL_2).splitToList(orderNo);
                    // 临时存储订单号
                    stagePlan.setStagePlanNo(strs.get(0));
                    return stagePlan;
                })
                .collect(groupingBy(StagePlan::getStagePlanNo));
        return orderAndMaps.entrySet().stream()
                .flatMap(entry -> {
                    String orderNo = entry.getKey();
                    List<StagePlan> stagePlans = entry.getValue();
                    // 排序还款计划
                    List<StagePlan> sortedStagePlans = stagePlans.stream()
                            .sorted(Comparator.comparingInt(StagePlan::getStageNo))
                            .collect(toList());
                    for (int i = 0; i < sortedStagePlans.size(); i++) {
                        StagePlan stagePlan = sortedStagePlans.get(i);
                        // 设置符合订单号
                        stagePlan.setStageOrderNo(
                                Joiner.on(SplitAmountConstant.SPLIT_SYMBOL_1)
                                        // 订单号&期数
                                        .join(stagePlan.getStageOrderNo(),
                                                // 批次信息
                                                stagePlans.size() + "-" + (i + 1))
                        );
                        log.info("订单{}的复合信息为：订单号{}，最大期号{}", orderNo, stagePlan.getStageOrderNo(), stagePlan.getStageNo());
                    }
                    return sortedStagePlans.stream();
                }).collect(toList());
    }
}
