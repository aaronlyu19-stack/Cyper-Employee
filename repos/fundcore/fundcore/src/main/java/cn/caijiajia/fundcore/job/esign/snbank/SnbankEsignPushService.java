package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.util.*;
import java.util.zip.ZipOutputStream;

import static cn.caijiajia.fundcore.service.fundcore.contract.fix.FixContractByDpService.BIGDATA_FLAG;

/**
 * 苏宁个人贷款委托担保合同批量上传
 * @author bazhandao
 * @date 2023-12-14
 */
@Slf4j
@Service
public class SnbankEsignPushService {

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private StageOrderMapper stageOrderMapper;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Resource
    private Configs configs;

    private static final String INTERFACEID = "u.snbank.lend.file";

    //上传空压缩包
    private static final String INTERFACEID_EMPTY = "u.snbank.lend.file.empty";

    /**
     * 生成需要上传的协议
     * @autor bazhandao
     * @date 2023-12-14
     * @param bank
     * @param startDt
     */
    public void generateFile(String bank, Date startDt) {
        // 1. 先查订单
        List<StageOrder> stageOrders = queryOrderSuccessList(bank, startDt);
        if (stageOrders == null || stageOrders.isEmpty()) {
            log.warn("{}无放款成功订单", startDt);
            uploadEmptyFile();
            return;
        }
        // 2. 获取需要上传的协议配置模板编码：fundcore_bank_assetid -> SNBANK_esignPush2BankTemplateCodes
        List<String> templateCodes = configs.getBankAssetidList().get(bank + "_esignPush2BankTemplateCodes");
        if (CollectionUtils.isEmpty(templateCodes)) {
            log.warn("苏宁上传协议,个人担保合同，未配置需要上传的模板，不上传，请检查配置中心配置：fundcore_bank_assetid -> SNBANK_esignPush2BankTemplateCodes");
            return;
        }
        // 4. 查寻合同
        List<ContractLog> allContractLogs = new ArrayList<>();
        for (StageOrder stageOrder : stageOrders) {
            String stageOrderNo = stageOrder.getStageOrderNo();
            List<ContractLog> contractLogs = contractLogService.queryContractLogs(stageOrderNo, templateCodes);
            allContractLogs.addAll(contractLogs);
        }
        if (CollectionUtils.isEmpty(allContractLogs)) {
            log.warn("苏宁上传协议,协议列表为空，不上传");
            return;
        }
        // 5. 构建filegw请求体，同步调用filegw结果返回
        log.info("苏宁上传协议数量 = {}", allContractLogs.size());
        FileGwTransferReq fileGwTransferReq = buildFileGwTransferReq(allContractLogs);
        fileGwTransferReq.getExtField().put("bizDate", DateUtils.dateToString(startDt, "yyyyMMdd"));
        fileGwTransferReq.getExtField().put("execDate", DateUtils.dateToString(DateUtils.addDay(startDt, 1), "yyyyMMdd"));
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(fileGwTransferReq);
        if (fileGwTransferResp != null && fileGwTransferResp.isAccept() && "2000".equals(fileGwTransferResp.getCode())) {
            log.info("苏宁银行上传协议正常结束");
        } else {
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }

    /**
     * 创建空zip文件
     * @throws Exception
     */
    public static File createNewzip(String folderPath, String fileName) throws Exception {
        ZipOutputStream zoutput = null;
        try {
            File folder = new File(folderPath);
            File file = new File(folderPath, fileName);
            if (!folder.exists()) {
                folder.mkdir();
            }
            file.createNewFile();
            FileOutputStream fOutputStream = new FileOutputStream(file);
            zoutput = new ZipOutputStream(fOutputStream);
            return file;
        } catch (Exception e) {
            log.warn("苏宁银行创建zip文件失败");
            e.printStackTrace();
        } finally {
            zoutput.closeEntry();
            zoutput.close();
        }
        return null;
    }

    private void uploadEmptyFile() {
        String fileFolder = "temp";
        String fileName = "SHXX0001_100217.zip";

        File file = null;
        boolean uploadResult = true;
        try {
            file = createNewzip(fileFolder, fileName);
            Boolean objectExist = s3Service.doesObjectExist(bucketName, fileFolder, fileName);
            log.info("s3文件是否存在：{}", objectExist);
            if (!objectExist) {
                uploadResult = s3Service.uploadFile(bucketName, fileFolder, file);
            }
            if (!uploadResult) {
                log.warn("上传文件至oss失败");
                return;
            }
            FileGwTransferReq build = FileGwTransferReq.builder()
                    .bizSerial(UUID.randomUUID().toString())
                    .interfaceId(INTERFACEID_EMPTY)
                    .subFileTransferReqs(Lists.newArrayList(SubFileTransferReq.builder()
                            .s3Bucket(bucketName)
                            .srcFileId(fileFolder + File.separator + fileName)
                            .dstFileName(fileName)
                            .build()))
                    .extField(null)
                    .build();

            FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(build);
            if (fileGwTransferResp != null && fileGwTransferResp.isAccept() && "2000".equals(fileGwTransferResp.getCode())) {
                log.info("苏宁银行上传协议正常结束");
            } else {
                throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
            }

        } catch (Exception e) {
            log.warn("苏宁银行上传空文件到oss失败", e);
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "苏宁银行上传空文件到oss失败");
        } finally {
            FileUtil.del(file);
        }
    }

    /**
     * 根据协议上传请求体
     * @author bazhandao
     * @date 2023-12-14
     * @param allContractLogs
     * @return
     */
    private FileGwTransferReq buildFileGwTransferReq(List<ContractLog> allContractLogs) {
        List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();

        for (ContractLog contractLog : allContractLogs) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(contractLog.getContractSerial());
            if (Objects.isNull(order) || !StringUtils.equals(contractLog.getState(), "SUCCESS")) {
                continue;
            }
            SubFileTransferReq subReq = subFileTransferReq(
                    contractLog.getS3Bucket(),
                    contractLog.getS3Path(),
                    "RD" + order.getTransSerial() + ".pdf",
                    contractLog.getContractSerial());
            subFileTransferReqs.add(subReq);
        }
        HashMap<String, Object> extFields = Maps.newHashMap();

        return FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(INTERFACEID)
                .subFileTransferReqs(subFileTransferReqs)
                .extField(extFields)
                .build();
    }

    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }

    List<StageOrder> queryOrderSuccessList(String bank, Date date) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andFundEqualTo(bank)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(date);

        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return null;
        }
        return stageOrders;
    }

    public void pushGuaranteeContractByOssPath(String bank, JSONObject jsonObject) {
        String ossPath = jsonObject.getString("ossPath");
        String ossBucket = jsonObject.getString("ossBucket");
        Integer batchSize = jsonObject.getInteger("batchSize");

        // readOssData方法中已经处理了AliyunVaultContext的设置和清理，这里不需要重复处理
        pushGuaranteeContractByOssBatch(bank, ossBucket, ossPath, batchSize);
    }

    /**
     * 从OSS文件批量读取订单号并上传担保合同
     * @param bank 资方
     * @param ossBucket OSS bucket名称
     * @param ossPath OSS文件路径
     * @param batchSize 分批查询大小，为空时默认500
     */
    public void pushGuaranteeContractByOssBatch(String bank, String ossBucket, String ossPath, Integer batchSize) {
        // 分批查询大小，避免SQL in条件过多和内存溢出
        final int batchQuerySize = batchSize != null && batchSize > 0 ? batchSize : 1000;
        final List<String> batchOrderNos = new ArrayList<>(batchQuerySize);
        final List<ContractLog> allContractLogs = new ArrayList<>();
        java.util.concurrent.atomic.AtomicInteger totalOrderCount = new java.util.concurrent.atomic.AtomicInteger(0);

        // 1. 获取需要上传的协议配置模板编码
        List<String> templateCodes = configs.getBankAssetidList().get(bank + "_esignPush2BankTemplateCodes");

        // 2. 从OSS读取订单号，分批查询，汇总所有合同日志
        readOssData(ossBucket, ossPath, (line) -> {
            batchOrderNos.add(line.trim());
            totalOrderCount.incrementAndGet();

            // 达到批次大小，执行查询
            if (batchOrderNos.size() >= batchQuerySize) {
                List<ContractLog> batchContractLogs = queryContractLogsByOrderNos(bank, new ArrayList<>(batchOrderNos), templateCodes);
                if (CollectionUtils.isNotEmpty(batchContractLogs)) {
                    allContractLogs.addAll(batchContractLogs);
                }
                batchOrderNos.clear();
                log.info("已处理订单数:{}, 已汇总合同数:{}", totalOrderCount.get(), allContractLogs.size());
            }
        });

        // 3. 处理剩余的订单
        if (!batchOrderNos.isEmpty()) {
            List<ContractLog> batchContractLogs = queryContractLogsByOrderNos(bank, batchOrderNos, templateCodes);
            if (CollectionUtils.isNotEmpty(batchContractLogs)) {
                allContractLogs.addAll(batchContractLogs);
            }
        }

        log.info("订单读取完成, 总订单数:{}, 汇总合同数:{}", totalOrderCount.get(), allContractLogs.size());

        if (CollectionUtils.isEmpty(allContractLogs)) {
            log.warn("苏宁上传协议,协议列表为空，不上传");
            return;
        }

        // 4. 一次性上传所有合同
        log.info("开始上传协议, 协议数量:{}", allContractLogs.size());
        Date now = new Date();
        FileGwTransferReq fileGwTransferReq = buildFileGwTransferReq(allContractLogs);
        fileGwTransferReq.getExtField().put("bizDate", DateUtils.dateToString(now, "yyyyMMdd"));
        fileGwTransferReq.getExtField().put("execDate", DateUtils.dateToString(DateUtils.addDay(now, 1), "yyyyMMdd"));

        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(fileGwTransferReq);
        if (fileGwTransferResp != null && fileGwTransferResp.isAccept() && "2000".equals(fileGwTransferResp.getCode())) {
            log.info("苏宁银行批量上传协议正常结束, 总订单数:{}, 上传协议数:{}", totalOrderCount.get(), allContractLogs.size());
        } else {
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, ErrorResponse.CONTRACT_UPLOAD_ERR_MSG);
        }
    }

    /**
     * 根据订单号列表批量查询合同日志
     * @param bank 资方
     * @param orderNos 订单号列表
     * @param templateCodes 模板编码列表
     * @return 合同日志列表
     */
    private List<ContractLog> queryContractLogsByOrderNos(String bank, List<String> orderNos, List<String> templateCodes) {
        if (CollectionUtils.isEmpty(orderNos)) {
            return Collections.emptyList();
        }

        // 1. 批量查询订单
        List<StageOrder> stageOrders = queryOrdersByOrderNos(bank, orderNos);
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.warn("根据订单号查询订单为空, bank:{}, orderNos size:{}", bank, orderNos.size());
            return Collections.emptyList();
        }

        // 2. 查询合同日志
        List<ContractLog> contractLogs = new ArrayList<>();
        for (StageOrder stageOrder : stageOrders) {
            String stageOrderNo = stageOrder.getStageOrderNo();
            List<ContractLog> logs = contractLogService.queryContractLogs(stageOrderNo, templateCodes);
            if (CollectionUtils.isNotEmpty(logs)) {
                contractLogs.addAll(logs);
            }
        }

        return contractLogs;
    }

    /**
     * 根据订单号列表批量查询订单
     * @param bank 资方
     * @param orderNos 订单号列表
     * @return 订单列表
     */
    private List<StageOrder> queryOrdersByOrderNos(String bank, List<String> orderNos) {
        if (CollectionUtils.isEmpty(orderNos)) {
            return Collections.emptyList();
        }

        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andFundEqualTo(bank)
                .andStageOrderNoIn(orderNos);

        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
        if (CollectionUtils.isEmpty(stageOrders)) {
            return Collections.emptyList();
        }

        return stageOrders;
    }

    /**
     * 从OSS读取文件数据，逐行处理
     * @param ossBucket OSS bucket名称
     * @param ossPath OSS文件路径前缀
     * @param consumer 行数据处理函数
     */
    private void readOssData(String ossBucket, String ossPath, java.util.function.Consumer<String> consumer) {
        try {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }

            cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest objectsRequest =
                    new cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest();
            objectsRequest.setBucketName(ossBucket);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);

            cn.caijiajia.cloud.service.oss.api.model.ObjectListing listing = s3Service.listObjects(objectsRequest);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("OSS文件列表为空, ossBucket:{}, ossPath:{}", ossBucket, ossPath);
                return;
            }

            java.util.concurrent.atomic.AtomicInteger atomicInteger = new java.util.concurrent.atomic.AtomicInteger();
            for (cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("读取OSS文件, bucket:{}, key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    try (java.io.InputStream in = s3Service.downloadFile(ossBucket, ossObjectSummary.getKey());
                         java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(in))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (StringUtils.isNotBlank(line)) {
                                consumer.accept(line);
                                atomicInteger.incrementAndGet();
                            }
                        }
                    } catch (Exception e) {
                        log.warn("下载OSS文件异常, ossBucket:{}, key:{}", ossBucket, ossObjectSummary.getKey(), e);
                        throw new RuntimeException("下载OSS文件异常");
                    }
                } catch (Exception e) {
                    log.warn("处理OSS文件异常", e);
                }
            }

            log.info("从OSS读取完成, 总行数:{}", atomicInteger.get());
        } catch (Exception e) {
            log.warn("从OSS读取文件异常, ossBucket:{}, ossPath:{}", ossBucket, ossPath, e);
            throw new CjjServerException(ErrorResponse.UNKNOWN_ERROR_CODE, "从OSS读取文件异常");
        } finally {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }
    }
}
