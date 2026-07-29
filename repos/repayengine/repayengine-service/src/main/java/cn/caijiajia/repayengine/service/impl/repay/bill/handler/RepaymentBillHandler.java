package cn.caijiajia.repayengine.service.impl.repay.bill.handler;

import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/11/28
 */
@Service
@Slf4j
public class RepaymentBillHandler {

    /**
     * 根据stageOrder分类stagePlanList
     */
    public Map<String, List<StagePlanItem>> classifyByStageOrder(List<StagePlanItem> stagePlanItemList) {
        Map<String, List<StagePlanItem>> stageOrderPlainMap = Maps.newHashMap();
        stagePlanItemList.forEach(item -> {
            stageOrderPlainMap.computeIfAbsent(item.getStageOrderNo(), stagePlanList -> Lists.newArrayList());
            stageOrderPlainMap.get(item.getStageOrderNo()).add(item);
        });
        return stageOrderPlainMap;
    }

}
