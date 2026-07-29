package cn.caijiajia.repayengine.domain.base;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 扣款处理记录查询领域定义，承载还款申请编号和归档分页查询条件。
 *
 * @author liMingLiang
 * @date 2019-04-10
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class QueryDeductBillDef extends BaseArchiveQueryDef {

    private String repayApplyNo;
    private List<String> repayApplyNoList;

}
