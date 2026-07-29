package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 绑卡返回结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardData implements Serializable {

    private static final long serialVersionUID = -7209678446716296928L;
    /**
     * 是否需要短信验证
     */
    @Builder.Default
    private boolean needAdvance = false;
    /**
     * 绑卡流水号
     */
    private String bindCardNo;
}
