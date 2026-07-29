package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ApplyTypeEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 结清证明申请shibushi
 */
@Slf4j
@Component
public class SettleCertNotifyFundProcess extends AutoNameProcess<SettleCertGwTransBo> {

    private static final List<String> bankCollection = Lists.newArrayList(BankEnum.SRCBANK.name(),BankEnum.AIBANK.name(),BankEnum.CITICCFC.name(),BankEnum.HRBBCF.name(),BankEnum.AIBANKDCP.name(),
            BankEnum.QINNOBANK.name(), BankEnum.BQDBANK.name(), BankEnum.XISHANG.name(), BankEnum.HRBANK.name(),BankEnum.FMBANK.name(),BankEnum.CZBANK.name(),BankEnum.FMXWDBANK.name());

    private static final List<String> bankSftpCollection = Lists.newArrayList(BankEnum.YILLION.name());

    private final String QINNO_LOGO_LENDING = "LOAN";
    private final String QINNO_LOGO_COMPEN = "COMPENSATION";
    private final String QINNO_LOGO_SETTLE = "SETTLE";
    private final String QINNO_LOGO_SUCCESS = "SUCCESS";
    private final String QINNO_LOGO_PROCESS = "PROCESS";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    CertDealBaseService certDealBaseService;

    @Autowired
    ConfigurationService configurationService;

    @Autowired
    ValidationLogService validationLogService;

    /**
     *StatusType 区分新旧业务逻辑 1.清证明Settle 2。放款凭证Lending 3.代偿证明Substitute
     * @param context 上下文对象
     * @param bo 流传输对象
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {
        if (bankCollection.contains(bo.getBank())) {
            if (!StringUtils.isEmpty(bo.getStatusType())) {
                if(bankSftpCollection.contains(bo.getBank())){
                    insertCertDataInfo(SettleCertResult.builder().status(StatusEnum.PROCESS).build(),bo);
                    return next();
                }else{
                    Map<String, Object> params = new HashMap<>();
                    StageOrder order = JSON.parseObject(bo.getData().toJSONString(), StageOrder.class);
                    params.put("uid", order.getUid());
                    params.put("orderNo", order.getStageOrderNo());
                    JSONObject datas = obtainDataService.obtainData(bo.getBank(), ObtainTypeEnum.VOUCHER_APPLICATION_CHECK, params);
                    JSONObject selfData = obtainDataService.obtainDate(bo.getBank(), ObtainTypeEnum.VOUCHER_APPLICATION_CHECK, bo);
                    Optional.ofNullable(selfData).ifPresent(selfJson -> datas.putAll(selfJson));

                    JSONObject data = new JSONObject();
                    //发起申请的当前时间
                    data.put(GwParamKeyConstant.AGREED_REPAY_DATE, DateUtils.getMinusMillisDatestr(0, DateStyle.YYYY_MM_DD));
                    //放款类型
                    data.put(GwParamKeyConstant.LOAN_TYPE, bo.getStatusType());
                    //取数
                    data.put(GwParamKeyConstant.DATA, selfData);
                    //获取授信id
                    data.put("validationUid", validationLogService.queryValidationbyBankLog(order.getUid(),order.getLendCardNo()));
                    UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(bo.getUid());
                    data.put("userApplyInfoResp", userApplyInfoResp);
                    data.put("loanReceiptNo", order.getLoanReceiptNo());
                    //担保公司  data.put("guaranteeFirm", configurationService.getGuaranteeCompany(bo.getBank(), order.getAssetId()));
                    SettleCertResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), getTransCodeEnum(bo), data.toJSONString(), SettleCertResult.class);
                    if(result != null && insertCertDataInfo(result, bo)) {
                        return next();
                    }
                }
                return pause();
            }else {
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(bo.getUid());
                bo.getData().put(GwParamKeyConstant.BIZ_SERIAL, bo.getBizSerial());
                bo.getData().put(GwParamKeyConstant.MOBILE, userInfo.getMobile());
                SettleCertResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.SETTLE_CERT_NOTIFY_FUND, bo.getData().toJSONString(), SettleCertResult.class);
                if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
                    bo.setIosuNo(result.getIosuNo());
                    bo.getData().put("iosuNo", bo.getIosuNo());
                    return next();
                }
                return pause();
            }
        }
        return next();
    }

    /**
     * 获取请求接口
     * @param bo 结构场景
     * @return
     */
    public TransCodeEnum getTransCodeEnum(SettleCertGwTransBo bo){
        if (ApplyTypeEnum.LENDINGPROOF.getApplyType().equals(bo.getStatusType())) {
            return   TransCodeEnum.LEND_VOUCHERS_APPLY;
        }
        if (ApplyTypeEnum.SUBSTITUTIONPROOF.getApplyType().equals(bo.getStatusType())) {
            return TransCodeEnum.SUBSTITUTE_PROOF_APPLY;
        }
        if (ApplyTypeEnum.SETTLEMENTPROOF.getApplyType().equals(bo.getStatusType())) {
            return TransCodeEnum.SETTLE_CERT_APPLY;
        }
        throw new RuntimeException("未知的凭证类型");
    }

    /**
     * 將值存入CertData表中
     * @param result 拉取结果
     * @param bo  场景参数
     * @return
     */
    public boolean insertCertDataInfo(SettleCertResult result, SettleCertGwTransBo bo) {
        StageOrder order = JSON.parseObject(bo.getData().toJSONString(), StageOrder.class);
        CertDataInfoBo certData = CertDataInfoBo.builder()
                .uid(bo.getUid())
                .bankCode(bo.getBank())
                .bankName(BankEnum.valueOf(bo.getBank()).getBankName())
                .certType(getCertType(bo))
                .orderNo(order.getStageOrderNo())
                .bankFileDate(DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD))
                .pullStatus(StatusEnum.SUCCESS.equals(result.getStatus()) ? QINNO_LOGO_SUCCESS : QINNO_LOGO_PROCESS)
                .sourceOssIndex(Optional.ofNullable(result.getPath()).orElse(""))
                .bucketName(Optional.ofNullable(result.getBucketName()).orElse(""))
                .rsv1(bo.getBizSerial())
                .build();

        if(BankEnum.FMBANK.name().equals(bo.getBank()) || BankEnum.FMXWDBANK.name().equals(bo.getBank())){
            certData.setTargetOssIndex(Optional.ofNullable(result.getPath()).orElse(""));
        }
        certDealBaseService.saveInitCertDataInfo(certData);
        return  StatusEnum.SUCCESS.equals(result.getStatus());
    }


    /**
     *获取凭证类型
     * @param bo
     * @return
     */
    public String getCertType(SettleCertGwTransBo bo) {
        if(ApplyTypeEnum.LENDINGPROOF.getApplyType().equals(bo.getStatusType())){
            return QINNO_LOGO_LENDING;
        }
        if(ApplyTypeEnum.SUBSTITUTIONPROOF.getApplyType().equals(bo.getStatusType())){
            return QINNO_LOGO_COMPEN;
        }
        if(ApplyTypeEnum.SETTLEMENTPROOF.getApplyType().equals(bo.getStatusType())){
            return QINNO_LOGO_SETTLE;
        }
        return "";
    }
}
