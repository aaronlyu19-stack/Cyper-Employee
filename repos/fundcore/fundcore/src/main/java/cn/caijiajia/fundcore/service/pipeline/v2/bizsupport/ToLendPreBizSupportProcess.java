package cn.caijiajia.fundcore.service.pipeline.v2.bizsupport;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * bizSupport 切换成 放款前阶段
 */

@Slf4j
@Service
public class ToLendPreBizSupportProcess extends AutoNameProcess<LendTransBo> {

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        lendTransBo.setBizSupport(BizSupportEnum.LEND_PRE);
        return next();
    }
}
