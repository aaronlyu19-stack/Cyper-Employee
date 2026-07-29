package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.contract;

import cn.caijiajia.channelcore.difference.tcfq.constants.contract.ContractType;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 查询合同地址请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqSceneAgreeRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 4890520613879635499L;
    /**
     * 订单编号
     */
    private String thirdOrderNo;
    /**
     * 合同展示类型
     * @see ContractType
     */
    @NotNull(message = "合同展示类型不能为空")
    private Integer scene;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

}
