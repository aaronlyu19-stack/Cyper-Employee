package cn.caijiajia.fundcore.bo.reconciliation.bobank;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BobankRepayFileBo {

    /**
     * 数据行标识
     */
    @ArrayMappingBean
    private String dataFlag;

    /**
     * 合作方标识，固定值
     */
    @ArrayMappingBean
    private String cooperateId;

    /**
     * 合作方借据号
     */
    @ArrayMappingBean
    private String outerLoanId;

    /**
     * 还款日期(yyyyMMdd)
     */
    @ArrayMappingBean
    private String repayDate;

    /**
     * 还款期次(A-全部代偿 期次-单期代偿),首先，不允许提前还当期，如果要提前还款，必须全部结清；正常还款、逾期还款、部分代偿，这个字段都是送还款的当前其次；
     */
    @ArrayMappingBean
    private String scheduleNo;

    /**
     * 还款金额(元)
     */
    @ArrayMappingBean
    private String totalAmt;

    /**
     * 还款本金(元)
     */
    @ArrayMappingBean
    private String principalRepay;

    /**
     * 归还利息(元)
     */
    @ArrayMappingBean
    private String interestRepay;

    /**
     * 还款类型(0-批量(正常)还款 1-提前还款-不允许单期提前结清，只对应提前结清 2-部分代偿 3-全部代偿 4-逾期还 款)
     */
    @ArrayMappingBean
    private String repayType;

    /**
     * 还款结果(S-成功 E-失败)
     */
    @ArrayMappingBean
    private String status;

    /**
     * 还款结果说明
     */
    @ArrayMappingBean
    private String statusDesc;

    /**
     * 备用字段 1
     */
    @ArrayMappingBean
    private String backup;

    /**
     * 备用字段 2
     */
    @ArrayMappingBean
    private String backup2;

}
