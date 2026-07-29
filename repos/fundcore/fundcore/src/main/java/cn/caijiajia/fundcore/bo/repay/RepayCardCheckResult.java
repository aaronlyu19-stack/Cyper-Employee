package cn.caijiajia.fundcore.bo.repay;

import cn.caijiajia.fundcore.domain.ValidationLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款卡检验结果
 *
 * @author liuchenglong
 * @date 2023/02/20/17:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayCardCheckResult {

    /**
     * 是否通过，true-通过，false-不通过
     */
    private Boolean pass;

    /**
     * 校验不通过时，对应的错误信息
     */
    private String errorMessage;

    /**
     * 校验通过时，对应的绑卡记录
     */
    private ValidationLog validationLog;
}
