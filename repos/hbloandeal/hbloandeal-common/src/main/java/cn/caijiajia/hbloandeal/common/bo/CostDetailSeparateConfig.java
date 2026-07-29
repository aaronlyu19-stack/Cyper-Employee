package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 分区确认弹窗独立灰度配置 BO（REQ-35108）
 * <p>
 * 配置编码: hbloandeal_cost_detail_separate_config，
 * 格式: {"gray":1,"costDetailContractTypes":["综合融资成本明细","xxx"]}。
 * <p>
 * 本期分区确认叠加在一期息费弹窗之上，另起独立灰度与一期 {@link CostDetailConfig} 解耦，
 * 便于单独灰度/单独回滚、不影响一期存量。常规 + 极速借款共用此一份配置。
 * gray=0 关闭本期分区（回退 combine），不影响一期息费弹窗。
 *
 * @author huanghao
 * @date 2026/07/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CostDetailSeparateConfig {

    /**
     * 灰度开关（0=关闭，1=开启）
     */
    private int gray;

    /**
     * 息费明示表识别用 contractType 列表（与协议平台息费表模板 contractType 对齐，支持多种）。
     * <p>
     * 分区确认弹窗据此把命中的协议归入费用分区，其余归协议分区；
     * 未配置或为空则识别不到费用表（费用分区为空）。用 List 便于后续多类息费表扩展。
     */
    private List<String> costDetailContractTypes;

    /**
     * 判断灰度开关是否开启
     */
    public boolean isGrayEnabled() {
        return gray == 1;
    }

    /**
     * 判断给定 contractType 是否属于息费明示表（命中配置列表任一）。
     *
     * @param contractType 待判定的协议类型
     * @return true=息费明示表（归费用分区），false=普通借款协议（归协议分区）
     */
    public boolean isCostDetailContract(String contractType) {
        return contractType != null
                && CollectionUtils.isNotEmpty(costDetailContractTypes)
                && costDetailContractTypes.contains(contractType);
    }
}
