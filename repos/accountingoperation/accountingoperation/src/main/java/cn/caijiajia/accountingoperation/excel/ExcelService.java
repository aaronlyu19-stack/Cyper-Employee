package cn.caijiajia.accountingoperation.excel;

import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.util.BeanValidationUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class ExcelService {
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getInstance();
    @Autowired
    private BeanValidationUtil beanValidationUtil;

    public <T extends ExData> List<T> readExcel(InputStream in,
                                                Class<T> clazz,
                                                int maxRow,boolean isFormat) {
        try {
            Checker.checkArgument(in != null, "文件不存在");
            ExSheetClass exSheetClass = ExClassHolder.getExSheetClass(clazz);
            Checker.checkArgument(exSheetClass != null, clazz.getSimpleName() + "未注册");
            ExSheet exSheet = exSheetClass.getSheet();

            Workbook wb = WorkbookFactory.create(in);
            Sheet sheet = StringUtils.isBlank(exSheet.name()) ? wb.getSheetAt(0) : wb.getSheet(exSheet.name());
            Checker.checkArgument(sheet != null, String.format("Sheet%s不存在", exSheet.name()));

            int totalRowNum = sheet.getPhysicalNumberOfRows();
            Checker.checkArgument(totalRowNum > 0, "数据不能为空");

            final List<ExColumnField> columnFields = exSheetClass.getColumnFields();
            List<T> data = Lists.newArrayList();
            for (int i = exSheet.dataStart(); i < sheet.getPhysicalNumberOfRows(); i++) {
                Row row = sheet.getRow(i);
                if (!emptyRow(row)) {
                    T instance = create(row, clazz, columnFields,isFormat);
                    instance.setRowIndex(i + 1);
                    List<String> errors = beanValidationUtil.validateToList(instance);
                    if (CollectionUtils.isNotEmpty(errors)) {
                        String error = errors.stream().filter(it -> it != null).reduce((l, r) -> l + " " + r).get();
                        instance.setErrorMsg(error);
                    }
                    data.add(instance);
                }
            }
            Checker.checkArgument(data.size() > 0, "数据不能为空");
            Checker.checkArgument(data.size() <= maxRow, String.format("数据最多%d行", maxRow));
            return data;
        } catch (Exception e) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_PARSE_ERROR_CODE, e.getMessage(), e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    log.warn("Close excel stream error", e);
                }
            }
        }
    }

    private <T extends ExData> T create(Row row, Class<T> clazz, List<ExColumnField> columnFields,boolean isFormat) throws IllegalAccessException, InstantiationException {
        T instance = clazz.newInstance();
        for (ExColumnField item : columnFields) {
            String val = getCellValue(row.getCell(item.getColumn().index()),isFormat);
            if(val != null){
                val = StringUtils.trimToEmpty(val);
            }
            ReflectionUtils.setField(item.getField(), instance, val);
        }
        return instance;
    }

    public static String getCellValue(Cell cell,boolean isFormat) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            //数字
            case NUMERIC:
                if (isFormat) {
                    return new BigDecimal(String.valueOf(cell.getNumericCellValue()))
                            .setScale(2, RoundingMode.DOWN).toPlainString();
                } else {
                    return NUMBER_FORMAT.format(cell.getNumericCellValue());
                }
            case STRING:
            case BOOLEAN:
            case FORMULA:
                cell.setCellType(CellType.STRING);
                return cell.getStringCellValue();
            default:
                return "";
        }
    }

    private boolean emptyRow(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null && StringUtils.isNotBlank(getCellValue(row.getCell(i),false))) {
                return false;
            }
        }
        return true;
    }
}
