package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 回购切量工具（REQ-34927 哈银 D+50 回购）。
 * 判断是否 X 日起放款的"回购订单"——代偿 D+7 守卫、回购发起切量、信息流推送截止 三处共用，避免逻辑分叉。
 */
@Slf4j
public final class BuyBackCutUtil {

    private BuyBackCutUtil() {
    }

    /**
     * 是否 X 日起放款的"回购订单"（bizDate ≥ buyBackCutDate）。
     * 切量日取 bankProperties.&lt;fund&gt;.buyBackCutDate(yyyyMMdd)；未配 / 异常一律视为非回购（安全默认，保持原代偿行为）。
     */
    public static boolean isBuyBackOrder(Configs configs, StageOrder order) {
        try {
            Map<String, Object> bankMap = configs.getBankProperties().get(order.getFund());
            Object cut = bankMap == null ? null : bankMap.get("buyBackCutDate");
            if (cut == null) {
                return false;
            }
            Date cutDate = new SimpleDateFormat("yyyyMMdd").parse(cut.toString().split(":")[0]);
            return !order.getBizDate().before(cutDate);
        } catch (Exception e) {
            log.warn("判断回购订单切量配置异常,按非回购处理: " + e);
            return false;
        }
    }
}
