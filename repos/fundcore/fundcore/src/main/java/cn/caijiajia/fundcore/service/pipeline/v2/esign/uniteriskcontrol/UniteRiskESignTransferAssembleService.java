package cn.caijiajia.fundcore.service.pipeline.v2.esign.uniteriskcontrol;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.config.UniteRiskControlExtParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class UniteRiskESignTransferAssembleService {

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ContractLogService contractLogService;

    /**
     * 封装传输Node
     *
     * @param lendTransBo
     * @return
     */
    public FileTransferNode transfer(LendTransBo lendTransBo, Object creditApplyFlag) {
        String bank = lendTransBo.getBank();
        LendForm lendForm = lendTransBo.getLendForm();

        // 优先读取阶段合同，不存在则读取bank合同esignPushMQProcess
        EsignConfig.BankEsignMapping eSignMaps = new EsignConfig.BankEsignMapping();

        UniteRiskControlExtParam uniteRiskControlExtParam = configs.getUniteRiskControlExtParam().get(bank);
        // 需要创建esign的接口ID
        List<String> esignInterfaces = uniteRiskControlExtParam.getEsignFilegwInterfaces().stream()
                .map(UniteRiskControlExtParam.EsignMappingFilegw::getEsignInterfaceId)
                .collect(Collectors.toList());
        eSignMaps.setBank(bank);
        eSignMaps.setInterfaceId(esignInterfaces);

        if (eSignMaps != null) {
            List<EsignConfig.BankEsignInfo> bankESignInfosToTransfer = eSignMaps.getInterfaceId().stream()
                    .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                    .filter(EsignConfig.BankEsignInfo::getNeedTransfer).collect(toList());

            // 文件网关ID
            FileTransferNode transferNode = null;
            for (EsignConfig.BankEsignInfo eSignInfo : bankESignInfosToTransfer) {
                ContractLog resp = contractLogService.queryContractLogByState(lendForm.getUid(), eSignInfo.getTemplateCode(), ESignStateEnum.SUCCESS.name());

                UniteRiskControlExtParam.EsignMappingFilegw esignMappingFilegw = uniteRiskControlExtParam.getEsignFilegwInterfaces().stream().filter(param -> param.getEsignInterfaceId().equals(eSignInfo.getInterfaceId())).findFirst().get();
                String fileGwId = esignMappingFilegw.getFileGwTransferId();

                if (resp != null) {
                    Map<String, Object> exts = Maps.newHashMap();
                    if(bank.equals(BankEnum.ZYBANK.name())){
                        exts.put("fileNo", lendTransBo.getLendProcess().getCreditApplyNo());
                    }
                    exts.put("uid", lendTransBo.getLendForm().getUid());
                    exts.put("idNo", lendTransBo.getDataJson().getString("idNo") != null ? lendTransBo.getDataJson().getString("idNo")
                            : obtainUserInfoService.getUserInfo(lendTransBo.getUid()).getIdentificationNo());
                    //HTBNKA资方协议生成需放款时间，因该阶段无订单，取系统时间
                    exts.put("cashDate", DateUtils.dateToString(lendTransBo.getLendProcess().getEntrustDt() != null
                            ? lendTransBo.getLendProcess().getEntrustDt() : lendTransBo.getRechargeDt(), DateStyle.YYYYMMDD));
                    FileTransferNode tmpNode = FileTransferNode.builder().bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                            .interfaceId(fileGwId)
                            .fileName(resp.getS3Path())
                            .ext(exts)
                            .build();
                    if (transferNode != null) {
                        tmpNode.setNext(transferNode);
                    }
                    transferNode = tmpNode;
                } else {
                    log.info("用户uid={}合同未完成，等待重试", lendTransBo.getLendForm().getUid());
                    throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "合同未完成，等待重试");
                }
            }
            return transferNode;
        }
        return null;
    }
}
