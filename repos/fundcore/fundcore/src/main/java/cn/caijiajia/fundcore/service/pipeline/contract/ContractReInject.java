package cn.caijiajia.fundcore.service.pipeline.contract;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ContractReInject  extends AutoNameProcess<LendTransBo>{


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo requestParam) {
        return null;
    }
}
