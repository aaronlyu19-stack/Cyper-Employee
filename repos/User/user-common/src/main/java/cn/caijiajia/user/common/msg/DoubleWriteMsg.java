package cn.caijiajia.user.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author luzhenyu
 * @date 2020/05/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoubleWriteMsg {
    /**
     * 操作
     */
    private String operate;

    /**
     * 表明
     */
    private String tableName;

    /**
     * 报文
     */
    private Object data;

    /**
     * trigger
     */
    private String trigger;
}
