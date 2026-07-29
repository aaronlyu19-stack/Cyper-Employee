package cn.caijiajia.loancore.component.bo.sync;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


/**
 * 借据同步调整BO
 */
@Getter
@Setter
public class SyncTermBO {
    /**
     * 调整流水号
     */
    private String adjustSerialNo;
    /**
     * 业务日期
     */
    private LocalDate businessDate;
    /**
     * 用户编号
     */
    private String uid;
    /**
     * 借据号
     */
    private String billNo;

    /**
     * 分期调整明细
     */
    private List<SyncTermItemBO> syncTermItemBOS;
}
