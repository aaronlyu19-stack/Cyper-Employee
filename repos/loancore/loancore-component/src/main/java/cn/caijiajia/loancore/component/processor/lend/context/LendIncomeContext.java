package cn.caijiajia.loancore.component.processor.lend.context;

import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 放款入账上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class LendIncomeContext extends LendContext {

    /**
     * 借款事件对应账务码
     */
    private List<LoanCodeDO> lendLoanCodeList;
    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
    /**
     * 结果对象
     */
    private LendIncomeResp result;
    /**
     * 联合贷子借据信息
     */
    private SubLoanSaveDTO subloanSaveDTO;

    /**
     * 主借据序列号
     */
    private LedgerSeqDO nextLedgerSeq;
}
