package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

/**
 * 重资产还款策略处理
 *
 * @author liuchenglong
 */
@Slf4j
@Service
public class FundStandardRepayStrategyHandlerProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    private static final String OUT_PUT = "OUTPUT";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        Map<String, Object> facts = processContext.getFacts();

        log.info("还款策略信息获取流程，sparkling策略输出 bizSerial={} facts={}", repayTransBo.getBizSerial(), JSON.toJSONString(facts));
        // 从fact参数中取出策略返回值，并封装到上下文
        SparklingStrategyOutBo sparklingStrategyOutBo = Optional.ofNullable(facts.get(OUT_PUT))
                .map(out -> JSON.parseObject(JSON.toJSONString(out), SparklingStrategyOutBo.class))
                .orElse(null);

        if (ObjectUtils.isEmpty(sparklingStrategyOutBo)) {
            return createErrorProcessResult("sparkling策略输出为空");
        }
        repayTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);
        return createSuccessProcessResult();

    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
