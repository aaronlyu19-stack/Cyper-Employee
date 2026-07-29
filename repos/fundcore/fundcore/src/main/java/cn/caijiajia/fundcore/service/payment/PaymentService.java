package cn.caijiajia.fundcore.service.payment;

import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.RepaySplitAccountFactory;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * payemnt扣款，处理类
 *
 * @author 黄士民
 * @date 2024/10/22 10:43
 */
@Slf4j
@Service
public class PaymentService {

    @Value("${spring.application.name}")
    private String applicationName;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private RepaySplitAccountFactory repaySplitAccountFactory;

    @Autowired
    private JointLoanService jointLoanService;

    private static final String USER_APPLY_INFO_RESP = "userApplyInfoResp";

    /**
     * 调用payment扣款
     *
     * @param repayTransBo 还款业务流参数
     * @return 扣款结果
     */
    public UserPayResultResp paymentRepay(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        UserApplyInfoResp user = userApplyInfoResp(repayReq.getUid(), repayTransBo.getDataJson());
        String bank = repayReq.getBank();
        Integer amount = Optional.ofNullable(repayTransBo.getDeductAmount())
                .map(BigDecimal::intValue).orElse(repayReq.getRepayTotal());

        String bizCode = getBizCode(repayTransBo.getBank(), repayTransBo.getAssetId(), repayReq.getExt().getString("bizCode"));

        IRepaySplitAccountService repaySplitAccountService = repaySplitAccountFactory.findOrDefault(bank);
        List<MulShareInfo> mulShareInfos = repaySplitAccountService.mulShareInfos(repayTransBo);

        UserPayFormReq userPayFormReq = buildUserPayBasicParam(user, repayReq.getUid());
        userPayFormReq.setAmount(amount);
        userPayFormReq.setBizCode(bizCode);
        userPayFormReq.setCardNo(repayReq.getCardNo());
        userPayFormReq.setBizSerial(repayReq.getBizSerial());
        userPayFormReq.setMulShareInfos(mulShareInfos);
        return paymentFeignClient.userPayV2(userPayFormReq);
    }

    /**
     * 调用payment扣款
     *
     * @param repayListTransBo 还款业务流参数
     * @return 扣款结果
     */
    public UserPayResultResp repayListPaymentRepay(RepayListTransBo repayListTransBo) {
        try {
            RepayListsReq repayListsReq = repayListTransBo.getRepayListsReq();
            UserApplyInfoResp user = userApplyInfoResp(repayListsReq.getUid(), repayListTransBo.getDataJson());
            String bank = repayListsReq.getBank();
            // 这边DCP默认assetId扣款
            String bizCode = getBizCode(repayListTransBo.getBank(), repayListTransBo.getAssetId(), null);
            List<MulShareInfo> mulShareInfos = mulShareInfos(bank, repayListTransBo.getRepayTrialResp(), repayListsReq.getRepayTotal());

            UserPayFormReq userPayFormReq = buildUserPayBasicParam(user, repayListsReq.getUid());
            userPayFormReq.setAmount(repayListsReq.getRepayTotal());
            userPayFormReq.setBizCode(bizCode);
            userPayFormReq.setCardNo(repayListsReq.getCardNo());
            userPayFormReq.setBizSerial(repayListsReq.getBizSerial());
            userPayFormReq.setMulShareInfos(mulShareInfos);
            userPayFormReq.setCollaborativeEntity(Optional.ofNullable(repayListTransBo.getCollaborativeEntity()).orElse("SHKJ"));

            return paymentFeignClient.userPayV2(userPayFormReq);
        } catch (Exception e) {
            log.warn("流水号={},调用payment扣款异常", repayListTransBo.getBizSerial(), e);
        }
        return null;
    }

    /**
     * 构建基础的payment扣款请求字段
     *
     * @param user
     * @param uid
     * @return
     */
    private UserPayFormReq buildUserPayBasicParam(UserApplyInfoResp user, String uid) {
        UserPayFormReq userPayFormReq = new UserPayFormReq();
        userPayFormReq.setUid(uid);
        userPayFormReq.setCardType(CardTypeEnum.DEBIT);
        userPayFormReq.setCertificateNo(user.getIdentificationNo());
        userPayFormReq.setCertificateType(CertificateType.ID_CARD);
        userPayFormReq.setName(user.getName());
        userPayFormReq.setTransactionChannelSource(applicationName);
        return userPayFormReq;
    }

    /**
     * 获取分账金额
     *
     * @param bank
     * @param repayTrialResp
     * @param repayTotal
     * @return
     */
    public List<MulShareInfo> mulShareInfos(String bank, RepayTrialResp repayTrialResp, Integer repayTotal) {
        Integer shareAmount = getShareAmount(repayTrialResp, repayTotal);
        if (Objects.isNull(shareAmount)) {
            return new ArrayList<>();
        }
        String shareCode = Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(bank))
                .map(BankInfoConfig::getPaymentShareCode)
                .orElse(null);
        return Collections.singletonList(MulShareInfo.builder().shareCode(shareCode).shareAmount(shareAmount).build());
    }

    /**
     * 获取需要分账的金额，如果分账金额不为空，则直接返回，为空，拿总金额 - 试算金额 = 分给担保方的金额
     *
     * @param repayTrialResp
     * @param repayTotal
     * @return
     */
    private Integer getShareAmount(RepayTrialResp repayTrialResp, Integer repayTotal) {
        if (repayTrialResp != null && repayTrialResp.getShareAmount() != null) {
            return repayTrialResp.getShareAmount().intValue();
        }
        // 如果试算没有返回分账金额，则使用还款总金额 - 试算金额 = 分账金额
        Integer trialAmount = Optional.ofNullable(repayTrialResp)
                .map(RepayTrialResp::getTrialAmount)
                .map(BigDecimal::intValue)
                .orElse(null);
        if (Objects.isNull(repayTotal) || Objects.isNull(trialAmount)) {
            return null;
        }
        return repayTotal - trialAmount;
    }

    /**
     * 映射bizCode
     *
     * @param bank
     * @param assetId
     * @param bizCode
     * @return
     */
    private String getBizCode(String bank, String assetId, String bizCode) {
        // payment需要assetId时
        if (Objects.equals(paymentUseAssetId(bank), Boolean.TRUE)) {
            return assetId;
        } else {
            // 走担保方扣款时，需要上游告诉你bizCode
            return bizCode;
        }
    }

    /**
     * 判断是否使用资金包作为bizCode
     *
     * @param bank
     * @return
     */
    private Boolean paymentUseAssetId(String bank) {
        return Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(bank))
                .map(BankInfoConfig::getPaymentUseAssetId)
                .orElse(false);
    }

    /**
     * 获取用户信息
     *
     * @param uid
     * @param dataJson
     * @return
     */
    private UserApplyInfoResp userApplyInfoResp(String uid, JSONObject dataJson) {
        UserApplyInfoResp user = null;
        if (dataJson != null && dataJson.containsKey(USER_APPLY_INFO_RESP)) {
            user = JSON.parseObject(JSON.toJSONString(dataJson.get(USER_APPLY_INFO_RESP)), UserApplyInfoResp.class);
        }
        if (user != null) {
            return user;
        }
        return obtainUserInfoService.getUserInfo(uid);
    }

    /**
     * 调用payment查询扣款结果
     *
     * @param bizSerial
     * @return
     */
    public TransLogResp searchLogV2(String bizSerial, String bank) {
        try {
            SearchLogForm searchLogForm = new SearchLogForm();
            searchLogForm.setBizSerial(bizSerial);
            searchLogForm.setTransType(TransType.USER_PAY);
            return paymentFeignClient.searchLogV2(searchLogForm);
        } catch (Exception e) {
            log.warn("流水号={},调用payment查询扣款结果异常", bizSerial, e);
        }
        return null;
    }

    /**
     * 小贷调用 payment查询放款结果
     *
     * @param bizSerial 交易流水号
     * @return translog
     */
    public TransLogResp searchPaymentResultXD(String bizSerial, TransType transType) {
        try {
            SearchLogForm searchForm = new SearchLogForm();
            searchForm.setBizSerial(bizSerial);
            searchForm.setEntityTypeEnum(EntityTypeEnum.XD);
            searchForm.setTransType(transType);
            return paymentFeignClient.searchLogV2(searchForm);
        } catch (Exception e) {
            log.warn("流水号={},调用payment查询扣款结果异常", bizSerial, e);
        }
        return null;
    }

    /**
     * 防止小贷返回结果不一致导致超放，fundcore在小贷返回结果后，主动查询payment二次校验一下放款结果
     *
     * @param bizSerial 流水号
     * @param transType 交易类型
     * @return 校验结果
     */
    public boolean checkFocusLoanXdResult(String bizSerial, StatusEnum status, TransType transType) {
        TransLogResp paymentQueryResp = searchPaymentResultXD(bizSerial, transType);
        if (paymentQueryResp == null) {
            return false;
        }
        String paymentResult = paymentQueryResp.getResult();
        StatusEnum resultEnum = StatusEnum.PROCESS;
        if (TransResultStatus.FAILED.name().equals(paymentResult)) {
            resultEnum = StatusEnum.FAIL;
        }
        if (TransResultStatus.SUCCESS.name().equals(paymentResult)) {
            resultEnum = StatusEnum.SUCCESS;
        }
        return resultEnum == status;
    }

    /**
     * 校验是否需要走payment扣款
     *
     * @param bank
     * @param assetId
     * @param transType
     * @return
     */
    public boolean needPaymentDeduct(String bank, String assetId, String transType, String uid) {
        if (!Objects.equals(transType, cn.caijiajia.fundcore.enums.TransType.REPAY.name())) {
            return false;
        }

        String key = bank + "." + assetId;
        BankInfoConfig bankInfoConfig = getBankInfoConfig(key);
        if (bankInfoConfig == null) {
            bankInfoConfig = getBankInfoConfig(bank);
        }

        return Optional.ofNullable(bankInfoConfig)
                .map(BankInfoConfig::getPaymentDeductInRepay)
                .orElse(false);
    }

    private BankInfoConfig getBankInfoConfig(String key) {
        return Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(key)).orElse(null);
    }

}
