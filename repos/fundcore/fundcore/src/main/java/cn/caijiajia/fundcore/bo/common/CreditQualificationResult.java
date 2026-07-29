package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuhai
 * @Date : 2023/10/16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditQualificationResult extends CommonResult {
    /**
     * 预审结果
     */
    private String acceptStatus;
}
