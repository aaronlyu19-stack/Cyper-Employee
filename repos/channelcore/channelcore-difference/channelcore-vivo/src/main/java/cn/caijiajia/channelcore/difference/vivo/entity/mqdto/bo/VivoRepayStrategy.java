package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 还款规则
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
public class VivoRepayStrategy implements Serializable {
    private static final long serialVersionUID = -2394905314531204421L;
    /**
     * 还款失效规则
     **/
    private VivoRepaymentRestriction repaymentRestriction;
}