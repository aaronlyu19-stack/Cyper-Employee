package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.sql.Date;

/**
 * 日切实体对象
 * @author zfl
 * @date 2024/10/28 11:33
 */
@Getter
@Setter
@ToString
public class CutDayDao extends BaseDO {

    private Date bizDate;
    private Date lastBizDate;
    private String jobName;
    private Long jobInstanceId;
    private String jobParams;
    private String cutDayStatus;
    private Date startAt;
    private Date finishedAt;
}
