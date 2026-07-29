package cn.caijiajia.loancore.component.processor;

import cn.caijiajia.loancore.function.util.LocalDateUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 * 费用计算通用上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class FeeFunctionContext {

    /**
     * 系统数据
     */
    private String org;

    /**
     * 业务日期
     */
    private LocalDate businessDate;

    /**
     * 业务时间
     */
    private LocalDateTime businessDateTime;

    public void setBusinessDate(LocalDate businessDate) {
        this.businessDate = businessDate;
        setBusinessDateTime(LocalDateUtil.nowWithTargetDate(businessDate));
    }

    private void setBusinessDateTime(LocalDateTime businessDateTime) {
        this.businessDateTime = businessDateTime;
    }
}
