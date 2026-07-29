package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * lendengine 查询订单信息请求
 *
 * @author liuchenglong
 * @date 2025-02-25 20:02
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeQueryOrderInfoBO {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private List<String> orderNos;
    /**
     * 订单状态
     */
    private List<String> lendStatues;
    /**
     * 账户类型,为空默认不查询还享花数据
     */
    private List<String> accountTypes;
    /**
     * 是否查询资方标签
     */
    private Boolean fetchFundTag;
}
