package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;


/**
 * @author liuhai
 * @Date : 2024/4/11
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.SYKJBANK)
public class SykjbankProofService implements CommonProofIficateService{


    private static final String QINNO_LOGO_SUCCESS = "SUCCESS";


    private static final String LOAN_PROOF_PDF = "d.sykjbank.loanProof";

    private static final String SETTLE_PROOF_PDF = "d.sykjbank.settleProof";

    private static final String BUYBACK_PROOF_PDF = "d.sykjbank.buybackProof";

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonProofBizFlowService commonProofBizFlowService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    ProofApplyCertService proofApplyCertService;
    @Autowired
    private CertDealBaseService certDealBaseService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Override
    public void execute(CommonProofBankDto certificateDto) {
        certificateDto.getCommonProofEnums().forEach(
                v -> {
                    List<StageOrder> stageOrders = new ArrayList<>();
                    if (CollectionUtils.isNotEmpty(certificateDto.getOrderNos())) {
                        stageOrders.addAll(stageOrderService.listByOrderNo(certificateDto.getOrderNos()));
                    } else {
                        stageOrders.addAll(commonProofBizFlowService.listStageOrder(v, certificateDto));
                    }
                    handleStageOrder(stageOrders, v);
                }

        );
    }

    void handleStageOrder(List<StageOrder> stageOrders, CommonProofEnum commonProofEnum) {
        stageOrders.forEach(e->downLoanProofAndUpdateCertDataInfo(e,commonProofEnum));
    }


    void downLoanProofAndUpdateCertDataInfo(StageOrder stageOrder,CommonProofEnum commonProofEnum) {
        //下载放款凭证
        FileGwTransferReq settleProofPdf = new FileGwTransferReq();
        settleProofPdf.setInterfaceId(getInterFaceId(commonProofEnum));
        Map<String, Object> settleProofPdfMap = new HashMap();
        settleProofPdfMap.put("loanNo", stageOrder.getLoanReceiptNo());
        settleProofPdfMap.put("lendApplyNo" , stageOrder.getTransSerial());
        settleProofPdfMap.put("stageOrderNo", stageOrder.getStageOrderNo());
        settleProofPdfMap.put("settleDate", stageOrder.getSettleUpAt());
        settleProofPdfMap.put("bizDate", new SimpleDateFormat("yyyyMMdd").format(stageOrder.getBizDate()));
        settleProofPdf.setBizSerial(UuidUtils.getUuid());
        settleProofPdf.setExtField(settleProofPdfMap);
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(settleProofPdf);
        if ("2000".equals(fileGwTransferResp.getCode())) {
            //保存到表里
            initCertDataInfo(convertCertDataInfoBoByLoan(stageOrder, fileGwTransferResp.getDstPath(),commonProofEnum));
        }
    }

    void initCertDataInfo(CertDataInfoBo certData) {
        certDealBaseService.saveInitCertDataInfo(certData);
    }


    CertDataInfoBo convertCertDataInfoBoByLoan(StageOrder stageOrder, String filePath,CommonProofEnum commonProofEnum) {
        return CertDataInfoBo.builder()
                .certType(commonProofEnum.name())
                .uid(stageOrder.getUid())
                .bankFileDate(new SimpleDateFormat("yyyyMMdd").format(new Date()))
                .bucketName(bucketName)
                .targetOssIndex(filePath)
                .sourceOssIndex(filePath)
                .bankCode(stageOrder.getFund())
                .bankName("苏银凯基消金")
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(QINNO_LOGO_SUCCESS)
                .build();
    }


   String getInterFaceId(CommonProofEnum commonProofEnum){
       switch (commonProofEnum) {
           case LOAN:
               return LOAN_PROOF_PDF;
           case SETTLE:
               return SETTLE_PROOF_PDF;
           case COMPENSATION:
               return BUYBACK_PROOF_PDF;
           default:
               return null;
       }
   }
}
