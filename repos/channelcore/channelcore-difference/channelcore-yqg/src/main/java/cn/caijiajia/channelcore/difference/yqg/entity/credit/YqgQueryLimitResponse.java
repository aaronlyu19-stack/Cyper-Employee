package cn.caijiajia.channelcore.difference.yqg.entity.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 洋钱罐授信额度查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgQueryLimitResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -5081150616455875229L;
    /**
     * 授信编号
     */
    @JSONField(name = "credit_no")
    private String creditNo;
    /**
     * 额度状态
     * 1:可借
     * 2:不可借
     */
    @JSONField(name = "status")
    private Integer status;
    /**
     * 期限信息
     */
    @JSONField(name = "terms")
    private List<Term> terms;
    /**
     * 备注
     */
    @JSONField(name = "remark")
    private String remark;
    /**
     * 不可借原因
     */
    @JSONField(name = "reason")
    private String reason;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Term implements Serializable {

        private static final long serialVersionUID = -276941624921046973L;
        /**
         * 审批金额最小范围
         */
        @JSONField(name = "min_loan_amount", serializeUsing = MoneyParser.class)
        private Integer minLoanAmount;
        /**
         * 审批金额最大范围
         */
        @JSONField(name = "max_loan_amount", serializeUsing = MoneyParser.class)
        private Integer maxLoanAmount;
        /**
         * 审批金额变更粒度
         */
        @JSONField(name = "range_amount")
        @Builder.Default
        private Integer rangeAmount = 500;
        /**
         * 审批可选期数
         */
        @JSONField(name = "loan_term_option")
        private List<Integer> loanTermOption;
    }
}
