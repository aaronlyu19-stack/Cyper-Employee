package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @ClassName RepaymentWayConfig
 * @Author wangzhenbin
 * @Date 2019/3/19 8:48 PM
 * @Version 1.0
 **/
@Setter
@Getter
public class RepaymentWayConfig {

    private Map<RepaymentWay, RepaymentWayResource> repaymentWayResourceMap;

    @Setter
    @Getter
    private static class RepaymentWayResource {
        private String title;
        private String iconUrl;
        private String tips;
    }

    public static RepaymentWayBo getRepaymentWay(RepaymentWay wayType, RepaymentWayConfig config) {
        Args.notNull(wayType, "wayType");
        if (config == null || MapUtils.isEmpty(config.repaymentWayResourceMap) || !TradeUtils.containsKey(config.repaymentWayResourceMap, wayType)) {
            return getDefaultRepaymentWay(wayType);
        }
        RepaymentWayResource resource = TradeUtils.safeGet(wayType, config.repaymentWayResourceMap);
        RepaymentWayBo repaymentWayBo = RepaymentWayBo.builder().build();
        repaymentWayBo.setTitle(resource.title);
        repaymentWayBo.setIconUrl(resource.iconUrl);
        repaymentWayBo.setTips(resource.tips);
        repaymentWayBo.setRepaymentWayType(wayType);
        return repaymentWayBo;
    }

    private static RepaymentWayBo getDefaultRepaymentWay(RepaymentWay wayType) {
        RepaymentWayBo repaymentWayBo = RepaymentWayBo.builder().build();
        repaymentWayBo.setRepaymentWayType(wayType);
        if (RepaymentWay.REPAY_ANY == wayType) {
            repaymentWayBo.setTitle("随借随还");
            repaymentWayBo.setIconUrl("");
            repaymentWayBo.setTips("提前结清，按日计息");
        } else if (RepaymentWay.REPAY_BY_STAGE_PLAN == wayType) {
            repaymentWayBo.setTitle("分期付款");
            repaymentWayBo.setIconUrl("");
            repaymentWayBo.setTips("按期定时还款");
        }
        return repaymentWayBo;
    }
}
