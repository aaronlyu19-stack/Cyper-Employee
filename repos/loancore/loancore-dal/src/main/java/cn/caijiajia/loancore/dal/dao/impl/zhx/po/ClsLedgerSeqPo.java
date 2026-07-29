package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 借据台账序列表
 * Description: 借据台账序列表
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_ledger_seq")
public class ClsLedgerSeqPo extends BasePo{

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

