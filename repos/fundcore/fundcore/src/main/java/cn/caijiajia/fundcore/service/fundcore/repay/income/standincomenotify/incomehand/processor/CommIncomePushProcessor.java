package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomehand.processor;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CommIncomePushProcessor implements IncomePushProcessor {

    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    @Autowired
    private ConfigsService configsService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    /**
     * 正常入账推送
     * @param context
     */
    @Override
    public void hand(StandIncomeNotifyContext context) {
        StageOrder order = context.getStageOrder();
        List<String> checkItems = context.getCheckItems();
        List<Pair<Integer, List<Integer>>> incomeStageBatchList = context.getIncomeStageBatchList();
        if (CollectionUtils.isEmpty(incomeStageBatchList)) {
            return;
        }
        // 小贷无担保特殊流程无需通知资方 或 在提前回购推送入账名单内，跳过推送
        if (configsService.xdLoanUnsecuredAsset(order.getAssetId())
                || standardGrayChecker.skipPushIncome(StandardBusinessTypeEnum.PUSH_INCOME_FUND.name(),
                        order.getFund(), order.getAssetId(), order.getStageOrderNo())) {
            return;
        }
        Map<Integer, StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBoMap = context.incomePlanList().stream().collect(Collectors.toMap(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo, Function.identity()));
        /**
         * 处理场景
         * 1. 单批次场景
         *  a. 直接推送符合的入账分期
         *  b. 上下文不会发生变化
         * 2. 多笔批次场景
         *  a. 除了首批次的入账流水号不变，后续的流水号入账流水号+批次最小分期
         *  b. 重新判定入账的扩展参数
         */
        if (incomeStageBatchList.size() == 1) {
            IncomeNotify incomeNotify = context.getIncomeNotify();
            incomeNotify.setNotifyPlans(getNotifyPlans(incomeStageBatchList.get(0).getRight(),stageIncomePlanBoMap));
            // 开始执行推送
            fundStrandIncomeNotifyPusher.pushIncomeNotify(incomeNotify, false);
            return;
        }

        AtomicInteger atomicInteger = new AtomicInteger(0);
        incomeStageBatchList.stream().sorted(Comparator.comparingInt(v -> v.getKey())).forEach(v -> {
            IncomeNotify splitIncomeNotify = new IncomeNotify();
            BeanUtils.copyProperties(context.getIncomeNotify(), splitIncomeNotify);

            splitIncomeNotify.setNotifyPlans(getNotifyPlans(v.getRight(), stageIncomePlanBoMap));
            Integer maxStage = splitIncomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).reduce(Integer::max).get();
            // 因为分开推送，不一定是结清。
            Optional.ofNullable(splitIncomeNotify.getExt()).ifPresent(ext -> {
                JSONObject jsonObject = JSON.parseObject(splitIncomeNotify.getExt());
                jsonObject.put("settle", maxStage.equals(order.getTotalStage()));
                splitIncomeNotify.setExt(JSONObject.toJSONString(jsonObject));
            });
            int andIncrement = atomicInteger.getAndIncrement();
            if (andIncrement > 0) {
                splitIncomeNotify.setBizSerial(splitIncomeNotify.getBizSerial() + "_" + v.getLeft());
            }
            // 开始执行推送
            fundStrandIncomeNotifyPusher.pushIncomeNotify(splitIncomeNotify, false);
        });

    }

    private List<IncomeNotify.NotifyPlan> getNotifyPlans(List<Integer> incomeStageList, Map<Integer, StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBoMap) {
        return incomeStageList.stream().sorted().map(v -> stageIncomePlanBoMap.get(v).getNotifyPlan()).collect(Collectors.toList());
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        return CollectionUtils.isNotEmpty(context.getIncomeStageBatchList());
    }

    @Override
    public ProcessorType processorType() {
        return ProcessorType.INCOME;
    }
}
