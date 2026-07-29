package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;

import java.util.List;

@Data
public class YzfQueryCreditResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private String userId;//合作方用户ID

    private String applyNo;//申请请求流水号

    private Integer limitAmount;//授信额度

    private Integer availableAmount;//可用额度

    private Integer minAmount;//最小申请金额

    private Integer rangeAmount;//   颗粒度

    private Integer loanUnit;//借款期限单位

    private List<Integer> loanTerm;//借款期限单位 1：日、2：月

    private Float loanRate;//费率(%)

    private Long approvalTime;//授信通过时间戳

    /**
     * 额度到期时间
     */
    private Long expireTime;

}
