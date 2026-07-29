package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 将其他需要一起上传的，放进map
 * <p>
 * Created by huangshimin on 2019-05-28.
 */
@Slf4j
@Component
public class UploadDataStartV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private ESignConfigs eSignConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        if (MapUtils.isEmpty(imagesFile)) {
            imagesFile = Maps.newHashMap();
        }

        Map<String, EsignConfig.BankEsignInterfaceTrans> esignInterfaceTrans = eSignConfigs.getEsignInterfaceTrans();
        EsignConfig.BankEsignInterfaceTrans bankEsignInterfaceTrans = esignInterfaceTrans.get(lendForm.getBank());

        // 需要通过接口传输的协议模版code
        List<String> tempCodes;
        List<ContractLog> contractLogs;
        switch (lendTransBo.getBizSupport()) {
            case CREDIT:
                // 授信
                tempCodes = bankEsignInterfaceTrans.getCreditTemCode();
                contractLogs = contractLogService.queryContractLogs(lendTransBo.getLendForm().getUid(), tempCodes);
                break;
            case LEND:
                // 放款
                tempCodes = bankEsignInterfaceTrans.getLendTemCode();
                contractLogs = contractLogService.queryContractLogs(lendTransBo.getLendForm().getStageOrderNo(), tempCodes);
                break;
            default:
                tempCodes = bankEsignInterfaceTrans.getAllTemCode();
                // 不区分阶段，全量
                contractLogs = contractLogService.queryContractLogs(lendTransBo.getLendForm().getStageOrderNo(), tempCodes);
        }

        if (tempCodes.size() != contractLogs.size()) {
            log.info("bank={}, stageOrderNo={} need created templateCodes={}", lendForm.getBank(), lendForm.getStageOrderNo(), JSONObject.toJSONString(tempCodes));
            return createPausedProcessResult("合同尚未生成");
        }

        List<String> noSuccessTempCodes = contractLogs.stream()
                .filter(contractLog -> !contractLog.getState().equals(ESignStateEnum.SUCCESS.name()))
                .map(ContractLog::getContractName)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(noSuccessTempCodes)) {
            // 存在未创建成功的协议

            log.info("Have no success contracts bank={}, stageOrderNo={} templateCodes={}", lendForm.getBank(), lendForm.getStageOrderNo(), JSONObject.toJSONString(noSuccessTempCodes));
            return createPausedProcessResult("合同尚未生成");
        }

        for (ContractLog contractLog : contractLogs) {
            // 协议名称 - 协议路径

            // 文件在s3路径
            Map<String, String> buctPath = Maps.newHashMap();
            buctPath.put("s3Path", contractLog.getS3Path());
            buctPath.put("s3Bucket", contractLog.getS3Bucket());
            imagesFile.put(contractLog.getContractName(), JSONObject.toJSONString(buctPath));
        }

        lendTransBo.setImagesFile(imagesFile);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
