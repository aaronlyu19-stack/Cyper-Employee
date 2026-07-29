package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 借款金额限制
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
public class VivoAmountRestriction implements Serializable {
    private static final long serialVersionUID = 2771839235562101880L;
    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 金额下限
     * 借款金额限制：金额下限，单位：分
     **/
    private Integer minAmountInclude;
    /**
     * 金额上限
     * 借款金额限制：金额上限，单位：分
     **/
    private Integer maxAmountInclude;
}
