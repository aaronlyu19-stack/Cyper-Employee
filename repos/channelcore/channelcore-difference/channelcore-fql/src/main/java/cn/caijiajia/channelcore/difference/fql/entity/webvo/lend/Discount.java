package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2023/3/24 14:31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Discount {
    /**
     * 优惠券名称
     */
    private String tps_name;

    /**
     * 优惠券说明文案
     */
    private String discount_content;
}
