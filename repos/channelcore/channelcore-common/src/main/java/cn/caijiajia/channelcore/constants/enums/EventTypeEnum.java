
package cn.caijiajia.channelcore.constants.enums;

import com.google.common.collect.Lists;
import java.util.List;

public enum EventTypeEnum {
    LIMIT_OPEN("额度创建"),
    LIMIT_CHANGE("调额"),
    LIMIT_SYNC("额度同步"),
    LEND_TRY("借款冻结额度"),
    LEND_CONFIRM("借款使用额度"),
    LEND_CANCEL("借款冻结撤销"),
    LEND_REVERSE("退汇"),
    REPAY("还款"),
    REPAY_REVERSE("还款冲销"),
    REFUND("退货"),
    LIMIT_EXPIRE("额度到期"),
    LIMIT_INVALID("额度失效"),
    MANE_REFRESH("手动刷新");

    private final String desc;


    public static List<String> getAdjustQueryEvent() {
        return Lists.newArrayList(new String[]{LIMIT_OPEN.name(), LIMIT_CHANGE.name(), LIMIT_EXPIRE.name(), LIMIT_INVALID.name()});
    }

    public String getDesc() {
        return this.desc;
    }

    private EventTypeEnum(String desc) {
        this.desc = desc;
    }
}
