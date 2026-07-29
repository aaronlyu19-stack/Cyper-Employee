package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName SettleCertNotifyFundService
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/14 15:48
 * @Version 1.0
 **/
@Service
public class ProofApplyCertService {


    @Autowired
    private CertDealBaseService certDealBaseService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    /**
     * 初始化certData表  文件状态直接在init时落数
     *
     * @param bo 上下文传播对象
     */
    public void initSettleCert(CertApplyGwTransBo bo) {
        CertDataInfoBo certData = CertDataInfoBo.builder()
                .uid(bo.getUid())
                .bankCode(bo.getBank())
                .bankName(BankEnum.valueOf(bo.getBank()).getBankName())
                .certType(bo.getStatusType().name())
                .orderNo(bo.getOrderNo())
                .bankFileDate(DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD))
                .rsv1(bo.getBizSerial())
                .rsv2(bo.getStageNo() != null ? bo.getStageNo().toString() : null)
                .build();
        certDealBaseService.saveInitCertDataInfo(certData);
    }

    /**
     * 根据场景获取BizSupport
     *
     * @param bo 凭证申请BO
     * @return 返回bizsupportEnum
     */
    public BizSupportEnum getCertApplyBizSupportEnum(CertApplyGwTransBo bo) {
        if (fundGatewayAdaptor.getFundGwConfigByKey(bo.getBank(), TransCodeEnum.COMM_CERT_APPLY) != null) {
            return BizSupportEnum.COMM_CERT_APPLY;
        }
        switch (bo.getStatusType()) {
            case SETTLE:
                return BizSupportEnum.SETTLE_CERT_APPLY;
            case LOAN:
                return BizSupportEnum.LEND_VOUCHERS_APPLY;
            default:
                return BizSupportEnum.SUBSTITUTE_PROOF_APPLY;

        }
    }


    /**
     * 根据场景获取参数
     *
     * @param bo 结构场景
     * @return
     */
    public TransCodeEnum getApplyTransCodeEnum(CertApplyGwTransBo bo) {
        if (fundGatewayAdaptor.getFundGwConfigByKey(bo.getBank(), TransCodeEnum.COMM_CERT_APPLY) != null) {
            return TransCodeEnum.COMM_CERT_APPLY;
        }
        switch (bo.getStatusType()) {
            case SETTLE:
                return TransCodeEnum.SETTLE_CERT_APPLY;
            case LOAN:
                return TransCodeEnum.LEND_VOUCHERS_APPLY;
            default:
                return TransCodeEnum.SUBSTITUTE_PROOF_APPLY;

        }
    }

    public TransCodeEnum getQueryTransCodeEnum(CertApplyGwTransBo bo) {
        if (fundGatewayAdaptor.getFundGwConfigByKey(bo.getBank(), TransCodeEnum.PROOF_SEARCH_QUERY) != null) {
            return TransCodeEnum.PROOF_SEARCH_QUERY;
        }
        switch (bo.getStatusType()) {
            case SETTLE:
                return TransCodeEnum.SETTLE_CERT_QUERY;
            case LOAN:
                return TransCodeEnum.LEND_VOUCHERS_QUERY;
            default:
                return TransCodeEnum.SUBSTITUTE_PROOF_QUERY;

        }
    }

    /**
     * 构建取数参数
     *
     * @param bo
     * @param stageOrder
     * @return
     */
    public JSONObject getData(CertApplyGwTransBo bo, StageOrder stageOrder) {

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        JSONObject data = new JSONObject();
        //发起申请的当前时间
        data.put(GwParamKeyConstant.AGREED_REPAY_DATE, DateUtils.getMinusMillisDatestr(0, DateStyle.YYYY_MM_DD));
        // 证明申请类型
        data.put(GwParamKeyConstant.PROOF_APPLY_TYPE, bo.getStatusType());
        // 证明申请流水号
        data.put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY));
        //取数
        JSONObject gwData = grayReleaseService.execute(stageOrder.getUid(), stageOrder.getFund(), stageOrder.getAssetId(),
                () -> obtainDataOld(stageOrder, bo),
                () -> fundStandardObtainDataService.standardObtainDataByScene(ObtainTypeEnum.VOUCHER_APPLICATION_CHECK.name(), ObtainParamBo.builder()
                        .uid(stageOrder.getUid())
                        .cardNo(stageOrder.getLendCardNo())
                        .bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId())
                        .lendAmount(stageOrder.getAmount())
                        .orderNo(stageOrder.getStageOrderNo())
                        .build()),
                "标准流程凭证取数-proofCertApply");
        data.put(GwParamKeyConstant.DATA, gwData);
        //获取授信id
        if (BankEnum.SRCBANK.name().equals(bo.getBank())) {
            ValidationLog validationLog = validationLogService.queryValidationbyByUid(bo.getUid(), bo.getLendCardNo());
            data.put("validationUid", validationLog == null ? null : validationLog.getMessage());
        }
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(bo.getUid());
        data.put("userApplyInfoResp", userApplyInfoResp);
        data.put("loanReceiptNo", stageOrder.getLoanReceiptNo());
        data.put("stageOrder", stageOrder);
        data.put("bizDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
        data.put("fundRepayTime", DateUtils.dateToString(stageOrder.getFundRepayTime(), DateStyle.YYYYMMDD));
        data.put("creditInfo", creditInfo);
        return data;
    }

    @Deprecated
    private JSONObject obtainDataOld(StageOrder order, CertApplyGwTransBo bo) {
        Map<String, Object> params = new HashMap<>();
        params.put("uid", order.getUid());
        params.put("orderNo", order.getStageOrderNo());
        JSONObject jsonObject = obtainDataService.obtainData(order.getFund(), ObtainTypeEnum.VOUCHER_APPLICATION_CHECK, params);
        // 自定义取数
        JSONObject selfJsonObject = null;
        List<ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(bo.getBank() + "/" + ObtainTypeEnum.VOUCHER_APPLICATION_CHECK);
        if (CollectionUtils.isEmpty(obtainDateExpressionBos)) {
            return jsonObject;
        }
        selfJsonObject = obtainDataService.obtainData(obtainDateExpressionBos, bo);
        if (jsonObject == null) {
            return selfJsonObject;
        }
        if (selfJsonObject == null) {
            return jsonObject;
        }
        jsonObject.putAll(selfJsonObject);
        return jsonObject;
    }

    /**
     * 完善cart_data信息
     *
     * @param bo
     */
    public void setSettleCert(CertApplyGwTransBo bo) {
        CertApplyResult result = bo.getCertApplyResult();
        CertDataInfoBo certData = CertDataInfoBo.builder()
                .bankCode(bo.getBank())
                .certType(bo.getStatusType().name())
                .orderNo(bo.getOrderNo())
                .pullStatus(result.getStatus().name())
                .sourceOssIndex(result.getPath())
                .bucketName(result.getBucketName())
                .bankFileDate(new SimpleDateFormat(DateStyle.YYYYMMDD.getValue()).format(new Date()))
                .rsv2(bo.getStageNo() != null ? bo.getStageNo().toString() : null)
                .build();

        if (StringUtils.isNotEmpty(bo.getCertApplyResult().getDownloadNo())) {
            certData.setTargetOssIndex(result.getPath());
        }
        if (StringUtils.isNotEmpty(bo.getCertApplyResult().getTargetPath())) {
            certData.setTargetOssIndex(result.getTargetPath());
        }
        certDealBaseService.saveEndCertDataInfo(certData);
    }


}
