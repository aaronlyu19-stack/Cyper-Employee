package cn.caijiajia.fundcore.service.standard.bo;

import cn.caijiajia.fundcore.enums.YesNoEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditBeforeCheckResult {

    private String checkItemName;

    /**
     * 作为输入项，供下面流程使用的判断条件或值
     */
    private Map<String, Object> resultFacts;

    private String bizFlowHandlerStatus;

    /**
     * 流程终止或挂起的话术
     */
    private String message;

    /**
     * 授信检查失败时，是否需要变更授信状态
     * YES: 需要变更授信状态
     * NO: 不需要变更授信状态（如放款卡校验失败但授信已成功的场景）
     */
    private YesNoEnum needChangeCreditStatus;


}
