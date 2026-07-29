package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 转账业务流上下文
 *
 * @date 2021-09-01 10:13
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchPayApplyContext extends MerchPayContext {

    /**
     * 代付路由结果
     */
    private PayRouterResultBo payRouterResultBoFullParam;

    /**
     * bpm信息
     */
    private ApprovalProcessInfoBo approvalProcessInfoBoFullParam;

    /**
     * 渠道交易结果
     */
    private TransResultBo transResultBoFullParam;

}
