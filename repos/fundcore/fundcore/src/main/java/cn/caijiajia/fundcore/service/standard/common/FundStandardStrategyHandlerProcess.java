package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 策略信息获取 process
 *
 * @author liuchenglong
 * @date 2022/01/01 下午2:00
 */
@Slf4j
@Service
public class FundStandardStrategyHandlerProcess extends AbstractStandardBizFlowProcess<SparklingStrategyTransBo> {

    private static final String OUT_PUT = "OUTPUT";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<SparklingStrategyTransBo> processContext,
                                            SparklingStrategyTransBo strategyTransBo) {
        Map<String, Object> facts = processContext.getFacts();

        log.info("策略信息获取流程，sparkling策略输出 transSerial={} facts={}", strategyTransBo.getTransSerial(), JSON.toJSONString(facts));
        // 从fact参数中取出策略返回值，并封装到上下文
        SparklingStrategyOutBo sparklingStrategyOutBo = Optional.ofNullable(facts.get(OUT_PUT))
                .map(out -> JSON.parseObject(JSON.toJSONString(out), SparklingStrategyOutBo.class))
                .orElse(null);
        strategyTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
