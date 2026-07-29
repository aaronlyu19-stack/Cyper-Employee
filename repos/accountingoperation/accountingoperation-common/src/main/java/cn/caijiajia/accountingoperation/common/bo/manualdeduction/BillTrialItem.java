package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import lombok.*;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/7 16:23
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillTrialItem {

    /**
     * uid
     */
    private String uid;

    /**
     * 最终扣款金额
     */
    private Integer deductAmount;

    /**
     * 账单号列表
     */
    private List<String> stmtList;
}
