package cn.caijiajia.fundcore.bo.workorder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用结果接口
 *
 * @Author huangzhida
 * @Date 2025-11-27 14:43
 * @Version 1.0
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderBaseResp<T> {

    private Integer code;

    private String msg;

    private T data;

    public static <T> WorkOrderBaseResp<T> success(T data) {
        return WorkOrderBaseResp.<T>builder()
                .code(200)
                .msg("success")
                .data(data)
                .build();
    }

    public static <T> WorkOrderBaseResp<T> success() {
        return WorkOrderBaseResp.<T>builder()
                .code(200)
                .msg("success")
                .build();
    }

    public static <T> WorkOrderBaseResp<T> error(Integer code, String msg) {
        return WorkOrderBaseResp.<T>builder()
                .code(code)
                .msg(msg)
                .build();
    }
}
