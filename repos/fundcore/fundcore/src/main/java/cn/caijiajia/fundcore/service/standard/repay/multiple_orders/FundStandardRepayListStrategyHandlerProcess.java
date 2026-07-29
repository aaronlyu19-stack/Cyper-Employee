package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListStrategyHandlerProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    private static final String OUT_PUT = "OUTPUT";
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        Map<String, Object> facts = processContext.getFacts();
        log.info("还款策略信息获取流程，sparkling策略输出 bizSerial={} facts={}", repayListTransBo.getBizSerial(), JSON.toJSONString(facts));
        // 从fact参数中取出策略返回值，并封装到上下文
        SparklingStrategyOutBo sparklingStrategyOutBo = Optional.ofNullable(facts.get(OUT_PUT))
                .map(out -> JSON.parseObject(JSON.toJSONString(out), SparklingStrategyOutBo.class))
                .orElse(null);

        if (ObjectUtils.isEmpty(sparklingStrategyOutBo)) {
            return createErrorProcessResult("sparkling策略输出为空");
        }
        repayListTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);
        if (CollectionUtils.isNotEmpty(repayListTransBo.getRepayTransBoList())){
            // todo 没有必要每个transbo都塞一个sparklingStrategyOutBo
            repayListTransBo.getRepayTransBoList().forEach(repayTransBo ->
                    repayTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo));
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
