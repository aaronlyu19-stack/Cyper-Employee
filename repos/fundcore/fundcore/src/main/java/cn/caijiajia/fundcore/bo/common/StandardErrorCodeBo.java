package cn.caijiajia.fundcore.bo.common;

import lombok.*;
/**
 * @desc ：标准错误码
 * @author ：liugaochao
 * @date ：2025/09/08
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandardErrorCodeBo {

    /**
     * 错误码接口标准码值
     */
    private Integer apiStandardErrorCode;

    /**
     * 错误码商务标准码值
     */
    private String businessStandardCode;

    /**
     * 错误码标准码值含义
     */
    private String businessStandardMsg;

}
