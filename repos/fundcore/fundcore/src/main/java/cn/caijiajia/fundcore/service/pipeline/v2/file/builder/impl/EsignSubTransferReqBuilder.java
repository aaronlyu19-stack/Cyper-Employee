package cn.caijiajia.fundcore.service.pipeline.v2.file.builder.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.builder.AbstractFileGwSubTransferReqBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 合同字段文件获取
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 5:23 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.FACT_CONTRACT_TO_UPLOAD)
public class EsignSubTransferReqBuilder extends AbstractFileGwSubTransferReqBuilder {

    @Autowired
    private EsignHelperService esignHelperService;
    @Autowired
    private ESignConfigs configs;
    @Autowired
    private ContractLogService contractLogService;

    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, JSONObject jsonObject) {
        // 获取该阶段对应的协议
        EsignConfig.BankEsignMapping bankEsignMapping = esignHelperService.get(lendTransBo.getBank(),
                lendTransBo.getBizSupport(),
                Optional.of(lendTransBo)
                        .map(LendTransBo::getLendForm)
                        .map(LendForm::getAssetId)
                        .orElse(null), lendTransBo.getGuaranteeModel());

        // 中信消金授信失败单独处理
        if (BankEnum.CITICCFC.name().equals(lendTransBo.getBank())) {
            StatusEnum creditStatus = Optional.ofNullable(lendTransBo.getLendProcess().getCreditResult()).map(gcr -> Optional.ofNullable(gcr.getStatus()).orElse(StatusEnum.INIT)).orElse(StatusEnum.INIT);
            if (StatusEnum.SUCCESS.name().equals(creditStatus.name()) && BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                String asset = StatusEnum.SUCCESS.name();
                if ("CITICCFC_APICHANNEL".equals(lendTransBo.getAssetId())) {
                    asset = lendTransBo.getAssetId() + "." + asset;
                }
                bankEsignMapping = esignHelperService.get(lendTransBo.getBank(), asset);
            }
        }

        // 兼容亿联补传担保协议
        if (BankEnum.YILLION.name().equals(lendTransBo.getBank()) &&
                lendTransBo.getDataJson() != null &&
                lendTransBo.getDataJson().containsKey("yillionRePushWarrant")
                && lendTransBo.getDataJson().getBoolean("yillionRePushWarrant")) {
            List<String> rePushWarrant = "YILLION_YLC".equals(lendTransBo.getLendForm().getAssetId()) ? Lists.newArrayList("yillion.wtdbht.ylc") : Lists.newArrayList("yillion.wtdbht");
            bankEsignMapping.setInterfaceId(rePushWarrant);
        }

        List<String> interfaceIds = bankEsignMapping.getInterfaceId();

        List<EsignConfig.BankEsignInfo> esignInfos = configs.getESignInfos().entrySet().stream()
                .filter(entry -> interfaceIds.contains(entry.getKey()))
                .map(entry -> entry.getValue())
                .filter(bankEsignInfo -> bankEsignInfo.getNeedTransfer())
                .collect(toList());
        // 查询待传输的合同
        List<String> templateCodes = esignInfos.stream().map(EsignConfig.BankEsignInfo::getTemplateCode).collect(toList());
        String stageOrderNo = lendTransBo.getStageOrderNo();
        List<ContractLog> contractSignLogs = contractLogService.queryContractLogs(stageOrderNo, templateCodes);
        // 判断协议是否异常
        if (contractSignLogs.size() != templateCodes.size()
                || contractSignLogs.stream().anyMatch(contractSignLog -> !ESignStateEnum.SUCCESS.name().equals(contractSignLog.getState()))
        ) {
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传协议异常");
        }
        return contractSignLogs.stream()
                .map(contractLog -> subFileTransferReq(contractLog.getS3Bucket(), contractLog.getS3Path(),
                        resolveValue(jsonObject.getString(contractLog.getContractName())),contractLog.getContractName())
                ).collect(toList());
    }
}
