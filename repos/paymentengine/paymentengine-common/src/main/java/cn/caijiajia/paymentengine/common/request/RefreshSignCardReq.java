package cn.caijiajia.paymentengine.common.request;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 更新协议签约绑卡
 *
 * @author: wuqingwu
 * @create: 2025/04/10 17:55
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefreshSignCardReq {

    /**
     * 用户标识
     *
     */
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 流水号列表
     *
     */
    @NotEmpty(message = "流水号列表不能为空")
    private List<String> bizSerialList;
}
