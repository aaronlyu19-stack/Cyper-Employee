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
public class VivoRepaymentWayRestriction implements Serializable {
    private static final long serialVersionUID = 2208696431138604374L;
    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 还款方式：ON_SCHEDULE 按期还；空值/FLEXIBLE 灵活还；
     **/
    private String repaymentWay;
}
