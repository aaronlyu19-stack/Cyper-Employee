package cn.caijiajia.fundcore.job.esign.lanzhoubank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.ContractLogMapper;
import cn.caijiajia.fundcore.mapper.ContractSignLogMapper;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.BatchHandleTaskService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FileUtil;
import cn.caijiajia.fundcore.util.ThreadLocalUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.amazonaws.util.StringInputStream;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class LanzhoubankEsignPushService extends BatchHandleTaskService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private ContractLogMapper contractLogMapper;
    @Autowired
    private ContractSignLogMapper contractSignLogMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CommonConfigs commonConfigs;


    private static final String BASEPATH = System.getProperty("user.dir");

    private static final int defaultBatchSize = 30;

    private static final String SYMBOL = "/";

    //临时文件夹目录
    private static final String TEMPFOLDER = "temp_lanzhoubank";

    private static AtomicInteger batchSize = new AtomicInteger(0);

    /**
     * 上传目录日期，用于补历史订单时指定上传到哪个日期目录
     * 为空时使用查询日期（原有逻辑）
     */
    private static final ThreadLocal<String> UPLOAD_DATE_THREAD_LOCAL = new ThreadLocal<>();

    public static void setUploadDate(String uploadDate) {
        UPLOAD_DATE_THREAD_LOCAL.set(uploadDate);
    }

    public static String getUploadDate() {
        return UPLOAD_DATE_THREAD_LOCAL.get();
    }

    public static void clearUploadDate() {
        UPLOAD_DATE_THREAD_LOCAL.remove();
    }

    @Override
    public Integer getCount(Date date) {
        StageOrderExample stageOrderExample = listAllLendSuccessStageorderExample(DbKeyThreadlocalStore.getBankThreadLocal(), date);
        int count = stageOrderMapper.countByExample(stageOrderExample);
        //如果当天不存在订单,则直接上传空zip文件
        if (count == 0) {
            String uploadDate = getUploadDate();
            if (StringUtils.isNotBlank(uploadDate)) {
                createAndUploadEmptyZip(DateUtils.stringToDate(uploadDate, DateStyle.YYYYMMDD));
            } else {
                createAndUploadEmptyZip(date);
            }
        }

        double size = (double) count / limit();
        ThreadLocalUtils.setProperties((int) Math.ceil(size) + "");
        return count;
    }

    @Override
    public Integer limit() {
        Map<String, Object> bankProperties = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (MapUtils.isNotEmpty(bankProperties)) {
            if (Objects.isNull(bankProperties.get("batchSize"))) {
                return defaultBatchSize;
            }
            return Integer.parseInt(bankProperties.get("batchSize").toString());
        }
        return defaultBatchSize;
    }

    @Override
    public void handle(Date startDt, Integer begin, Integer limit) {

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        //查询前一日所有放款成功的订单【分页查询】
        StageOrderExample stageOrderExample = listAllLendSuccessStageorderExample(bank, startDt);
        stageOrderExample.setOrderByClause(("id limit " + begin + "," + limit));
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(stageOrderExample);

        if (CollectionUtils.isEmpty(stageOrderList)) {
            return;
        }

        //创建目录并压缩上传，优先使用指定的上传日期
        String uploadDate = getUploadDate();
        String date = StringUtils.isNotBlank(uploadDate) ? uploadDate : DateUtils.dateToString(startDt, DateStyle.YYYYMMDD);

        mkdirAndZipAndUpload(date, stageOrderList);
    }

    /**
     * 目录层级：
     * YYYYMMDD
     * 借据号/借据号_shenfenxinxi/
     * id_positive_photo.jpg、id_back_photo.jpg
     * 借据号/借据号_xieyi/
     * withhold_author.pdf、electronic_contract.pdf
     *
     * @param date           日期
     * @param stageOrderList 订单列表
     */
    private void mkdirAndZipAndUpload(String date, List<StageOrder> stageOrderList) {
        for (StageOrder stageOrder : stageOrderList) {
            //下载影像文件保存本地临时目录
            downloadImageFileAndSaveLocal(stageOrder, date);

            //下载协议文件保存本地临时目录
            downloadContractFileAndSaveLocal(stageOrder, date);
        }

        File zipFile = new File(BASEPATH + SYMBOL + date + "-" + batchSize.incrementAndGet() + ".zip");
        try (FileOutputStream fos1 = new FileOutputStream(zipFile)) {
            //压缩zip
            FileUtil.toZip(BASEPATH + SYMBOL + date, fos1, true);
            //上传zip到oss
            boolean uploadResult = s3Service.uploadFile(bucketName, TEMPFOLDER, zipFile);

            if (BooleanUtils.isFalse(uploadResult)) {
                log.warn("兰州银行贷款影像文件上传OSS失败");
                throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "兰州银行贷款影像文件上传OSS失败");
            }
            filegwTransferFromOss2Fund(TEMPFOLDER, zipFile.getName(), date);

            //如果已经是最后一个zip包，则创建ok文件上传
            if (Integer.parseInt(ThreadLocalUtils.getProperties()) == batchSize.get()) {
                createOkFileAndUpload(date, batchSize.get());
            }
        } catch (Exception e) {
            log.warn("兰州银行贷款影像文件异常");
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "兰州银行贷款影像文件异常");
        } finally {
            s3Service.delete(bucketName, TEMPFOLDER + SYMBOL + zipFile.getName());
            cn.hutool.core.io.FileUtil.del(zipFile);
            cn.hutool.core.io.FileUtil.del(BASEPATH + SYMBOL + date);
        }
    }

    private void createOkFileAndUpload(String date, int size) {
        StringBuilder fileContent = new StringBuilder();
        for (int i = 1; i <= size; i++) {
            fileContent.append(date).append("-").append(i).append(".zip").append(CommonConstant.LINE_SEPERATOR);
        }

        String okfileName = date + ".ok";
        try (InputStream is = new StringInputStream(fileContent.toString())) {
            s3Service.uploadFile(bucketName, TEMPFOLDER, okfileName, is, "txt");
            //将ok文件上传资方ftp
            filegwTransferFromOss2Fund(TEMPFOLDER, okfileName, date);
            batchSize = new AtomicInteger(0);
        } catch (Exception ex) {
            log.warn("兰州银行上传ok文件到S3失败", ex);
        }
    }

    private void downloadContractFileAndSaveLocal(StageOrder stageOrder, String date) {
        //获取协议路径
        List<ContractLog> contractLogs = getContractOssPath(DbKeyThreadlocalStore.getBankThreadLocal(), stageOrder.getStageOrderNo());
       //获取借款合同回灌的路径
        List<ContractSignLog> contractSignLogs=getContractSignOssPath(DbKeyThreadlocalStore.getBankThreadLocal(), stageOrder.getStageOrderNo());
        String loanReceiptNo = stageOrder.getLoanReceiptNo();
        List<Map<String, String>> pathlist = commonConfigs.getContractS3PathConfig().get(stageOrder.getFund());
        contractLogs.forEach(contractLog -> {
            StringBuilder localPath = new StringBuilder();
            String contractValue = Optional.ofNullable(pathlist)
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0))
                    .filter(map -> map != null && contractLog != null)
                    .map(map -> map.get(contractLog.getContractName()))
                    .filter(StringUtils::isNotEmpty)
                    .orElse(null);

            if (contractValue != null) {
                localPath.append(date).append(SYMBOL)
                        .append(loanReceiptNo).append(SYMBOL)
                        .append(loanReceiptNo).append("_xieyi").append(SYMBOL)
                        .append(contractValue);
            }
            FileUtil.createFileRecursion(BASEPATH + SYMBOL + localPath.toString(), 0);
            downloadFile2Local(contractLog.getS3Bucket(), contractLog.getS3Path(), localPath.toString());
        });
        contractSignLogs.forEach(contractSignLog -> {
            StringBuilder localPath = new StringBuilder();
            String contractValue = Optional.ofNullable(pathlist)
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0))
                    .filter(map -> map != null && contractSignLog != null)
                    .map(map -> map.get(contractSignLog.getContractType()))
                    .filter(StringUtils::isNotEmpty)
                    .orElse(null);
            if (contractValue != null) {
                localPath.append(date).append(SYMBOL)
                        .append(loanReceiptNo).append(SYMBOL)
                        .append(loanReceiptNo).append("_xieyi").append(SYMBOL)
                        .append(contractValue);
            }
            FileUtil.createFileRecursion(BASEPATH + SYMBOL + localPath.toString(), 0);
            downloadFile2Local(bucketName,"EsignRecharge_LANZHOUBANK/"+stageOrder.getStageOrderNo()+"_dkht.pdf", localPath.toString());
        });

    }

    private void downloadImageFileAndSaveLocal(StageOrder stageOrder, String date) {
        String loanReceiptNo = stageOrder.getLoanReceiptNo();
        ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(stageOrder.getUid());
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        if (!Objects.isNull(imageInfo)) {
            StringBuilder imageLocalFrontPath = new StringBuilder();
            StringBuilder imageLocalBackPath = new StringBuilder();
            StringBuilder imageLocalFacePath = new StringBuilder();
            ImageInfoResp.IdCardInfo idCardBo = imageInfo.getIdCardBo();
            //身份证正面
            imageLocalFrontPath.append(date).append(SYMBOL)
                    .append(loanReceiptNo).append(SYMBOL)
                    .append(loanReceiptNo + "_shenfenxinxi")
                    .append(SYMBOL).append(userInfo.getIdentificationNo()).append("_").append("positive_photo.jpg");

            //身份证反面
            imageLocalBackPath.append(date).append(SYMBOL)
                    .append(loanReceiptNo).append(SYMBOL)
                    .append(loanReceiptNo + "_shenfenxinxi")
                    .append(SYMBOL).append(userInfo.getIdentificationNo()).append("_").append("back_photo.jpg");

            //活体照片
            imageLocalFacePath.append(date).append(SYMBOL)
                    .append(loanReceiptNo).append(SYMBOL)
                    .append(loanReceiptNo + "_shenfenxinxi")
                    .append(SYMBOL).append(userInfo.getIdentificationNo()).append("_").append("living_body_photo.jpg");

            //递归创建目录并将文件下载到本地指定目录
            FileUtil.createFileRecursion(BASEPATH + SYMBOL + imageLocalFrontPath.toString(), 0);
            FileUtil.createFileRecursion(BASEPATH + SYMBOL + imageLocalBackPath.toString(), 0);
            FileUtil.createFileRecursion(BASEPATH + SYMBOL + imageLocalFacePath.toString(), 0);
            downloadFile2Local(imageInfo.getBucketName(), idCardBo.getIdCardFont(), imageLocalFrontPath.toString());
            downloadFile2Local(imageInfo.getBucketName(), idCardBo.getIdCardBack(), imageLocalBackPath.toString());
            //新增影像件传输,如果为空不阻塞job流程,打印用户uid
            if (CollectionUtils.isNotEmpty(imageInfo.getLivePhotos())) {
                downloadFile2Local(imageInfo.getBucketName(), imageInfo.getLivePhotos().get(0), imageLocalFacePath.toString());
            } else {
                log.warn("用户 [{}] 影像件活体信息不存在!", stageOrder.getUid());
            }
        }
    }

    private List<ContractLog> getContractOssPath(String bank, String stageOrderNo) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andContractSerialEqualTo(stageOrderNo)
                .andFundEqualTo(bank)
//                .andContractNameIn(Lists.newArrayList("lzbank.dbhtzsph", "lzbank.dycnh","lzbank.grxxcx","lzbank.fxscnh"))
                .andStateEqualTo("SUCCESS");

        return contractLogMapper.selectByExample(contractLogExample);
    }
    private List<ContractSignLog> getContractSignOssPath(String bank, String stageOrderNo) {
        ContractSignLogExample contractSignLogExample = new ContractSignLogExample();
        contractSignLogExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                .andFundEqualTo(bank)
//                .andContractTypeIn(Lists.newArrayList( "lzbank.jkht"))
                .andContractStatusEqualTo("SUCCESS");
        return contractSignLogMapper.selectByExample(contractSignLogExample);
    }

    private void createAndUploadEmptyZip(Date date) {
        String fileFolder = TEMPFOLDER;
        String fileName = DateUtils.dateToString(date, DateStyle.YYYYMMDD) + ".zip";

        File file = null;
        boolean uploadResult = true;
        try {
            file = FileUtil.createEmptyzip(fileFolder, fileName);
            boolean objectExist = s3Service.doesObjectExist(bucketName, fileFolder, fileName);
            if (!objectExist) {
                uploadResult = s3Service.uploadFile(bucketName, fileFolder, file);
            }
            //文件上传 OSS 成功
            if (uploadResult) {
                filegwTransferFromOss2Fund(fileFolder, fileName, DateUtils.dateToString(date, DateStyle.YYYYMMDD));
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "兰州空文件到oss失败");
        } finally {
            cn.hutool.core.io.FileUtil.del(file);
            //删除oss zip文件
            s3Service.delete(bucketName, fileFolder + SYMBOL + fileName);
        }
    }

    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }

    protected StageOrderExample listAllLendSuccessStageorderExample(String bank, Date date) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andFundEqualTo(bank)
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(date);

        return stageOrderExample;
    }

    protected void filegwTransferFromOss2Fund(String fileFolder, String fileName, String date) {
        Map<String, Object> exts = new HashMap<>(4);
        exts.put("date", date);
        exts.put("index", batchSize.get());

        String interfaceId = "";
        if (fileName.endsWith(".ok")) {
            interfaceId = "u.lanzhoubank.image.contract.ok";
        } else {
            interfaceId = configs.getLendFileTranserConfig().get("LANZHOUBANK.image.contract.upload");
        }

        FileGwTransferReq build = FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(interfaceId)
                .subFileTransferReqs(Lists.newArrayList(SubFileTransferReq.builder()
                        .s3Bucket(bucketName)
                        .srcFileId(fileFolder + File.separator + fileName)
                        .dstFileName(fileName)
                        .build()))
                .extField(exts)
                .build();

        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(build);
        if (fileGwTransferResp != null && fileGwTransferResp.isAccept() && "2000".equals(fileGwTransferResp.getCode())) {
            log.info("兰州银行上传协议正常结束");
        }
    }

    /**
     * 合并处理多个查询日期的订单，统一上传到uploadDate目录，一个.ok文件
     *
     * @param queryDates 需要查询的日期列表（当天 + 历史日期）
     * @param uploadDate 上传目录日期（当天日期，YYYYMMDD格式）
     */
    public void handleMultipleDates(List<Date> queryDates, String uploadDate) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        int limit = limit();

        // 1. 先计算所有日期的订单总数和总批次数
        int totalCount = 0;
        for (Date date : queryDates) {
            totalCount += countOrders(date);
        }

        // 所有日期都没有订单，上传空zip
        if (totalCount == 0) {
            createAndUploadEmptyZip(DateUtils.stringToDate(uploadDate, DateStyle.YYYYMMDD));
            return;
        }

        int totalBatches = (int) Math.ceil((double) totalCount / limit);
        ThreadLocalUtils.setProperties(String.valueOf(totalBatches));

        // 2. 设置上传目录日期
        setUploadDate(uploadDate);
        try {
            // 3. 逐日期分页处理，batchSize连续递增，ok文件只在最后触发
            for (Date date : queryDates) {
                int count = countOrders(date);
                int begin = 0;
                while (count > begin) {
                    handle(date, begin, limit);
                    begin += limit;
                }
            }
        } finally {
            clearUploadDate();
        }
    }

    /**
     * 纯查询订单数量，不触发空zip上传和ThreadLocalUtils设置
     */
    public int countOrders(Date date) {
        StageOrderExample stageOrderExample = listAllLendSuccessStageorderExample(
                DbKeyThreadlocalStore.getBankThreadLocal(), date);
        return stageOrderMapper.countByExample(stageOrderExample);
    }

    /**
     * 从S3下载文件到本地
     *
     * @param filePath
     * @param localPath
     * @return
     */
    protected boolean downloadFile2Local(String bucketName, String filePath, String localPath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath); OutputStream out = new FileOutputStream(localPath)) {
            IOUtils.copy(in, out);
            return true;
        } catch (Exception e) {
            log.warn("兰州下载oss文件失败到本地失败，{} , {}", bucketName, filePath);
        }
        return false;
    }
}
