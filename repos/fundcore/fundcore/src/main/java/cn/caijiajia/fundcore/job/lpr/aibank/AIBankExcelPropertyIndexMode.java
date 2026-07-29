package cn.caijiajia.fundcore.job.lpr.aibank;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuppressWarnings("all")
public class AIBankExcelPropertyIndexMode  extends BaseRowModel implements Serializable {

    private static final long serialVersionUID = -5996090098288205191L;

    @ExcelProperty(value = {"outer_order_id"}, index = 0)
    private String outerOrderId;

    @ExcelProperty(value = {"file_type"}, index = 1)
    private String fileType;

}
