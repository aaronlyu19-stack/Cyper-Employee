
package cn.caijiajia.channelcoreapi.domain.pricing;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 算费业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class UserPricingBO {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 产品编码
     */
    private String productCd;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 用户定价
     */
    private String userLevel;
    /**
     * 营销
     */
    private Double marketing;
    /**
     * 档位定价-by期数
     */
    private List<StagePricingBO> stagePricingBOList;
}
