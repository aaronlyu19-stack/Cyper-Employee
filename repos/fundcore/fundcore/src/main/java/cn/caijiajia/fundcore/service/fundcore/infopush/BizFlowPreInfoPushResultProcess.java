package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface BizFlowPreInfoPushResultProcess<T extends CommonInfoPushBo>  extends PreInfoPushResultProcess<T ,ProcessResult>{
    @Override
    default ProcessResult process(T commonInfoPushBo){
       return process(commonInfoPushBo,commonInfoPushBo.getAttch("processContext",ProcessContext.class));
    };

    ProcessResult process(T commonInfoPushBo, ProcessContext processContext);

}
