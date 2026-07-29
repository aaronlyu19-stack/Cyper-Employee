package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 计息方式限制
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
public class VivoInterestTypeRestriction implements Serializable {
    private static final long serialVersionUID = 8376002591686180247L;
    /**
     * 是否启用
     **/
    @Builder.Default
    private Boolean enable = false;
    /**
     * 计息方式
     * 计息方式 1：等额本金 2：等额本息
     **/
    private Integer interestType;
}
