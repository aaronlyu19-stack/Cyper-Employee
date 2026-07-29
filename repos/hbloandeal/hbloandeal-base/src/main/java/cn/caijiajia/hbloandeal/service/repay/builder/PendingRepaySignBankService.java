package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-12-18 10:50
 * @Description: 待还签约资方
 */
@Service
public class PendingRepaySignBankService {

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    /**
     * 获取签约资方
     *
     * @param bankMap <orderNo, bank>
     * @return
     */
    public String getSignBank(Map<String, String> bankMap) {
        Collection<String> banks = Optional.ofNullable(bankMap).orElseGet(Maps::newHashMap).values();
        for (String bank : banks) {
            if (assetBankConfigService.requireProtocolPayment(bank, null)) {
                return bank;
            }
        }
        return null;
    }

}
