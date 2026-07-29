package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import lombok.*;

import java.util.List;

/**
 * 借款记录查询请求
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendListQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -5089165539352483485L;

    private String userId;

    private String thirdOrderNo;

    /**
     * 第几页，不传默认查询全部
     */
    private Integer page;

    /**
     * 分页，每页大小
     */
    private Integer pageSize;

    /**
     * 订单状态
     *
     * @see LendOrderStatusEnum
     */
    private List<String> statusList;
}
