package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author xyq
 * @description CreditLimitResponse
 * @date 20220411
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreditApplyResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 38501538437810179L;

    /**
     * 授信响应
     */
    private ApplyResp applyResp;


}
