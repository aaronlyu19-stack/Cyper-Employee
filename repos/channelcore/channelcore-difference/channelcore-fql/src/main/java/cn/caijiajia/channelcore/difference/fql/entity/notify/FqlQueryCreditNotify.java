package cn.caijiajia.channelcore.difference.fql.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.Setter;


/**
 * <pre>
 * 授信结果回调
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
public class FqlQueryCreditNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -7524825998776932999L;
    /**
     * 用户ID
     */
    private String openId;

    /**
     * 授信状态
     */
    private String creditState;

    /**
     * 授信结果描述、失败原因描述
     */
    private String creditMessage;

    /**
     * 授信总额度
     */
    private String creditQuota;

    /**
     * 授信通过时间
     */
    private String creditSuccessTime;

    /**
     * 风险定价(万基准整数)
     */
    private Integer interestRate;

    /**
     * 1-合作方新户
     * 2-合作方老户
     */
    private Integer partnerUserType;


}
