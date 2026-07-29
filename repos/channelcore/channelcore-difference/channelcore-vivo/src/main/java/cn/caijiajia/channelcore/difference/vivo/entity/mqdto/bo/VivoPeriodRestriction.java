package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 借款期限限制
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
public class VivoPeriodRestriction implements Serializable {
    private static final long serialVersionUID = 2439723995557606461L;

    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 期数限制,最小可用期数
     **/
    private Integer minPeriod;
}
