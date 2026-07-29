package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.vo.LoanLogVO;
import cn.caijiajia.channelcore.vo.TermExtLogVO;
import cn.caijiajia.channelcore.vo.TermLogVO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <pre>
 * 账务流水同步请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@ToString
public class LoanSyncRequest {
    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;
    /**
     * 请求流水号-幂等
     */
    @NotBlank(message = "请求流水号不能为空")
    private String requestSerial;
    /**
     * 渠道uid
     */
    @NotBlank(message = "渠道uid不能为空")
    private String channelUid;
    /**
     * 渠道借据号
     */
    @NotBlank(message = "渠道借据号不能为空")
    private String channelOrderNo;
    /**
     * 渠道变更序号
     */
    @NotBlank(message = "渠道变更序号不能为空")
    private String channelLoanEventId;
    /**
     * 借据变更流水(格式同数禾cls_loan_log)
     */
    @NotNull(message = "借据变更流水不能为空")
    private LoanLogVO loanLog;
    /**
     * 分期变更流流水(格式同数禾cls_term_log))
     */
    private List<TermLogVO> termLogs;
    /**
     * 分期扩展信息变更流水(格式同数禾cls_term_ext_log))
     */
    private List<TermExtLogVO> termExtLogs;
    /**
     * 是否放款入账场景
     */
    private Indicator lendIncome;
}