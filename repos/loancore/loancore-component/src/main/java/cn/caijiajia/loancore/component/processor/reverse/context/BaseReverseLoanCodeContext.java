package cn.caijiajia.loancore.component.processor.reverse.context;

import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * BaseReverseLoanCodeContext
 * @description: BaseReverseLoanCodeContext
 * @author: zfl
 * @create: 2025-10-28 17:56
 **/
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class BaseReverseLoanCodeContext extends FeeFunctionContext {
    /**
     * 用户id
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 冲销业务流水号
     */
    private String reverseBizSerial;

    /**
     * 账务码配置列表, 按loan_code分组
     */
    Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
