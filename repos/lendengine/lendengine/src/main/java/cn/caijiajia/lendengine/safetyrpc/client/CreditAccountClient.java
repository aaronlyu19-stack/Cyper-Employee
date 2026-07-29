package cn.caijiajia.lendengine.safetyrpc.client;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.BizTypeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitCancelReq;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitConfirmReq;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.BalanceResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limingliang
 */
@Slf4j
@Component
public class CreditAccountClient {

    private final String tt_cash_code = "TT_CASH";
    private final String traffic_transfer_code = "TRAFFIC_TRANSFER";
    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;
    List<String> lightBusinessTypes = Lists.newArrayList(traffic_transfer_code, tt_cash_code);
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;
    @Autowired
    private Configs configs;

    /**
     * 借款资源Try操作，当前仅实现额度Try
     */
    public void accountLimitTry(LendApplyBo lendApplyBo, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitInput input, LoanServiceMapLeSceneEnum scene, Integer lendAmount) {
        UpdateAvailableLimitReq req = buildAvailableLimitReq(input, lendApplyBo, scene.getCode());
        if (lendAmount != null) {
            req.setAmount(lendAmount);
        }
        BalanceResp balanceResp;
        try {
            balanceResp = deductAvailableLimitTry(req);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("借款额度锁定发生异常，借款置失败处理中", lendApplyBo.fetchAccount()));
            throw e;
        }
        // 重复Try时获取不到v1,v2两个字段
        lendApplyBo.fetchAccount().setLv1PreAvailableLimit(balanceResp.getLv1PreAvailableLimit());
        lendApplyBo.fetchAccount().setLv2PreAvailableLimit(balanceResp.getLv2PreAvailableLimit());
    }

    /**
     * 轻资产额度查询
     *
     * @param uid     uid
     * @param assetId 资金包id
     * @return 轻资产额度信息
     */
    public UserLimitAccount accountLimitLight(String uid, String assetId) {
        String businessType = getAccountTypeLight(assetId);
        GetLimitReq req = GetLimitReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(businessType))
                .requireMarketLimit(false)
                .build();
        List<GetLimitResp> limitResps = creditAccountFeignClient.listLimitsV1(req);
        for (GetLimitResp resp : limitResps) {
            if (StringUtils.equals(resp.getBusinessType(), businessType)) {
                UserLimitAccount userLimitAccount = new UserLimitAccount();
                userLimitAccount.setAccountNo(resp.getAccountNo());
                userLimitAccount.setBusinessType(resp.getBusinessType());
                userLimitAccount.setActualAccountType(resp.getBusinessType());
                userLimitAccount.setLimit(resp.getRiskCreditAcl());
                userLimitAccount.setAvailableLimit(LEUtils.nvl(resp.getRiskAvailableAcl(), 0));
                userLimitAccount.setCreatedAt(resp.getCreatedDate());
                userLimitAccount.setFrozen(resp.getFrozen());
                return userLimitAccount;
            }
        }
        return null;
    }

    /**
     * 轻资产额度查询(查询 TT_CASH 和 TT)
     *
     * @param uid uid
     * @return 轻资产额度信息
     */
    public List<UserLimitAccount> accountLimitLight(String uid) {
        GetLimitReq req = GetLimitReq.builder()
                .uid(uid)
                .businessTypes(lightBusinessTypes)
                .requireMarketLimit(false)
                .build();
        List<GetLimitResp> limitResps = creditAccountFeignClient.listLimitsV1(req);
        if (CollectionUtils.isEmpty(limitResps)) {
            return null;
        }
        List<UserLimitAccount> result = new ArrayList<>();
        for (GetLimitResp resp : limitResps) {
            if (lightBusinessTypes.contains(resp.getBusinessType())) {
                UserLimitAccount userLimitAccount = new UserLimitAccount();
                userLimitAccount.setAccountNo(resp.getAccountNo());
                userLimitAccount.setBusinessType(resp.getBusinessType());
                userLimitAccount.setActualAccountType(resp.getBusinessType());
                userLimitAccount.setLimit(resp.getRiskCreditAcl());
                userLimitAccount.setAvailableLimit(LEUtils.nvl(resp.getRiskAvailableAcl(), 0));
                userLimitAccount.setCreatedAt(resp.getCreatedDate());
                userLimitAccount.setFrozen(resp.getFrozen());
                result.add(userLimitAccount);
            }
        }
        return result;
    }

    public BalanceResp deductAvailableLimitTry(UpdateAvailableLimitReq req) {
        BalanceResp balanceResp = creditAccountFeignClient.tryDeductAvailableLimit(req);
        if (balanceResp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LIMIT_ACCOUNT_TRY_EXCEPTION);
        }
        return balanceResp;
    }

    public void deductAvailableLimitConfirm(String transSerial, String uid) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.RISK_ACCOUNT_ENGINE_LIMIT_TCC_MIGRATE, uid, configs.getFunGraySwitchNew())) {
            // 额度接口切换
            UpdateAvailableLimitConfirmReq confirmReq = UpdateAvailableLimitConfirmReq.builder().uid(uid).transSerial(transSerial).build();
            creditAccountFeignClient.confirmDeductAvailableLimitV2(confirmReq);
        } else {
            creditAccountFeignClient.confirmDeductAvailableLimit(transSerial);
        }
    }

    public void deductAvailableLimitCancel(String transSerial, String uid) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.RISK_ACCOUNT_ENGINE_LIMIT_TCC_MIGRATE, uid, configs.getFunGraySwitchNew())) {
            // 额度接口切换
            UpdateAvailableLimitCancelReq limitCancelReq = UpdateAvailableLimitCancelReq.builder().uid(uid).transSerial(transSerial).build();
            creditAccountFeignClient.cancelDeductAvailableLimitV2(limitCancelReq);
        } else {
            creditAccountFeignClient.cancelDeductAvailableLimit(transSerial);
        }
    }

    private UpdateAvailableLimitReq buildAvailableLimitReq(LendApplyCommitInput input, LendApplyBo lendApplyBo, String scene) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        String deductLimitSerial = account.getDeductLimitSerial();
        if (StringUtils.isBlank(deductLimitSerial)) {
            deductLimitSerial = input.getBizSerial();
            account.setDeductLimitSerial(deductLimitSerial);
        }
        return UpdateAvailableLimitReq.builder()
                .uid(input.getUid())
                .businessType(getAccountType(account, lendRecordDataBo.getAssetId(), input.getLendSource()))
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .transSerial(deductLimitSerial)
                .event(AccountOperationTypeEnum.LEND)
                .limitDeductType(LimitDeductTypeEnum.NORMAL)
                .limitLockedId(lendApplyBo.getStageOrderNo())
                .requestSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()))
                .extraBizNo(lendApplyBo.getParentBizSerial())
                .flowScene(scene)
                .build();
    }

    /**
     * 目前不支持H5账户获取
     */
    private String getAccountType(LendApplyBo.Account account, String assetId, String lendSource) {
        String originAccountType = account.getAccountType();
        if (BizTypeEnum.isFLASH_PAY(originAccountType) || BizTypeEnum.isFLASH_PAY_EMPLOYEE(originAccountType)) {
            return BizTypeEnum.ENJOY_PAY.name();
        }

        //轻资产
        if (LightUtils.accountTypes.contains(originAccountType)) {
            return businessTypeBindUtil.bindLightBusinessType(originAccountType, assetId);
        }
        return bizFlowBizPojoGetter.accountTypeForLimitAccount(account.getProductCd(), lendSource);
    }

    private String getAccountTypeLight(String assetId) {
        //轻资产默认使用TT_CASH
        return businessTypeBindUtil.bindLightBusinessType(BusinessTypeEnum.TT_CASH.name(), assetId);
    }

}
