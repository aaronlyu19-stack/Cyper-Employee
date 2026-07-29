package cn.caijiajia.loancore.component.bo.loancode;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/19 5:20 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanWithCode {

    /**
     * 借据对象
     */
    private LoanDO clsLoan;

    /**
     * 分期对象
     */
    private List<TermDO> clsTermList;

    /**
     * 分期扩展信息对象
     */
    private Map<String, TermExtDO> clsTermExtMap;

    /**
     * 本次TC数据
     */
    private List<LoanCodeDO> loanCodeDOS;

    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;


}
