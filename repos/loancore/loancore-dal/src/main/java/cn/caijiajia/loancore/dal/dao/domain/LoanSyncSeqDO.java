package cn.caijiajia.loancore.dal.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 借据同步序列号对象
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/19
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class LoanSyncSeqDO extends BaseDO {

    /** 用户ID */
    private String uid;

    /** 借据号 */
    private String billNo;

    /** 事件序列号 */
    private Integer eventId;
}
