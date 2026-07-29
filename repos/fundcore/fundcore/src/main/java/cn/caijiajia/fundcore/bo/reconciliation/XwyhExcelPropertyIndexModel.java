package cn.caijiajia.fundcore.bo.reconciliation;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by zhanghao on 2019/7/31.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class XwyhExcelPropertyIndexModel extends BaseRowModel {
    @ExcelProperty(value = {"序号"}, index = 0)
    private String seqNo;

    @ExcelProperty(value = {"借款人姓名"}, index = 1)
    private String userName;

    @ExcelProperty(value = {"借款人身份证"}, index = 2)
    private String userIdNo;

    @ExcelProperty(value = {"客群标识"}, index = 3)
    private String userGroup;

    @ExcelProperty(value = {"合作伙伴订单编号"}, index = 4)
    private String parOrderNo;

    @ExcelProperty(value = {"新网借据编号"}, index = 5)
    private String loanNo;

    @ExcelProperty(value = {"商户编号"}, index = 6)
    private String merchantId;

    @ExcelProperty(value = {"主债权金额"}, index = 7)
    private String loanAmount;

    @ExcelProperty(value = {"借款日期"}, index = 8)
    private String loanDate;

    @ExcelProperty(value = {"借款期数"}, index = 9)
    private String loanTerm;

    @ExcelProperty(value = {"期数单位"}, index = 10)
    private String termUnit;

    @ExcelProperty(value = {"当前期数"}, index = 11)
    private String currentTerm;

    @ExcelProperty(value = {"代偿金额"}, index = 12)
    private String compSum;

    @ExcelProperty(value = {"代偿本金"}, index = 13)
    private String compPrincipal;

    @ExcelProperty(value = {"代偿利息"}, index = 14)
    private String compInterest;

    @ExcelProperty(value = {"代偿罚息"}, index = 15)
    private String compPenaltyInterest;

    @ExcelProperty(value = {"代偿滞纳金"}, index = 16)
    private String compPenaltyFee;

    @ExcelProperty(value = {"代偿费用"}, index = 17)
    private String compServiceFee;

    @ExcelProperty(value = {"代偿日期"}, index = 18)
    private String compDate;

    @ExcelProperty(value = {"代偿类型"}, index = 19)
    private String compMode;

    @ExcelProperty(value = {"备注"}, index = 20)
    private String comment;
}
