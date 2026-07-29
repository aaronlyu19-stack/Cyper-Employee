package cn.caijiajia.accountingoperation.common.msg;

import com.alibaba.fastjson.util.TypeUtils;
import lombok.*;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountingAdjustMsg<T> {


    private AccountingAdjustEventEnum adjustEvent;


    private T adjustMsg;

    private String idempotentKey;


    @Getter
    @AllArgsConstructor
    public enum AccountingAdjustEventEnum {
        REBUILD_FAIL_ORDER_EVENT("失败订单重建事件", RebuildFailOrderMsg.class),

        REPAY_REVERSE_EVENT("还款冲销事件", RepayReverseMsg.class);

        private final String desc;

        private final Class<?> adjustBo;

    }

    // only used in fastjson converted object
    @SuppressWarnings("unchecked")
    public T adjustMsg() {
        return convertToBo((Class<T>) this.adjustEvent.adjustBo);
    }

    // safe in fastjson when adjust msg is a map
    @SuppressWarnings("unchecked")
    public T convertToBo(Class<T> klass) {
        return TypeUtils.castToJavaBean((Map<String, Object>) adjustMsg, klass, null);
    }
}


