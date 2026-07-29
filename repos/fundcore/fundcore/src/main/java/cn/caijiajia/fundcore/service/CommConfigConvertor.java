package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @desc ：通用配置 by业务场景转换器
 * @auth ：majc
 * @date ：2023/3/21
 **/
@Slf4j
@Component
public class CommConfigConvertor {

    @Autowired
    private Configs configs;

    public boolean ifBenefit(String bankName) {
        try {
            Map<String, List<String>> bankAssetidList = configs.getBankAssetidList();
            if (MapUtils.isEmpty(bankAssetidList)) {
                return false;
            }

            List<String> benefitBank = configs.getBankAssetidList().get("benefitBank");
            return CollectionUtils.isEmpty(benefitBank) ? false : benefitBank.contains(bankName);
        } catch (Exception e) {
            log.warn("获取配置异常,{}", bankName, e);
            return false;
        }
    }
}
