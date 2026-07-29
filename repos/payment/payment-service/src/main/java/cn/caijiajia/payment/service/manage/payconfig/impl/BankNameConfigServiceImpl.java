package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.BankForDeductBaseConfig;
import cn.caijiajia.payment.common.configuration.entity.BankForDeductBaseConfig.BankNameComponent;
import cn.caijiajia.payment.service.manage.payconfig.IBankNameConfigManageService;
import cn.caijiajia.payment.service.manage.payconfig.IBankNameInnerConfigService;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-05-28
 */
@Service
public class BankNameConfigServiceImpl implements IBankNameInnerConfigService, IBankNameConfigManageService {

    @Autowired
    private PaymentConfigs paymentConfigs;

    private Optional<BankNameComponent> queryOneByBankName(String bankName) {
        BankForDeductBaseConfig bankForDeduct = paymentConfigs.getBankForDeductBaseConfig();
        if (bankForDeduct == null || MapUtils.isEmpty(bankForDeduct.getBankNameMap())) {
            return Optional.empty();
        }
        BankNameComponent bankNameComponent = bankForDeduct.getBankNameMap().get(bankName);
        return Optional.ofNullable(bankNameComponent);
    }

    @Override
    public Optional<Long> splitDeductAmount(String bankName) {
        return queryOneByBankName(bankName).map(BankNameComponent::getSplitDeductAmount);
    }
}
