package cn.caijiajia.channelcoreapi.processor.repay.multiple;

import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 多笔订单还款上下文
 * 
 * @author shaowei.duan
 * @date 2025-06-24
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RepayMultipleSubmitContext implements IBizContext{
    /**
     * 渠道
     */
    private String channel;
    /**
     * 内部还款流水号。
     */
    private String repaySerial;
    /**
     * 渠道还款流水号。
     */
    private String channelRepaySerial;
    /**
     * 还款提交业务对象
     */
    @JSONField(serialize = false)
    private RepayMultipleSubmitBO repayMultipleSubmitBO;
    /**
     * 还款卡对象
     */
    @JSONField(serialize = false)
    private BindCardBO repayCardBo;
    /**
     * 还款订单信息,来自客账查询
     */
    @JSONField(serialize = false)
    private List<StageOrderBO> stageOrderBO;
    /**
     * 还款配置信息
     */
    @JSONField(serialize = false)
    private RepayConfig repayConfig;
}
