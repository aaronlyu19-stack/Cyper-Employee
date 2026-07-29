package cn.caijiajia.lendengine.lendapply.repository.util;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
public class LeBfFlowInfoUtils {

    private static final Map<String, BizFlowKeyEnum> BIZ_FLOW_KEY_ENUM_MAP = Arrays.stream(BizFlowKeyEnum.values()).collect(Collectors.toMap(BizFlowKeyEnum::getBizKey, Function.identity()));

    private LeBfFlowInfoUtils() {
    }

    public static Optional<BizFlowKeyEnum> convertToBizFlowKeyEnum(String bizKey) {
        return Optional.ofNullable(BIZ_FLOW_KEY_ENUM_MAP.get(bizKey));
    }
}
