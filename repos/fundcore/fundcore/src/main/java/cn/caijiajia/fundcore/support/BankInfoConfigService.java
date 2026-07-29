package cn.caijiajia.fundcore.support;

import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 资方信息配置服务类
 *
 * @Author wangjingyuan
 * @Date 2020/12/18 10:26 上午
 * @Version 1.0
 **/
@Slf4j
@Service
public class BankInfoConfigService {

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    /**
     * 获取资方名称信息
     *
     * @param bank
     * @param assetId
     * @return
     */
    public BankInfoConfig getBankInfoConfig(String bank, String assetId) {
        // 如果assetId为空则执行获取bank对应值
        if (Strings.isNullOrEmpty(assetId)) {
            return getBankInfoConfigInternal(bank);
        }

        // 如assetId不为空则获取bank.assetId对应值
        BankInfoConfig bankInfoConfig = getBankInfoConfig(bank + "." + assetId, null);
        // 未获取成功则获取bank对应值
        if (bankInfoConfig == null) {
            bankInfoConfig = getBankInfoConfig(bank, null);
        }
        return bankInfoConfig;
    }

    /**
     * 获取资方名称信息
     *
     * @param bank
     * @return
     */
    public BankInfoConfig getBankInfoConfig(String bank) {
        return getBankInfoConfig(bank, null);
    }

    /**
     * 获取资方信息
     *
     * @param bank
     * @return
     */
    public BankInfoConfig getBankInfoConfigInternal(String bank) {
        return bankInfoConfigs.getBankInfoConfig() != null ?
                bankInfoConfigs.getBankInfoConfig().get(bank) : null;
    }
}
