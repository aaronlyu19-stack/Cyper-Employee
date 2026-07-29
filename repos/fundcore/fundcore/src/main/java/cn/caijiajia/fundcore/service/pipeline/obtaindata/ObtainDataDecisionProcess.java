package cn.caijiajia.fundcore.service.pipeline.obtaindata;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 体系化取数决策Process
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 15:37
 * @Version 1.0
 **/
@Slf4j
@Component
public class ObtainDataDecisionProcess extends AutoNameProcess<ObtainDataBo> {

    /**
     * 获取排序靠前的体系取数模板并设置为当前模板
     *
     * @param context
     * @param obtainDataBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<ObtainDataBo> context, ObtainDataBo obtainDataBo) {
        List<TemplateAndParamKey> tmplAndParamKeys = obtainDataBo.getTmplAndParamKey();
        if (tmplAndParamKeys.size() > 0) {
            // 获取排序后的第一个执行的模板
            obtainDataBo.setCurTmpl(tmplAndParamKeys.remove(0));
            context.addFact(DecisionInputConstant.FACT_CONTINUE_OBTAIN_DATA, YesNoEnum.YES);
        } else {
            context.addFact(DecisionInputConstant.FACT_CONTINUE_OBTAIN_DATA, YesNoEnum.NO);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
