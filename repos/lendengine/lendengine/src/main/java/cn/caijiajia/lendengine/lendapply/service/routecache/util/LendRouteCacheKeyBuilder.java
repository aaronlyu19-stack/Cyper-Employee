package cn.caijiajia.lendengine.lendapply.service.routecache.util;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.hash.Funnel;
import com.google.common.hash.PrimitiveSink;
import org.apache.commons.lang3.StringUtils;

import static cn.caijiajia.lendengine.lendapply.util.LeBizUtils.concatBizTypeTagCodeSet;
import static cn.caijiajia.lendengine.lendapply.util.LeBizUtils.concatStringList;

/**
 * @author limingliang
 */
public class LendRouteCacheKeyBuilder {

    public static final Funnel<LendRouteV3Bo> FUNNEL = (LendRouteV3Bo from, PrimitiveSink into) -> into
            .putInt(TradeUtils.nvl(from.getLendAmount(), 0))
            .putInt(TradeUtils.nvl(from.getStage(), 0))
            .putUnencodedChars(concatBizTypeTagCodeSet(from.getBizTypeTagCodeSet()))
            .putUnencodedChars(StringUtils.trimToEmpty(from.getProductCd()))
            .putUnencodedChars(StringUtils.trimToEmpty(from.getCouponId()))
            .putUnencodedChars(StringUtils.trimToEmpty(from.getLendSource()))
            .putUnencodedChars(StringUtils.trimToEmpty(from.getUid()))
            .putUnencodedChars(StringUtils.trimToEmpty(from.getBizType()))
            .putBoolean(from.isSupportEquity())
            .putBoolean(from.isHasUsedEquity())
            .putUnencodedChars(concatStringList(from.getExcludeBanks()));

    private LendRouteCacheKeyBuilder() {
    }
}
