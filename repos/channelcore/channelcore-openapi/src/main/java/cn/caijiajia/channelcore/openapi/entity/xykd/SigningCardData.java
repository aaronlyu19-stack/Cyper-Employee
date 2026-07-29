package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 绑卡签约返回结果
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
public class SigningCardData implements Serializable {

    private static final long serialVersionUID = 5543579978314182242L;
    /**
     * 卡id
     */
    private String bankCardId;
}
