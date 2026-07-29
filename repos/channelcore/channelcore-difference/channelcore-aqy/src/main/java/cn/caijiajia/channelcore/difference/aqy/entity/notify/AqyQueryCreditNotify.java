package cn.caijiajia.channelcore.difference.aqy.entity.notify;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFeeRateInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


/**
 * <pre>
 * 授信结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
public class AqyQueryCreditNotify extends RestFulRequestBody {

    private static final long serialVersionUID = 5359770549700069516L;

    /**
     * 合作方用户ID
     */
    private String userId;

    /**
     * 申请请求流水号
     */
    private String applyNo;

    /**
     * 授信结果
     */
    private String result;

    /**
     * 结果说明
     */
    private String reasonMsg;

    /**
     * 授信总额度
     */
    private Integer limitAmount;

    /**
     * 最大可用额度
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
     * 借款可选期限
     */
    private List<Integer> loanTerm;

    /**
     * 授信通过时间
     */
    private Long approvalTime;

    /**
     * 费率信息列表
     */
    private List<AqyFeeRateInfo> feeRateInfoList;


}
