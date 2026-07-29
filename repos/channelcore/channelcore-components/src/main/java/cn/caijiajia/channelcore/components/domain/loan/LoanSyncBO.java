package cn.caijiajia.channelcore.components.domain.loan;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.Getter;
import lombok.Setter;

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
public class LoanSyncBO extends BaseInfoBo {
    /**
     * 渠道
     */
    private String channel;
    /**
     * 请求流水号-幂等
     */
    private String requestSerial;
    /**
     * 放款流水号
     */
    private String lendSerial;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 渠道借据号
     */
    private String channelOrderNo;
    /**
     * 借据号
     */
    private String orderNo;
    /**
     * 数禾变更序号
     */
    private String channelLoanEventId;
    /**
     * 借据变更流水(格式同数禾cls_loan_log)
     */
    private LoanLogBO loanLog;
    /**
     * 分期变更流流水(格式同数禾cls_term_log))
     */
    private List<TermLogBO> termLogs;
    /**
     * 分期扩展信息变更流水(格式同数禾cls_term_ext_log))
     */
    private List<TermExtLogBO> termExtLogs;
    /**
     * 是否放款入账场景
     */
    private Indicator lendIncome;

    //-----------------------------出参----------------------------------

    /**
     *  账务同步结果
     */
    private LoanSyncStatus loanSyncStatus;
    /**
     * 账务同步结果码
     */
    private String code;
    /**
     * 账务同步结果信息
     */
    private String msg;
}