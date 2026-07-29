package cn.caijiajia.channelcoreapi.constants.credit;

import org.springframework.lang.NonNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 进件状态
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum CreditApplyStatus {
    /**
     * 进件提交初始化
     */
    INIT(1, "P","进件提交初始化"),
    /**
     * 进件提交准备中
     */
    PRE_PROCESSING(2, "P","进件提交准备中"),
    /**
     * 进件提交处理中
     */
    PROCESSING(3,"P","进件提交处理中"),
    /**
     * 进件提交失败
     */
    SUBMIT_FAIL(4, "F","进件提交失败"),
    /**
     * 进件提交成功
     */
    SUBMIT_SUCCESS(5, "P","进件提交成功"),
    /**
     * 进件审核中
     */
    AUDITING(6, "P","进件审核中"),
    /**
     * 进件风险审核通过
     */
    ACCEPTED(7, "S","进件审核通过"),
    /**
     * 进件风险审核拒绝
     */
    DENIED(7, "F","进件审核拒绝"),
    ;
    private final int order;
    private final String creditStatus;
    private final String message;
    
    /**
     * 是否终态
     *
     * @param creditApplyStatus 授信状态
     * @return true-终态，false-非终态
     */
    public static boolean isTerminalStatus(@NonNull CreditApplyStatus creditApplyStatus) {
        return SUBMIT_FAIL.equals(creditApplyStatus) 
        		|| SUBMIT_SUCCESS.equals(creditApplyStatus) 
        		|| ACCEPTED.equals(creditApplyStatus) 
        		|| DENIED.equals(creditApplyStatus);
    }

}
