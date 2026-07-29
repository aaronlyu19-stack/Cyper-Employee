package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class XzTrustLendFailPushMqProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;

    /**
     * 放款失败-推送影像及协议
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("推送影像及协议，请求参数：{}", lendTransBo);
        LendForm lendForm = lendTransBo.getLendForm();
        //需要在借款成功后生成担保协议的资方，新启动process。生成担保协议
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (!MapUtils.isEmpty(lendSuccessGenContractMap)
                && lendSuccessGenContractMap.containsKey(lendTransBo.getBank())) {
            // 新配置
            String needBizFlow = lendSuccessGenContractMap.get(lendTransBo.getBank());

            // 创建文件上传决策流，触发文件上传业务流
            if (!StringUtils.isBlank(needBizFlow)) {
                lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), needBizFlow);
                bizFlowFactory.createBizFlow(needBizFlow, bizSerial, Maps.newHashMap(), lendTransBo);
            }

        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}