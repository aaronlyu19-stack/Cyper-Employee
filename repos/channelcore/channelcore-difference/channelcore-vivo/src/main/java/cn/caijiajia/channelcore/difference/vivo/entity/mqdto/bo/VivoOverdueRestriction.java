package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 借款逾期限制
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoOverdueRestriction implements Serializable {
    private static final long serialVersionUID = 2208696431138604374L;
    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 逾期规则
     * 1：其他订单逾期不可用  2：其他订单逾期可用
     **/
    private Integer available;
}
