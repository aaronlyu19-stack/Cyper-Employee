package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.*;

/**
 * desc:子代偿消息
 *
 * @author 1+7
 * @date 2025/8/22 1:43 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubCompensateMsgBO {

    /**
     * 子借据号
     */
    private String subBillNo;
    /**
     * 子出资方
     */
    private String subAssetId;
    /**
     * 代偿/回购本金
     */
    private Integer compensatePrincipal;
    /**
     * 是否兜底方
     */
    private Indicator backup;

}
