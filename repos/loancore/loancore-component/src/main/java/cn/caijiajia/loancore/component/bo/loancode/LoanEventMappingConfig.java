package cn.caijiajia.loancore.component.bo.loancode;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import lombok.*;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/22 4:52 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanEventMappingConfig {

    /**
     * 变更事件
     */
    private LoanEventEnum loanEventEnum;

    /**
     * 事件对应基础TC_CODE
     */
    private List<String> baseCodeList;

}
