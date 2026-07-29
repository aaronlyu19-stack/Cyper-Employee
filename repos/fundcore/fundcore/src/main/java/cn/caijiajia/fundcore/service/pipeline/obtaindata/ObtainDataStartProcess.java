package cn.caijiajia.fundcore.service.pipeline.obtaindata;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * 体系化取数准备process
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 13:33
 * @Version 1.0
 **/
@Slf4j
@Component
public class ObtainDataStartProcess extends AutoNameProcess<ObtainDataBo> {

    /**
     * 体系化取数
     *
     * @param context
     * @param obtainDataBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<ObtainDataBo> context, ObtainDataBo obtainDataBo) {
        // 对体系取数模板进行排序以确保执行的优先顺序
        List<TemplateAndParamKey> tmplAndParamKeys = obtainDataBo.getTmplAndParamKey();
        tmplAndParamKeys.sort(Comparator.comparing(TemplateAndParamKey::getOrder));
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
