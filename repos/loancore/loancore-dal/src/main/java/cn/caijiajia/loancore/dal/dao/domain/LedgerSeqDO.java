package cn.caijiajia.loancore.dal.dao.domain;

import lombok.*;
import lombok.experimental.Accessors;


/**
 * <pre>
 * 借据序列号对象
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class LedgerSeqDO extends BaseDO {
    private String uid;
    private String billNo;
    private Integer eventId;
}
