package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
public class QueryCardRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -7012232642232553357L;
	@NotBlank(message = "用户id不能为空")
    private String userId;
    @NotBlank(message = "银行卡类型")
    private String bankCardType;

    // 是否去重
    private Boolean distinct;

    /**
     * 无Uid查询绑卡记录
     */
    private Indicator queryCardWithoutUid;

}
