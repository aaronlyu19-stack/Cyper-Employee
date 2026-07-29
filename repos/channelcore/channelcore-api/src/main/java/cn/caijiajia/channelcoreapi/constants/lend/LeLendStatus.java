package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * lendengine 借款状态
 *
 * @author liuchenglong
 * @date 2025-02-26 13:52
 */
@Getter
@AllArgsConstructor
public enum LeLendStatus {

    LENDING("lending", "放款中"),
    ;

    private final String lendStatus;
    private final String desc;
}
