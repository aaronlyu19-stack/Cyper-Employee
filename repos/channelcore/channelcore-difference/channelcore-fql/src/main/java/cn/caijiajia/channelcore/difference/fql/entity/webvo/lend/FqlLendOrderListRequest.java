package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendOrderListRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -1513153732447546759L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;


    /**
     * 合作方授信流水号
     * 授信接口返回的合作方授信流水号
     */
    private String creditFlowId;


    /**
     * 订单状态筛选列表
     * 传多个，不传则查全部。可选状态20,100,350,360,430
     */
    private String orderStateList;


    /**
     * 分页页码
     */
    @NotNull(message = "分页页码必填")
    private Integer page;

    /**
     * 每页订单数
     * 默认10条
     */
    @NotNull(message = "每页订单数必填")
    private Integer pageSize;
}
