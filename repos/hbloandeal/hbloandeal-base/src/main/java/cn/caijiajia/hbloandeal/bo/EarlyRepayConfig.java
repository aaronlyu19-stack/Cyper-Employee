package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:18 2017/12/26
 * @Description:
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EarlyRepayConfig {

    /** 拼接提示消息的头信息 */
    private String messageHead;

    /** 提示消息尾 */
    private String messageTail;

    /** 是否使用 */
    private Boolean used;

    /** 提前还款提示 */
    private Map<String, EarlyRepayMessage> earlyRepayMessage;

    @Setter
    @Getter
    public static class EarlyRepayMessage {

        /** 消息头 */
        private String messageHead;

        /** 消息尾 */
        private String messageTail;

        /** 订单信息 */
        private String order;

        /** 是否有提前结清手续费 */
        private Boolean hasEarlyRepayFee;
    }
}
