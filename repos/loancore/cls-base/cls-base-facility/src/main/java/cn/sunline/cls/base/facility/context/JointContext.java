package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 联合上下文
 *
 * @author zfl
 * @date 2025/6/16 14:44
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JointContext {

    /**
     * 变更后借据信息
     */
    private ClsLoan postLoan;
    /**
     * 主借据日志
     */
    private ClsLoanLog loanLog;

    /**
     * 主分期日志
     */
    private List<ClsTermLog> clsTermLogs;

    /**
     * 子借据回灌信息
     */
    private List<SubLoanReq> subLoanRechargeList;

}
