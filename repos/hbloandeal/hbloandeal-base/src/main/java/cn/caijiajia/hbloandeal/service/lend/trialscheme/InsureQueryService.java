package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.hbloandeal.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * @ClassName TrialInsureQueryService
 * @Description 保险信息展示
 * @Author wangzhenbin
 * @Date 2019/3/19 3:50 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class InsureQueryService {

    @Autowired
    private Configs configs;

    /**
     * 放款机构是否支持保险
     *
     * @param bank
     * @return
     */
    public boolean isSupport(String bank) {
        boolean isSupportInsure = true;
        Map<String, Object> bankIsSupportInsure = configs.getBankIsSupportInsure();
        if (bankIsSupportInsure != null && bankIsSupportInsure.containsKey(bank)) {
            isSupportInsure = Boolean.parseBoolean((String) bankIsSupportInsure.get(bank));
        }
        return isSupportInsure;
    }
}
