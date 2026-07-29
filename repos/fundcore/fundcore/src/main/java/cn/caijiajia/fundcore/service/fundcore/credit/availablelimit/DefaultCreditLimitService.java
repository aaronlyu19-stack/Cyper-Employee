package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.credit.JointLoanCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 客户授信可用额度service
 * 默认通过本地订单表和还款计划表计算
 * 如果资方提供额度查询接口，调资方额度查询接口
 */
@Service
@Slf4j
public class DefaultCreditLimitService implements ICreditLimitService {

    @Autowired
    private CreditLimitService creditLimitService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private JointLoanCreditLimitService jointLoanCreditLimitService;

    @Override
    public CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId) {
        return null;
    }

    @Override
    public void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId) {
        this.creditLimitService.recoveryCredit(bank,uid,amount.intValue(), assetId);
    }

    @Override
    public void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        this.creditLimitService.drawCredit(bank,uid,amount.intValue(),assetId);
    }

    @Override
    public void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        FundConfigBasicConfig basicConfig = configurationService.getBasicConfig(bank, assetId);
        Boolean jointLoan = basicConfig.getPartnerBasicConfigModule().getJointLoan();
        if (BooleanUtils.isTrue(jointLoan)) {
            jointLoanCreditLimitService.availableLimitRefresh(basicConfig, bank, uid, assetId);
            return;
        }
        this.creditLimitService.recalculateCreditAvailableLimit(bank,uid,assetId);
    }
}
