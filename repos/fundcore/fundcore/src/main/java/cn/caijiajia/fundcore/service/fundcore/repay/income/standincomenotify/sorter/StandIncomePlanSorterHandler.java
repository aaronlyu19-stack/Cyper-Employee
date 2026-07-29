package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.StandIncomeBizSceneSorter;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.stagefilter.IncomeStageFilter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class StandIncomePlanSorterHandler implements BaseStandIncomeNotifyHandler {

    @Autowired
    protected RepayConfigs repayConfigs;
    @Autowired
    protected CommonConfigs commonConfigs;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected SparklingStrategyService sparklingStrategyService;
    @Autowired
    protected StandIncomeHelper standIncomeHelper;
    @Autowired
    protected List<IncomeStageFilter> incomeStageFilters;
    @Autowired
    protected TransLogService transLogService;

    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    @Override
    public boolean preCheck(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return CollectionUtils.isNotEmpty(context.getStageIncomeBos());
    }

    /**
     * @desc ：
     * 标准入账-还款计划分类
     * a. 根据场景分类
     * 1. 无需入账的分期
     * 2. 需要入账的分期
     * a. 标记每笔分期的场景
     * 1. 正常还款
     * 2. 提前还款
     * 3. 逾期还款宽限期内
     * @auth ：majc
     * @date ：2023/9/15
     **/
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        // 入场分期场景过滤
        // 对每笔分期场景进行筛选填充
        // 分期场景：提前还款，正常还款，逾期还款（宽限期内）
        List<IncomeStageFilter> collect = incomeStageFilters.stream().sorted(Comparator.comparingInt(v -> v.stageScene().getSort())).collect(Collectors.toList());
        collect.stream().forEach(v -> {
            v.filter(context);
        });
    }

    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.PLAN_SORTER;
    }
}
