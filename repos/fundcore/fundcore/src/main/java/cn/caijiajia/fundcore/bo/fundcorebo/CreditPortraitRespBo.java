package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 人行审核记录表respInfo BO对象
 * @author 黄士民
 * @date 2025/7/21 10:17
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditPortraitRespBo {

    /**
     * 审核场景
     * {@link cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene}
     */
    private String creditScene;

    /**
     * 小贷侧授信审核编号
     */
    private String lawId;
}
