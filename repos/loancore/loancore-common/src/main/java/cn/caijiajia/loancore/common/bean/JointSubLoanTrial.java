package cn.caijiajia.loancore.common.bean;

import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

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
public class JointSubLoanTrial {
    /**
     * 联合贷出资金额
     */
    private Integer principal;
    /**
     * 联合贷出资方
     */
    private String subAssetId;
    /**
     * 联合贷比例
     */
    private BigDecimal contributionRatio;
    /**
     * 是否为兜底方
     */
    private boolean backUp;
    /**
     * 联合贷子计划信息
     */
    private List<JointSubTermTrial> jointSubTermTrials;
}
