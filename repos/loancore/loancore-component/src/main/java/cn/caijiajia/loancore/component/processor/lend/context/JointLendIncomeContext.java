package cn.caijiajia.loancore.component.processor.lend.context;

import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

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
public class JointLendIncomeContext extends LendIncomeContext {

    private List<SubLoanSaveDTO> jointSubloanSaveDTOList;

}
