package cn.caijiajia.fundcore.job.cert.fileapply.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertFileApplyConfigBo;
import cn.caijiajia.fundcore.bo.cert.FundCertFileApplyResultBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.job.cert.fileapply.dto.FundCertFileApplyResultDto;
import cn.caijiajia.fundcore.mapper.CertDataInfoMapper;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

/**
 * 亿联凭证申请结果处理
 *
 * @author wanweiying
 * @className YillionCertFileApplyResultService
 * @date 2025/10/27 16:41
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION, supportBanks = {BankEnum.YLYXBANK})
public class YillionCertFileApplyResultService implements FundCertFileApplyResultService{

    @Autowired
    private Configs configs;

    @Resource
    private S3Service ossService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CertDealBaseService certDealBaseService;

    @Autowired
    private CertDataInfoMapper certDataInfoMapper;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    /**
     * 凭证/资方编码映射关系
     */
    private static final Map<String, String> CERT_CODE_MAP = new HashMap<String, String>() {
        {
            put("C", "SETTLE");
            put("D", "COMPENSATION");
            put("A", "LOAN");
        }
    };

    @Override
    public void execute(FundCertFileApplyResultDto fundCertFileApplyResultDto) {
        CertFileApplyConfigBo certFileApplyConfigBo = configs.getCertFileApplyConfig().get(fundCertFileApplyResultDto.getBank());
        if (Objects.isNull(certFileApplyConfigBo)){
            log.warn("YillionCertFileApplyResultService err certFileApplyConfigBo is null");
            return;
        }
        int applyResultOffsetDay = Objects.nonNull(certFileApplyConfigBo.getApplyResultOffsetDay()) ? certFileApplyConfigBo.getApplyResultOffsetDay() : -2;
        String bizDate = Optional.ofNullable(fundCertFileApplyResultDto.getBizDate()).orElse(DateUtils.formatYYYYMMDD(DateUtils.addDay(new Date(), applyResultOffsetDay)));
        fundCertFileApplyResultDto.setBizDate(bizDate);
        //解析结果文件
        List<FundCertFileApplyResultBo>  fundCertFileApplyResultBos = analysisResultFile(fundCertFileApplyResultDto, certFileApplyConfigBo);
        //处理结果（只处理失败，文件转存通过标准流程实现）
        applyResultProcess(fundCertFileApplyResultBos, fundCertFileApplyResultDto, certFileApplyConfigBo);
    }

    /**
     * 处理结果（只处理失败，文件转存通过标准流程实现）
     * @Author: wwy
     * @Date: 2025/10/27 17:13:39
     * @Params: [fundCertFileApplyResultBos, fundCertFileApplyResultDto, certFileApplyConfigBo]
     * @Return: void
     */
    private void applyResultProcess(List<FundCertFileApplyResultBo> fundCertFileApplyResultBos,
                                    FundCertFileApplyResultDto fundCertFileApplyResultDto,
                                    CertFileApplyConfigBo certFileApplyConfigBo) {
        if (CollectionUtils.isEmpty(fundCertFileApplyResultBos)){
            return;
        }
        for (FundCertFileApplyResultBo fundCertFileApplyResultBo : fundCertFileApplyResultBos) {
            try {
                if (StringUtils.isBlank(fundCertFileApplyResultBo.getResult()) ||
                        Objects.equals(fundCertFileApplyResultBo.getResult(), "S") ||
                        StringUtils.isBlank(fundCertFileApplyResultBo.getCertType())||
                        StringUtils.isBlank(CERT_CODE_MAP.get(fundCertFileApplyResultBo.getCertType()))||
                        StringUtils.isBlank(fundCertFileApplyResultBo.getLoanReceiptNo())){
                    continue;
                }
                StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(fundCertFileApplyResultBo.getLoanReceiptNo());
                if (Objects.isNull(stageOrder)){
                    log.warn("YillionCertFileApplyResultService,查询订单失败 loanReceiptNo={}", fundCertFileApplyResultBo.getLoanReceiptNo());
                    continue;
                }
                String certType = CERT_CODE_MAP.get(fundCertFileApplyResultBo.getCertType());
                if (!certDealBaseService.checkCertDataInfo(stageOrder.getFund(), stageOrder.getStageOrderNo(), certType)){
                    log.info("YillionCertFileApplyResultService,文件已存在 loanReceiptNo={}", fundCertFileApplyResultBo.getLoanReceiptNo());
                    continue;
                }
                List<CertDataInfo> certDataInfos = certDealBaseService.selectCertDataByOrderList(stageOrder, certType);
                if (CollectionUtils.isEmpty(certDataInfos)){
                    CertDataInfo record = new CertDataInfo();
                    record.setBankCode(fundCertFileApplyResultDto.getBank());
                    record.setBankName(BankEnum.valueOf(fundCertFileApplyResultDto.getBank()).getBankName());
                    record.setOrderNo(stageOrder.getStageOrderNo());
                    record.setCertType(certType);
                    record.setUid(stageOrder.getUid());
                    record.setPullStatus(CertPullStatus.FAILED.name());
                    record.setRsv3(fundCertFileApplyResultBo.getRemark());
                    certDataInfoMapper.insertSelective(record);
                }else {
                    CertDataInfo certDataInfo = certDataInfos.get(0);
                    certDataInfo.setPullStatus(CertPullStatus.FAILED.name());
                    certDataInfo.setRsv3(fundCertFileApplyResultBo.getRemark());
                    certDataInfoMapper.updateByPrimaryKeySelective(certDataInfo);
                }
            }catch (Exception e){
                log.warn("YillionCertFileApplyResultService exce loanReceiptNo={}", fundCertFileApplyResultBo.getLoanReceiptNo(), e);
            }
        }
    }

    /**
     * 解析结果文件
     * @Author: wwy
     * @Date: 2025/10/27 17:13:23
     * @Params: [fundCertFileApplyResultDto, certFileApplyConfigBo]
     * @Return: List<FundCertFileApplyResultBo>
     */
    private List<FundCertFileApplyResultBo> analysisResultFile(FundCertFileApplyResultDto fundCertFileApplyResultDto, CertFileApplyConfigBo certFileApplyConfigBo) {
        List<FundCertFileApplyResultBo> fundCertFileApplyResultBos = new ArrayList<>();
        // 构建OSS路径
        String ossPath = getOssPath(certFileApplyConfigBo.getOssResultFilePath(), fundCertFileApplyResultDto);
        // 可能会存在多个文件
        try {
            // 创建请求以列出OSS对象
            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(bucketName);
            objectsRequest.setMaxKeys(1000);
            // dp 产出的文件，有可能分区表，需要根据日期获取
            objectsRequest.setPrefix(ossPath);
            // 列出OSS对象
            ObjectListing listing = ossService.listObjects(objectsRequest);
            // 如果没有找到任何对象，则记录警告并返回
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("YillionCertFileApplyResultService，bucketName {},ossPatch {} ", objectsRequest.getBucketName(), objectsRequest.getPrefix());
                throw new RuntimeException("YillionCertFileApplyResultService桶为空");
            }
            // 循环 DP 产出的所有子文件
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try (InputStream in = ossService.downloadFile(bucketName, ossObjectSummary.getKey());
                     BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                    // 记录日志信息
                    log.info("YillionCertFileApplyResultService,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    String line;
                    // 循环行数据
                    while ((line = reader.readLine()) != null) {
                        // 开始处理数据
                        log.info("YillionCertFileApplyResultService line:{}", line);
                        line = line.replace("|+|", ",");
                        String[] dataArr = line.split(",");
                        // 数据行内容 0借据号 1凭证类型:(A放款凭证 C结清证明 D代偿证明) 2开具结果（S成功，F失败） 3文件名 4结果描述
                        fundCertFileApplyResultBos.add(FundCertFileApplyResultBo.builder()
                                .certType(dataArr[1])
                                .loanReceiptNo(dataArr[0])
                                .fileName(dataArr[3])
                                .result(dataArr[2])
                                .remark(dataArr.length > 4 ? dataArr[4] : "")
                                .build());
                    }
                } catch (Exception e) {
                    log.warn("YillionCertFileApplyResultService,通过桶下载解析文件异常", e);
                }
            }
        }catch (Exception e){
            log.warn("YillionCertFileApplyResultService,通过桶下载解析文件异常", e);
        }
        return fundCertFileApplyResultBos;
    }

    /**
     * 构建oss路径
     * @Author: wwy
     * @Date: 2025/10/23 17:43:41
     * @Params: [ossPath, fundCertFileApplyResultDto]
     * @Return: String
     */
    private String getOssPath(String ossPath, FundCertFileApplyResultDto fundCertFileApplyResultDto) {
        return ossPath.replace("${date}", fundCertFileApplyResultDto.getBizDate());
    }
}
