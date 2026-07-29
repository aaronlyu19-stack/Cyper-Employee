package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
public class LeBizTypeTagUtils {

    public static final Set<BizTypeTagCode> PROTOCOL_PAYMENT_SUPPORTED_TAG = Sets.immutableEnumSet(BizTypeTagCode.QUICK_LEND, BizTypeTagCode.TIMED_LEND);

    public static final Set<BizTypeTagCode> NO_SUPPORT_OPEN_ACCT_TAG = Sets.immutableEnumSet(BizTypeTagCode.QUICK_LEND, BizTypeTagCode.QUICK_LEND_V2,
            BizTypeTagCode.QUICK_LEND_V3, BizTypeTagCode.CALLBOX, BizTypeTagCode.QUICK_LEND_V4);
    /**
     * 不支持轻资产兜底路由的场景
     */
    public static final Set<BizTypeTagCode> NOT_SUPPORT_LIGHT_ROUTE_BOTTOM_FLOW_TAG = Sets.immutableEnumSet(BizTypeTagCode.QUICK_LEND, BizTypeTagCode.QUICK_LEND_V2,
            BizTypeTagCode.QUICK_LEND_V3, BizTypeTagCode.TIMED_LEND, BizTypeTagCode.CALLBOX, BizTypeTagCode.QUICK_LEND_V4);

    private LeBizTypeTagUtils() {
    }

    public static String fixBizTypeTag(String bizTypeTag) {
        if (StringUtils.isBlank(bizTypeTag)) {
            return bizTypeTag;
        }
        return Arrays.stream(StringUtils.split(bizTypeTag, ","))
                .map(StringUtils::trim)
                .filter(StringUtils::isNotBlank)
                .map(LeBizTypeTagUtils::fixAnyRepayTag)
                .collect(Collectors.joining(","));
    }

    /**
     * 返回交集中任意一个元素
     *
     * @param comparedTagSet 原始的，被比较的列表
     * @param reqTagSet      请求的列表
     * @return 交集中任意一个元素
     */
    public static Optional<BizTypeTagCode> intersectionAny(Set<BizTypeTagCode> comparedTagSet, Set<BizTypeTagCode> reqTagSet) {
        Set<BizTypeTagCode> tagCodeSet = Sets.intersection(comparedTagSet, reqTagSet);
        if (tagCodeSet.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(tagCodeSet.iterator().next());
    }

    public static Set<BizTypeTagCode> parseBizTypeTag(String bizTypeTag) {
        if (StringUtils.isBlank(bizTypeTag)) {
            return Sets.newHashSet();
        }
        return Arrays.stream(StringUtils.split(bizTypeTag, ","))
                .map(StringUtils::trim)
                .filter(StringUtils::isNotBlank)
                .map(LeBizTypeTagUtils::fixAnyRepayTag)
                .map(tagItem -> parseTagItem(tagItem, bizTypeTag))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    private static Optional<BizTypeTagCode> parseTagItem(String tagItem, String bizTypeTag) {
        Optional<BizTypeTagCode> tagCode = EnumUtils.getIfPresent(BizTypeTagCode.class, tagItem);
        if (!tagCode.isPresent()) {
            LELog.warn(log, null, () -> String.format(ErrorRspCode.ENUM_CONVERT_EXCEPTION.getMsg(), BizTypeTagCode.class, bizTypeTag));
        }
        return tagCode;
    }

    private static String fixAnyRepayTag(String tag) {
        if (ProductEnum.ANY_REPAY.name().equals(tag)) {
            return BizTypeTag.REPAY_ANY;
        }
        return tag;
    }
}
