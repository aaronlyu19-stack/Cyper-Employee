package cn.caijiajia.fundcore.service.pipeline.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.service.fundcore.infopush.BeanPreInfoPushFactory;
import cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowPreInfoPushResultProcess;
import cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowPushResultProcess;
import cn.caijiajia.fundcore.service.fundcore.infopush.PreInfoPush;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static cn.caijiajia.fundcore.service.fundcore.infopush.AbstractPreInfoPushService.RETRY_NUMBER;

@Slf4j
public class CommonPreInfoFlowPushProcess extends AutoNameProcess<CommonInfoPushBo> {
    @Autowired
    private BeanPreInfoPushFactory beanPreInfoPushFactory;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @SuppressWarnings("unchecked")
    @Override
    protected ProcessResult doProcess(ProcessContext <CommonInfoPushBo> processContext, CommonInfoPushBo commonInfoPushBo) {
        BizFlowPreInfoPushResultProcess preInfoPushResultProcess;
        try {
            BfProcessInfo bizFlowLastProcess = bizFlowEngineService.findBizFlowLastProcess(processContext.getBizSerial());
            commonInfoPushBo.attch(RETRY_NUMBER,bizFlowLastProcess.getOrderNumber());
            PreInfoPush preInfoPush = beanPreInfoPushFactory.getPreInfoPush(commonInfoPushBo);
            preInfoPushResultProcess=(BizFlowPreInfoPushResultProcess)Optional.of(preInfoPush.preInfoPush(commonInfoPushBo)).orElse(BizFlowPushResultProcess.PAUSED);
        } catch (Exception e) {
            log.warn("预先信息推送流程 异常={}",JSONObject.toJSONString(commonInfoPushBo),e);
            preInfoPushResultProcess= BizFlowPushResultProcess.PAUSED;
        }
        return preInfoPushResultProcess.process(commonInfoPushBo,processContext);
    }
}
