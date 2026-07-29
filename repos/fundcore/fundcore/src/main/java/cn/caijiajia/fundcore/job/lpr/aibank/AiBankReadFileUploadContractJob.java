package cn.caijiajia.fundcore.job.lpr.aibank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.GenerateImagesTransferNode;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.AibankContractUploadService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 读取文件进行文件上传
 *
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "aiBankReadFileUploadContractJob")
public class AiBankReadFileUploadContractJob extends FundcoreJobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private GenerateImagesTransferNode generateImagesTransferNode;

    @Autowired
    private FileTransferService fileTransferService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private AibankContractUploadService aibankContractUploadService;

    @Override
    protected void executeInternal(String externalData) {
        try {
            List<String> externalDataArr = Splitter.on(",").splitToList(externalData);

            // 文件类型，授信文件 还是借款文件
            String configKey = externalDataArr.get(0);

            String filePath = (String) configs.getBankProperties().get(configKey).get("filePath");
            String fileBizType = (String) configs.getBankProperties().get(configKey).get("fileBizType");
            String bizFlowKey = (String) configs.getBankProperties().get(configKey).get("bizFlowKey");
            List<String> imageFileTypes = Optional.ofNullable(configs.getBankProperties().get(configKey)).map(map -> map.get("imageFileTypes")).map(vaule -> (List<String>) vaule).orElseGet(ArrayList::new);
            boolean useOtherBizFlow = Optional.ofNullable(configs.getBankProperties().get(configKey)).map(map -> map.get("useOtherBizFlow")).map(value -> Boolean.parseBoolean(value.toString())).orElse(false);

            boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
            log.info("资方上传列表是否存在，文件{}, {}", filePath, isExist);
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);

            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            aiBankFileExcelList.stream().forEach(aiBankExcelPropertyIndexMode -> {
                // 根据不同文件类型，调用所属业务流
                try {
                    TimeUnit.SECONDS.sleep(3);
                } catch (InterruptedException e) {
                    log.warn("资方上传列表休眠异常", e);
                }
                if (imageFileTypes.contains(aiBankExcelPropertyIndexMode.getFileType())) {
                    uploadImageFile(aiBankExcelPropertyIndexMode.getOuterOrderId());
                } else {
                    if (BizSupportEnum.CREDIT.name().equals(fileBizType)) {
                        uploadContractFile(aiBankExcelPropertyIndexMode.getOuterOrderId(), fileBizType, bizFlowKey, false);
                    } else {
                        uploadContractFile(aiBankExcelPropertyIndexMode.getOuterOrderId(), fileBizType, bizFlowKey, useOtherBizFlow);
                    }
                }
            });
            log.info("资方文件上传完成，文件路径{}", filePath);
        } catch (Exception e) {
            log.warn("百信上传文件执行失败", e);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "文件执行失败");
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void uploadImageFile(String creditApplyNo) {
        try {
            CreditInfo creditInfo = this.creditInfoService.getCreditInfoByRsv1(creditApplyNo);
            HashMap<String, Object> extMap = Maps.newHashMap();
            extMap.put("fileNo", creditInfo.getRsv1());
            extMap.put("dateStr", getDateStr(creditInfo.getChannel(), BizSupportEnum.CREDIT.name(), creditInfo.getRsv1()));
            extMap.put("bizDate", getDateStr(creditInfo.getChannel(), BizSupportEnum.CREDIT.name(), creditInfo.getRsv1()));
            extMap.put("transSerial", creditInfo.getRsv1());
            FileTransferNode node = this.generateImagesTransferNode.generateImages(DbKeyThreadlocalStore.getBankThreadLocal(), creditInfo.getUid(), true, extMap);
            while (node != null) {
                FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
                if (result.getStatus() == StatusEnum.SUCCESS) {
                    log.info("aiBankReadFileUploadContractJob影像资料补传成功：{},{}", creditApplyNo, JSON.toJSONString(result));
                    node = node.getNext();
                } else {
                    log.info("aiBankReadFileUploadContractJob影像资料补传:文件传输失败,node:{}", JSONObject.toJSONString(node));
                    node = node.getNext();
                }
            }
        } catch (Exception e) {
            log.info("aiBankReadFileUploadContractJob影像资料补传:文件传输失败,applyNo:{}", creditApplyNo);
        }
    }

    private void uploadContractFile(String outerBizSerial, String bizType, String bizKey, boolean useOtherBizFlow) {
        try {
            LendForm lendForm = new LendForm();
            StageOrder stageOrder;
            CreditInfo creditInfo;

            QuotaHandleResult quotResult = QuotaHandleResult.builder().build();
            if (BizSupportEnum.CREDIT.name().equals(bizType)) {
                creditInfo = creditInfoService.getCreditInfoByRsv1(outerBizSerial);
                List<StageOrder> stageOrders = stageOrderService.queryStageOrderByUid(creditInfo.getUid());
                stageOrder = Optional.ofNullable(stageOrders).map(orders -> orders.get(0)).orElse(null);
            } else {
                stageOrder = stageOrderService.getStageOrderBizSerial(outerBizSerial);
                creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId()).build());
                quotResult.setStatus(StatusEnum.SUCCESS);
            }

            lendForm.setBank(Optional.ofNullable(stageOrder).map(StageOrder::getFund).orElse(DbKeyThreadlocalStore.getBankThreadLocal()));
            lendForm.setStageOrderNo(Optional.ofNullable(stageOrder).map(StageOrder::getStageOrderNo).orElse(null));
            lendForm.setAssetId(Optional.ofNullable(stageOrder).map(StageOrder::getAssetId).orElse(null));
            lendForm.setDebitCardNo(Optional.ofNullable(stageOrder).map(StageOrder::getLendCardNo).orElse(null));
            lendForm.setCreditCardNo(Optional.ofNullable(stageOrder).map(StageOrder::getLendCardNo).orElse(null));
            lendForm.setUid(Optional.ofNullable(stageOrder).map(StageOrder::getUid).orElse(null));
            lendForm.setBizSerial(Optional.ofNullable(stageOrder).map(StageOrder::getBizSerial).orElse(null));
            lendForm.setAmount(Optional.ofNullable(stageOrder).map(StageOrder::getAmount).orElse(null));
            lendForm.setTotalStage(Optional.ofNullable(stageOrder).map(StageOrder::getTotalStage).orElse(null));


            if (BankEnum.AIBANK.name().equals(DbKeyThreadlocalStore.getBankThreadLocal())) {
                Map<String, String> map = new HashMap<>();
                map.put("contributorTotilAlias", "中信百信银行股份有限公司");
                map.put("contributionProportion", "100");
                map.put("contributorTotilGuaranteeAlias", "中信百信银行股份有限公司");
                quotResult.setLendExtParam(map);
            }

            LendProcessParam lendProcess = LendProcessParam.builder()
                    .stageOrder(lendForm.getStageOrderNo())
                    .applyNo(Optional.ofNullable(stageOrder).map(StageOrder::getTransSerial).orElse(null))
                    .lendApplyTime(Optional.ofNullable(stageOrder).map(StageOrder::getBizDate).orElseGet(Date::new))
                    .lendResult(quotResult)
                    .creditApplyNo(Optional.ofNullable(creditInfo).map(CreditInfo::getCreditNo).orElse(null))
                    .build();

            LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).lendProcess(lendProcess).bank(DbKeyThreadlocalStore.getBankThreadLocal()).dataJson(new JSONObject()).bizSupport(BizSupportEnum.valueOf(bizType)).build();

            String uploadBizSerial = UUID.randomUUID().toString();
            log.info("aibank contract reUpload start, applyNo is {}, upload biz_serial is {}", outerBizSerial, uploadBizSerial);
            if (useOtherBizFlow) {
                aibankContractUploadService.generatedContractAndTransfer(stageOrder.getStageOrderNo());
            } else {
                bizFlowFactory.createBizFlow(bizKey, uploadBizSerial, Maps.newHashMap(), lendTransBo);
            }
        } catch (Exception e) {
            log.warn("aibank contract reUpload error, applyNo is {}", outerBizSerial, e);
        }
    }

    private String getDateStr(String bank, String bizType, String creditApplyNo) {
        Map<String, Map<String, SeqGenerateRule>> seqGenerateRules = configs.getFundcoreSeqGenerateRule();
        SeqGenerateRule generateRule = seqGenerateRules.get(bizType).get(bank);
        String delPrefix = creditApplyNo.substring(generateRule.getPrefix().length());
        return delPrefix.substring(0, 8);
    }

}
