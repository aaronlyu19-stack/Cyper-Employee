package cn.caijiajia.fundcore.support;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 应用支持信息判断类
 *
 * @Author wangjingyuan
 * @Date 2019-06-25 09:27
 * @Version 1.0
 **/
@Slf4j
@Service
public class BankSupportCheckService {


    @Value("${spring.application.name}")
    private String fundcoreName;
    @Autowired
    private BankInfoConfigs configs;

    /**
     * 判断应用是否支持资方
     *
     * @param bank
     * @return
     */
    public boolean isAppSupportBank(String bank) {
        Map<String, List<String>> supportBankConfig = configs.getSupportBankConfig();
        if (supportBankConfig == null
                || supportBankConfig.get(fundcoreName) == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "应用支持资方信息未配置");
        }
        List<String> supportBanks = supportBankConfig.get(fundcoreName);
        return supportBanks != null && supportBanks.contains(bank);
    }

}
