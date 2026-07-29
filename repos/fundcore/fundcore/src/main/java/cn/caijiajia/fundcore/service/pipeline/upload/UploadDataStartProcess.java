package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * 将其他需要一起上传的，放进map
 * <p>
 * Created by huangshimin on 2019-05-28.
 */
@Slf4j
@Component
public class UploadDataStartProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractLogService contractLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, String> imagesFile = lendTransBo.getImagesFile();

        try {
            //针对中信影像和合同一起上传的场景
            if (lendForm.getBank().equals(BankSupportEnum.CITICCFC.name()) && lendTransBo.getBizSupport().equals(BizSupportEnum.CREDIT)) {
                List<String> contractName = Lists.newArrayList("citiccfc_grjkht", "citiccfc_xxsysqs", "citiccfc_grzxsqs");
                if (CITICCFC_APICHANNEL.equals(lendForm.getAssetId())) {
                    contractName = Lists.newArrayList("citiccfch5_grjkht", "citiccfch5_zxsqs", "citiccfch5_grxxsysqs");
                }
                return handleContract(imagesFile, contractName, lendTransBo);
            }
            if (lendForm.getBank().equals(BankSupportEnum.CITICCFC.name()) && lendTransBo.getBizSupport().equals(BizSupportEnum.LEND)) {
                List<String> contractName = Lists.newArrayList("citiccfc_wtdbht");
                if (CITICCFC_APICHANNEL.equals(lendForm.getAssetId())) {
                    contractName = Lists.newArrayList("citiccfch5_wtdbht");
                }
                return handleContract(imagesFile, contractName, lendTransBo);
            }
        } catch (Exception e) {
            log.warn("从S3获取影像资料异常:{}", e);
            return createPausedProcessResult("获取上传资料异常");
        }
        lendTransBo.setImagesFile(imagesFile);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    public ProcessResult handleContract (Map<String, String> imagesFile, List<String> contractNames, LendTransBo lendTransBo) {
        List<ContractLog> contractLogs = contractLogService.queryContractLogs(lendTransBo.getLendForm().getStageOrderNo(), contractNames);
        long count = contractLogs.stream().filter(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState())).count();
        if (count > 0) {
            return createPausedProcessResult("合同尚未生成");
        }
        for (ContractLog contractLog : contractLogs) {
            imagesFile.put(contractLog.getContractName(), contractLog.getS3Path());
        }
        lendTransBo.setImagesFile(imagesFile);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
