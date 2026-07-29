package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferAssembleService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.*;

@Slf4j
@JobInfo(jobName = "commonContractOnlyUploadJob")
public class CommonContractOnlyUploadJob extends FundcoreJobExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private ObtainDataService obtainDataService;
    @Autowired
    private ESignTransferAssembleService eSignTransferAssembleService;
    @Autowired
    private FileTransferService fileTransferService;

    private static String biz_key_push ="fundcore_esign_push";
    private static String biz_key_upload ="fundcore_syxj_upload_image_esign";
    private static String bizSupport ="LEND";
    private static String esignPush ="PUSH";

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            log.warn("commonContractOnlyUploadJob-param参数为空");
            return;
        }
        /**
         * paramList 参数下标 0:可以为空，指业务类型（LEND或其他，如果不是LEND，认为是订单） 1：如果不是PUSH，则指订单 2:读取OSS文件
         * LEND,PUSH,CH001 或者 LEND,CH001 或者 CH001
         * 如果是文件，需要拼接，再原来基础上LEND,PUSH,OSS 或 LEND,,OSS,文件路径 或者,,OSS,文件路径
         */
        List<String> inputParamList = Splitter.on(",").splitToList(externalData);
        List<String> paramList = new ArrayList<>(inputParamList);
        if (paramList.size() > 2 && "OSS".equals(paramList.get(2))) {
            paramList.addAll(readOssFile(paramList.get(3)));
        }

        List<StageOrder> stageOrderList = stageOrderService.queryOrders(paramList);
        if(CollectionUtils.isEmpty(stageOrderList)){
            log.warn("commonContractOnlyUploadJob-param订单号获取失败,{}",externalData);
            return;
        }
        if(bizSupport.equals(paramList.get(0))){
            stageOrderList  = stageOrderList.stream().filter(o-> Lists.newArrayList(LENDING.name(), PAY_OFF.name()).contains(o.getFundStatus())).collect(Collectors.toList());
        }else{
            stageOrderList  = stageOrderList.stream().filter(o-> Lists.newArrayList(LENDING.name(), PAY_OFF.name(), FAILED.name()).contains(o.getFundStatus())).collect(Collectors.toList());
        }
        if(CollectionUtils.isEmpty(stageOrderList)){
            log.warn("commonContractOnlyUploadJob-param无放款成功订单,{}",externalData);
            return;
        }
        log.info("commonContractOnlyUploadJob-param订单信息,{}",externalData);
        for (StageOrder stageOrder : stageOrderList) {
            try {
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId()).build());
                LendForm lendForm = new LendForm();
                lendForm.setBank(stageOrder.getFund());
                lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
                lendForm.setAssetId(stageOrder.getAssetId());
                lendForm.setDebitCardNo(stageOrder.getLendCardNo());
                lendForm.setCreditCardNo(stageOrder.getLendCardNo());
                lendForm.setUid(stageOrder.getUid());
                lendForm.setBizSerial(stageOrder.getBizSerial());

                UserApplyInfoResp userApplyInfoResp = obtainDataService.getUserInfo(lendForm.getUid());
                if (userApplyInfoResp != null) {
                    lendForm.setIdNo(userApplyInfoResp.getIdentificationNo());
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("userApplyInfoResp", JSONObject.toJSONString(userApplyInfoResp));
                jsonObject.put("creditApplyNo", creditInfo.getRsv1());

                LendProcessParam lendProcess = LendProcessParam.builder()
                        .stageOrder(lendForm.getStageOrderNo())
                        .applyNo(stageOrder.getTransSerial())
                        .creditApplyNo(creditInfo == null ? null : creditInfo.getRsv1())
                        .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS).loanNo(stageOrder.getLoanReceiptNo())
                                .applyNo(stageOrder.getTransSerial())
                                .actualLendDt(stageOrder.getBizDate()).contractNo(stageOrder.getStageOrderNo()).build())
                        .build();

                if("SYXJ".equals(stageOrder.getFund()) && stageOrder.getTransSerial()!=null){
                    lendProcess.setApplyNo(stageOrder.getTransSerial());
                }

                LendTransBo lendTransBo = LendTransBo.builder()
                        .lendForm(lendForm)
                        .lendProcess(lendProcess)
                        .bank(stageOrder.getFund())
                        .dataJson(jsonObject)
                        .bizSupport(BizSupportEnum.valueOf(paramList.get(0)))// LEND/CREDIT
                        .fixEsignFlag(true)
                        .guaranteeModel(stageOrder.getGuaranteeModel())
                        .build();

                log.info("commonContractOnlyUploadJob-param订单信息,{}",JSONObject.toJSONString(lendTransBo));

                // 拼参数，发消息
                if(esignPush.equals(paramList.get(1))){
                    log.info("commonContractOnlyUploadJob-协议资料发送esign消息：{},{}", stageOrder.getStageOrderNo(), JSON.toJSONString(lendTransBo));
                    bizFlowFactory.createBizFlow(biz_key_push,
                            stageOrder.getStageOrderNo() +"_"+"pu"+ "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);
                }

                FileTransferNode transferNode = eSignTransferAssembleService.transfer(lendTransBo, null);
                while (transferNode != null) {
                    FileTransferResultBo result = fileTransferService.executeFileTransfer(transferNode);
                    if (result.getStatus() == StatusEnum.SUCCESS) {
                        log.info("commonContractOnlyUploadJob-协议资料补传成功：{},{}", stageOrder.getStageOrderNo(), JSON.toJSONString(result));
                        transferNode = transferNode.getNext();
                    } else {
                        log.info("commonContractOnlyUploadJob-协议资料补传:文件传输失败,node:{}", JSONObject.toJSONString(result));
                        transferNode = transferNode.getNext();
                    }
                }
                log.info("commonContractOnlyUploadJob-param-end信息,{}", stageOrder.getStageOrderNo(), JSONObject.toJSONString(transferNode));
            }catch(Exception e){
                log.warn("commonContractOnlyUploadJob-协议补传异常,{}",stageOrder.getStageOrderNo(),e);
            }
        }
    }

    private List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件{}, {}", filePath, isExist);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);

            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            return aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
