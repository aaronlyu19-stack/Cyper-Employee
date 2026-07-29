package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;

/**
 * <pre>
 * 资金借据台账序列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Table(name = "cls_ledger_seq_fund")
public class ClsLedgerSeqFundPo extends BasePo {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 借据变动流水号
     */
    private String eventId;

}
