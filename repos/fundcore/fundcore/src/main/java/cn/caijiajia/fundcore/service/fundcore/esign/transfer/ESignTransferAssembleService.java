package cn.caijiajia.fundcore.service.fundcore.esign.transfer;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ESignTransferAssembleService {

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private EsignHelperService esignHelperService;

    @Autowired
    private Configs configs;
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
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        LendForm lendForm = lendTransBo.getLendForm();

        // 获取待传输的合同
        BizSupportEnum bankSupport = lendTransBo.getBizSupport();
        // 优先读取阶段合同，不存在则读取bank合同esignPushMQProcess
        EsignConfig.BankEsignMapping eSignMaps;
        if (CollectionUtils.isNotEmpty(lendTransBo.getESignInterfaceIds())) {
            eSignMaps = new EsignConfig.BankEsignMapping();
            eSignMaps.setBank(bank);
            eSignMaps.setInterfaceId(lendTransBo.getESignInterfaceIds());
        } else {
            eSignMaps = esignHelperService.get(bank, bankSupport, lendForm.getAssetId(), lendTransBo.getGuaranteeModel());
        }
        if (eSignMaps != null) {
            List<EsignConfig.BankEsignInfo> bankESignInfosToTransfer = eSignMaps.getInterfaceId().stream()
                    .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                    .filter(EsignConfig.BankEsignInfo::getNeedTransfer).collect(toList());

            // 文件网关ID
            FileTransferNode transferNode = null;
            for (EsignConfig.BankEsignInfo eSignInfo : bankESignInfosToTransfer) {
                ContractLog resp = contractLogService.queryContractLogByState(lendForm.getStageOrderNo(), eSignInfo.getTemplateCode(), ESignStateEnum.SUCCESS.name());
                String fileGwId = eSignInfo.getFileGwTransferId();
                if (resp != null) {
                    Map<String, Object> exts = Maps.newHashMap();
                    exts.put("fileNo", creditApplyNo);

                    if (BankEnum.AIBANKDCP.name().equals(lendTransBo.getBank())) {
                        Map<String, Map<String, SeqGenerateRule>> aibankdcpSeq = this.configs.getFundcoreSeqGenerateRule();
                        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                            SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.CREDIT.name()).get(BankEnum.AIBANKDCP.name());
                            String delPrefix = lendTransBo.getCreditApplyNo().substring(seqGenerateRule.getPrefix().length());
                            exts.put("dateStr", delPrefix.substring(0, 8));
                            exts.put("fileNo", lendTransBo.getDataJson().getString("creditApplyNo"));
                        }
                        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
                            SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.LEND.name()).get(BankEnum.AIBANKDCP.name());
                            String delPrefix = lendTransBo.getApplyNo().substring(seqGenerateRule.getPrefix().length());
                            exts.put("dateStr", delPrefix.substring(0, 8));
                        }
                    }

                    //兼容哈银独立人行逻辑
                    if (BankEnum.HRBBCF.name().equals(lendTransBo.getBank())) {
                        if (BizSupportEnum.CREDIT_PORTRAIT.equals(lendTransBo.getBizSupport())) {
                            exts.put("hrbbcfApplyNo", lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO));
                        } else if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                            exts.put("hrbbcfApplyNo", creditApplyNo);
                        } else {
                            exts.put("hrbbcfApplyNo", lendTransBo.getLendProcess().getApplyNo());
                        }
                    }
                    if (BankEnum.SYXJ.name().equals(lendTransBo.getBank())) {
                        if (lendTransBo.getLendProcess().getCreditResult() != null) {
                            exts.put("creditNo", lendTransBo.getLendProcess().getCreditResult().getCreditNo() != null ? lendTransBo.getLendProcess().getCreditResult().getCreditNo() : null);
                        }

                        if (lendTransBo.getLendProcess().getLendResult() != null) {
                            exts.put("dbContractNo", Optional.ofNullable(lendTransBo.getLendProcess().getLendResult().getLoanNo()).map(loanNoStr -> loanNoStr.replaceFirst("HT", "WB")).orElse(""));
                        } else {
                            exts.put("dbContractNo", "");
                        }
                    }
                    exts.put("applyNo", lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getApplyNo() : null);
                    exts.put("lendApplyNo", lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getApplyNo() : null);
                    exts.put("contractNo", lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getContractNo() : null);
                    exts.put("loan", lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getLoanNo() : null);
                    exts.put("stageOrderNo", lendTransBo.getLendForm().getStageOrderNo());
                    exts.put("time", DateUtils.dateToString(lendForm.getCreditTime(), DateStyle.YYYYMMDDHHMMSS));
                    exts.put("cashDate", DateUtils.dateToString(lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getActualLendDt() : new Date(), DateStyle.YYYYMMDD));
                    exts.put("idNo", lendForm.getIdNo() != null ? lendForm.getIdNo() : lendTransBo.getDataJson().getString("idNo"));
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
                    log.info("订单{}合同未完成，等待重试", orderNo);
                    throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "合同未完成，等待重试");
                }
            }
            return transferNode;
        }
        return null;
    }
}
