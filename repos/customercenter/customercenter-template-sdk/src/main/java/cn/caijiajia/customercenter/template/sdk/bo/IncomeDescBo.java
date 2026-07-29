package cn.caijiajia.customercenter.template.sdk.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能: 收入表述bo
 *
 * @author 刘豪
 * @date 2025/11/28
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncomeDescBo {
    /**
     * 收入编码
     */
    String incomeCode;
    /**
     * 收入下限
     */
    Integer incomeLowerLimit;
    /**
     * 收入上限
     */
    Integer incomeUpperLimit;
}
