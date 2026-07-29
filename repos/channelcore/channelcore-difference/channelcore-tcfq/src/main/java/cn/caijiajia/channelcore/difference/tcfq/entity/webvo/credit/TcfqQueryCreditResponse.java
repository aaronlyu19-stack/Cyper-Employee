package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 授信结果查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TcfqQueryCreditResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 5859674851752967992L;
    /**
     * 合作方用户ID
     */
    private String userId;
    /**
     * 申请请求流水号
     */
    private String applyNo;
    /**
     * 授信额度
     */
    private Integer limitAmount;
    /**
     * 可用额度
     */
    private Integer availableAmount;
    /**
     * 最小申请金额
     */
    private Integer minAmount;
    /**
     * 颗粒度
     */
    private Integer rangeAmount;
    /**
     * 借款期限单位
     */
    private Integer loanUnit;
    /**
     * 借款期限单位 1：日、2：月
     */
    private List<Integer> loanTerm;
    /**
     * 费率(%)
     */
    private Float loanRate;
    /**
     * 授信通过时间戳
     */
    private Long approvalTime;

    @Builder(builderMethodName = "tcfqQueryCreditResponseBuilder")
    public TcfqQueryCreditResponse(String result, String reasonCode, String reasonMsg, String userId, String applyNo, Integer limitAmount, Integer availableAmount, Integer minAmount, Integer rangeAmount, Integer loanUnit, List<Integer> loanTerm, Float loanRate, Long approvalTime) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.applyNo = applyNo;
        this.limitAmount = limitAmount;
        this.availableAmount = availableAmount;
        this.minAmount = minAmount;
        this.rangeAmount = rangeAmount;
        this.loanUnit = loanUnit;
        this.loanTerm = loanTerm;
        this.loanRate = loanRate;
        this.approvalTime = approvalTime;
    }
}
