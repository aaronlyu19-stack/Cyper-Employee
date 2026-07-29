package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @ClassName LendSchemeUtils
 * @Description 试算
 * @Author wangzhenbin
 * @Date 2019/3/18 5:45 PM
 * @Version 1.0
 **/
@Service
public class LendSchemeUtils {

    @Autowired
    private Configs configs;

    /**
     * 小贷（等额本息）不展示
     * 上海银行（等本等费）展示日利率（年化/36000,合规要求）
     * 其他（等本等费） 展示月手续费率
     *
     * @param feeRateDsp
     * @param feeRate
     * @param assetId
     * @param bank
     * @return
     */
    public String calcFeeRateDsp(String feeRateDsp, String feeRate, String assetId, String bank) {
        if (BankConstants.FOCUS_LOAN.equals(bank) || BankConstants.BQD.equals(bank))
            return null;

        if (feeRateDsp != null)
            return feeRateDsp;

        if (StringUtils.isNotBlank(feeRate)) {
            String feeRateDspFormat = getFeeRateDspFormat(assetId);
            if (StringUtils.isNotBlank(feeRateDspFormat)) {
                // 万分之 两位小数
                String feeRateStr = RateUtil.formatDailyRate(new BigDecimal(feeRate));
                return feeRateDspFormat.replace("#feeRate", feeRateStr);
            }
        }
        return null;
    }

    /**
     * 费率标题展示
     */
    public String calcFeeTitle(String assetId) {
        String feeTitle = null;
        if (configs.getTrialConfig() != null) {
            feeTitle = LoandealUtils.mapGet(assetId, configs.getTrialConfig().getFeeTitles());
            if (feeTitle == null) {
                feeTitle = LoandealUtils.mapGet("DEFAULT", configs.getTrialConfig().getFeeTitles());
            }
        }
        return LoandealUtils.nvl(feeTitle, "手续费总计");
    }

    /**
     * 费率标题展示
     */
    private String getFeeRateDspFormat(String assetId) {
        if (configs.getTrialConfig() == null)
            return null;
        return LoandealUtils.mapGet(assetId, configs.getTrialConfig().getFeeResps());
    }


    /**
     * by 某个值去重
     *
     * @param keyExtractor
     * @param <T>
     * @return 断言
     */
    public <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>(16);
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    /**
     * 判断是否重复
     *
     * @param list
     * @param fieldExtractor
     * @param <T>
     * @return
     */
    public <T> boolean hasDuplicateField(List<T> list, Function<T, Object> fieldExtractor) {

        if (list.size() == 1) {
            return false;
        }

        long distinctCount = list.stream().map(fieldExtractor).distinct().count();
        if (1 == distinctCount) {
            return false;
        }
        return true;
    }
}
