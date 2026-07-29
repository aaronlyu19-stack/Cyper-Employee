package cn.caijiajia.fundcore.job.cert.fileapply.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertFileApplyConfigBo;
import cn.caijiajia.fundcore.bo.cert.FundCertFileApplyBo;
import cn.caijiajia.fundcore.bo.cert.HistoryCertExcBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyDto;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 亿联凭证申请
 *
 * @author wanweiying
 * @className YillionCertFileApplyService
 * @date 2025/10/23 13:56
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION, supportBanks = {BankEnum.YLYXBANK})
public class YillionCertFileApplyService implements FundCertFileApplyService{

    @Autowired
    private Configs configs;

    @Value("${aws.s3.bucketName.bigdata}")
    private String bigdataBucketName;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Resource
    private S3Service ossService;

    @Autowired
    private FundWorkshopConfigClient configService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CertDealBaseService certDealBaseService;

    public static final String BIGDATA_FLAG = "bigdata";

    /**
     * 凭证/资方编码映射关系
     */
    private static final Map<String, String> CERT_CODE_MAP = new HashMap<String, String>() {
        {
            put("SETTLE", "C");
            put("COMPENSATION", "D");
            put("LOAN", "A");
        }
    };

    @Override
    public void execute(FundCertFileApplyDto fundCertFileApplyDto) {
        CertFileApplyConfigBo certFileApplyConfigBo = configs.getCertFileApplyConfig().get(fundCertFileApplyDto.getBank());
        if (Objects.isNull(certFileApplyConfigBo)){
            log.warn("YillionCertFileApplyService err certFileApplyConfigBo is null");
            return;
        }
        int applyOffsetDay = Objects.nonNull(certFileApplyConfigBo.getApplyOffsetDay()) ? certFileApplyConfigBo.getApplyOffsetDay() : -1;
        String bizDate = Optional.ofNullable(fundCertFileApplyDto.getBizDate()).orElse(DateUtils.formatYYYYMMDD(DateUtils.addDay(new Date(), applyOffsetDay)));
        fundCertFileApplyDto.setBizDate(bizDate);
        //解析需要申请的订单
        List<FundCertFileApplyBo> fundCertFileApplyBos = fetchApplyOrder(fundCertFileApplyDto, certFileApplyConfigBo);
        //构造文件并上传
        buildFileAndUpload(fundCertFileApplyBos, fundCertFileApplyDto, certFileApplyConfigBo);
    }

    /**
     * 解析需要申请的订单
     * @Author: wwy
     * @Date: 2025/10/23 18:10:48
     * @Params: [fundCertFileApplyDto, certFileApplyConfigBo]
     * @Return: List<FundCertFileApplyBo>
     */
    private List<FundCertFileApplyBo> fetchApplyOrder(FundCertFileApplyDto fundCertFileApplyDto, CertFileApplyConfigBo certFileApplyConfigBo) {
        List<FundCertFileApplyBo> fundCertFileApplyBos = new ArrayList<>();
        // 构建OSS路径
        String ossPath = getOssPath(certFileApplyConfigBo.getOssFilePath(), fundCertFileApplyDto);
        // 可能会存在多个文件
        try {
            // 设置阿里云账户
            AliyunVaultContext.setAccount(BIGDATA_FLAG);
            // 创建请求以列出OSS对象
            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(bigdataBucketName);
            objectsRequest.setMaxKeys(1000);
            // dp 产出的文件，有可能分区表，需要根据日期获取
            objectsRequest.setPrefix(ossPath);
            // 列出OSS对象
            ObjectListing listing = ossService.listObjects(objectsRequest);
            // 如果没有找到任何对象，则记录警告并返回
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("YillionCertFileApplyService，bucketName {},ossPatch {} ", objectsRequest.getBucketName(), objectsRequest.getPrefix());
                throw new RuntimeException("YillionCertFileApplyService桶为空");
            }
            // 循环 DP 产出的所有子文件
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try (InputStream in = ossService.downloadFile(bigdataBucketName, ossObjectSummary.getKey());
                     BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                    // 记录日志信息
                    log.info("YillionCertFileApplyService,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    String line;
                    // 循环行数据
                    while ((line = reader.readLine()) != null) {
                        // 开始处理数据
                        log.info("YillionCertFileApplyService.readDpFile line:{}", line);
                        String[] dataArr = line.split(",");
                        // 数据行内容 0资方 1凭证类型 2订单号 3借据号 4是否强制更新
                        fundCertFileApplyBos.add(FundCertFileApplyBo.builder()
                                .certType(dataArr[1])
                                .stageOrderNo(dataArr[2])
                                .loanReceiptNo(dataArr[3])
                                .ifRetry(Objects.equals("1", dataArr[4]))
                                .build());
                    }
                } catch (Exception e) {
                    log.warn("YillionCertFileApplyService,通过桶下载解析文件异常", e);
                }
            }
        }catch (Exception e){
            log.warn("YillionCertFileApplyService,通过桶下载解析文件异常", e);
        }finally {
            AliyunVaultContext.removeAccount();
        }
        return fundCertFileApplyBos;
    }

    /**
     * 构造文件并上传
     * @Author: wwy
     * @Date: 2025/10/24 14:37:46
     * @Params: [fundCertFileApplyBos, fundCertFileApplyDto, certFileApplyConfigBo]
     * @Return: void
     */
    public void buildFileAndUpload(List<FundCertFileApplyBo> fundCertFileApplyBos,
                                    FundCertFileApplyDto fundCertFileApplyDto,
                                    CertFileApplyConfigBo certFileApplyConfigBo){
        if (CollectionUtils.isEmpty(fundCertFileApplyBos)){
            return;
        }
        //生成文件内容
        String content = buildFileContent(fundCertFileApplyBos, fundCertFileApplyDto, certFileApplyConfigBo);
        //上传
        String filePath = buildApplyFileOssPath(fundCertFileApplyDto, certFileApplyConfigBo);
        uploadFile(content, filePath);
    }

    /**
     * 文件上传
     * @Author: wwy
     * @Date: 2025/10/24 14:36:15
     * @Params: [content, filePath]
     * @Return: void
     */
    public void uploadFile(String content, String filePath) {
        log.info("凭证证明申请文件上传: {}/{}", bucketName, filePath);
        ossService.uploadFile(bucketName, filePath, new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), "text/plain");
    }

    /**
     * 构造文件路径
     * @Author: wwy
     * @Date: 2025/10/24 14:36:30
     * @Params: [fundCertFileApplyDto, certFileApplyConfigBo]
     * @Return: String
     */
    private String buildApplyFileOssPath(FundCertFileApplyDto fundCertFileApplyDto, CertFileApplyConfigBo certFileApplyConfigBo) {
        String dateString = DateUtils.dateToString(new Date(), "yyyyMMdd");
        String batchNo = UuidUtils.getUuid().substring(0, 10);
        String fileName = certFileApplyConfigBo.getFileNameTemplate().replace("${date}", dateString).replace("${batchNo}", batchNo);
        String filePath = certFileApplyConfigBo.getFilePathTemplate().replace("${bank}", fundCertFileApplyDto.getBank()).replace("${date}", dateString);
        return filePath + fileName;
    }

    /**
     * 构造文件内容
     * @Author: wwy
     * @Date: 2025/10/24 14:36:53
     * @Params: [fundCertFileApplyBos, fundCertFileApplyDto, certFileApplyConfigBo]
     * @Return: String
     */
    public String buildFileContent(List<FundCertFileApplyBo> fundCertFileApplyBos,
                                   FundCertFileApplyDto fundCertFileApplyDto,
                                   CertFileApplyConfigBo certFileApplyConfigBo) {
        String lineTemplate = certFileApplyConfigBo.getFileLineTemplate();
        List<String> lineList = new ArrayList<>();
        for (FundCertFileApplyBo fundCertFileApplyBo : fundCertFileApplyBos) {
            try {
                //是否校验
                if (!fundCertFileApplyBo.getIfRetry()
                        && !certDealBaseService.checkCertDataInfo(
                        fundCertFileApplyDto.getBank(),
                        fundCertFileApplyBo.getStageOrderNo(),
                        fundCertFileApplyBo.getCertType())){
                    log.info("YillionCertFileApplyService,文件已存在 fundCertFileApplyBo={}", JSON.toJSONString(fundCertFileApplyBo));
                    continue;
                }
                String line = lineTemplate
                        .replace("${productCode}", certFileApplyConfigBo.getProductCode())
                        .replace("${loanReceiptNo}", fundCertFileApplyBo.getLoanReceiptNo())
                        .replace("${certCode}", CERT_CODE_MAP.get(fundCertFileApplyBo.getCertType()));
                if (Objects.equals(fundCertFileApplyBo.getCertType(), CertTypeEnum.COMPENSATION.name())){
                    String guaranteeCompany = getGuaranteeCompany(fundCertFileApplyBo.getStageOrderNo());
                    if (StringUtils.isBlank(guaranteeCompany)){
                        log.warn("YillionCertFileApplyService,查询担保公司失败 fundCertFileApplyBo={}", JSON.toJSONString(fundCertFileApplyBo));
                        continue;
                    }
                    line = line.replace("${guarantee}", guaranteeCompany);
                }else {
                    line = line.replace("${guarantee}", "");
                }
                lineList.add(line);
            }catch (Exception e){
                log.warn("YillionCertFileApplyServiceexce fundCertFileApplyBo={}", JSON.toJSONString(fundCertFileApplyBo), e);
            }
        }
        return String.join("\n", lineList);
    }

    /**
     * 查询担保公司
     * @Author: wwy
     * @Date: 2025/10/24 14:37:14
     * @Params: [stageOrderNo]
     * @Return: String
     */
    private String getGuaranteeCompany(String stageOrderNo){
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (Objects.isNull(stageOrder)){
            log.warn("YillionCertFileApplyService,查询订单失败 stageOrderNo={}", stageOrderNo);
            return "";
        }
        FundConfigBasicConfig basicConfig = configService.getBasicConfig(stageOrder.getFund(), stageOrder.getAssetId());
        if(Objects.isNull(basicConfig) || Objects.isNull(basicConfig.getPartnerBasicConfigModule())) {
            log.warn("YillionCertFileApplyService,查询基础配置失败 stageOrder={}", JSON.toJSONString(stageOrder));
            return "";
        }
        PartnerBasicConfigModule partnerBasicConfigModule = basicConfig.getPartnerBasicConfigModule();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("guaranteeNo", "HUANBEI_" + partnerBasicConfigModule.getGuaranteeCompanyCode());
        jsonObject.put("guaranteeName", partnerBasicConfigModule.getGuaranteeCompany());
        return jsonObject.toJSONString();
    }

    /**
     * 构建oss路径
     * @Author: wwy
     * @Date: 2025/10/23 17:43:41
     * @Params: [ossPath, fundCertFileApplyDto]
     * @Return: String
     */
    private String getOssPath(String ossPath, FundCertFileApplyDto fundCertFileApplyDto) {
        return ossPath.replace("${date}", fundCertFileApplyDto.getBizDate());
    }
}
