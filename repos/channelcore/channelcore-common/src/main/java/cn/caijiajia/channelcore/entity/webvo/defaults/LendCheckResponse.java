package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class LendCheckResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 2495611546192335966L;
    /** 是否可借 **/
    private Boolean canLoan = true;
    /** 拒绝枚举 **/
    private RejectReasonEnum reason;
    /** 支持的期数 **/
    private List<Integer> periods;
    /** 授信额度 **/
    private Integer totalAmount;
    /** 可用额度 **/
    private Integer availableAmount;
    /** 单笔最大可借 **/
    private Integer canLendLimit;
    /** 最大期数,最小可借 **/
    private Integer minAmount;
    /** 最大期数,最大可借 **/
    private Integer maxAmount;
    /**
     * 管制天数
     * reason = BLOCKED 且 blockDays<= 0 则永久管制
     */
    private Integer blockDays;
    /**
     * 管制码失效时间
     */
    private Long blockExpireTime;
}
