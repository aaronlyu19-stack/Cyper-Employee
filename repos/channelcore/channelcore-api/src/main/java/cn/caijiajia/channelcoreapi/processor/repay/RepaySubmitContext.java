package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.processor.IBizContext;
import lombok.*;


/**
 * 还款提交上下文
 *
 * @author: wuqingwu
 * @create: 2025/02/13 09:54
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RepaySubmitContext implements IBizContext {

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
    private RepaySubmitBO repaySubmitBO;
    /**
     * 还款卡对象
     */
    private BindCardBO repayCardBo;
    /**
     * 还款订单信息,来自客账查询
     */
    private StageOrderBO stageOrderBO;
    /**
     * 还款配置信息
     */
    private RepayConfig repayConfig;
}
