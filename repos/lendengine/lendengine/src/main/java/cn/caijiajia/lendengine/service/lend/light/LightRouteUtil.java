package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingContext;

import java.util.List;

/**
 * 轻资产路由工具类
 *
 * @author fuxiaofei
 * at 2022/9/13 4:33 下午
 */
public class LightRouteUtil {

    public static void buildLightSortSparklingContext(LightLendRouteContext context,
                                                      LightFundRouteStepEnum fundSource,
                                                      List<String> bankNameList,
                                                      Integer allowPreLoan,
                                                      boolean isLightPreLoan) {
        LightSortSparklingContext sortSparklingContext = LightSortSparklingContext.builder().fundSource(fundSource)
                .bankNameList(bankNameList).allowPreLoan(allowPreLoan)
                .lightPreLoan(isLightPreLoan).build();
        context.getLightFundInfo().setLightSortSparklingContext(sortSparklingContext);

    }
}
