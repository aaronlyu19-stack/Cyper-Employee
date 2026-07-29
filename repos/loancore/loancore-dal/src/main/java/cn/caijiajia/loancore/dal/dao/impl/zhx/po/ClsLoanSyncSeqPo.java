package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * Title: 借据同步序列表
 * Description: 借据同步序列表
 * Copyright: 数禾科技 Copyright(c) 2026-01-19
 *
 * @author Claude Code
 */
@Getter
@Setter
@Table(name = "cls_loan_sync_seq")
public class ClsLoanSyncSeqPo extends BasePo {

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
