package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateResultDto;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通过文件方式请求资方,继承AbstractFundCertficateService
 * 多了文件上传、文件路径生成、文件内容生成抽象方法，不同资方根据不同要求可以自行继承实现
 *
 * @author bazhandao
 * @date 2023-06-02
 */
@Slf4j
public abstract class FundCertificateFileService extends AbstractFundCertficateService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Resource
    private S3Service s3Service;

    @Resource
    private CertDealBaseService certDealBaseService;

    @Resource
    private StageOrderService stageOrderService;

    @Override
    public void doExecute(FundCertificateDto certificateDto) {
        // 1.取数
        List<StageOrder> orderList = fetchStageOrder(certificateDto)
                .stream().filter(x -> certDealBaseService.selectCertByOrderNo(x, getCertType(certificateDto)))
                .collect(Collectors.toList());
        log.info("凭证申请订单取数结束!size={}", orderList.size());
        // 2.生成文件内容
        String content = buildFileContent(orderList, certificateDto);
        // 3.上传
        String filePath = buildOssPath(certificateDto);
        uploadFile(content, filePath);
        // 4.数据落库
        String bankFileDate = DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD);
        for (StageOrder stageOrder : orderList) {
            CertDataInfoBo certData = CertDataInfoBo.builder()
                    .uid(stageOrder.getUid())
                    .bankCode(stageOrder.getFund())
                    .bankName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                    .bucketName(bucketName)
                    .certType(getCertType(certificateDto))
                    .orderNo(stageOrder.getStageOrderNo())
                    .bankFileDate(bankFileDate)
                    .pullStatus(PROCESS)
                    .rsv1(stageOrder.getBizSerial())
                    .build();
            certDealBaseService.saveInitCertDataInfo(certData);
        }
    }

    public void uploadFile(String content, String filePath) {
        log.info("凭证证明申请文件上传: {}/{}", bucketName, filePath);
        s3Service.uploadFile(bucketName, filePath, new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), "text/plain");
    }

    public void doParse(String bank, Date date, String applyType) {
        List<FundCertificateResultDto> resultDtoList = parseBackFile(bank, date, applyType);
        for (FundCertificateResultDto resultDto : resultDtoList) {
            doUpdateResult(resultDto);
        }
    }

    private void doUpdateResult(FundCertificateResultDto resultDto) {
        StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(resultDto.getLoanNo());
        if (stageOrder == null) {
            log.warn("凭证开据回盘数据处理失败,订单不存在,loanNo={},path={}", resultDto.getLoanNo(), resultDto.getFilePath());
            return;
        }
        boolean b = certDealBaseService.selectCertByOrderNo(stageOrder, resultDto.getCertType());
        if (!b) {
            // 存在则更新
            resultDto.setStageOrderNo(stageOrder.getStageOrderNo());
            CertDataInfoBo bo = CertDataInfoBo.builder()
                    .bankCode(stageOrder.getFund())
                    .loanReceiptNo(resultDto.getLoanNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .certType(resultDto.getCertType())
                    .pullStatus(resultDto.getStatus())
                    .rsv2(resultDto.getMsg())
                    .sourceOssIndex(resultDto.getFilePath())
                    .build();
            certDealBaseService.saveCertDataInfo(bo, StringUtils.EMPTY);
        } else {
            // 不存在,输出warn日志
            log.warn("凭证申请记录不存在,反馈记录不处理,result={}", JSON.toJSONString(resultDto));
        }
    }

    /**
     * 创建文件内容,不同资方可能格式不同
     *
     * @param orderList
     * @param certificateDto
     * @return
     * @author bazhandao
     * @date 2023-06-02
     */
    abstract public String buildFileContent(List<StageOrder> orderList, FundCertificateDto certificateDto);

    /**
     * 创建在oss上的路径,不同资方可以不同,(也可以统一掉的，在网关上再转换)
     *
     * @param certificateDto
     * @return
     * @author bazhandao
     * @date 2023-06-02
     */
    abstract public String buildOssPath(FundCertificateDto certificateDto);

    /**
     * 根据资方、日期、凭证类型获取回盘文件
     *
     * @param bank
     * @param date
     * @param applyType
     * @return
     */
    abstract public List<FundCertificateResultDto> parseBackFile(String bank, Date date, String applyType);

    /**
     * 获取支持的银行编码列表
     *
     * @return
     */
    abstract public Set<String> getSupportBanks();

    /**
     * 读取结果文件
     *
     * @param path
     * @param keyword
     * @return
     * @author bazhandao
     * @date 2023-06-07
     */
    public List<String> readFileLine(String path, String keyword) {
        if (StringUtils.isNotBlank(keyword)) {
            path = path + "/" + keyword;
        }
        log.info("获取所有回盘文件,path={},keyword={}", path, keyword);
        List<String> list = new ArrayList<>();
        List<String> fileList = listOssFiles(path);
        log.info("获取所有回盘文件,path={},keyword={},fileList={}", path, keyword, fileList);
        for (String key : fileList) {
            if (StringUtils.isBlank(keyword) || (StringUtils.isNotBlank(keyword) && key.contains(keyword))) {
                try {
                    list.addAll(IOUtils.readLines(s3Service.downloadFile(bucketName, key), StandardCharsets.UTF_8));
                } catch (Exception e) {
                    log.error("读取OSS文件出错,path={}", path, e);
                }
            }
        }
        return list;
    }

    public List<String> listOssFiles(String path) {
        ObjectListing objList = s3Service.listObjects(bucketName, path);
        if (objList == null) {
            return new ArrayList<>();
        }
        List<OSSObjectSummary> list = objList.getObjectSummaries();
        log.info("凭证回盘文件获取:size={}", list.size());
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> files = new HashSet<>();
        for (OSSObjectSummary summary : list) {
            String key = summary.getKey();
            files.add(key);
        }
        List<String> fileList = new ArrayList<>();
        for (String key : files) {
            log.info("凭证回盘文件获取:key={}", key);
            if (key.endsWith(".txt") && files.contains(key + ".ok")) {
                fileList.add(key);
            }
        }
        return fileList;
    }

}
