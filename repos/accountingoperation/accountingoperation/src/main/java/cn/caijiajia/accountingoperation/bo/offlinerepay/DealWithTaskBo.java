package cn.caijiajia.accountingoperation.bo.offlinerepay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2019/1/28
 * @Time 下午2:54
 * @Author LiLongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DealWithTaskBo {
    /*
     * 返回码
     * */
    private Integer code;
    /*
     * 返回错误信息
     * */
    private String message;
    /*
     * 返回错误级别
     * */
    private String errorLevel;
    /*
     * 返回错误状态码
     * */
    private Integer status;

}
