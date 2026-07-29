package cn.caijiajia.fundcore.service.standcert.pullfile;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePlaceholderEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 根据凭证文件 匹配订单
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class FundFileGw2CertFileProcessor extends AbsCertFileProcessor {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private Configs configs;
    private static final String INTERFACE_ID = "d.%s.voucher.transfer";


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

            // 获取对应的订单信息
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(context.getStageOrderNo());
            // 初始化本次凭证信息对象
            CertDataInfoBo currCertBo = getCertDataInfoBo(stageOrder, context);

            log.info("FundFileGw2CertFileProcessor,bizSerial:{},currCertBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(currCertBo));

            //查询是否存在对应凭证信息
            List<CertDataInfo> certDataInfoList = certDataQueryService.listCertDataInfo(currCertBo);

            //查询是否有已经存在的凭证信息
            CertDataInfo matchCertDataInfo = matchCertDataInfo(currCertBo, certDataInfoList);

            log.info("FundFileGw2CertFileProcessor,bizSerial:{},matchCertDataInfo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(matchCertDataInfo));
            //检查凭证信息是否已经处理过
            if (checkExist(matchCertDataInfo, context)) {
                log.info("FundCertFile2OrderProcessor,文件已处理,{}", JSONObject.toJSONString(context));
                return;
            }
            JSONObject certOrderParamsBo = buildParamsBo(stageOrder, context, currCertBo);
            log.info("FundFileGw2CertFileProcessor,bizSerial:{},certOrderParamsBo:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(certOrderParamsBo));

            // 获取凭证配置
            CertConfigBo certConfigBo = context.getCertConfigBo();

            // 通过文件网关传输文件，并获取目标OSS索引
            String targetOssIndex = transferFileByFileGw(certOrderParamsBo, matchCertDataInfo, certConfigBo);
            log.info("FundFileGw2CertFileProcessor,bizSerial:{},targetOssIndex:{}", stageOrder.getBizSerial(), JSONObject.toJSONString(targetOssIndex));
            // 如果目标OSS索引为空，则记录警告日志并返回
            if (StringUtils.isBlank(targetOssIndex)) {
                log.warn("FundCertFile2OrderProcessor,获取不到对应的文件");
                return;
            }

            //检查凭证信息是否已经处理过
            if (checkExistTargetOssIndex(certDataInfoList, targetOssIndex)) {
                log.info("FundCertFile2OrderProcessor,oss转存后的地址已存在,无需处理,{},{}", targetOssIndex, JSONObject.toJSONString(certDataInfoList));
                return;
            }

            // 设置当前认证对象的目标OSS索引和Bucket名称
            currCertBo.setTargetOssIndex(targetOssIndex);
            currCertBo.setBucketName(bucketName);


            // 转存并存储
            saveRecord(currCertBo, matchCertDataInfo);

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
    private boolean checkExistTargetOssIndex(List<CertDataInfo> certDataInfoList, String targetOssIndex) {
        if (CollectionUtils.isEmpty(certDataInfoList)) {
            return false;
        }
        // 判断目的路径是否有对应凭证行数据
        CertDataInfo existTargetOss = certDataInfoList.stream().filter(a -> targetOssIndex.equals(a.getTargetOssIndex())).findFirst().orElse(null);
        return existTargetOss != null;
    }

    private void saveRecord(CertDataInfoBo currCertBo, CertDataInfo matchCertDataInfo) {
        try {
            currCertBo.setPullStatus(CertPullStatus.SUCCESS.name());
            // 保存凭证数据信息
            check2RecordCertData(currCertBo, matchCertDataInfo);
        } catch (Exception e) {
            log.warn("AbsCertFileProcessor,处理异常,{}", JSONObject.toJSONString(currCertBo));
            throw new RuntimeException(e);
        }
    }

    /**
     * 通过文件网关传输文件
     *
     * @param certOrderParamsBo 包含凭证订单参数的JSON对象
     * @param matchCertDataInfo
     * @param certConfigBo      凭证配置对象
     * @return 如果文件传输成功并满足特定条件，则返回文件的目标路径；否则返回null
     */
    private String transferFileByFileGw(JSONObject certOrderParamsBo, CertDataInfo matchCertDataInfo, CertConfigBo certConfigBo) {

        String interfaceId = certConfigBo.getInterfaceId();
        if (StringUtils.isBlank(interfaceId)) {
            // 使用默认的interfaceid 规则
            interfaceId = String.format(INTERFACE_ID, matchCertDataInfo.getBankCode().toLowerCase());
        }

        // filegw相关参数组装
        FileGwTransferReq req = FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(interfaceId)
                .extField(certOrderParamsBo)
                .build();

        // 检查匹配证书数据信息是否非空，来源OSS索引是否非空字符串，以及是否使用来源索引
        if (matchCertDataInfo != null && StringUtils.isNotBlank(matchCertDataInfo.getSourceOssIndex()) && Boolean.TRUE.equals(certConfigBo.getUseSourceIndex())) {
            req.setSrcPath(matchCertDataInfo.getSourceOssIndex());
        }

        // 记录文件网关请求内容
        log.info("FundFileGw2CertFileProcessor,文件网关请求内容：{}", JSON.toJSONString(req));

        // 发送文件传输请求并接收响应
        FileGwTransferResp response = fileGwTransferAdapter.transfer(req);

        // 记录文件网关返回内容
        log.info("FundFileGw2CertFileProcessor,文件网关返回内容：{}", JSON.toJSONString(response));

        // 网关返回成功且配置需要保存cert_data_info 才存库
        if (response != null && response.isAccept() && "2000".equals(response.getCode())) {
            // 返回文件的目标路径
            return response.getDstPath();
        }

        // 如果不满足条件，则返回null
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
            }
            // 根据资方文件日期是否有对应凭证行数据
            CertDataInfo updateCertDataInfo = certDataInfoList.stream().filter(certDataInfo -> certDataInfoBo.getBankFileDate().equals(certDataInfo.getBankFileDate())).findFirst().orElse(null);
            if (updateCertDataInfo != null) {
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
                .orderNo(stageOrder.getStageOrderNo()).pullStatus(StatusEnum.PROCESS.name())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .rsv2(context.getStageNo() == null ? null : context.getStageNo().toString())
                .bankFileDate(context.getBizDateString())
                .stageOrder(stageOrder)
                .build();
        return certDataInfoBo;
    }

    /**
     * 构建凭证订单参数对象
     * <p>
     * 该方法用于组装凭证订单参数对象（CertOrderParamsBo），基于代偿证明文件的上下文和匹配的凭证数据信息
     * 它主要处理的是从订单和凭证文件上下文中提取相关信息，并结合匹配到的凭证数据，形成一个完整的参数对象
     * 以便于后续的业务处理或请求发送
     *
     * @param stageOrder 订单对象，包含订单的相关信息
     * @param context    凭证文件拉取上下文，包含业务日期、号和凭证类型等信息
     * @param currCertBo 当前 bo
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
        certOrderParamsBo.put(CertFilePlaceholderEnum.PRO_NO.getPlaceholder(), configs.getFundAssetId() == null ? null : configs.getFundAssetId().get(stageOrder.getAssetId()));

        // 获取授信信息
        CreditInfo creditInfo = getCreditInfo(stageOrder);
        if (creditInfo != null) {
            certOrderParamsBo.put(CertFilePlaceholderEnum.CREDIT_NO.getPlaceholder(), creditInfo.getCreditNo());
            certOrderParamsBo.put(CertFilePlaceholderEnum.CREDIT_APPLY_NO.getPlaceholder(), creditInfo.getRsv1());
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
    }


    /**
     * 订单匹配文件
     *
     * @return
     */

    @Override
    public CertFilePullModeEnum filePullMode() {
        return CertFilePullModeEnum.FILEGW_2_FILE;
    }
}
