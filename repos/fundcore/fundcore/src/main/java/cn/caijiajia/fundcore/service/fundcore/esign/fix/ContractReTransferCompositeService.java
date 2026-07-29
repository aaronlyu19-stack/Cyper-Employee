package cn.caijiajia.fundcore.service.fundcore.esign.fix;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * 文件传输-esign
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 17:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractReTransferCompositeService {

    @Autowired
    private ESignConfigs eSignConfigs;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 封装传输Node
     *
     * @param order
     * @param contractLog
     * @return
     */
    public FileTransferNode transfer(StageOrder order, ContractLog contractLog) {
        EsignConfig.BankEsignInfo eSignInfo = eSignConfigs.getESignInfos().entrySet().stream().filter(v -> v.getValue().getTemplateCode().equals(contractLog.getContractName())).findFirst().get().getValue();
        eSignConfigs.getESignInfos().entrySet().stream().filter(v -> v.getValue().getTemplateCode().equals(contractLog.getContractName())).findFirst().get().getValue();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(order.getUid());

        // 查询生成合同成功的数据
        String fileGwId = eSignInfo.getFileGwTransferId();

        Map<String, Object> exts = Maps.newHashMap();
        exts.put("cardNo", order.getLendCardNo());
        exts.put("fileNo", order.getTransSerial());
        exts.put("execDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("cashDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("docTime", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("idNo", userApplyInfoResp == null ? null : userApplyInfoResp.getIdentificationNo());
        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("applyNo", order.getTransSerial());
        exts.put("contractNo", order.getLoanReceiptNo());
        exts.put("applyTime", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("lendApplyNo", order.getTransSerial());
        // 添加授信流水号
        exts.put("creditApplyNo", creditInfo == null ? null : creditInfo.getRsv1());

        // 添加默认配置
        if (eSignInfo.getTransferExts() != null) {
            exts.putAll(eSignInfo.getTransferExts());
        }

        return FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(fileGwId)
                .fileName(contractLog.getS3Path())
                .ext(exts)
                .build();
    }


}
