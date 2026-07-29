package cn.caijiajia.fundcore.infrustracture.mq.info;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款批扣通知消息bo
 *
 * @author liuhai
 * @Date : 2023/5/9
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatchNotifyMsgBo {
    private String repayStatus; //还款状态（还款成功、部分还款成功、还款失败）
    private String failCauseForCustomer; //对客失败原因,经过字典装换后的。
    private Long repaySuccessAmount; //还款成功金额,单位分
    private Integer repayFailureAmount; //还款失败金额,单位分
    private Integer reduceAmount; //本次还款减免金额，单位分
    private Integer rebackAmount; //本次还款返现金额，单位分
    private String rebackChannel; //本次还款返现渠道（溢缴款、银行卡）
    private String repayWay; //还款方式，微信、溢缴款、[扣款银行][卡后四位]、对公工单号后四位
    private String businessType; //业务类型
    private String sceneCode; //场景码
    private String uid; //用户uid
    private String channel; //借款渠道，用于区分小店邦和还呗
    private String productCds;//CASH_FREE_REPAY,CASH,ENJOY_PAY",如果同时存在多个channel，以列表的形式去重带出，用英文逗号分隔
}
