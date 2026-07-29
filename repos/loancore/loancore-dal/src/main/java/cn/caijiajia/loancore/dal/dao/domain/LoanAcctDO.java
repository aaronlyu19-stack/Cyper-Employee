package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanAcctDO extends BaseDO {
    private String uid;
    private String org;
    private String custId;
    private String loanAcctNo;
    private String productGroupType;
    private Integer contrPrin;
    private Date setupDate;
    private Integer stmtDay;
    private String applyNo;
    private Date applyDate;
    private String purpose;
    private Integer pmtDay;
    private String channel;
    private Integer defaultTerm;

}
