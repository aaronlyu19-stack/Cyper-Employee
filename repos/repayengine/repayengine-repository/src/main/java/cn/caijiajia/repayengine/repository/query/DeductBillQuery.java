package cn.caijiajia.repayengine.repository.query;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：扣款单归档查询 Repository 入参 DTO。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Getter
@Setter
public class DeductBillQuery {

    /** 用户 ID，必填。 */
    private String uid;

    /** 创建时间下界（含），冷存查询必填。 */
    private Date timeStart;

    /** 创建时间上界（含），冷存查询必填。 */
    private Date timeEnd;

    /** 还款申请号精确匹配，非空时优先于 repayApplyNoList。 */
    private String repayApplyNo;

    /** 还款申请号列表（IN 查询），repayApplyNo 为空时生效，为空时不作为过滤条件。 */
    private List<String> repayApplyNoList;
}
