package cn.caijiajia.accountingoperation.util;

import cn.sunline.common.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ResourceUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static cn.sunline.common.DateUtils.DD;
import static cn.sunline.common.DateUtils.MM;

/**
 * excel工具类
 * create date: 2020/9/8
 * @author yuzhimin
 */
@Slf4j
public class ExcelToolUtil {

    private static NumberFormat numberFormat = NumberFormat.getInstance();
    private static final String EXCEL_TEMPLATE_PATH = "classpath:cn/caijiajia/accountingoperation/excel_template/";

    static {
        numberFormat.setGroupingUsed(false);
    }

    /**
     * 获取excel单元格值
     * @param cell
     * @return
     */
    public static String getCellValue(Cell cell) {
        String cellValue = "";
        if (cell == null) {
            return cellValue;
        }
        // 判断数据的类型
        switch (cell.getCellType()) {
            // 数字
            case NUMERIC:
                cellValue = numberFormat.format(cell.getNumericCellValue());
                break;
            // 字符串、Boolean、公式
            case STRING:
            case BOOLEAN:
            case FORMULA:
                cell.setCellType(CellType.STRING);
                cellValue = cell.getStringCellValue();
                break;
            // 空值
            case BLANK:
                cellValue = "";
                break;
            // 故障
            case ERROR:
                cellValue = "非法字符";
                break;
            default:
                cellValue = "未知类型";
                break;
        }
        return cellValue;
    }

    /**
     * sheet打包为指定行
     * @param sheet
     * @param totalRowNum
     * @param splitSize
     * @return
     */
    public static List<List<Row>> spiltToSmallBag(Sheet sheet, int totalRowNum, int splitSize) {
        List<Row> rows = new ArrayList<>();
        for (int i = 1; i < totalRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row != null && !isRowEmptyNull(row)) {
                rows.add(row);
            } else {
                break;
            }
        }
        if (CollectionUtils.isEmpty(rows)) {
            return null;
        }
        return Lists.partition(rows, splitSize);
    }

    /**
     * 判断是否空行
     * @param row
     * @return
     */
    public static boolean isRowEmptyNull(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null && !row.getCell(i).toString().equals("")) {
                return false;
            }

        }
        return true;
    }

    /**
     * 下载模版,模版存放到resouce/excel_template
     * @param templateName
     * @param response
     */
    public static void downloadTemplate(String templateName, String fileName, HttpServletResponse response) {
        String templatePath = "\\cn\\caijiajia\\accountingoperation\\excel_template\\" + templateName;

        try {
            ClassPathResource resource = new ClassPathResource(templatePath);
            InputStream inputStream = resource.getInputStream();

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                               "attachment; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");

            IOUtils.copy(inputStream, response.getOutputStream());
        } catch (FileNotFoundException e) {
            log.error("模版路径不存在【{}】", templatePath);
        } catch (Exception e) {
            log.error("文件下载错误", e);
        }
    }
}
