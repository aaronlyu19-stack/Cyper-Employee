package cn.caijiajia.fundcore.service.standcert.pullfile;

import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePlaceholderEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 根据指定订单拉取凭证文件
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class FundOrder2CertFileProcessor extends AbsCertFileProcessor {


    /**
     * 标准源文件文件路径规则
     * CERT_DYBANK/LOAN/
     */
    public static final String ORDER2FILE_SOURCE_FILE_PATH = "CERT_%s/%s/";

    public static final String ORDER2FILE_SOURCE_FILE_PATH_BY_ASSET = "CERT_%s/%s/%s/";


    /**
     * 处理凭证文件到订单的匹配拉取
     *
     * @param context
     */
    @Override
    public void process(CertFilePullContext context) {
        try {
            // 检查上下文数据
            checkContext(context);

            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(context.getStageOrderNo());
            CertDataInfoBo currCertBo = getCertDataInfoBo(stageOrder, context);
            log.info("FundOrder2CertFileProcessor,bizSerial:{},certDataInfoBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(currCertBo));

            //查询是否存在对应凭证信息
            List<CertDataInfo> certDataInfoList = certDataQueryService.listCertDataInfo(currCertBo);

            //查询是否有已经存在的凭证信息
            CertDataInfo matchCertDataInfo = matchCertDataInfo(currCertBo, certDataInfoList);
            log.info("FundOrder2CertFileProcessor,bizSerial:{},matchCertDataInfo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(matchCertDataInfo));

            //检查凭证信息是否已经处理过
            if (checkExist(matchCertDataInfo, context)) {
                log.info("FundCertFile2OrderProcessor,文件已处理,{}", JSONObject.toJSONString(context));
                return;
            }
            JSONObject certOrderParamsBo = buildParamsBo(stageOrder, context, currCertBo);
            String sourceS3Index = getSourceS3Index(certOrderParamsBo, matchCertDataInfo, context);
            log.info("FundOrder2CertFileProcessor,bizSerial:{},certOrderParamsBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(certOrderParamsBo));
            log.info("FundOrder2CertFileProcessor,bizSerial:{},sourceS3Index:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(sourceS3Index));

            if (sourceS3Index == null) {
                log.warn("FundCertFile2OrderProcessor,文件路径规则组装异常,{}", JSONObject.toJSONString(certOrderParamsBo));
                return;
            }
            // 获取凭证配置
            CertConfigBo certConfigBo = context.getCertConfigBo();
            // 获取文件名中的期次
            String stageNo = getParamByFilenameRule(certConfigBo, certOrderParamsBo, CertFilePlaceholderEnum.STAGE_NO);
            // 获取文件名中的日期
            String bizDate = getParamByFilenameRule(certConfigBo, certOrderParamsBo, CertFilePlaceholderEnum.BIZ_DATE);
            // 组装目标路径
            String targetS3Index = getTargetS3Index(context, stageOrder, stageNo, bizDate);
            // 二次检查凭证信息是否已经处理过
            CertDataInfo certDataInfo = checkExistTargetOssIndex(certDataInfoList, targetS3Index);
            if (certDataInfo != null) {
                if (!context.isIfForceUpdate()) {
                    log.info("FundCertFile2OrderProcessor,文件已处理,{}", JSONObject.toJSONString(context));
                    return;
                }
                // 如果是强制更新，则变更一下目的路径相同的凭证对象，用于触发转存后，更新逻辑
                matchCertDataInfo = certDataInfo;
            }
            // 设置源路径
            currCertBo.setSourceOssIndex(sourceS3Index);
            // 设置目的路径
            currCertBo.setTargetOssIndex(targetS3Index);
            currCertBo.setBucketName(bucketName);

            log.info("FundOrder2CertFileProcessor,bizSerial:{},certDataInfoBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(currCertBo));

            // 转存并存储
            transferFile2Record(currCertBo, matchCertDataInfo);

        } catch (Exception e) {
            log.warn("FundOrder2CertFileProcessor,处理异常,{}", JSONObject.toJSONString(context), e);
        }

    }

    /**
     * 检查目标OSS索引是否存在于凭证数据列表中
     *
     * @param certDataInfoList 凭证数据列表
     * @param targetOssIndex   目标OSS索引
     * @return 如果目标OSS索引存在于凭证数据列表中，则返回false；否则返回true
     */
    private CertDataInfo checkExistTargetOssIndex(List<CertDataInfo> certDataInfoList, String targetOssIndex) {
        if (CollectionUtils.isEmpty(certDataInfoList)) {
            return null;
        }
        // 判断目的路径是否有对应凭证行数据
        CertDataInfo existTargetOss = certDataInfoList.stream().filter(a -> targetOssIndex.equals(a.getTargetOssIndex())).findFirst().orElse(null);
        return existTargetOss;
    }


    /**
     * 根据文件名规则获取对应的参数值
     *
     * @param certConfigBo      凭证配置对象，包含文件名规则等信息
     * @param certOrderParamsBo 凭证订单参数对象，包含各类凭证相关参数
     * @param placeholderEnum   凭证文件占位符枚举，用于指定文件名规则中的特定占位符
     * @return 如果文件名规则中包含指定的占位符，则返回该占位符对应的参数值；否则返回null
     */
    private String getParamByFilenameRule(CertConfigBo certConfigBo, JSONObject certOrderParamsBo, CertFilePlaceholderEnum placeholderEnum) {
        // 获取文件名规则
        String fileNameRule = certConfigBo.getFileNameRule();
        // 检查文件名规则中是否包含指定的占位符
        if (fileNameRule.indexOf(placeholderEnum.getPlaceholder()) >= 0) {
            // 如果包含，从凭证订单参数中获取并返回占位符对应的参数值
            return certOrderParamsBo.getString(placeholderEnum.getPlaceholder());
        }
        // 如果不包含，返回null
        return null;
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
            // 代偿凭证的逻辑特殊
            // 根据期数 找凭证信息行
            if (StringUtils.isNotBlank(certDataInfoBo.getRsv2())) {
                CertDataInfo updateCertDataInfo = certDataInfoList.stream().filter(certDataInfo -> certDataInfoBo.getRsv2().equals(certDataInfo.getRsv2())).findFirst().orElse(null);
                if (updateCertDataInfo != null) {
                    return updateCertDataInfo;
                }
            }   // 根据资方文件日期是否有对应凭证行数据
            CertDataInfo updateCertDataInfo = certDataInfoList.stream().filter(certDataInfo -> certDataInfoBo.getBankFileDate().equals(certDataInfo.getBankFileDate())).findFirst().orElse(null);
            if (updateCertDataInfo != null && StringUtils.isBlank(updateCertDataInfo.getTargetOssIndex())) {
                return updateCertDataInfo;
            }
            // 如果以上都不符合则取最新一条的凭证行数据
            CertDataInfo lastCertData = certDataInfoList.stream().sorted(Comparator.comparing(CertDataInfo::getCreatedAt).reversed()).filter(a -> StringUtils.isBlank(a.getTargetOssIndex())).findFirst().orElse(null);
            return lastCertData;
        }

    }

    /**
     * 构建凭证数据信息对象
     * 该方法根据订单和凭证文件拉取上下文，创建并返回一个包含相关凭证数据信息的CertDataInfoBo对象
     * 主要用于在凭证文件处理过程中，生成必要的数据信息，以便后续处理使用
     *
     * @param stageOrder 订单对象，包含订单相关信息
     * @param context    凭证文件拉取上下文，包含凭证类型、银行代码等信息
     * @return 返回构建好的CertDataInfoBo对象，包含源文件和目标文件的详细信息
     */
    private CertDataInfoBo getCertDataInfoBo(StageOrder stageOrder, CertFilePullContext context) {
        // 构建凭证数据信息对象，包含源文件和目标文件的详细信息
        CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                .uid(stageOrder.getUid())
                .certType(context.getCertType().name())
                .bankCode(context.getBank())
                .bankName(BankEnum.valueOf(context.getBank()).getBankName())
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(StatusEnum.PROCESS.name())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .rsv2(context.getStageNo() == null ? null : context.getStageNo().toString())
                .stageOrder(stageOrder)
                .build();
        // 设置银行文件日期
        certDataInfoBo.setBankFileDate(context.getBizDateString());
        return certDataInfoBo;
    }


    /**
     * 根据凭证配置和订单参数生成目标S3索引路径
     * 此方法用于构造凭证文件在S3存储中的目标路径，基于配置的文件命名规则和上下文信息
     *
     * @param certOrderParamsBo 凭证订单参数对象，包含订单相关的信息
     * @param matchCertDataInfo
     * @param context           凭证文件拉取上下文，包含了银行信息、凭证类型和凭证配置等
     * @return 返回构造的S3索引路径，如果文件名规则为空则返回null
     */
    private String getSourceS3Index(JSONObject certOrderParamsBo, CertDataInfo matchCertDataInfo, CertFilePullContext context) {
        // 获取凭证配置对象
        CertConfigBo certConfigBo = context.getCertConfigBo();

        // 检查证书数据信息是否非空，且其来源OSS索引是否已设置，同时证书配置中是否启用了来源OSS索引
        if (matchCertDataInfo != null && StringUtils.isNotBlank(matchCertDataInfo.getSourceOssIndex()) && Boolean.TRUE.equals(certConfigBo.getUseSourceIndex())) {
            // 如果所有条件均满足，则返回来源OSS索引
            return matchCertDataInfo.getSourceOssIndex();
        }
        // 检查文件名规则是否为空，为空则无法生成目标路径，直接返回null
        if (StringUtils.isBlank(certConfigBo.getFileNameRule())) {
            return null;
        }
        // 根据文件命名规则和订单参数生成文件名
        String fileName = getSourceFileName(certConfigBo.getFileNameRule(), certOrderParamsBo);
        // 使用银行信息和凭证类型格式化基础文件路径
        String filePath = StringUtils.isNotBlank(context.getAssetId()) ?
                String.format(ORDER2FILE_SOURCE_FILE_PATH_BY_ASSET, context.getBank(), context.getAssetId(), context.getCertType())
                : String.format(ORDER2FILE_SOURCE_FILE_PATH, context.getBank(), context.getCertType());

        // 拼接文件路径、文件名和文件后缀，生成完整的S3索引路径
        return filePath + fileName + FILE_SEPARATOR + certConfigBo.getFileType();
    }


    /**
     * 根据文件名规则和凭证订单参数生成文件名
     * 该方法通过将凭证订单参数中的值替换文件名规则中的占位符来构造最终的文件名
     *
     * @param fileNameRule      文件名规则，包含可能的占位符
     * @param certOrderParamsBo 凭证订单参数对象，包含实际参数值
     * @return 根据规则和参数生成的文件名
     */
    private String getSourceFileName(String fileNameRule, JSONObject certOrderParamsBo) {

        // 初始化文件名为文件名规则，随后将根据规则中的占位符进行替换
        String fileName = fileNameRule;

        // 遍历JSON对象的键集，对文件名中的占位符进行替换
        for (String key : certOrderParamsBo.keySet()) {
            if (certOrderParamsBo.get(key) == null) {
                continue;
            }
            // 将文件名规则中与JSON对象键对应的占位符替换为实际的参数值
            fileName = fileName.replace(key, certOrderParamsBo.getString(key));
        }

        // 返回经过替换后生成的文件名
        return fileName;
    }

    /**
     * 构建凭证订单参数对象
     * <p>
     * 该方法用于组装凭证订单参数对象（CertOrderParamsBo），基于代偿证明文件的上下文和匹配的凭证数据信息
     * 它主要处理的是从订单和凭证文件上下文中提取相关信息，并结合匹配到的凭证数据，形成一个完整的参数对象
     * 以便于后续的业务处理或请求发送
     *
     * @param stageOrder        订单对象，包含订单的相关信息
     * @param context           凭证文件拉取上下文，包含业务日期、号和凭证类型等信息
     * @param currCertBo        组装的当前 bo 对象
     * @return 返回构建好的CertOrderParamsBo对象，包含组装后的参数信息
     */
    private JSONObject buildParamsBo(StageOrder stageOrder, CertFilePullContext context, CertDataInfoBo currCertBo) {

        JSONObject certOrderParamsBo = new JSONObject();
        // 代偿证明文件网关方式
        certOrderParamsBo.put(CertFilePlaceholderEnum.STAGE_ORDER_NO.getPlaceholder(), stageOrder.getStageOrderNo());
        certOrderParamsBo.put(CertFilePlaceholderEnum.LOAN_RECEIPT_NO.getPlaceholder(), stageOrder.getLoanReceiptNo());
        certOrderParamsBo.put(CertFilePlaceholderEnum.TRANS_SERIAL.getPlaceholder(), stageOrder.getTransSerial());
        certOrderParamsBo.put(CertFilePlaceholderEnum.CREDIT_APPLY_NO.getPlaceholder(), stageOrder.getCreditApplyNo());
        if (StringUtils.isNotBlank(stageOrder.getFundAccountNo())) {
            certOrderParamsBo.put(CertFilePlaceholderEnum.FUND_ACCOUNT_NO.getPlaceholder(), stageOrder.getFundAccountNo());
        }
        certOrderParamsBo.put(CertFilePlaceholderEnum.BIZ_DATE.getPlaceholder(), context.getBizDateString());
        if (context.getStageNo() != null) {
            certOrderParamsBo.put(CertFilePlaceholderEnum.STAGE_NO.getPlaceholder(), context.getStageNo().toString());
        }
        certOrderParamsBo.put(CertFilePlaceholderEnum.APPLY_DATE.getPlaceholder(), currCertBo.getBankFileDate());
        certOrderParamsBo.put(CertFilePlaceholderEnum.CERT_TYPE.getPlaceholder(), context.getCertType().name());

        // 获取授信信息
        CreditInfo creditInfo = getCreditInfo(stageOrder);

        if (creditInfo != null) {
            certOrderParamsBo.put(CertFilePlaceholderEnum.CREDIT_NO.getPlaceholder(), creditInfo.getCreditNo());
            if (StringUtils.isBlank(stageOrder.getCreditApplyNo())){
                certOrderParamsBo.put(CertFilePlaceholderEnum.CREDIT_APPLY_NO.getPlaceholder(), creditInfo.getRsv1());
            }
        }


        //增加资方返回的放款流水号新字段
        if (stageOrder.getRespInfo() != null) {
            try {
                LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
                if (lendProcessParam != null && lendProcessParam.getFundLendApplyNo() != null) {
                    certOrderParamsBo.put(CertFilePlaceholderEnum.FUND_LEND_APPLY_NO.getPlaceholder(),
                            lendProcessParam.getFundLendApplyNo());
                }
            } catch (Exception e) {
                log.warn("解析respInfo为LendProcessParam失败, respInfo: {}", stageOrder.getRespInfo(), e);
            }
        }
        return certOrderParamsBo;
    }


    /**
     * 检查凭证文件拉取上下文中是否包含有效的订单号
     * 此方法旨在确保处理凭证文件之前，能够获取到有效的订单号，以防止因缺少订单号导致的处理错误
     *
     * @param context 凭证文件拉取的上下文对象，包含了处理凭证文件所需的各种信息
     * @throws RuntimeException 如果上下文中未提供订单号或者订单号为空，则抛出运行时异常
     */
    private void checkContext(CertFilePullContext context) {
        // 检查上下文中的订单号是否为空或空白，如果不符合要求，则抛出异常
        if (StringUtils.isBlank(context.getStageOrderNo())) {
            throw new RuntimeException("FundOrder2CertFileProcessor,未获取到订单号");
        }
        CertConfigBo certConfigBo = context.getCertConfigBo();
        if (StringUtils.isBlank(certConfigBo.getFileNameRule())) {
            throw new RuntimeException("FundOrder2CertFileProcessor,文件名规则未配置");
        }
    }


    /**
     * 订单匹配文件
     *
     * @return
     */

    @Override
    public CertFilePullModeEnum filePullMode() {
        return CertFilePullModeEnum.ORDER_2_FILE;
    }
}
