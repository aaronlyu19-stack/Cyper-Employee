package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.constant.AdmissionResult;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.req.CreditSubmitReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AgreementInfoResp;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditAccountService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.loanutil.enums.CreditStatusEnum.SUCCESS;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/1
 */
@Slf4j
@Service
public class MixedCreditFlowService {
    @Autowired
    private CommonCreditSubmitService commonCreditSubmitService;

    @Autowired
    private CreditAccessService creditAccessService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    ObtainCardService obtainCardService;

    @Autowired
    private CommonCreditAccountService CommonCreditAccountService;

    @Autowired
    private FundCoreService fundCoreService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private Configs configs;

    /**
     * 校验通过
     */
    private static final String PASS = "1";
    /**
     * 校验不通过
     */
    private static final String UNPASS = "0";

    public ApplyCreditResp mixCredit(ApplyCreditReq applyCreditReq) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(applyCreditReq.getUid())
                .bank(applyCreditReq.getBankEnum().name())
                .assetId(applyCreditReq.getAssetId() == null ? applyCreditReq.getBankEnum().name() : applyCreditReq.getAssetId().name())
                .build());
        CreditStatusEnum creditStatus = Optional.ofNullable(creditInfo).map(info -> CreditStatusEnum.valueOf(info.getCreditStatus())).orElse(CreditStatusEnum.UNCREATED);
        switch (creditStatus) {
            case SUCCESS:
                return buildApplyCreditResp(creditInfo.getCreditAvailableLimit(), SUCCESS);
            case DENIED:
                return buildApplyCreditResp(0, CreditStatusEnum.DENIED);
            case UNCREATED:
                return innerBeginCreditProcess(applyCreditReq);
            default:
                return buildApplyCreditResp(0, CreditStatusEnum.PROCESSING);
        }
    }

    public ApplyCreditResp innerBeginCreditProcess(ApplyCreditReq applyCreditReq) {
        String uid = applyCreditReq.getUid();
        String bank = applyCreditReq.getBankEnum().name();

        //撞库,刷新applyNo,防止申请单过期
        String result = fundCoreService.queryCreditAccess(uid, bank, null, null, null, null);
        if (result == null || AdmissionResult.UNPASS.toString().equals(result)) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "撞库不通过:用户准入失败", false);
            return ApplyCreditResp.builder().creditLimit(0).creditStatus(CreditStatusEnum.DENIED).build();
        }
        //1.查询撞库结果
        CreditPreInfo creditAccess = creditAccessService.selectLatestRecord(uid, bank, TransType.CREDIT_ADMISSION.name());
        if (creditAccess == null) {
            log.warn("未进行授信准入,用户id{}", uid);
            creditInfoService.insertDeniedInfo(applyCreditReq, "未进行授信准入", false);
            return ApplyCreditResp.builder().creditLimit(0).creditStatus(CreditStatusEnum.DENIED).build();
        }
        JSONObject jsonObject = JSONObject.parseObject(creditAccess.getExtFiled());
        String access = jsonObject.getString("access");
        String accountBind = jsonObject.getString("accountBind");
        String userStu = jsonObject.getString("userStu");
        if (UNPASS.equals(access)) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "撞库不通过:用户准入失败", false);
            return ApplyCreditResp.builder().creditLimit(0).creditStatus(CreditStatusEnum.DENIED).build();
        } else {
            if (UNPASS.equals(accountBind) && UNPASS.equals(userStu)) {
                boolean valid = creditFlowWithSubmit(creditAccess, applyCreditReq);
                if (valid) {
                    return CommonCreditAccountService.applyCredit(applyCreditReq);
                } else {
                    return buildApplyCreditResp(0, CreditStatusEnum.DENIED);
                }
            } else if (UNPASS.equals(accountBind) && PASS.equals(userStu)) {
                boolean valid = creditFlowWithoutSubmit(creditAccess, applyCreditReq);
                if (valid) {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                            .uid(applyCreditReq.getUid())
                            .bank(applyCreditReq.getBankEnum().name())
                            .assetId(applyCreditReq.getAssetId() == null ? applyCreditReq.getBankEnum().name() : applyCreditReq.getAssetId().name())
                            .build());
                    return buildApplyCreditResp(creditInfo.getCreditLimit(), CreditStatusEnum.valueOf(creditInfo.getCreditStatus()));
                } else {
                    return buildApplyCreditResp(0, CreditStatusEnum.DENIED);
                }
            } else {
                log.warn("账户状态不正常,用户id{}", uid);
                return buildApplyCreditResp(0, SUCCESS);

            }
        }
    }

    private boolean creditFlowWithoutSubmit(CreditPreInfo creditAccess, ApplyCreditReq applyCreditReq) {
        String uid = applyCreditReq.getUid();
        String bank = applyCreditReq.getBankEnum().name();
        //1.调用资方账户关系绑定
        CommonResult commonResult = commonCreditSubmitService.accountBind(bank, uid, creditAccess.getApplyNo());
        if (commonResult == null || StatusEnum.SUCCESS != commonResult.getStatus()) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "账户关系绑定失败", false);

            return false;
        }
        //2.初始化授信表
        String bizSerial = UUID.randomUUID().toString();
        ApplyCreditInfo applyCreditInfo = ApplyCreditInfo.builder()
                .uid(applyCreditReq.getUid())
                .bank(applyCreditReq.getBankEnum().name())
                .assetId(applyCreditReq.getAssetId() == null ? applyCreditReq.getBankEnum().name() : applyCreditReq.getAssetId().name())
                .bizSerial(bizSerial)
                .build();
        creditInfoService.insertOrUpdateCreditInfo(applyCreditInfo);
        //3.创建业务流进行额度的同步
        LendTransBo lendTransBo = buildlendTransBo(applyCreditReq, bizSerial);
        createCreditInfoSyncBizFlow(lendTransBo, bizSerial);
        return true;
    }

    private boolean creditFlowWithSubmit(CreditPreInfo creditAccess, ApplyCreditReq applyCreditReq) {
        String uid = applyCreditReq.getUid();
        String bank = applyCreditReq.getBankEnum().name();
        //1.调用资方账户关系绑定
        CommonResult commonResult = commonCreditSubmitService.accountBind(bank, uid, creditAccess.getApplyNo());
        if (commonResult == null || StatusEnum.SUCCESS != commonResult.getStatus()) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "账户关系绑定失败:" + commonResult.getRetMsg(), false);
            return false;
        }
        //2.获取请求参数信息
        CardVo cardVo = obtainCardService.getCardInfoByUid(uid);
        if (cardVo == null) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "未绑定储蓄卡", false);
            return false;
        }
        CreditSubmitReq creditSubmitReq = new CreditSubmitReq();
        creditSubmitReq.setUid(uid);
        creditSubmitReq.setBank(bank);
        creditSubmitReq.setCardNo(cardVo.getCardNo());
        //先默认职业为其他，后续会修改
        creditSubmitReq.setOccupationCode("4");
        //3.调用资方授信数据提交
        CreditCommonResult creditCommonResult = commonCreditSubmitService.submitData(creditSubmitReq, creditAccess);
        if (creditCommonResult == null || StatusEnum.SUCCESS != creditCommonResult.getStatus()) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "授信数据提交失败:" + commonResult.getRetMsg(), false);
            return false;
        }
        //4.调用资方查询授信协议
        AgreementInfoResp agreementInfoResp = commonCreditSubmitService.queryContract(creditSubmitReq.getBank(), creditSubmitReq.getUid(), creditAccess.getApplyNo());
        if (agreementInfoResp == null || StatusEnum.SUCCESS != agreementInfoResp.getStatus()) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "查询联营金条协议失败:" + agreementInfoResp.getRetMsg(), false);
            return false;
        }
        if (CollectionUtils.isEmpty(agreementInfoResp.getAgreementList())) {
            creditInfoService.insertDeniedInfo(applyCreditReq, "查询联营金条协议失败:" + agreementInfoResp.getRetMsg(), false);
            return false;
        }
        return true;
    }

    private void createCreditInfoSyncBizFlow(LendTransBo lendTransBo, String bizSerial) {
        Map<String, String> creaditProcessBsKey = configs.getCreditInfoSyncKey();
        String bsKey = creaditProcessBsKey.get(lendTransBo.getBank());
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, bizSerial, Maps.newHashMap(), lendTransBo);
    }

    private LendTransBo buildlendTransBo(ApplyCreditReq applyCreditReq, String bizSerial) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(applyCreditReq.getUid());
        lendForm.setBizSerial(bizSerial);
        lendForm.setBank(applyCreditReq.getBankEnum().name());
        JSONObject dataJson = new JSONObject();
        return LendTransBo.builder().bank(applyCreditReq.getBankEnum().name()).lendProcess(new LendProcessParam()).lendForm(lendForm).bizSupport(BizSupportEnum.CREDITINFO_SYNC).dataJson(dataJson).build();
    }

    private ApplyCreditResp buildApplyCreditResp(Integer creditLimit, CreditStatusEnum creditStatus) {
        return ApplyCreditResp.builder().creditLimit(creditLimit).creditStatus(creditStatus).build();
    }

}
