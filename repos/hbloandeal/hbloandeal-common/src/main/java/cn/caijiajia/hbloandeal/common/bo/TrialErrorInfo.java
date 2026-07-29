package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 试算异常信息
 *
 * @author: chenjingxuan
 * @date: 2025-11-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialErrorInfo {

    /**
     * 系统错误码
     */
    private String code;

    /**
     * 资方异常信息
     */
    private String message;

    /**
     * 标准异常码
     */
    private String standardErrorCode;
}
