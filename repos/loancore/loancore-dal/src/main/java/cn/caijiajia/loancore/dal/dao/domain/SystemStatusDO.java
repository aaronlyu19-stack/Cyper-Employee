package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/4.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SystemStatusDO extends BaseDO {
    private String org;
    private LocalDate businessDate;
    private LocalDate processDate;
    private LocalDate lastProcessDate;
    private LocalDate graceTime;
    private LocalDate mtnDate;

    public void cutDay(long seconds){
        businessDate = businessDate.plusDays(1);
        processDate = processDate.plusDays(1);
        lastProcessDate = lastProcessDate.plusDays(1);
        mtnDate = LocalDate.now().atStartOfDay().toLocalDate();
        graceTime = processDate.atStartOfDay().plusSeconds(seconds).toLocalDate();
    }
}
