package cn.caijiajia.fundcore.service.standcert.pullfile;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePlaceholderEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 根据凭证文件 匹配订单
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class FundCertFile2OrderProcessor extends AbsCertFileProcessor {


    /**
     * 标准源文件文件路径规则
     * CERT_DYBANK/LOAN/20250202/
     */
    public static final String FILE2ORDER_SOURCE_FILE_PATH = "CERT_%s/%s/%s/";

    public static final String FILE2ORDER_SOURCE_FILE_PATH_BY_ASSET = "CERT_%s/%s/%s/%s/";

    public static final String CERT_TRANSFER_FILE_KEY = "fundcore_cert_transfer:%s_%s";

    /**
     * 处理凭证文件到订单的匹配拉取
     *
     * @param context
     */
    @Override
    public void process(CertFilePullContext context) {

        // 找到所有文件集合，开始匹配订单
        Consumer<String> matchOrder = parseFile2Order(context);
        // 在指定目录中查找文件名集合
        findFilesInDirectory(context, matchOrder);


    }


    /**
     * 在指定目录中查找文件
     * 该方法用于构建文件路径列表，根据给定的上下文信息，包括银行、凭证类型和业务日期，
     * 从配置的S3存储桶中查找并收集符合条件的文件路径
     *
     * @param context 凭证文件到订单拉取的上下文对象，包含银行、凭证类型、业务日期等信息
     */
    private void findFilesInDirectory(CertFilePullContext context, Consumer<String> file2Order) {

        // 构造目录路径，根据银行、凭证类型和业务日期
        String directory = String.format(FILE2ORDER_SOURCE_FILE_PATH, context.getBank(), context.getCertType(), context.getBizDateString());
        if (StringUtils.isNotBlank(context.getAssetId())) {
            directory = String.format(FILE2ORDER_SOURCE_FILE_PATH_BY_ASSET, context.getBank(), context.getAssetId(), context.getCertType(), context.getBizDateString());
        }
        // 获取s3文件列表
        ObjectListing objectListing;
        // 初始化分页查询的标记
        String nextMarker = "";
        // 获取配置对象
        CertConfigBo certConfigBo = context.getCertConfigBo();

        // 循环获取s3文件列表，直到没有更多文件
        do {
            // 调用S3服务列出对象方法，获取文件列表
            objectListing = s3Service.listObjects(bucketName, directory, nextMarker, "", context.getMaxNum());
            // 获取当前页的文件摘要列表
            List<OSSObjectSummary> sums = objectListing.getObjectSummaries();
            // 如果当前页的文件摘要列表不为空
            if (CollectionUtils.isNotEmpty(sums)) {
                // 过滤出以特定后缀结尾的文件，循环文件集合，以匹配对应的订单
                sums.stream()
                        .filter(item -> item.getKey().endsWith(FILE_SEPARATOR + certConfigBo.getFileType()))
                        .forEach(ossObj -> file2Order.accept(ossObj.getKey()));
            }
            // 更新分页查询的标记
            nextMarker = objectListing.getNextMarker();
        } while (objectListing.isTruncated());
    }

    /**
     * 将文件解析为订单的消费者
     * 该方法创建并返回一个Consumer函数，用于处理OSSObjectSummary对象
     * 主要用于从文件名中提取信息，并匹配到相应的订单凭证
     *
     * @param context 上下文对象，包含凭证到订单的转换所需的信息
     * @return Consumer<String> 一个消费型函数，处理一个 目的路径
     */
    public Consumer<String> parseFile2Order(CertFilePullContext context) {
        return ossPath -> {
            String lockKey = null;
            try {
                // 从文件名中提取占位符及其值的映射
                Map<CertFilePlaceholderEnum, String> placeholder2value = getPlaceholderValueByExtractFileName(context, ossPath);
                if (placeholder2value == null) {
                    log.info("FundCertFile2OrderProcessor,文件名解析失败:{}", ossPath);
                    return;
                }
                // 根据占位符的值匹配相应的订单
                StageOrder stageOrder = matchOrder(placeholder2value);
                if (stageOrder == null) {
                    log.info("FundCertFile2OrderProcessor,文件名匹配订单失败:{},{}", ossPath, JSONObject.toJSONString(placeholder2value));
                    return;
                }
                lockKey = String.format(CERT_TRANSFER_FILE_KEY, stageOrder.getStageOrderNo(), context.getCertType());
                // 分布式锁，为了防止凭证被重复处理
                distributedLock.lock(lockKey);
                log.info("FundCertFile2OrderProcessor,bizSerial:{},placeholder2value:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(placeholder2value));

                //构建本次变更的凭证信息 BO
                CertDataInfoBo currChangeBo = getCertDataInfoBo(context, placeholder2value, stageOrder, ossPath);

                log.info("FundCertFile2OrderProcessor,bizSerial:{},currChangeBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(currChangeBo));

                //查询是否存在对应凭证信息
                List<CertDataInfo> certDataInfoList = certDataQueryService.listCertDataInfo(currChangeBo);

                //查询是否有已经存在的凭证信息
                CertDataInfo matchCertDataInfo = matchCertDataInfo(currChangeBo, certDataInfoList);

                log.info("FundCertFile2OrderProcessor,bizSerial:{},matchCertDataInfo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(matchCertDataInfo));
                //检查凭证信息是否已经处理过
                if (checkExist(matchCertDataInfo, context)) {
                    log.info("FundCertFile2OrderProcessor,文件已处理,{}", JSONObject.toJSONString(currChangeBo));
                    return;
                }

                // 转存文件，并且记录到数据库中
                transferFile2Record(currChangeBo, matchCertDataInfo);
            } catch (Exception e) {
                log.warn("FundCertFile2OrderProcessor,parseFile2Order,执行异常,{},{}", ossPath, JSONObject.toJSONString(context), e);
            } finally {
                if (lockKey != null) {
                    distributedLock.unlock(lockKey);
                }
            }

        };
    }

    /**
     * 根据提取的文件名获取占位符值
     * 该方法用于从给定的OSS对象摘要中提取文件名，并根据文件名规则匹配占位符值
     *
     * @param context 凭证文件匹配订单的上下文对象，包含凭证配置信息
     * @param ossPath       获取OSS对象的键值（包含路径和文件名）
     * @return 返回一个映射，键是占位符枚举，值是占位符对应的值如果匹配不到占位符，则返回null
     */
    private Map<CertFilePlaceholderEnum, String> getPlaceholderValueByExtractFileName(CertFilePullContext context, String ossPath) {
        // 获取配置对象
        CertConfigBo certConfigBo = context.getCertConfigBo();
        // 获取文件名占位符规则
        String fileNameRule = certConfigBo.getFileNameRule();
        // 获取OSS对象的键值（包含路径和文件名）
        // 去掉路径，只保留文件名部分
        int lastSlashIndex = ossPath.lastIndexOf('/');
        String fileName = null;
        if (lastSlashIndex != -1) {
            fileName = ossPath.substring(lastSlashIndex + 1);
        }
        // 根据文件名和文件名规则提取占位符及其值
        Map<CertFilePlaceholderEnum, String> placeholder2value = extractFileName(fileName, fileNameRule, FILE_SEPARATOR + certConfigBo.getFileType());
        // 如果提取结果为空，则记录日志信息
        if (placeholder2value == null) {
            log.info("FundCertFile2OrderProcessor,匹配不到占位符,{}", ossPath);
        }

        // 如果文件名包含占位符，则判断是否需要使用文件夹中的日期填充
        if (fileNameRule.contains(CertFilePlaceholderEnum.BIZ_DATE.getPlaceholder())) {
            // 如果文件中不存在日期，则使用文件夹中的日期填充到上下文
            placeholder2value.putIfAbsent(CertFilePlaceholderEnum.BIZ_DATE, DateUtils.dateToString(context.getBizDate(), DateStyle.YYYYMMDD));
        }
        // 返回提取的占位符及其值的映射
        return placeholder2value;
    }

    /**
     * 根据文件名和文件名规则提取占位符及其值
     * 该方法旨在将文件名（去除后缀）与预定义的占位符信息匹配，以Map的形式返回匹配的部分
     *
     * @param sampleFileName  样本文件名，用于提取信息
     * @param placeholderRule 占位符信息，作为匹配模式
     * @param fileType
     * @return 返回一个Map，其中键是CertFile2OrderPlaceholderEnum枚举类型，值是从样本文件名中提取的对应部分
     */
    public Map<CertFilePlaceholderEnum, String> extractFileName(String sampleFileName, String placeholderRule, String fileType) {
        // 移除样本文件名的后缀，以便进行后续的匹配处理
        String sampleFileNameByRmSuffix = sampleFileName.replace(fileType, "");
        // 初始化一个Map，用于存储匹配结果
        Map<CertFilePlaceholderEnum, String> placeholder2value = new HashMap<>();
        // 使用Splitter根据占位符分隔字符串
        Splitter splitter = Splitter.on(PLACEHOLDER_SEPARATOR);
        // 拆分样本文件名（已去除后缀），并将结果存储在 List 中
        List<String> sampleList = splitter.splitToList(sampleFileNameByRmSuffix);
        // 拆分模式文件名，并将结果存储在 List 中
        List<String> patternList = splitter.splitToList(placeholderRule);
        // 遍历样本和模式列表，将它们映射到Map中
        // 样本文件名 和 占位符规则 所处的下标一致
        for (int i = 0; i < sampleList.size(); i++) {
            // 根据占位符规则获取枚举类型，并将样本文件名中的对应部分作为值，存入Map
            if (CertFilePlaceholderEnum.getByPlaceholder(patternList.get(i)) != null) {
                placeholder2value.put(CertFilePlaceholderEnum.getByPlaceholder(patternList.get(i)), sampleList.get(i));
            }
        }
        // 返回填充了匹配结果的Map
        return placeholder2value;
    }


    /**
     * 根据凭证文件到订单的上下文和占位符到值的映射，匹配并返回对应的订单
     *
     * @param placeholder2value 占位符到实际值的映射，用于查询订单
     * @return 匹配到的订单对象，如果没有找到匹配的订单，则返回空对象或null
     */
    private StageOrder matchOrder(Map<CertFilePlaceholderEnum, String> placeholder2value) {
        // 初始化订单对象
        StageOrder stageOrder = new StageOrder();

        // 遍历占位符到值的映射，以确定订单的查询条件
        for (CertFilePlaceholderEnum placeholder : placeholder2value.keySet()) {
            // 获取当前占位符对应的值
            String value = placeholder2value.get(placeholder);
            // 根据不同的占位符，调用相应的服务方法来获取订单
            switch (placeholder) {
                case LOAN_RECEIPT_NO:
                    // 根据借款收据号获取订单
                    stageOrder = stageOrderService.getStageOrderWithBLOBByLoanReceiptNo(value);
                    break;
                case TRANS_SERIAL:
                    // 根据交易流水号获取订单
                    stageOrder = stageOrderService.getStageOrderWithBLOBByTransSerialNo(value);
                    break;
                case BIZ_SERIAL:
                    // 对于业务流水号，首先检查格式，并可能转换为UUID格式，然后获取订单
                    String bizSerial = value;
                    if (!bizSerial.contains("-")) {
                        // 转换成表中uuid格式
                        bizSerial = transferBizSerial(bizSerial);
                    }
                    // 根据bizSerial获取数据
                    stageOrder = stageOrderService.getStageOrderWithBLOBBizSerial(bizSerial);
                    break;
                case STAGE_ORDER_NO:
                    // 直接根据订单号获取订单
                    stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(value);
                    break;

            }
        }
        // 返回匹配到的订单
        return stageOrder;

    }


    /**
     * 匹配 存储中对应的凭证信息
     *
     * @param certDataInfoBo
     * @param certDataInfoList
     * @return
     */
    private CertDataInfo matchCertDataInfo(CertDataInfoBo certDataInfoBo, List<CertDataInfo> certDataInfoList) {
        if (CollectionUtils.isEmpty(certDataInfoList)) {
            return null;
        }
        // 如果是非代偿，则只能出现一条数据
        if (!CertTypeEnum.COMPENSATION.name().equals(certDataInfoBo.getCertType())) {
            CertDataInfo certDataInfo = certDataInfoList.get(0);
            return certDataInfo;
        } else {

            // 判断目的路径是否有对应凭证行数据
            CertDataInfo existTargetOss = certDataInfoList.stream().filter(a -> certDataInfoBo.getTargetOssIndex().equals(a.getTargetOssIndex())).findFirst().orElse(null);
            if (existTargetOss != null) {
                return existTargetOss;
            }

            // 代偿凭证的逻辑特殊
            // 根据期数 找凭证信息行
            if (StringUtils.isNotBlank(certDataInfoBo.getRsv2())) {
                CertDataInfo updateCertDataInfo = certDataInfoList.stream().filter(certDataInfo -> certDataInfoBo.getRsv2().equals(certDataInfo.getRsv2())).findFirst().orElse(null);
                if (updateCertDataInfo != null) {
                    return updateCertDataInfo;
                }
            }
            // 如果文件名不存在期次
            // 判断源路径是否有对应凭证行数据
            CertDataInfo existSourceOss = certDataInfoList.stream().filter(a -> certDataInfoBo.getSourceOssIndex().equals(a.getSourceOssIndex())).findFirst().orElse(null);
            if (existSourceOss != null) {
                return existSourceOss;
            }
            // 如果以上都不符合则取最新一条的一个目的路径为空的凭证行数据更新进去
            CertDataInfo lastCertData = certDataInfoList.stream().sorted(Comparator.comparing(CertDataInfo::getCreatedAt).reversed()).filter(a -> StringUtils.isBlank(a.getTargetOssIndex())).findFirst().orElse(null);
            return lastCertData;

        }

    }

    /**
     * 检查凭证数据信息是否需要更新
     * <p>
     * 此方法用于判断给定的凭证数据信息是否需要进行更新操作它基于两个条件来做出判断：
     * 1. 如果提供的凭证数据信息对象为空，则认为需要更新，因为没有现有数据的记录
     * 2. 如果凭证数据信息对象的源OSS索引为空或更新操作被强制执行（通过上下文对象判断），则认为需要更新
     *
     * @param matChCertDataInfo 凭证数据信息对象，包含凭证的相关数据
     * @param context           凭证文件拉取上下文，包含操作的上下文信息，如是否强制更新
     * @return 返回一个布尔值，表示是否需要更新凭证数据信息如果返回true，则需要更新；如果返回false，则不需要更新
     */
    private boolean checkExist(CertDataInfo matChCertDataInfo, CertFilePullContext context) {
        // 检查凭证数据信息对象是否为空
        if (matChCertDataInfo == null) {
            return false;
        }
        // 根据凭证数据信息的源OSS索引是否为空或上下文是否要求强制更新来决定是否需要更新
        return StringUtils.isNotBlank(matChCertDataInfo.getTargetOssIndex()) && !context.isIfForceUpdate();
    }


    /**
     * 构建并返回一个CertDataInfoBo对象，该对象包含了从凭证文件拉取上下文中提取的必要信息
     * 此方法主要用于组装凭证数据信息，以便在不同凭证的订单中使用
     *
     * @param context           凭证文件拉取上下文，包含了凭证类型、银行代码等信息
     * @param placeholder2value 占位符到实际值的映射，用于替换模板中的占位符
     * @param stageOrder        凭证性订单对象，包含了订单相关信息
     * @param sourceS3Index     源文件的S3索引
     * @return 返回一个构建好的CertDataInfoBo对象，包含源文件和目标文件的详细信息
     */
    private CertDataInfoBo getCertDataInfoBo(CertFilePullContext context, Map<CertFilePlaceholderEnum, String> placeholder2value, StageOrder stageOrder, String sourceS3Index) {

        // 获取目标文件全路径
        String targetS3Index = getTargetS3Index(context, stageOrder, placeholder2value.get(CertFilePlaceholderEnum.STAGE_NO), placeholder2value.get(CertFilePlaceholderEnum.BIZ_DATE));

        // 构建凭证数据信息对象，包含源文件和目标文件的详细信息
        CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                .uid(stageOrder.getUid())
                .certType(context.getCertType().name())
                .bankCode(context.getBank())
                .bankName(BankEnum.valueOf(context.getBank()).getBankName())
                .orderNo(stageOrder.getStageOrderNo())
                .sourceOssIndex(sourceS3Index)
                .targetOssIndex(targetS3Index)
                .bucketName(bucketName)
                .pullStatus(StatusEnum.SUCCESS.name())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .rsv2(placeholder2value.get(CertFilePlaceholderEnum.STAGE_NO))
                .stageOrder(stageOrder)
                .build();
        // 设置银行文件日期
        certDataInfoBo.setBankFileDate(context.getBizDateString());
        return certDataInfoBo;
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

    /**
     * 文件 匹配 订单
     *
     * @return
     */

    @Override
    public CertFilePullModeEnum filePullMode() {
        return CertFilePullModeEnum.FILE_2_ORDER;
    }

}
