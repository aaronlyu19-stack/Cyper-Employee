package cn.caijiajia.loancore.common.bean;

import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/9 4:05 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JointSubLoanInfo {
    /**
     * 联合贷出资金额
     */
    private Integer principal;
    /**
     * 联合贷出资方
     */
    private String subAssetId;
}
