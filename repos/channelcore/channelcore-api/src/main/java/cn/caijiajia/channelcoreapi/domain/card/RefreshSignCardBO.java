package cn.caijiajia.channelcoreapi.domain.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 更新协议签约绑卡
 *
 * @author liuchenglong
 * @date 2025-06-26 11:39
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RefreshSignCardBO {

    /**
     * 用户标识
     */
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 流水号列表
     */
    @NotEmpty(message = "流水号列表不能为空")
    private List<String> bizSerialList;
}
