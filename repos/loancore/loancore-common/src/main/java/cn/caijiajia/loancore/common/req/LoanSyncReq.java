package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 账务流水同步请求
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanSyncReq {
    /**
     * 放款流水号
     */
    private String lendBizSerial;
    /**
     * 用户uid
     */
    @NotBlank(message = "用户uid不能为空")
    private String uid;
    /**
     * 借据号
     */
    @NotBlank(message = "借据号不能为空")
    private String billNo;
    /**
     * 数禾变更序号
     */
    @NotBlank(message = "数禾变更序号不能为空")
    private String shEventId;
    /**
     * 借据变更流水(格式同数禾cls_loan_log)
     */
    @NotNull(message = "借据变更流水不能为空")
    private LoanLogDTO loanLog;
    /**
     * 分期变更流流水(格式同数禾cls_term_log))
     */
    private List<TermLogDTO> termLogs;
    /**
     * 分期扩展信息变更流水(格式同数禾cls_term_ext_log))
     */
    private List<TermExtLogDTO> termExtLogs;
}