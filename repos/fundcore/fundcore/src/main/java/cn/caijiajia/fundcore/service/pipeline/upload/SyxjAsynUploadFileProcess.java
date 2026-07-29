package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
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

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class SyxjAsynUploadFileProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("SYXJ异步上传文件PROCESS开始，请求参数：{}", lendTransBo);
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Map<String, Object>> bankProperties = configs.getBankProperties();
        if (!MapUtils.isEmpty(bankProperties)
                && bankProperties.containsKey(lendTransBo.getBank())) {
            Map<String, Object> bankMap = bankProperties.get(lendTransBo.getBank());
            String needBizFlow = bankMap.get("uploadBskey").toString();
            if (lendTransBo.getFileTransferBo() != null) {
                FileTransferNode node = lendTransBo.getFileTransferBo().getFirst();
                while (node != null) {
                    if (lendTransBo.getLendProcess().getCreditResult() != null) {
                        Map<String, Object> exts = new HashMap<>();
                        exts.put("creditNo", lendTransBo.getLendProcess().getCreditResult().getCreditNo() != null ? lendTransBo.getLendProcess().getCreditResult().getCreditNo() : null);
                        node.getExt().putAll(exts);
                    }
                    node = node.getNext();
                }
            }
            log.info("SYXJ异步上传文件，请求参数：{}", lendTransBo);
            // 创建文件上传决策流，触发文件上传业务流
            if (!StringUtils.isBlank(needBizFlow)) {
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
