package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BizFlowInfoPushResultProcess  implements InfoPushResultProcess<CommonPushInfoResult,ProcessResult> {
    public static final String PROCESS_CONTEXT="processContext";

    private List<CommonBizFlowPushResultProcessHelper> helpers;

    @Autowired
    public void init(List<CommonBizFlowPushResultProcess> list){
        helpers=list.stream().map(CommonBizFlowPushResultProcessHelper::handle).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    @Override
    public ProcessResult process(CommonInfoPushBo commonInfoPushBo,CommonPushInfoResult commonPushInfoResult) {
        ProcessContext attch = commonInfoPushBo.getAttch(PROCESS_CONTEXT, ProcessContext.class);
        if(attch==null){
            throw new CjjServerException(1001,"缺少"+PROCESS_CONTEXT+"数据");
        }
         for (CommonBizFlowPushResultProcessHelper helper : helpers) {
                if(helper.bo.isInstance(commonInfoPushBo)&&helper.result.isInstance(commonPushInfoResult)){
                    return helper.commonBizFlowPushResultProcess.process(commonInfoPushBo,commonPushInfoResult,attch);
                }
            }
        return getDefaultResultProcess().process(commonInfoPushBo,commonPushInfoResult,attch);
    }

    private static class CommonBizFlowPushResultProcessHelper{
        private ResolvableType bo;
        private ResolvableType result;
        private CommonBizFlowPushResultProcess commonBizFlowPushResultProcess;

        private CommonBizFlowPushResultProcessHelper(ResolvableType bo,ResolvableType result,CommonBizFlowPushResultProcess commonBizFlowPushResultProcess){
            this.bo=bo;
            this.result=result;
            this.commonBizFlowPushResultProcess=commonBizFlowPushResultProcess;
        }

        public static CommonBizFlowPushResultProcessHelper handle(CommonBizFlowPushResultProcess commonBizFlowPushResultProcess){
            ResolvableType[] generics = ResolvableType.forType(commonBizFlowPushResultProcess.getClass()).as(CommonBizFlowPushResultProcess.class).getGenerics();
            return new CommonBizFlowPushResultProcessHelper(generics[0],generics[1],commonBizFlowPushResultProcess);
        }

    }

    private CommonBizFlowPushResultProcess getDefaultResultProcess(){
        return (commonInfoPushBo, commonPushInfoResult, processContext) -> {
            if(commonPushInfoResult.getStatus().equals(StatusEnum.SUCCESS)||commonPushInfoResult.getStatus().equals(StatusEnum.FAIL)){
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }else {
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();

            }
        };
    }

}
