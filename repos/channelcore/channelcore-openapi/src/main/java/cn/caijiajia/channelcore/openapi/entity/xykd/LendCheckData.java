package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 交易鉴权返回结果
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
public class LendCheckData implements Serializable {

    private static final long serialVersionUID = 2579994127249616734L;
    /**
     * 验证状态
     */
    private String result;
    /**
     * 不允许借款原因
     */
    private String refuseMsg;
    /**
     * 待验证列表项
     */
    private List<String> verifyList;
}
