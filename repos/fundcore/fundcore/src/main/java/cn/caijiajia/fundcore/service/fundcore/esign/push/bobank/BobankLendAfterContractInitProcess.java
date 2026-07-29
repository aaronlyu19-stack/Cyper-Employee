package cn.caijiajia.fundcore.service.fundcore.esign.push.bobank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author GengZhuozhuo
 * @date 2019-09-24
 */
@Slf4j
@Component
public class BobankLendAfterContractInitProcess extends AutoNameProcess<LendTransBo> {

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        // 去除阶段参数，生成所有 contract_log 中还未记录的协议
        lendTransBo.setBizSupport(BizSupportEnum.LEND_QUERY);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
