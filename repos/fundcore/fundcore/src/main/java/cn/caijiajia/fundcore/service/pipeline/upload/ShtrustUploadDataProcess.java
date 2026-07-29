package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 放款过程中进行文件传输
 *
 * @Author wangjingyuan
 * @Date 2019-07-15 16:23
 * @Version 1.0
 **/
@Slf4j
@Component
public class ShtrustUploadDataProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (!MapUtils.isEmpty(lendSuccessGenContractMap)
                && lendSuccessGenContractMap.containsKey(lendTransBo.getBank())) {
            // 新配置
            String needBizFlow = lendSuccessGenContractMap.get(lendTransBo.getBank());
            // 创建文件上传决策流，触发文件上传业务流
            if (!StringUtils.isBlank(needBizFlow)) {
                String bizSerial = String.join("_", lendTransBo.getLendForm().getStageOrderNo(), needBizFlow);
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
