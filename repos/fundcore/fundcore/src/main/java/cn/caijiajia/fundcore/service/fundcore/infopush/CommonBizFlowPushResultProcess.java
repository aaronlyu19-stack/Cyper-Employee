package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;

public interface CommonBizFlowPushResultProcess<T extends CommonInfoPushBo,V extends CommonPushInfoResult> {
    ProcessResult process(T commonInfoPushBo,V commonPushInfoResult,ProcessContext processContext);
}
