package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-03-29 6:11 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlQueryCreditResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 4120412951825749647L;

    private String openId;

    /**
     * 授信状态
     */
    private Integer creditState;
    /**
     * 授信结果、失败原因描述
     */
    private String creditMessage;
    /**
     * 授信总额度, 元
     */
    private String creditQuota;

    /**
     * 当前可用额度, 元
     */
    private String availCreditQuota;

    /**
     * 授信总额度, 分
     */
    private Integer creditQuotaBranch;

    /**
     * 当前可用额度, 分
     */
    private Integer availCreditQuotaBranch;

    /**
     * 授信通过时间
     */
    private String creditSuccessTime;

    /**
     * 风险定价(万基准整数)irr口径
     */
    private Integer interestRate;

    /**
     * 额度状态
     * 0-可用
     * 1-冻结
     */
    private Integer creditQuotaState;
}
