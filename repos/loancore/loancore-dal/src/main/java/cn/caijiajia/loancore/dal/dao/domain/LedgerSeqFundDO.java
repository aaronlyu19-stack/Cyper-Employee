package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 * <pre>
 * 资金借据台账序列表
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LedgerSeqFundDO extends BaseDO {
    private String uid;
    private String billNo;
    private Integer eventId;
}
