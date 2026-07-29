package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.EnumSet;

/**
 * @author : wangzhicheng
 * @create 2023/3/17 3:15 PM
 */
@Getter
@AllArgsConstructor
public enum PayTradeHandleStatus {
    INIT("初始"),
    PROCESSING("处理中"),
    SUCCESS("成功"),
    PART_SUCCESS("部分成功"),
    FAILURE("失败"),
    INIT_ABORT("已作废");

    private String caption;

    public static boolean isFinalStatus(PayTradeHandleStatus value){
        EnumSet<PayTradeHandleStatus> finalStatus= EnumSet.of(SUCCESS,FAILURE,PART_SUCCESS,INIT_ABORT);
        return finalStatus.contains(value);
    }
}
