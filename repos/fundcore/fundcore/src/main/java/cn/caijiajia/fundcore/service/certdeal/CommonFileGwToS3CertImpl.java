package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.abconfig.common.constants.OperationEnum;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 陈烨婷
 * @date 2023/3/24 10:38 上午
 */
@Service
@Log4j2
public class CommonFileGwToS3CertImpl implements CertDealService {

    @Autowired
    private Configs configs;

    @Autowired
    private CertDealBaseService certDealBaseService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private CertDataInfoService certDataInfoService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    public static final String LOAN_RECEIPT_NO = "${loanReceiptNo}";

    public static final String STAGE_ORDER_NO = "${stageOrderNo}";

    public static final String TRANS_SERIAL = "${transSerial}";

    public static final String CREDIT_NO = "${creditNo}";

    public static final String CREDIT_APPLY_NO = "${creditApplyNo}";

    public static final String BIZ_SERIAL = "${bizSerial}";

    public static final String STAGE_NO = "${stageNo}";

    public static final String BIZ_DT = "${bizDt}";

    public static final String SETTLE_DT = "${settleDt}";

    public static final String APPLY_DT = "${applyDt}";

    @Override
    public void transferFile(CertExternalData certExternalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certExternalData.getBank());
            certDealBaseService.certFileTransfer(certExternalData);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 转存到fileGW和保存certdataInfo 数据
     *
     * @param stageOrder      订单号
     * @param loanReceiptNo   借据号
     * @param stageOrderNo    订单号
     * @param transSerial     还呗交易流水号
     * @param stageNo         期数
     * @param interfaceId     fileGw 接口id
     * @param dateStr         时间
     * @param certType        凭证类型
     * @param settleDt        结清时间
     * @param useBankFileDate 文件申请日
     * @param sourceFileGwUrl 源路径通配路径
     */
    public void transferFileGw(StageOrder stageOrder, String loanReceiptNo, String stageOrderNo, String transSerial, String stageNo, String interfaceId, String dateStr, String certType, String settleDt, boolean useBankFileDate, String sourceFileGwUrl, boolean saveDbFromFtoS) {
        log.info("当前转存的类型为:{},订单号为:{},saveDbFromFtoS为:{}", certType, stageOrderNo, saveDbFromFtoS);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        String creditNo = Objects.nonNull(creditInfo) ? creditInfo.getCreditNo() : "";
        String creditApplyNo = Objects.nonNull(creditInfo) ? creditInfo.getRsv1() : "";
        String bankFileDate = "";
        // 代偿证明文件网关方式
        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put("loanReceiptNo", loanReceiptNo);
        extFields.put("stageOrderNo", stageOrderNo);
        extFields.put("creditNo", creditNo);
        extFields.put("creditApplyNo", creditApplyNo);
        extFields.put("transSerial", transSerial);
        extFields.put("stageNo", stageNo);
        extFields.put("bizDt", dateStr);
        extFields.put("settleDt", settleDt);
        // certData申请日
        if (useBankFileDate) {
            List<CertDataInfo> certDataInfoList = certDataInfoService.queryCertDataInfo(certType, stageOrderNo);
            if (CertTypeEnum.COMPENSATION.name().equals(certType)) {
                certDataInfoList = certDataInfoList.stream()
                        .filter(certDataInfo ->
                                StringUtils.isBlank(certDataInfo.getRsv2())
                                        || Objects.equals(certDataInfo.getRsv2(), stageNo))
                        .collect(Collectors.toList());
            }
            if (CollectionUtils.isNotEmpty(certDataInfoList) && StringUtils.isNotBlank(certDataInfoList.get(0).getBankFileDate())) {
                bankFileDate = certDataInfoList.get(0).getBankFileDate();
                extFields.put("applyDt", bankFileDate);
                transferToFileGwAndSaveCertData(stageOrder, loanReceiptNo, stageOrderNo, transSerial, stageNo, interfaceId, dateStr, bankFileDate, certType, settleDt, sourceFileGwUrl, creditNo, creditApplyNo, extFields, saveDbFromFtoS);
            }
            return;
        }
        transferToFileGwAndSaveCertData(stageOrder, loanReceiptNo, stageOrderNo, transSerial, stageNo, interfaceId, dateStr, bankFileDate, certType, settleDt, sourceFileGwUrl, creditNo, creditApplyNo, extFields, saveDbFromFtoS);
    }

    // 转存到fileGW和保存certdataInfo 数据
    private void transferToFileGwAndSaveCertData(StageOrder stageOrder, String loanReceiptNo, String stageOrderNo, String transSerial,
                                                 String stageNo, String interfaceId, String dateStr, String applyDt, String certType, String settleDt,
                                                 String sourceFileGwUrl, String creditNo, String creditApplyNo,
                                                 HashMap<String, Object> extFields, boolean saveDbFromFtoS) {
        // filegw相关参数组装
        FileGwTransferReq req = FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(interfaceId)
                .extField(extFields)
                .build();
        log.info("代偿和放款证明文件网关请求内容：{}", JSON.toJSONString(req));
        FileGwTransferResp response = fileGwTransferAdapter.transfer(req);
        log.info("代偿和放款证明返回内容：{}", JSON.toJSONString(response));
        // 网关返回成功且配置需要保存cert_data_info 才存库
        if (response != null && response.isAccept() && "2000".equals(response.getCode()) && saveDbFromFtoS) {
            // 替换源路径
            String indexKey = sourceFileGwUrl
                    .replace(LOAN_RECEIPT_NO, loanReceiptNo)
                    .replace(STAGE_ORDER_NO, stageOrderNo)
                    .replace(TRANS_SERIAL, transSerial)
                    .replace(CREDIT_NO, creditNo)
                    .replace(CREDIT_APPLY_NO, creditApplyNo)
                    .replace(STAGE_NO, stageNo)
                    .replace(BIZ_DT, dateStr)
                    .replace(SETTLE_DT, settleDt)
                    .replace(APPLY_DT, applyDt);
            log.info("文件原路径为:{}", indexKey);
            CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                    .bankName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                    .bankCode(stageOrder.getFund())
                    .uid(stageOrder.getUid())
                    .bankFileDate(StringUtils.isBlank(applyDt) ? dateStr : applyDt)
                    .certType(certType)
                    .orderNo(stageOrderNo)
                    .bucketName(bucketName)
                    .sourceOssIndex(indexKey)
                    .targetOssIndex(response.getDstPath())
                    .build();
            certDealBaseService.saveCertDataInfo(certDataInfoBo, StringUtils.EMPTY);
        }
    }

    @Override
    public List<String> supportBanks() {
        return configs.getCertHandlerBanksBo().getFileGwToS3Handler();
    }
}
