package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.LendSuccessUpdateBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.ICreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author MJC
 * @create 2021/8/23
 * @desc 授信信息变更 服务类
 **/
@Slf4j
@Service
public class CreditChangeService {

    @Autowired
    private CreditLimitService creditLimitService;

    @Autowired
    private List<ICreditLimitService> creditAvailableLimitServices;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    /**
     * 放款环节 同步授信额度
     *
     * @param updateBo
     */
    public void syncCreditLimitByLend(LendSuccessUpdateBo updateBo) {
        // 是否使用资方
        if (commonConfigs.getCreditInfoSupportFund().contains(updateBo.getBank())) {
            syncFundCreditLimit(updateBo.getUid(), updateBo.getBank(), updateBo.getAssetId());
            return;
        }

        // 添加放款成功后的可用额度更新
        creditLimitService.updateCreditLimitByEventListener(updateBo.getBank(), updateBo.getUid(), "syncCreditLimitByLend", updateBo.getAssetId());

        // 资方直接返回可用额度(厦门)
        if (updateBo.getAvailLimtiAmt() != null && updateBo.getAvailLimtiAmt() > 0) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(updateBo.getUid())
                    .bank(updateBo.getBank())
                    .assetId(updateBo.getAssetId())
                    .build());
            if (creditInfo != null) {
                creditInfoService.updateCreditAvailableAmount(creditInfo, new BigDecimal(updateBo.getAvailLimtiAmt()));
            }
        }
    }

    /**
     * 还款环节 同步授信额度
     *
     * @param uid
     * @param bank
     */
    public void syncCreditLimitByRepay(String uid, String bank, String assetId) {
        // 是否使用资方
        if (commonConfigs.getCreditInfoSupportFund().contains(bank)) {
            syncFundCreditLimit(uid, bank, assetId);
        }
    }


    /**
     * 同步资方可用额度、授信额度
     *
     * @param uid
     * @param bank
     */
    private void syncFundCreditLimit(String uid, String bank, String assetId) {
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build());
            ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), null);
            if (null == analysisService) {
                return;
            }
            CreditLimitBo creditLimitBo = analysisService.getCreditLimit(bank, uid, null, assetId);

            if (creditLimitBo != null) {
                creditInfoService.updateLimitByAccountant(creditInfo,
                        creditLimitBo.getCreditLimit() == null ? null : creditLimitBo.getCreditLimit().intValue(),
                        creditLimitBo.getCreditAvailableLimit() == null ? null : creditLimitBo.getCreditAvailableLimit().intValue());
                creditLimitChange(creditInfo.getUid(), creditLimitBo.getCreditLimit() == null ? null : creditLimitBo.getCreditLimit().intValue(), null, (creditLimitBo.getCreditAvailableLimit() == null ? null : creditLimitBo.getCreditAvailableLimit().intValue()));
            }
        } catch (Exception e) {
            log.warn("syncFundCreditLimit调用资方额度接口刷新额度uid={},bank={},e={}", uid, bank, e);
        }
    }

    /**
     * 记录授信信息变更操作日志
     *
     * @param uid
     * @param creditLimit
     */
    private void creditLimitChange(String uid, Integer creditLimit, String creditStatus, Integer availLimit) {
        if (creditLimit == null) {
            return;
        }
        lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(uid).limit(creditLimit).creditStatus(creditStatus).availableLimit(availLimit).build());
    }

}
