package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotNull;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendLoanedNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 渠道放款通知
 * @author wangtaotao
 * @date 2021/12/23
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendGuaranteeLoanNotifyReq extends BaseReq {
	private static final long serialVersionUID = -4058238092937801925L;
	/**
     * 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 放款状态
     */
    @NotNull(message = "放款状态不能为空")
    private TeLendStatus loanStatus;
    
    /**
     * 借款到期日
     */
    private LocalDate dueDate;
    
    /**
     * 放款时间
     */
    private LocalDateTime lendTime;

    /**
     * 借款开始日
     */
    private LocalDate dueStartDate;

    /**
     * 借款到期日
     */
    private LocalDate dueEndDate;

    /**
     * 订单年化利率
     */
    private BigDecimal interestRate;
    
    /**
     * 渠道个性化字段
     */
    private Map<String,Object> extInfo;
    
    /**
     * 渠道放款计划
     */
    private List<LendLoanedNotifyBO.StagePlan> stagePlanList;

}
