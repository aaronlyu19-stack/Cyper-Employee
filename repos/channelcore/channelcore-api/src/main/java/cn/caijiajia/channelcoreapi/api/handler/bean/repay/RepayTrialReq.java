package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 还款试算请求对象
 *
 * @author: wuqingwu
 * @create: 2025/02/10 15:12
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayTrialReq extends BaseReq {

    private static final long serialVersionUID = -1438711096964650558L;
    /**
     * 还款试算请求流水号
     */
    @NotBlank(message = "还款试算请求流水号不能为空")
    private String channelRepayTrialSerial;
    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 借款流水号
     */
    private String lendSerial;
    /**
     * 还款期数
     */
    @NotEmpty(message = "还款期数不能为空")
    private List<Integer> stages;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;
}
