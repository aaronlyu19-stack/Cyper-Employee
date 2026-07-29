package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 还款失效规则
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
public class VivoRepaymentRestriction implements Serializable {
    private static final long serialVersionUID = -4889818993530579959L;
    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 提前还款是否失效
     **/
    private Boolean prepaymentInAdvance;
    /**
     * 提前结清是否失效
     **/
    private Boolean settleInAdvance;
    /**
     * 逾期是否失效
     **/
    private Boolean overdue;
    /**
     * 逾期失效宽限天数
     **/
    private Integer gracePeriod;

}
