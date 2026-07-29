package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LendTrialPlanResponse extends DefaultResponseBody {
	private static final long serialVersionUID = -4788596935459410030L;
	private int periodNo;
    private Long dueTime;
    private int amount;
    private int principal;
    private int fee;
    private int warrantyFee;

    /**
     * 资产管理咨询费
     */
    private Integer amcFee;
    /**
     * 原始资产管理咨询费
     */
    private Integer originalAmcFee;
    /**
     * 优惠券减免资产管理咨询费
     */
    private Integer couponAmcFee;

}
