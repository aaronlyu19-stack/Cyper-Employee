package cn.caijiajia.channelcore.difference.ppd.entity.mqdto;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;
import lombok.Builder.Default;

import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PPdActiveRepayNotifyBo extends AbstractSerializable implements Request {
    private static final long serialVersionUID = 2263663771447818569L;
    /**
     * 订单编号
     **/
    @JSONField(name = "order_no")
    private String orderNo;
    /**
     * 借据号
     **/
    @JSONField(name = "loan_no")
    private String loanNo;
    /**
     * 本次还款金额
     * 用户本次实际还款金额，包含本金和利息、罚息等各项费用
     * 若扣款失败，该字段需传本次应扣还款额
     **/
    @JSONField(name = "amount", serializeUsing = MoneyParser.class)
    private Integer amount;

    /**
     * 本次还款本金
     **/
    @JSONField(name = "principle_amount", serializeUsing = MoneyParser.class)
    private Integer principleAmount;
    /**
     * 息费
     * 用户本次还款，实际产生的息费，为本次还款本金产生的利息若扣款失败，该字段需传本次应扣利息
     **/
    @JSONField(name = "interest_fee", serializeUsing = MoneyParser.class)
    private Integer interestFee;
    /**
     * 总逾期费
     * 本次还款包含逾期费用，如：逾期费用=机构资方罚息+机构自身罚息 …
     * 若扣款失败，该字段需传本次应扣逾期费用
     **/
    @JSONField(name = "overdue_fee", serializeUsing = MoneyParser.class)
    private Integer overdueFee;
    /**
     * 逾期费明细列表
     * 单位：元，形如{“10”:10,”20”:5}格式，key表示费用类型，value表示具体费用，如果没有费用，可以传{}
     * 费用类型：10:机构资方罚息20:机构自身罚息
     * 计算规则：逾期费用=机构资方罚息+机构自身罚息 …
     * 若罚息费用类型不足，可联系我方添加
     * 若扣款失败，该字段需传本次应扣逾期费的明细
     **/
    @JSONField(name = "overdue_list")
    private Map<String, Object> overdueList;
    /**
     * 其他费用
     * 用户本次还款，包含的其他费用若扣款失败，该字段需传本次应扣其他费用
     **/
    @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
    private Integer otherFee;
    /**
     * 还款期数
     * 期数：1,2,3…all。all表示结清包含的所有期。
     * 只能是以上枚举值中的一种，不会出现1,2的情况。例如第一期，回传1.第二期，回传2。
     **/
    @JSONField(name = "period_nos")
    private String periodNos;
    /**
     * 还款触发/展期触发方式
     * 1：主动还款；2：机构方自动发起代扣；3：在流量平台主动申请展期
     **/
    @JSONField(name = "repay_place")
    private String repayPlace;
    /**
     * 还款/展期状态
     * 1：还款成功（展期成功），2：还款失败（展期失败），3：部分还款（机构产生扣款，且当期未结清时，传该状态）
     **/
    @JSONField(name = "repay_status")
    private String repayStatus;
    /**
     * 结清类型
     * 1：提前结清；2：逾期结清；3：其它，默认为3
     **/
    @JSONField(name = "settle_type")
    @Default
    private Integer settleType = 3;
    /**
     * 还款成功时间
     * 时间戳，秒。用户还款成功时，必传。（包括部分还款）
     **/
    @JSONField(name = "success_time")
    private Long successTime;
    /**
     * 备注
     **/
    @JSONField(name = "remark")
    private String remark;

    /**
     * 还款流水号
     **/
    @JSONField(name = "repay_no")
    private String repayNo;
}
