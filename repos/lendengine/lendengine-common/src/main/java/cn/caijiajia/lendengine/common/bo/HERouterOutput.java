package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * HEngine路由策略输出
 *
 * @author 付晓飞
 * @date 2024/3/8 2:51 下午
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HERouterOutput {

    /**
     * 输出示例：
     * {
     *     "rule_score": 0,
     *     "final_score": 0,
     *     "outputAssetId": "FMBANK_ZSPH_36",
     *     "asset_final_score": [],
     *     "output_describe": "手工路由-36定价分层-匀速放款",
     *     "loan_pass_score": 0,
     *     "loan_ratio_score": 0
     * }
     */

    /**
     * 规则权重
     */
    private Integer rule_score;

    /**
     * 资金包得分
     */
    private Integer final_score;

    /**
     * 输出资金包ID
     */
    private String outputAssetId;

    /**
     * 获取是否可以使用权益结果
     */
    private Boolean canUseEquity;

    /**
     * 资方最终得分
     */
    private String asset_final_score;

    /**
     * 输出策略描述
     */
    private String output_describe;

    /**
     * 通过率得分
     */
    private Integer loan_pass_score;

    /**
     * 放款速度得分
     */
    private Integer loan_ratio_score;

    /**
     * 排序后有序 assetId 列表（REQ-34839 息费明细改造）：HEngine 路由策略排序输出的有序资金包，
     * 直接取策略输出顺序，不二次重排，用于合成「可排序资金列表」（列表1）。
     */
    private List<String> sortable_asset_ids;

}
