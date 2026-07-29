package cn.caijiajia.fundcore.bo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CiticcfcCompensatoryInfo extends BaseRowModel {
    @ExcelProperty(value = {"借据号"},index = 0)
    private String loanNo;

    @ExcelProperty(value = {"期数"},index = 1)
    private String stageNo;

    @ExcelProperty(value = {"代偿金额"},index = 2)
    private String marginAmt;

    @ExcelProperty(value = {"代偿结果"},index = 3)
    private String result;

    @ExcelProperty(value = {"代偿日期"},index = 4)
    private String marginDate;

    @ExcelProperty(value = {"合作渠道"},index = 5)
    private String channel;
}
