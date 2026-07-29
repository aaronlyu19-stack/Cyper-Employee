package cn.caijiajia.lendengine.service.event;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 10:13
 * @Description:
 */
public class EventType {

    public static final String EVENT_TYPE_CANCEL_ORDER = "lendengine.cancelOrder";

    public static final String EVENT_TYPE_LEND_SYNC = "lendengine.lendSyncStatus";

    public static final String EVENT_NOTIFY_LEND = "lendengine.notifyLend";

    public static final String EVENT_FLASH_LEND = "lendengine.flashLend";

    public static final String EVENT_SPLIT_LEND = "lendengine.splitLend";

    public static final String EVENT_FAILED_LEND = "lendengine.failedLend";

    public static final String EVENT_LENT_ESIGN = "lendengine.lent.esign";

    //重试event start
    public static final String EVENT_RETRY_BASE = "lendengine.retry.";

    public static final String EVENT_RETRY_DCP_MSG = EVENT_RETRY_BASE + "dcp.msg";

    public static final String EVENT_RETRY_SEND_MSG = EVENT_RETRY_BASE + "send.msg";

    //重试event end

    /**
     * 调用docking查询放款状态
     *
     * @return
     */
    public static List<String> getSyncType() {
        return Lists.newArrayList(EventType.EVENT_TYPE_LEND_SYNC);
    }

    /**
     * 放款
     *
     * @return
     */
    public static List<String> getLendType() {
        return Lists.newArrayList(
                EventType.EVENT_NOTIFY_LEND, EventType.EVENT_FLASH_LEND,
                EventType.EVENT_SPLIT_LEND, EventType.EVENT_FAILED_LEND,
                EventType.EVENT_TYPE_CANCEL_ORDER);
    }

}
