package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.common.enums.EarlySettlePageType;
import cn.caijiajia.repayfront.domain.bo.SettleShowContext;
import cn.caijiajia.repayfront.util.RepayFrontRouteConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description: 结清展示策略出参节点
 * @author: wuqingwu
 * @create: 2023/09/22 11:26
 */
@Slf4j
@Service("settleShowCheckP020001")
public class SettleShowCheckP020001Process extends BaseBizFlowProcess<SettleShowContext> {


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleShowContext> processContext, SettleShowContext settleShowContext) {

        Map<String, Object> facts = processContext.getFacts();
        //默认情况
        settleShowContext.setEarlySettlePageType(EarlySettlePageType.NONE_SHOW);
        try {

            settleShowContext.setShowEarlySettleFee(RepayFrontRouteConvertUtils.toBoolean(facts.get(SparklingParamsConstants.SHOW_EARLY_SETTLE_FEE)));

            String earlySettleShowType = RepayFrontRouteConvertUtils.parseFact(facts.get(SparklingParamsConstants.EARLY_SETTLE_PAGE_TYPE));
            if(StringUtils.isNotBlank(earlySettleShowType)){
                settleShowContext.setEarlySettlePageType(EarlySettlePageType.valueOf(earlySettleShowType));
            }
        } catch (Exception e){
            log.warn("settleShowCheckP020001节点执行异常:" + e.getMessage());
        }
        return createSuccessProcessResult();
    }
}
