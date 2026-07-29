package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.pipeline.certapply.AbstractStandCertApplyProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

/**
 * 联合贷款凭证回灌入口
 * 判断凭证是否需要回灌协议，盖小贷章
 * 这边的process用于，资方生成的凭证直接回灌协议系统，盖小贷章
 * 与JointLoanCertSecondReChargeProcess用途类似，逻辑一致
 * 区别在于
 * JointLoanCertRechargeProcess 资方生成回灌凭证，小贷章
 * JointLoanCertSecondReChargeProcess 还呗生成后上传资方，资方盖章后需回灌协议到协议系统，无需盖章只是重新覆盖下
 *
 * @author 黄士民
 * @date 2025/9/22 22:11
 */
@Slf4j
@Component
public class JointLoanCertRechargeProcess extends AbstractStandCertApplyProcess {

    @Autowired
    private ContractSystemService contractSystemService;
    @Autowired
    private ContractSignLogService contractSignLogService;

    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {

        CertApplyResult certApplyResult = bo.getCertApplyResult();
        String orderNo = bo.getOrderNo();
        String targetPath = certApplyResult.getTargetPath();
        String certTemplateCode = bo.getCertTemplateCode();
        ContractSignLog needReChargeContract = contractSignLogService.queryContractSignByOrderNOAndTemCode(orderNo, certTemplateCode);
        if (needReChargeContract == null || ESignStateEnum.SUCCESS.toString().equals(needReChargeContract.getContractStatus())) {
            return next();
        }
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
        contractInfo.setFilePath(targetPath);
        contractInfo.setTemplateCode(certTemplateCode);
        contractInfoList.add(contractInfo);
        StatusEnum result = contractSystemService.contractRecharge(orderNo, bo.getUid(), certApplyResult.getBucketName(), contractInfoList);
        if (result == StatusEnum.SUCCESS) {
            List<String> templateCodes = Collections.singletonList(certTemplateCode);
            ContractCreatedQueryResp contractCreatedQueryResp = contractSystemService.queryContractInfo(bo.getUid(), templateCodes, orderNo);
            if (contractCreatedQueryResp == null || contractCreatedQueryResp.getContractInfoList().stream().anyMatch(c -> !"2".equals(c.getRechargeStatus()))) {
                return pause();
            }
            List<ContractSnapshotResponse> contractSnapshotResponses = contractSystemService.queryContractSnapshotsInfo(bo.getUid(), templateCodes);

            Map<String, ContractSnapshotResponse> contractSnapshotResponseMap = contractSnapshotResponses.stream().collect(toMap(ContractSnapshotResponse::getTemplateCode, Function.identity()));
            ContractSnapshotResponse contractSnapshotResponse = contractSnapshotResponseMap.get(certTemplateCode);

            ContractSignLog contractSignLog = new ContractSignLog();
            contractSignLog.setId(needReChargeContract.getId());
            contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
            contractSignLog.setContractPath(contractSnapshotResponse.getFilePath2());
            contractSignLogService.updateByPrimaryKeySelective(contractSignLog);

            bo.getCertApplyResult().setTargetPath(contractSnapshotResponse.getFilePath2());
            bo.getCertApplyResult().setBucketName(contractSnapshotResponse.getBucketName());
            return next();
        }
//        throw new RuntimeException("凭证回灌失败");
        return pause();
    }
}
