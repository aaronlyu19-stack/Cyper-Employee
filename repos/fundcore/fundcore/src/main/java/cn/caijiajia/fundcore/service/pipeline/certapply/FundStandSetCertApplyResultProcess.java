package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.service.standcert.CertDataQueryService;
import cn.caijiajia.fundcore.service.standcert.FundStandCertService;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.Map;

/**
 * 凭证结果处理
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
public class FundStandSetCertApplyResultProcess extends AbstractStandCertApplyProcess {

    @Autowired
    ProofApplyCertService proofApplyCertService;
    @Autowired
    private CertDataRepository certDataRepository;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CertDataQueryService certDataQueryService;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private FundStandCertService fundStandCertService;

    /**
     * 处理凭证申请结果
     *
     * @param processContext 流程上下文对象
     * @param bo             凭证申请业务对象
     * @return
     */

    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        // 获取本次处理的凭证信息对象
        CertDataInfo certDataInfoBo = bo.getCertDataInfo();
        // 获取凭证结果
        CertApplyResult result = bo.getCertApplyResult();
        CertDataInfo latestCertDataInfo = certDataQueryService.getCertData(certDataInfoBo);
        // 如果表中数据已经成功
        if (latestCertDataInfo != null && CertPullStatus.SUCCESS.name().equals(latestCertDataInfo.getPullStatus())) {
            // 判断是否已经设置过路径，如果是则结束流程
            if (StringUtils.isNotBlank(latestCertDataInfo.getTargetOssIndex())) {
                return next();
            }
        }
        // 构建本次变更的凭证信息
        CertDataInfoBo certData = CertDataInfoBo.builder()
                .bankCode(bo.getBank())
                .orderNo(bo.getOrderNo())
                .pullStatus(result.getStatus().name())
                .sourceOssIndex(result.getPath())
                .bucketName(StringUtils.isNotBlank(result.getBucketName()) ? bo.getCertApplyResult().getBucketName() : bucketName)
                .build();
        //  已经获取到路径，设置目的路径
        if (StringUtils.isNotEmpty(bo.getCertApplyResult().getTargetPath())) {
            certData.setTargetOssIndex(result.getTargetPath());
        }
        // 设置流程中的异常信息
        if (StringUtils.isNotBlank(result.getRetMsg())) {
            certData.setRsv3(result.getRetMsg());
        }
        // 更新凭证信息
        certDataRepository.updateCertData(certData, certDataInfoBo.getId());

        //  已经取到路径，判断是否发送消息通知
        if (StringUtils.isNotEmpty(bo.getCertApplyResult().getTargetPath())) {
            sendSettleMsg(certData);
        }

        StageOrder stageOrder = bo.getStageOrder();
        // 使用统一的配置获取方法，支持 asset 维度降级到 fund 维度
        CertConfigBo certConfigBo = fundStandCertService.getCertConfig(
                bo.getApplyFundCertReq().getBank(),
                stageOrder.getAssetId(),
                bo.getApplyFundCertReq().getCertType()
        );

        // 凭证是否需要回灌协议系统，签章
        if (certConfigBo != null && certConfigBo.isCertNeedReCharge()) {
            OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
            if (jointLoanService.isJointLoan(orderExtendBo)) {
                jointLoanService.executeContractNotify(stageOrder, BizSupportEnum.LEND, "cert",
                        bo.getApplyFundCertReq().getCertType());
            }
        }

        return next();
    }

    private void sendSettleMsg(CertDataInfoBo certDataInfoBo) {
        try {
            if (!CertTypeEnum.SETTLE.name().equals(certDataInfoBo.getCertType())) {
                return;
            }
            Map<String, String> msg = new HashMap<>();
            msg.put("bank", certDataInfoBo.getBankCode());
            msg.put("orderNo", certDataInfoBo.getOrderNo());
            msg.put("s3Path", certDataInfoBo.getTargetOssIndex());
            msg.put("s3Bucket", bucketName);
            log.info("sendSettleCertSuccessMsg,{}", msg);
            dockingProducer.sendSettleCertSuccessMsg(msg);
        } catch (Exception e) {
            log.warn("sendSettleMsg,exception,{}", JSONObject.toJSONString(certDataInfoBo), e);
        }
    }

}
