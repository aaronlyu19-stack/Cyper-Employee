package cn.caijiajia.loancore.common.resp;

import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/16 3:55 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JointSubLoan {

    /**
     * 子借据号
     */
    private String subBillNo;

    /**
     * 出资方
     */
    private String subAssetId;
}
