package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/24 14:19
 */
@AllArgsConstructor
@Getter
public enum NegotiateRepayLoanStatus {
    S_000("成功"),
    E_001("参数异常"),
    E_998("系统异常"),
    E_999("其他自定义异常"),
    ;


    private String desc;


}
