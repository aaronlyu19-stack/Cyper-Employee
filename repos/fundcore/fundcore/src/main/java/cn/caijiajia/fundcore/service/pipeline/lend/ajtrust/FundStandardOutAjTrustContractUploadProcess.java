package cn.caijiajia.fundcore.service.pipeline.lend.ajtrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractNeedRechargeQueryReq;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 1.授信成功后先爱建的借款协议
 * 2.调用爱建合同接口后，获取到sftp的借款协议地址
 * 3.将协议先下载到S3
 * 4.处理回灌协议
 * 5.上传回灌后的协议给资方的sftp
 * <p>
 * Created by huangshimin on 2022-08-17.
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutAjTrustContractUploadProcess extends AutoNameProcess<LendTransBo> {


    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private StageOrderService stageOrderService;

    private static final String AJTRUST_LOAN_NAME = "ajtrust.dkht";


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        ProcessResult processResult = createPausedProcessResult("爱建回灌协议未处理完成");
        String ajtrustSftpContractUrl = lendTransBo.getDataJson().getString("ajtrustSftpContractUrl");
        String ajtrustContractNo = lendTransBo.getDataJson().getString("ajtrustContractNo");
        LendForm lendForm = lendTransBo.getLendForm();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        contractRechargeToEsignService.InitContractSignLog(lendForm.getStageOrderNo(), lendForm.getBank(), AJTRUST_LOAN_NAME);

        String downloadPath = transferLoanContract(ajtrustSftpContractUrl, false, ajtrustContractNo, lendTransBo);
        // 是否下载成功，然后直接回灌
        if (StringUtils.isNotBlank(downloadPath) && contractRechargeToEsignService.pushContractToEsign(Lists.newArrayList(ContractRechargeReq.ContractInfo.builder()
                .filePath(downloadPath)
                .templateCode(AJTRUST_LOAN_NAME)
                .build()), order)) {

            ContractNeedRechargeQueryResp contractNeedRechargeQueryResp = queryRechargeSucContract(order);

            if (contractNeedRechargeQueryResp == null
                    || CollectionUtils.isEmpty(contractNeedRechargeQueryResp.getRechargeContractList())
                    || contractNeedRechargeQueryResp.getRechargeContractList().stream().noneMatch(c -> c.getTemplateCode().equals(AJTRUST_LOAN_NAME) && StringUtils.isNotEmpty(c.getFilePath()) && StringUtils.equals("2",c.getStatus()))) {
                // 如果没有取到，暂时设置为抛异常
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.SYSTEM_ERROR_MSG);
            }

            String path = contractNeedRechargeQueryResp.getRechargeContractList().stream()
                    .filter(c -> c.getTemplateCode().equals(AJTRUST_LOAN_NAME) && StringUtils.isNotEmpty(c.getFilePath()) && StringUtils.equals("2",c.getStatus()))
                    .findFirst().get().getFilePath();

            String filePath = transferLoanContract(path, true, ajtrustContractNo, lendTransBo);
            if (StringUtils.isNotBlank(filePath)) {
                lendTransBo.getDataJson().put("hb2AjtrustContractUrl", filePath);
                processResult = createSuccessProcessResult();
            }
        }

        return processResult;
    }

    private ContractNeedRechargeQueryResp queryRechargeSucContract(StageOrder order) {
        ContractNeedRechargeQueryReq contractNeedRechargeQueryReq = new ContractNeedRechargeQueryReq();
        contractNeedRechargeQueryReq.setBank(order.getFund());
        contractNeedRechargeQueryReq.setUid(order.getUid());
        contractNeedRechargeQueryReq.setAssetId(order.getAssetId());
        contractNeedRechargeQueryReq.setOrderNo(order.getStageOrderNo());
        return contractFeignClient.queryNeedRechargeContract(contractNeedRechargeQueryReq);
    }

    private String transferLoanContract(String srcPath, boolean isUpload, String ajtrustContractNo, LendTransBo lendTransBo) {
        // 扩展参数
        Map<String, Object> extFiledMap = new HashMap<>();
        extFiledMap.put("contractNo", ajtrustContractNo);
        extFiledMap.put("lendApplyNo", lendTransBo.getLendProcess().getApplyNo());

        FileGwTransferReq fileGwTransferReq = FileGwTransferReq.builder()
                .extField(extFiledMap).bizSerial(UUID.randomUUID().toString())
                .interfaceId(isUpload ? "u.ajtrust.loan.contract" : "d.ajtrust.lend.contract.recharge")
                .build();

        fileGwTransferReq.setSrcPath(srcPath);

        FileGwTransferResp transfer = fileGwTransferAdapter.transfer(fileGwTransferReq);
        if (transfer != null
                && transfer.isAccept()
                && "2000".equals(transfer.getCode())) {
            return transfer.getDstPath();
        } else {
            return null;
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
