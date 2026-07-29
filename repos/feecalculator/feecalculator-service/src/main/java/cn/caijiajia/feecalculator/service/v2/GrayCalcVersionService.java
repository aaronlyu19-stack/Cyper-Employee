package cn.caijiajia.feecalculator.service.v2;

import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.service.Configs;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 算费灰度控制
 *
 * @author yinjiaqi
 * @Date 2020/9/20 21:23
 */
@Service
public class GrayCalcVersionService {

    @Autowired
    private Configs configs;

    public CalculatorVersionEnum grayCalc(String productCd, String bank, String uid) {
        Map<String, Map<String, List<String>>> trayCalcVersion = configs.getTrayCalcVersion();
        if (trayCalcVersion == null) {
            return CalculatorVersionEnum.ALL_IRR;
        }
        Map<String, List<String>> bankGray = trayCalcVersion.get(productCd);
        if (bankGray != null) {
            if (MapUtils.isEmpty(bankGray)) {
                return CalculatorVersionEnum.IRR_AND_APR;
            }
            List<String> uidGray = bankGray.get(bank);
            if (uidGray != null) {
                if (CollectionUtils.isEmpty(uidGray)) {
                    return CalculatorVersionEnum.IRR_AND_APR;
                }
                for (String uidPrefix : uidGray) {
                    if (uid.startsWith(uidPrefix)) {
                        return CalculatorVersionEnum.IRR_AND_APR;
                    }
                }
            }
        }
        return CalculatorVersionEnum.ALL_IRR;
    }
}
