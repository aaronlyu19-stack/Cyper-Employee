package cn.caijiajia.channelcore.entity.webvo.defaults;

import javax.validation.constraints.NotNull;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContractUrlRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1516654081140072916L;
	/** 第三方渠道用户ID **/
    private String userId;
    /** 还呗用户ID **/
    private String uid;

    @NotNull
    private Integer contractPage;
    /** 金额 **/
    private Integer amount;
    
    private Integer term;

    private Integer termUnit;

    private String rate;

    /**
     * 订单号
     * 贷后签章协议时必传
     */
    private String orderNo;
}
