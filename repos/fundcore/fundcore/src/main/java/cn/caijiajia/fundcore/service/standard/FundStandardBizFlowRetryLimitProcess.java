package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 业务流重试次数控制流程，当达到重试次数后，需要告警
 *
 * @author 黄士民
 * @date 2024/10/14 14:24
 */
@Slf4j
@Service
public class FundStandardBizFlowRetryLimitProcess extends AbstractStandardBizFlowProcess<IBankBizSupport> {

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<IBankBizSupport> processContext, IBankBizSupport iBankBizSupport) {
        String bizSupport = iBankBizSupport.getBizSupport().name();
        String bank = iBankBizSupport.getBank();
        String retryName = String.format(RETRY_LIMIT, processContext.getBizSerial(), bizSupport, getName());
        Integer retryLimit = (Integer) processContext.getFacts().getOrDefault(retryName, 1);
        // 如果重试次数大于配置次数，待修复后重试
        // 优先根据流水号判断是否有控制重试次数，用于修复使用
        Map<String, Integer> retryLimitMap = configs.getBizFlowRetryLimitConf().get(bizSupport);
        Integer bizSerialLimit = retryLimitMap.get(processContext.getBizSerial());
        bizSerialLimit = bizSerialLimit == null ? retryLimitMap.getOrDefault(bank, retryLimitMap.get("DEFAULT")) : bizSerialLimit;
        if (retryLimit > bizSerialLimit) {
            return createPausedProcessResult("以达重试次数限制，暂停，待修复");
        }

        processContext.getFacts().put(retryName, retryLimit + 1);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
