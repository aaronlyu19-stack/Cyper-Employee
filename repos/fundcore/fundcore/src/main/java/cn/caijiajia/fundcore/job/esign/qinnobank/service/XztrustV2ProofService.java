package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum.*;

/**
 * @author liuhai
 * @Date : 2024/1/30
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.XZTRUSTV2)
public class XztrustV2ProofService implements CommonProofIficateService {

    public static final String FIELD_SEPERATOR = "|";

    private static final String QINNO_LOGO_SUCCESS = "SUCCESS";

    private static final String QINNO_LOGO_PROCESS = "PROCESS";

    private static final String SETTLE_PATH = "Proof_XZTRUSTV2/settle/apply/%s";

    private static final String COMPENSATORY_PATH = "Proof_XZTRUSTV2/compensation/apply/%s";

    private static final String LOAN_PROOF_PDF = "d.xztrustv2.loanProof";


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


    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;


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
                    handleStageOrder(stageOrders, v,certificateDto);
                }

        );
    }

    void handleStageOrder(List<StageOrder> stageOrders, CommonProofEnum commonProofEnum,CommonProofBankDto certificateDto) {
        if (LOAN == commonProofEnum) {
            stageOrders.forEach(this::downLoanProofAndUpdateCertDataInfo);
            return;
        }
        AtomicInteger count= new AtomicInteger();
        AtomicReference<Integer> sumAmount= new AtomicReference<>(0);
        //生成结清证明文件
        String filePath ="" ;
        StringBuilder sb = new StringBuilder();
        StringBuilder finalSb = new StringBuilder();
        if (SETTLE == commonProofEnum || COMPENSATION == commonProofEnum) {
            stageOrders.forEach(v -> {
                if (commonProofBizFlowService.isOrderStatus(v, commonProofEnum.name())) {
                    initCertDataInfo(convertCertDataInfoBo(v, commonProofEnum));
                    String proJNo=configs.getFundAssetId().get(v.getAssetId());
                    sb.append(proJNo).append(FIELD_SEPERATOR);
                    sb.append(v.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                    sb.append(v.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                    List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(v.getStageOrderNo());
                    if (CollectionUtils.isEmpty(stagePlanList)) {
                        throw new RuntimeException("分期计划查询异常,订单为" + v.getStageOrderNo());
                    }
                    if (COMPENSATION == commonProofEnum) {
                        //过滤出代偿的期次
                        stagePlanList = stagePlanList.stream().filter(sp->Boolean.TRUE.equals(sp.getIsMargin())).collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(stagePlanList)) {
                            throw new RuntimeException("西藏V2过滤代偿期次异常,订单为" + v.getStageOrderNo());
                        }
                    }
                    int principalSum = stagePlanList.stream().mapToInt(StagePlan::getPrincipal).sum();
//                    int interest = stagePlanList.stream().mapToInt(StagePlan::getInterest).sum();
                    //实还总
                    int actualAmountSum=stagePlanList.stream().mapToInt(StagePlan::getActualAmount).sum();
                    String principalSumString = new BigDecimal(Integer.toString(principalSum)).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
                    //实还总金额-实还总本金
                    String interestString=new BigDecimal(actualAmountSum-principalSum).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
//                    String interestString = new BigDecimal(Integer.toString(interest)).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
                    String totalAmountString = new BigDecimal(actualAmountSum).divide(new BigDecimal(100),2,RoundingMode.HALF_UP).toString();
                    sb.append(totalAmountString).append(FIELD_SEPERATOR); //实还总
                    sb.append(principalSumString).append(FIELD_SEPERATOR);//实还本
                    sb.append(interestString).append(FIELD_SEPERATOR);//实还利息
                    sb.append(0).append(FIELD_SEPERATOR);//实还罚息
                    sb.append(0);//实还违约金
                    //换行符号
                    sb.append(CommonConstant.LINE_SEPERATOR);
                    count.getAndIncrement();
                    sumAmount.set(sumAmount.get() + actualAmountSum);
                }
            });

            //文件组装完毕,开始上传
            filePath = String.format(SETTLE == commonProofEnum ? SETTLE_PATH : COMPENSATORY_PATH, certificateDto.getAssetId() + "_" + DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));

        }
        //需要拼接总文件头部
        finalSb.append(count).append("|").append(new BigDecimal(sumAmount.get()).divide(new BigDecimal(100),2,RoundingMode.HALF_UP)).append(CommonConstant.LINE_SEPERATOR).append(sb);
        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, finalSb.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }


    }


    void initCertDataInfo(CertDataInfoBo certData) {
        certDealBaseService.saveInitCertDataInfo(certData);
    }

    CertDataInfoBo convertCertDataInfoBo(StageOrder stageOrder, CommonProofEnum commonProofEnum) {
        return CertDataInfoBo.builder()
                .certType(commonProofEnum.name())
                .uid(stageOrder.getUid())
                .bankFileDate(new SimpleDateFormat("yyyyMMdd").format(new Date()))
                .bucketName(bucketName)
                .bankCode(stageOrder.getFund())
                .bankName("西藏信托V2")
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(QINNO_LOGO_PROCESS)
                .build();
    }

    CertDataInfoBo convertCertDataInfoBoByLoan(StageOrder stageOrder, String filePath) {
        return CertDataInfoBo.builder()
                .certType(LOAN.name())
                .uid(stageOrder.getUid())
                .bankFileDate(new SimpleDateFormat("yyyyMMdd").format(new Date()))
                .bucketName(bucketName)
                .targetOssIndex(filePath)
                .sourceOssIndex(filePath)
                .bankCode(stageOrder.getFund())
                .bankName("西藏信托V2")
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(QINNO_LOGO_SUCCESS)
                .build();
    }

    void downLoanProofAndUpdateCertDataInfo(StageOrder stageOrder) {
        //下载放款凭证
        FileGwTransferReq settleProofPdf = new FileGwTransferReq();
        settleProofPdf.setInterfaceId(LOAN_PROOF_PDF);
        Map<String, Object> settleProofPdfMap = new HashMap();
        settleProofPdfMap.put("loanNo", stageOrder.getLoanReceiptNo());
        settleProofPdfMap.put("stageOrderNo", stageOrder.getStageOrderNo());
        //项目编号配置化
        settleProofPdfMap.put("proNo", configs.getFundAssetId().get(stageOrder.getAssetId()));
        settleProofPdf.setBizSerial(UuidUtils.getUuid());
        settleProofPdf.setExtField(settleProofPdfMap);
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(settleProofPdf);
        if ("2000".equals(fileGwTransferResp.getCode())) {
            //保存到表里
            initCertDataInfo(convertCertDataInfoBoByLoan(stageOrder, fileGwTransferResp.getDstPath()));
        }
    }
}
