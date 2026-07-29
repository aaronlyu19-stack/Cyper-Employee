package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.service.certdeal
 * @BelongsProject: fundcore
 * @Description：以s3路径文件为左，反查表，获取文件
 * @date 3/29/23 11:00 AM
 * @Version 1.0
 */
@Service
@Slf4j
public class CertFileToS3DealImpl implements CertDealService {

    @Autowired
    private Configs configs;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CertDealBaseService certDealBaseService;


    @Override
    public void transferFile(CertExternalData certExternalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(certExternalData.getBank());
        if (Objects.isNull(certExternalData) || CollectionUtils.isEmpty(certExternalData.getTypes())) {
            return;
        }
        certExternalData.getTypes().stream().forEach(type -> {
            if (CertTypeEnum.COMPENSATION.name().equals(type)) {
                // 处理代偿凭证
                f2sDealCompensationCert(certExternalData);
            } else if (CertTypeEnum.LOAN.name().equals(type)) {
                // 处理放款凭证
                f2sDealLoanCert(certExternalData);
            } else if (CertTypeEnum.SETTLE.name().equals(type)) {
                // 处理结清凭证
                f2sDealSettleCert(certExternalData);
            }
        });
    }

    /**
     * 以s3路径文件为左 处理放款凭证
     *
     * @param certExternalData
     */
    private void f2sDealSettleCert(CertExternalData certExternalData) {

        // 获取目标路径的前缀
        String settleCertPath = certExternalData.getSettleCertPath();
        String targetSettleCertPath = certExternalData.getTargetSettleCertPath();
        if (StringUtils.isBlank(settleCertPath) || StringUtils.isBlank(targetSettleCertPath)) {
            return;
        }

        // 获取执行日期（文件获取时间）
        String bizDateStr = getBizDateStr(certExternalData);

        // 获取路径前缀
        String prefix = getPrefix(settleCertPath, bizDateStr);

        // 获取文件后缀格式
        String suffix = getSuffix(settleCertPath);

        // 处理前缀目录下所有文件并转存
        transFerByFileIndex(certExternalData, targetSettleCertPath, bizDateStr, prefix, suffix, CertTypeEnum.SETTLE.name());

    }

    /**
     * 放款文件转存
     *
     * @param certExternalData
     */
    private void f2sDealLoanCert(CertExternalData certExternalData) {

        // 获取目标路径的前缀
        String loanCertPath = certExternalData.getLoanCertPath();
        String targetLoanCertPath = certExternalData.getTargetLoanCertPath();
        if (StringUtils.isBlank(loanCertPath) || StringUtils.isBlank(targetLoanCertPath)) {
            return;
        }

        // 获取执行日期（文件获取时间）
        String bizDateStr = getBizDateStr(certExternalData);

        // 获取路径前缀
        String prefix = getPrefix(loanCertPath, bizDateStr);

        // 获取文件后缀格式
        String suffix = getSuffix(loanCertPath);

        // 处理前缀目录下所有文件并转存
        transFerByFileIndex(certExternalData, targetLoanCertPath, bizDateStr, prefix, suffix, CertTypeEnum.LOAN.name());

    }

    /**
     * 处理前缀目录下所有文件并转存
     *
     * @param certExternalData
     * @param targetLoanCertPath
     * @param bizDateStr
     * @param prefix
     * @param suffix
     */
    private void transFerByFileIndex(CertExternalData certExternalData, String targetLoanCertPath, String bizDateStr, String prefix, String suffix, String type) {


        // 获取s3文件列表
        List<String> indexList;
        ObjectListing objectListing;
        String nextMarker = "";
        do {
            objectListing = s3Service.listObjects(bucketName, prefix, nextMarker, "", certExternalData.getMaxNum());
            List<OSSObjectSummary> sums = objectListing.getObjectSummaries();
            if (CollectionUtils.isNotEmpty(sums)) {
                indexList = sums.stream()
                        .filter(item -> item.getKey().endsWith(certExternalData.getEndWith()))
                        .map(OSSObjectSummary::getKey)
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(indexList)) {
                    // 文件转存
                    fileTransfer(certExternalData, targetLoanCertPath, bizDateStr, prefix, suffix, type, indexList);
                }
            }
            nextMarker = objectListing.getNextMarker();
        } while (objectListing.isTruncated());


    }

    /**
     * 文件转存
     *
     * @param certExternalData
     * @param targetLoanCertPath
     * @param bizDateStr
     * @param prefix
     * @param suffix
     * @param type
     * @param indexList
     */
    private void fileTransfer(CertExternalData certExternalData, String targetLoanCertPath, String bizDateStr, String prefix, String suffix, String type, List<String> indexList) {

        if (CollectionUtils.isEmpty(indexList)) {
            log.info("处理凭证,文件index为空");
            return;
        }
        // 获取数据查询条件字段位置
        if (suffix.contains(certExternalData.getEndWith())) {
            suffix = suffix.replace(certExternalData.getEndWith(), "");
        }
        String splitTag = certExternalData.getSplitTag();
        if (CertTypeEnum.SETTLE.name().equals(type)) {
            splitTag = certExternalData.getSettleSplitTag();
        }
        List<String> suf = Arrays.asList(suffix.split(splitTag));
        int loanReceiptNoIndex = 0;
        int transSerialIndex = 0;
        int stageNoIndex = 0;
        int bizSerialIndex = 0;
        int stageOrderNoIndex = 0;
        if (suffix.contains(CertDealBaseService.LOAN_RECEIPT_NO)) {
            loanReceiptNoIndex = suf.indexOf(CertDealBaseService.LOAN_RECEIPT_NO);
        }
        if (suffix.contains(CertDealBaseService.TRANS_SERIAL)) {
            transSerialIndex = suf.indexOf(CertDealBaseService.TRANS_SERIAL);
        }
        if (suffix.contains(CertDealBaseService.STAGE_NO)) {
            stageNoIndex = suf.indexOf(CertDealBaseService.STAGE_NO);
        }
        if (suffix.contains(CertDealBaseService.BIZ_SERIAL)) {
            bizSerialIndex = suf.indexOf(CertDealBaseService.BIZ_SERIAL);
        }
        if (suffix.contains(CertDealBaseService.STAGE_ORDER_NO)) {
            stageOrderNoIndex = suf.indexOf(CertDealBaseService.STAGE_ORDER_NO);
        }

        // 文件处理
        Integer finalLoanReceiptNoIndex = loanReceiptNoIndex;
        Integer finalTransSerialIndex = transSerialIndex;
        Integer finalStageNoIndex = stageNoIndex;
        Integer finalBizSerialIndex = bizSerialIndex;
        Integer finalStageOrderNoIndex = stageOrderNoIndex;
        String finalSuffix = suffix;
        String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
        indexList.parallelStream().forEach(sourceIndex -> {
                    DbKeyThreadlocalStore.setBankThreadLocal(bankThreadLocal);
                    try {
                        transferFile(targetLoanCertPath, bizDateStr, prefix, finalSuffix, finalLoanReceiptNoIndex, finalTransSerialIndex, finalStageNoIndex, finalBizSerialIndex, finalStageOrderNoIndex, sourceIndex, type, certExternalData);
                    } catch (Exception e) {
                        log.info("certFileToS3DealImpl文件处理失败:{},{}", JSON.toJSONString(certExternalData), sourceIndex, e);
                    }
                }
        );
    }

    /**
     * 处理代偿凭证
     *
     * @param certExternalData
     */
    private void f2sDealCompensationCert(CertExternalData certExternalData) {

        // 获取目标路径的前缀
        String compensationCertPath = certExternalData.getCompensationCertPath();
        String targetCompensationCertPath = certExternalData.getTargetCompensationCertPath();
        if (StringUtils.isBlank(compensationCertPath) || StringUtils.isBlank(targetCompensationCertPath)) {
            return;
        }

        // 获取执行日期（文件获取时间）
        String bizDateStr = getBizDateStr(certExternalData);

        // 获取路径前缀
        String prefix = getPrefix(compensationCertPath, bizDateStr);

        // 获取文件后缀格式
        String suffix = getSuffix(compensationCertPath);

        // 获取该路径下所有文件index
        transFerByFileIndex(certExternalData, targetCompensationCertPath, bizDateStr, prefix, suffix, CertTypeEnum.COMPENSATION.name());
    }

    /**
     * 转存文件
     *
     * @param path                    目的文件路径
     * @param bizDateStr
     * @param prefix                  文件前缀
     * @param suffix                  文件后缀
     * @param finalLoanReceiptNoIndex 合同号路径下表
     * @param finalTransSerialIndex   交易流水号路径下表
     * @param finalStageNoIndex       代偿奇书路径下表
     * @param sourceIndex             源路径
     * @param type                    类型
     */
    private void transferFile(String path,
                              String bizDateStr,
                              String prefix,
                              String suffix,
                              Integer finalLoanReceiptNoIndex,
                              Integer finalTransSerialIndex,
                              Integer finalStageNoIndex,
                              Integer finalBizSerialIndex,
                              Integer finalStageOrderNoIndex,
                              String sourceIndex,
                              String type,
                              CertExternalData certExternalData) {
        String sourceIndexSuf = sourceIndex.substring(prefix.length() + 1);
        if (sourceIndexSuf.contains(certExternalData.getEndWith())) {
            sourceIndexSuf = sourceIndexSuf.replace(certExternalData.getEndWith(), "");
        }
        String splitTag = certExternalData.getSplitTag();
        if (CertTypeEnum.SETTLE.name().equals(type)) {
            splitTag = certExternalData.getSettleSplitTag();
        }
        List<String> element = Arrays.asList(sourceIndexSuf.split(splitTag));
        // 根据文件路径中参数占位，查询对应表中数据，最终拼接出代偿存放路径
        StageOrder stageOrder = new StageOrder();
        String stageNo = "";
        if (suffix.contains(CertDealBaseService.LOAN_RECEIPT_NO)) {
            // 根据合同号获取数据
            stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(element.get(finalLoanReceiptNoIndex));
        } else if (suffix.contains(CertDealBaseService.TRANS_SERIAL)) {
            // 根据流水号获取数据
            stageOrder = stageOrderService.getStageOrderByTransSerial(element.get(finalTransSerialIndex));
        } else if (suffix.contains(CertDealBaseService.BIZ_SERIAL)) {
            // bizserial特殊处理（加上横杠）
            String bizSerial = element.get(finalBizSerialIndex);
            if (!bizSerial.contains("-")) {
                // 转换成表中uuid格式
                bizSerial = transferBizSerial(bizSerial);
            }
            // 根据bizSerial获取数据
            stageOrder = stageOrderService.getStageOrderBizSerial(bizSerial);
        }
        String stageOrderNo;
        if (suffix.contains(CertDealBaseService.STAGE_ORDER_NO)) {
            stageOrderNo = element.get(finalStageOrderNoIndex);
        } else {
            stageOrderNo = Objects.nonNull(stageOrder) ? stageOrder.getStageOrderNo() : "";
        }

        if (suffix.contains(CertDealBaseService.STAGE_NO)) {
            // 获取期数
            stageNo = element.get(finalStageNoIndex);
        }
        if (StringUtils.isBlank(stageOrderNo)) {
            log.info("代偿文件转存未找到订单:{}", sourceIndex);
            return;
        }
        String targetS3Index;
        if (CertTypeEnum.LOAN.name().equals(type) || CertTypeEnum.SETTLE.name().equals(type)) {
            targetS3Index = String.format(path, stageOrderNo);
        } else {
            String replaceStr;
            if (StringUtils.isNotBlank(stageNo)) {
                replaceStr = stageOrderNo + "_" + stageNo;
            } else {
                replaceStr = stageOrderNo + "_" + bizDateStr;
            }
            targetS3Index = String.format(path, replaceStr);
        }
        if (StringUtils.isNotBlank(targetS3Index)) {
            // 文件转存
            s3Service.copyObject(bucketName, sourceIndex, bucketName, targetS3Index);

            String bankFileDate = StringUtils.EMPTY;
            CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                    .uid(stageOrder.getUid())
                    .certType(type)
                    .bankCode(certExternalData.getBank())
                    .bankName(BankEnum.valueOf(certExternalData.getBank()).getBankName())
                    .orderNo(stageOrderNo)
                    .sourceOssIndex(sourceIndex)
                    .targetOssIndex(targetS3Index)
                    .bucketName(bucketName)
                    .pullStatus(StatusEnum.SUCCESS.name())
                    .loanReceiptNo(stageOrder.getLoanReceiptNo())
                    .rsv2(stageNo)
                    .build();
            if (certExternalData.getNeedModifyBankFileDate()) {
                certDataInfoBo.setBankFileDate(bizDateStr);
            } else {
                bankFileDate = bizDateStr;
            }
            // 数据落表
            certDealBaseService.saveCertDataInfo(certDataInfoBo, bankFileDate);
        }
    }

    /**
     * bizserial转换
     *
     * @param bizSerial
     * @return
     */
    private String transferBizSerial(String bizSerial) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(bizSerial, 0, 8)
                .append("-").append(bizSerial, 8, 12)
                .append("-").append(bizSerial, 12, 16)
                .append("-").append(bizSerial, 16, 20)
                .append("-").append(bizSerial, 20, 32);
        return stringBuffer.toString();
    }

    @NotNull
    private String getBizDateStr(CertExternalData certExternalData) {
        Date bizDate = certExternalData.getTargetDay();
        if (Objects.isNull(bizDate)) {
            bizDate = DateTime.now().plusDays(certExternalData.getDiffDay()).withTimeAtStartOfDay().toDate();
        }
        return DateUtils.convertDate(bizDate, DateStyle.YYYYMMDD.getValue());
    }

    /**
     * 获取文件后缀
     *
     * @param path
     * @return
     */
    private String getSuffix(String path) {
        int tagLastIndex = StringUtils.lastIndexOf(path, "/");
        return path.substring(tagLastIndex + 1);
    }

    /**
     * 获取文件前缀
     *
     * @param path
     * @return
     */
    @NotNull
    private String getPrefix(String path, String bizDateStr) {
        int tagLastIndex = StringUtils.lastIndexOf(path, "/");
        String prefix = path.substring(0, tagLastIndex);
        return prefix.replace(CertDealBaseService.BIZ_DATE, bizDateStr);
    }

    @Override
    public List<String> supportBanks() {
        return configs.getCertHandlerBanksBo().getFileToS3Handler();
    }
}
