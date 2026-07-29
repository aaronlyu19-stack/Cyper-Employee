package cn.caijiajia.channelcoreapi.domain.riskaccount;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 额度账户业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccountBO {

    /**
     * uid
     */
    private String uid;
    /**
     * 账户号
     */
    private String accountNo;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 逾期状态
     */
    private String exceedStatus;

}
