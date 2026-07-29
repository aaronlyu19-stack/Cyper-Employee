package cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * 授信结果查询响应
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryCreditResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 8961297963362891107L;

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

    /**
     * 费率信息列表
     */
    private List<AqyFeeRateInfo> feeRateInfoList;

}
