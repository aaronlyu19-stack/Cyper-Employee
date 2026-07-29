package cn.caijiajia.loancore.common.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 账务同步DTO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanSyncDTO {
    /**
     * 请求流水号
     */
    private String requestSerial;
    /**
     * 渠道变更序号
     */
    private String channelLoanEventId;
    /**
     * 渠道用户id
     */
    private String channelUid;
    /**
     * 渠道订单号
     */
    private String channelOrderNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 是否放款入账
     * Y：是
     * N：否
     */
    private String lendIncome;
    /**
     * LoanLog
     */
    private LoanLogDTO loanLog;
    /**
     * TermLog
     */
    private List<TermLogDTO> termLogs;
    /**
     * TermExtLog
     */
    private List<TermExtLogDTO> termExtLogs;
}
