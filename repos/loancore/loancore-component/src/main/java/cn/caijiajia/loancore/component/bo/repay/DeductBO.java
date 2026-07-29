package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/12 6:47 PM
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class DeductBO {
    /**
     * 是否代偿入账
     */
    private Indicator compensateDeduct = Indicator.N;

    private Indicator buybackDeduct = Indicator.N;

    /**
     * 借据信息（代偿时有）
     */
    private LoanDO loanDO;
    /**
     * 分期信息（代偿时有）
     */
    private TermDO termDO;
    /**
     * 用户id
     */
    private String uid;

    /**
     * 扣款信息
     */
    private List<DeductInfo> deductInfoList;
    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
