package cn.caijiajia.accountingoperation.excel;

import io.github.biezhi.excel.plus.annotation.ExcelColumn;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.lang.reflect.Field;

/**
 * @author yuyizhao
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ExColumnField {
    private ExClolumn column;
    private Field field;
}
