package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 放款过程中进行文件传输
 *
 * @Author wangjingyuan
 * @Date 2019-07-15 16:23
 * @Version 1.0
 **/
@Slf4j
@Component
public class CreateSuccessProcess extends AutoNameProcess<LendTransBo> {

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
