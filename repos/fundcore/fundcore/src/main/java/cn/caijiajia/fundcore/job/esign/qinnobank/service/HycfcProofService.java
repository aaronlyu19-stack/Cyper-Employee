package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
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

import static cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum.LOAN;

/**
 * @author liuhai
 * @Date : 2024/3/14
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.HYCFC)
public class HycfcProofService implements CommonProofIficateService {

    public static final String FIELD_SEPERATOR = "|";

    private static final String QINNO_LOGO_SUCCESS = "SUCCESS";

    private static final String QINNO_LOGO_PROCESS = "PROCESS";

    private static final String SETTLE_PATH = "Proof_XZTRUSTV2/settle/apply/%s";

    private static final String COMPENSATORY_PATH = "Proof_XZTRUSTV2/compensation/apply/%s";

    private static final String LOAN_PROOF_PDF = "d.hycfc.loanProof";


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
    @Autowired
    private CertDataInfoService certDataInfoService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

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
                    handleStageOrder(stageOrders, v, certificateDto);
                }

        );
    }

    /**
     * 处理订单
     * sea
     */
    void handleStageOrder(List<StageOrder> stageOrders, CommonProofEnum commonProofEnum, CommonProofBankDto certificateDto) {
        //放款的话直接拉取并落表
        if (LOAN == commonProofEnum) {
            stageOrders.forEach(this::downLoanProofAndUpdateCertDataInfo);
            return;
        }
        //结清和代偿走申请
        commonProofBizFlowService.handApplyProofFlow(stageOrders, commonProofEnum, certificateDto);
    }


    /**
     * 下载并且更新落表
     * sea
     */
    void downLoanProofAndUpdateCertDataInfo(StageOrder stageOrder) {
        //下载放款凭证
        FileGwTransferReq settleProofPdf = new FileGwTransferReq();
        settleProofPdf.setInterfaceId(LOAN_PROOF_PDF);
        Map<String, Object> settleProofPdfMap = new HashMap();
        settleProofPdfMap.put("loanNo", stageOrder.getLoanReceiptNo());
        settleProofPdfMap.put("lendApplyNo" , stageOrder.getTransSerial());
        settleProofPdfMap.put("stageOrderNo", stageOrder.getStageOrderNo());
        settleProofPdfMap.put("bizDate", new SimpleDateFormat("yyyyMMdd").format(stageOrder.getBizDate()));
        settleProofPdf.setBizSerial(UuidUtils.getUuid());
        settleProofPdf.setExtField(settleProofPdfMap);
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(settleProofPdf);
        if ("2000".equals(fileGwTransferResp.getCode())) {
            //保存到表里
            initCertDataInfo(convertCertDataInfoBoByLoan(stageOrder, fileGwTransferResp.getDstPath()));
        }
    }

    /**
     * 保存到表中
     * sea
     */
    void initCertDataInfo(CertDataInfoBo certData) {
        certDealBaseService.saveInitCertDataInfo(certData);
    }


    /**
     * 构建落表信息
     * sea
     */
    CertDataInfoBo convertCertDataInfoBoByLoan(StageOrder stageOrder, String filePath) {
        return CertDataInfoBo.builder()
                .certType(LOAN.name())
                .uid(stageOrder.getUid())
                .bankFileDate(new SimpleDateFormat("yyyyMMdd").format(new Date()))
                .bucketName(bucketName)
                .targetOssIndex(filePath)
                .sourceOssIndex(filePath)
                .bankCode(stageOrder.getFund())
                .bankName("杭银消金")
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(QINNO_LOGO_SUCCESS)
                .build();
    }
}

