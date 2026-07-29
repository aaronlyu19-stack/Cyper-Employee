package cn.caijiajia.fundcore.job.esign.xztrust;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;

import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author liuhai
 * @Date : 2024/1/31
 */
@Slf4j
@JobInfo(jobName = "xztrustV2ProofResultJob")
public class XztrustV2ProofResultJob extends JobExecutor {

    private static final String SETTLE_PROOF_PDF = "d.xztrustv2.settleProofPdf";

    private static final String COMPENSATION_PROOF_PDF = "d.xztrustv2.compensationProofPdf";

    private static final String SETTLE_RESULT_PATH = "Proof_XZTRUSTV2/settle/result/";

    private static final String COMPENSATION_RESULT_PATH = "Proof_XZTRUSTV2/compensation/result/";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    ProofApplyCertService proofApplyCertService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private CertDataInfoService certDataInfoService;
    @Autowired
    private Configs configs;


    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public JobResult execute(String externalData) {
        try {
            XztrustV2ProofResultDto xztrustV2ProofResultDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), XztrustV2ProofResultDto.class);
            log.info("XztrustV2ProofResultJob-externalData={}", JSONObject.toJSON(xztrustV2ProofResultDto));
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XZTRUSTV2.name());
            String fileName = null;
            String fileContent;
            String interFaceId = null;
            //1.根据传入的类型,日期,读到result文件
            if (CommonProofEnum.SETTLE == xztrustV2ProofResultDto.getCommonProofEnum()) {
                interFaceId = SETTLE_PROOF_PDF;
                if (xztrustV2ProofResultDto.getDate() != null) {
                    fileName = SETTLE_RESULT_PATH + xztrustV2ProofResultDto.getAssetId() + "_" + xztrustV2ProofResultDto.getDate();
                } else {
                    fileName = SETTLE_RESULT_PATH + xztrustV2ProofResultDto.getAssetId() + "_" + new SimpleDateFormat("yyyyMMdd").format(new Date());
                }
            }
            if (CommonProofEnum.COMPENSATION == xztrustV2ProofResultDto.getCommonProofEnum()) {
                interFaceId = COMPENSATION_PROOF_PDF;
                if (xztrustV2ProofResultDto.getDate() != null) {
                    fileName = COMPENSATION_RESULT_PATH + xztrustV2ProofResultDto.getAssetId() + "_" + xztrustV2ProofResultDto.getDate();
                } else {
                    fileName = COMPENSATION_RESULT_PATH + xztrustV2ProofResultDto.getAssetId() + "_" + new SimpleDateFormat("yyyyMMdd").format(new Date());
                }
            }
            //2.加载并解析文件
            fileContent = s3FileTransferService.downloadListFromS3(bucketName, fileName, "UTF-8");
            if (fileContent != null) {
                List<XztrustV2ProofResultSettleDto> xztrustV2ProofResultSettleDtos = parseFile(fileContent);
                for (XztrustV2ProofResultSettleDto xztrustV2ProofResultSettleDto : xztrustV2ProofResultSettleDtos) {
                    downAndUpdateCertDataInfo(xztrustV2ProofResultSettleDto, interFaceId,xztrustV2ProofResultDto.getCommonProofEnum());
                }
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请结果失败!", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public static List<XztrustV2ProofResultSettleDto> parseFile(String line) {
        List<XztrustV2ProofResultSettleDto> xztrustV2ProofResultSettleDtos = new ArrayList<>();
        String[] parts = line.split(CommonConstant.LINE_SEPERATOR);
        for (String part : parts) {
            String[] part1 = part.split(("\\|"));
            if (part1.length >= 5) { // 确保有足够的部分来创建
                XztrustV2ProofResultSettleDto xztrustV2ProofResultSettleDto = new XztrustV2ProofResultSettleDto(part1[0], part1[1], part1[2], part1[3], part1[4]);
                if ("01".equals(xztrustV2ProofResultSettleDto.getResult())) {
                    //只处理开具成功的
                    xztrustV2ProofResultSettleDtos.add(xztrustV2ProofResultSettleDto);
                }
            }
        }
        return xztrustV2ProofResultSettleDtos;
    }

    public void downAndUpdateCertDataInfo(XztrustV2ProofResultSettleDto xztrustV2ProofResultSettleDto, String interFaceId,CommonProofEnum commonProofEnum) {
        FileGwTransferReq settleProofPdf = new FileGwTransferReq();
        settleProofPdf.setInterfaceId(interFaceId);
        Map<String, Object> settleProofPdfMap = new HashMap();
        settleProofPdfMap.put("loanNo", xztrustV2ProofResultSettleDto.getLoanPactNo());
        //通过借据号拿到订单号
        StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(xztrustV2ProofResultSettleDto.getLoanPactNo());
        settleProofPdfMap.put("stageOrderNo", stageOrder.getStageOrderNo());
        settleProofPdfMap.put("proNo", configs.getFundAssetId().get(stageOrder.getAssetId()));
        settleProofPdf.setBizSerial(UuidUtils.getUuid());
        settleProofPdf.setExtField(settleProofPdfMap);
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(settleProofPdf);
        if (fileGwTransferResp != null && "2000".equals(fileGwTransferResp.getCode())) {
            String OssPath = fileGwTransferResp.getDstPath();
            //接着干活
            List<CertDataInfo> list = certDataInfoService.queryCertDataInfo(commonProofEnum.name(), stageOrder.getStageOrderNo());
            if (CollectionUtils.isNotEmpty(list)) {
                CertDataInfo certDataInfo = list.get(0);
                certDataInfo.setTargetOssIndex(OssPath);
                certDataInfo.setSourceOssIndex(OssPath);
                certDataInfo.setPullStatus("SUCCESS");
                certDataInfo.setUpdatedAt(new Date());
                certDataInfoService.update(certDataInfo);
            }
        }
    }

}
