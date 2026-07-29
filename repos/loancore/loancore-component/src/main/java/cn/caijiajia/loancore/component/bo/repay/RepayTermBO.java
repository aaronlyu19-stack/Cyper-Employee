package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 还款分期业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayTermBO {
    /**
     * 分期号
     */
    private String termId;
    /**
     * 期数号
     */
    private Integer termNo;

    /**
     * 还款模式
     */
    private RepaySceneEnum repaySceneEnum;
}
