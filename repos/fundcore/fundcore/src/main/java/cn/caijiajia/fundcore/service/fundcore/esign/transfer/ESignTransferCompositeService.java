package cn.caijiajia.fundcore.service.fundcore.esign.transfer;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

/**
 * 文件传输-esign
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 17:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class ESignTransferCompositeService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private EsignHelperService esignHelperService;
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
    public FileTransferNode transfer(LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        LendForm lendForm = lendTransBo.getLendForm();
        String esignBank = bank;

        if (Arrays.asList(BankEnum.SRCBANK.name(), BankEnum.SDICTKTRUST.name()).contains(bank)) {
            BizSupportEnum bankSupport = lendTransBo.getBizSupport();
            StringBuilder esignKey = new StringBuilder(bank);
            if (bankSupport != null) {
                esignKey.append(".").append(bankSupport.name());
            }
            // 优先读取阶段回灌合同
            if (eSignConfigs.getESignMappings().containsKey(esignKey.toString())) {
                esignBank = esignKey.toString();
            }
        }
        // 获取待传输的合同
        EsignConfig.BankEsignMapping eSignMaps = esignHelperService.get(bank, lendTransBo.getBizSupport(), lendForm.getAssetId(), null);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (eSignConfigs.getEsignOrderbyHbStatus().contains(bank)) {
            if (order.getHbStatus().equals(StageOrderStatus.FAILED.toString())) {
                eSignMaps = esignHelperService.get(bank, lendTransBo.getBizSupport(), "REPUSH_FAIL", null);
            } else {
                eSignMaps = esignHelperService.get(bank, lendTransBo.getBizSupport(), "REPUSH", null);
            }
        }
        List<EsignConfig.BankEsignInfo> bankESignInfosToTransfer = eSignMaps.getInterfaceId().stream()
                .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                .filter(bankEsignInfo -> {
                    Boolean needTransfer = bankEsignInfo.getNeedTransfer();
                    return needTransfer == null ? false : needTransfer;
                }).collect(toList());

        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(StringUtils.isNotBlank(lendTransBo.getLendForm().getUid()) ? lendTransBo.getLendForm().getUid() : order.getUid());
        // 文件网关ID
        FileTransferNode transferNode = null;
        FileTransferNode fileTransferNode = null;
        for (EsignConfig.BankEsignInfo eSignInfo : bankESignInfosToTransfer) {
            // 查询生成合同成功的数据
            ContractLog resp = contractLogService.queryContractLogByState(orderNo, eSignInfo.getTemplateCode(), ESignStateEnum.SUCCESS.name());
            String fileGwId = eSignInfo.getFileGwTransferId();

            if (resp != null) {
                Map<String, Object> exts = Maps.newHashMap();
                if (BizSupportEnum.CONFIRM_BIND_CARD.equals(lendTransBo.getBizSupport())) {
                    exts.put("idNo", userApplyInfoResp.getIdentificationNo());
                    exts.put("cardNo", lendForm.getDebitCardNo());
                } else {
                    exts.put("fileNo", order.getTransSerial());
                    exts.put("execDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
                    exts.put("cashDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
                    exts.put("docTime", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
                    exts.put("idNo", userApplyInfoResp.getIdentificationNo());
                    exts.put("stageOrderNo", order.getStageOrderNo());
                    exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
                    exts.put("applyNo", order.getTransSerial());
                    exts.put("contractNo", order.getLoanReceiptNo());
                    if (lendTransBo.getLendProcess() != null) {
                        exts.put("applyTime", DateUtils.dateToString(lendTransBo.getLendProcess().getLendApplyTime(), DateStyle.YYYYMMDD));
                        exts.put("docTime", DateUtils.dateToString(lendTransBo.getLendProcess().getDocTime(), DateStyle.YYYYMMDD));
                        exts.put("lendApplyNo", lendTransBo.getLendProcess().getApplyNo());
                        // 添加授信流水号
                        exts.put("creditApplyNo", lendTransBo.getLendProcess().getCreditApplyNo());
                    }
                }
                // 添加默认配置
                if (eSignInfo.getTransferExts() != null) {
                    exts.putAll(eSignInfo.getTransferExts());
                }
                FileTransferNode tmpNode = FileTransferNode.builder()
                        .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                        .interfaceId(fileGwId)
                        .fileName(resp.getS3Path())
                        .ext(exts)
                        .build();
                if (transferNode == null) {
                    transferNode = tmpNode;
                    fileTransferNode = transferNode;
                } else {
                    transferNode.setNext(tmpNode);
                    transferNode = tmpNode;
                }

                // 将合同信息存入到待传输列表中
                if (order != null) {
                    String contractName = order.getTransSerial() + ".pdf";
                    if (lendTransBo.getContractNames() == null) {
                        lendTransBo.setContractNames(Lists.newArrayList(contractName));
                    } else {
                        if (!lendTransBo.getContractNames().contains(contractName)) {
                            lendTransBo.getContractNames().add(contractName);
                        }
                    }
                }
            } else {
                log.info("订单{}合同{}未完成，等待重试", orderNo, eSignInfo.getTemplateCode());
                return null;
            }
        }
        return fileTransferNode;
    }


}
