package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.enums.clearing.ClearingReconProcessorLevel;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor.IClearingRepayReconProcessor;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor.SimpleClearingRepayReconProcessor;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/12/24
 * @desc 二清对账解析器 筛选者
 **/
@Slf4j
@Service
public class ClearingRepayReconProcessorSelector {

    @Autowired
    private Map<ClearingReconProcessorLevel, List<IClearingRepayReconProcessor>> clearingRepayReconProcessorMap;

    @Autowired
    private SimpleClearingRepayReconProcessor simpleClearingRepayReconProcessor;

    public void selectAndProcess(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        try {
            List<ClearingReconProcessorLevel> levelList = Arrays.asList(ClearingReconProcessorLevel.values()).stream().sorted(Comparator.comparingInt(ClearingReconProcessorLevel::getLevel))
                    .collect(Collectors.toList());

            IClearingRepayReconProcessor repayReconProcessor = null;
            for (ClearingReconProcessorLevel level : levelList) {
                if (!clearingRepayReconProcessorMap.containsKey(level)) {
                    continue;
                }
                repayReconProcessor = clearingRepayReconProcessorMap.get(level)
                        .stream().filter(processor -> processor.ifParseCondition(repayReconInfo, context)).findFirst().orElse(null);
                if (repayReconProcessor != null) {
                    break;
                }
            }
            if (repayReconProcessor == null) {
                repayReconProcessor = simpleClearingRepayReconProcessor;
            }
            repayReconProcessor.process(repayReconInfo, context);
        } catch (Exception e) {
            log.warn("二清对账筛选器异常,{}",JSON.toJSONString(repayReconInfo), e);
        }
    }


}
