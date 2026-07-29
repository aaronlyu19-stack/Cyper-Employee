package cn.caijiajia.fundcore.service.pipeline.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.service.fundcore.infopush.SequencePushService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.fundcore.service.fundcore.infopush.SerialInpushGenerator.COMMON_SERIAL_KEY;
@Slf4j
public class CommonInfoPushSerialNoProcesss extends AutoNameProcess<CommonInfoPushBo>{
    @Autowired
    private SequencePushService sequencePushService;
    @Override
    protected ProcessResult doProcess(ProcessContext<CommonInfoPushBo> processContext, CommonInfoPushBo commonInfoPushBo) {
        String serialNo = sequencePushService.generate(commonInfoPushBo);
        if(StringUtils.isBlank(serialNo)){
            log.warn("生成序列号失败 bizSerial={}",processContext.getBizSerial());
            return pause();
        }
        commonInfoPushBo.attch(COMMON_SERIAL_KEY,serialNo);
        return next();
    }
}
