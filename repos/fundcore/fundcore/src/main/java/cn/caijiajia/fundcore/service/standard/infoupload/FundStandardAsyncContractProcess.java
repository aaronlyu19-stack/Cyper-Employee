package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.exeception.BizFlowExecutionException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @desc ：创建异步流程 协议处理
 * @auth ：majc
 * @date ：2024/5/23
 **/
@Slf4j
@Service
public class FundStandardAsyncContractProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;

    private static final String CONTRACT_CONFIG_KEY = "CONTRACT_CONFIG";
    private static final String CONTRACT_BIZ_KEY = "bizKey";
    private static final String ASYNC_BIZ_SERIAL = "%s_async";


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            Map<String, Map<String, Object>> contractFileGenerateConfigs = configs.getContractFileGenerateConfigs();
            Map<String, Object> configMap = contractFileGenerateConfigs.get(CONTRACT_CONFIG_KEY);
            if (configMap == null || !configMap.containsKey(CONTRACT_BIZ_KEY)) {
                return createPausedProcessResult("FundStandardAsyncContractProcess配置缺失", true);
            }

            Object bsKey = configMap.get(CONTRACT_BIZ_KEY);
            String bizSerial = lendTransBo.getBizSerial();
            String asyncBizSerial = String.format(ASYNC_BIZ_SERIAL, bizSerial);
            bizFlowFactory.createBizFlow(bsKey.toString(), asyncBizSerial, processContext.getFacts(), lendTransBo);

            return createSuccessProcessResult();
        } catch (BizFlowExecutionException e) {
            log.warn("FundStandardContractTransitProcess-创建资料上传业务流异常BizFlowExecutionException,{}", processContext.getBizSerial(), e);
            if (1001 == e.getCode() && e.getMessage().equals("不能重复创建业务流程")) {
                return createSuccessProcessResult();
            }

        } catch (Exception e) {
            log.warn("FundStandardContractTransitProcess-创建资料上传业务流,{},{}", new Object[]{lendTransBo.getStageOrderNo(), e});
        }
        return createPausedProcessResult("FundStandardContractTransitProcess创建资料上传业务流异常", true);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
