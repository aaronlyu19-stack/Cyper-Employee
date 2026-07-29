package cn.caijiajia.channelcore.openapi.entity.xykd;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 还款支付前签约校验
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class XykdRepayCardCheckResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 5993828415446247322L;
    /**
     * 是否需要签约
     * true:需要签约，false:不需要签约
     */
    private Boolean needAdvance;
}
