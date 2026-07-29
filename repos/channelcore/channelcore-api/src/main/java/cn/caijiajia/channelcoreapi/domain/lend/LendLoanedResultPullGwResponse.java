package cn.caijiajia.channelcoreapi.domain.lend;

import java.time.LocalDate;
import java.time.LocalDateTime;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LendLoanedResultPullGwResponse  extends BaseChannelGwResult{
    /**
     * 放款状态
     */
    private String loanStatus;
    
    /**
     * 借款到期日
     */
    private LocalDate dueDate;
    
    /**
     * 放款时间
     */
    private LocalDateTime lendTime;
    
    /**
     * 渠道借据号
     */
    private String loanNo;
    
    /**
     * 渠道借款流水号
     */
    private String lendNo;
}
