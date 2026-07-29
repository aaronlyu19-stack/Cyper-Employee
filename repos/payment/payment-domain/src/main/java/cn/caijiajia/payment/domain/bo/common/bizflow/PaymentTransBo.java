package cn.caijiajia.payment.domain.bo.common.bizflow;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.Map;

/**
 * 还款交易
 *
 * @author GengZhuozhuo
 * @date 2020-07-14
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentTransBo {

    /**
     * 还款请求参数
     */
    private UserPayForm userPayForm;

    /**
     * 可用扣款渠道列表
     */
    private LinkedList<String> channelList;
    /**
     * 可用扣款渠道费用
     */
    private Map<String, BigDecimal> channelCostMap;

    /**
     * 交易结果
     * 数据生命周期：
     * 1.RepayProcess 执行过程中落值
     * 2.RepayResultDealProcess 结果处理中使用改值进行结果处理
     */
    private TransResult transResult;

    /**
     * 当前扣款渠道
     */
    private String currentRealChannel;

    /**
     * 当前渠道交易流水号，trans_log.trans_serial，落trans_log成功后有值
     */
    private String currentTransLogTransSerial;

}
