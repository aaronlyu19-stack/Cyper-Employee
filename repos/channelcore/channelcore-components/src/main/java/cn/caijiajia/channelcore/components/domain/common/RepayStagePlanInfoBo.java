package cn.caijiajia.channelcore.components.domain.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <pre>
 * 还款分期信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayStagePlanInfoBo {

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 金额
     */
    private Integer amount;
}
