package cn.caijiajia.fundcore.job.stopOrder;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.*;

import java.io.Serializable;

/**
 * @author liuhai
 * @Date : 2022/8/10
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressWarnings("all")
public class StopOrderEmailPropertyIndexMode extends BaseRowModel implements Serializable {

    private static final long serialVersionUID = 7149793915503827343L;

    @ExcelProperty(value = {"用户uid"}, index = 0)
    private String uid;
    @ExcelProperty(value = {"数禾订单号"}, index = 1)
    private String stageOrderNo;
    @ExcelProperty(value = {"资方代码"}, index = 2)
    private String fund;
    @ExcelProperty(value = {"资方名称"}, index = 3)
    private String fundName;
    @ExcelProperty(value = {"资金包"}, index = 4)
    private String assetId;
    @ExcelProperty(value = {"资方授信申请号"}, index = 5)
    private String creditApplyNo;
    @ExcelProperty(value = {"资方流水号"}, index = 6)
    private String tranSerial;
    @ExcelProperty(value = {"资方借据号"}, index = 7)
    private String loanReceiptNo;
    @ExcelProperty(value = {"卡单流程序列号"}, index = 8)
    private String bizSerial;
    @ExcelProperty(value = {"卡单流程名称"}, index = 9)
    private String beanName;
    @ExcelProperty(value = {"订单发起时间"}, index = 10)
    private String createTime;

}
