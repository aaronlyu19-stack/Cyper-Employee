package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.Date;

/**
 * 退款
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundPayBo {
    /**
     * 状态:SUCCESS/FAIL
     */
    private String status;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMsg;

}
