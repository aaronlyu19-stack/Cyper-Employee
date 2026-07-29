package cn.caijiajia.channelcore.difference.aqy.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 查询合同地址请求
 * </pre>
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqySceneAgreeRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 396866829001763057L;

    /**
     * 订单编号
     */
    private String thirdOrderNo;
    /**
     * 合同展示类型
     */
    @NotNull(message = "合同展示类型不能为空")
    private Integer scene;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

}
