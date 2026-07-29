package cn.caijiajia.accountingoperation.excel;

import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static cn.caijiajia.accountingoperation.excel.FixDataService.*;

/**
 * @author yuyizhao
 */
// @Ignore
@Slf4j
public class ExcelServiceTest{
    @Autowired
    private ExcelService excelService;

    @Test
    @Ignore
    public void test(){
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("obatin.xlsx");
        List<ExObatin> obatins = excelService.readExcel(in, ExObatin.class, 100,false);
        String errorMsg = obatins.get(0).getErrorMsg();
        System.out.println(errorMsg);
    }

    @Test
    // @Ignore
    public void test2() throws IOException {
        String sourceFile = "exclefile.adjust/批量息费调减订单明细.xlsx";
//        String sourceFile = "excelfile/" + channel + "/" + "借还款模板.xlsx";
        ClassPathResource classPathResource = new ClassPathResource(sourceFile);
        Workbook wb = WorkbookFactory.create(new FileInputStream(classPathResource.getFile()));
        Sheet sheet = wb.getSheetAt(0);
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        List<Row> rows = spiltToRowList(sheet, totalRowNum);
        getAccountAdjust(rows, AccountAdjustOrderDirectionEnum.DOWN.name());
    }


    @Test
    // @Ignore
    public void test3() throws IOException {
        String sourceFile = "exclefile.adjust/还款冲销修数收集.xlsx";
//        String sourceFile = "excelfile/" + channel + "/" + "借还款模板.xlsx";
        ClassPathResource classPathResource = new ClassPathResource(sourceFile);
        Workbook wb = WorkbookFactory.create(new FileInputStream(classPathResource.getFile()));
        Sheet sheet = wb.getSheetAt(0);
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        List<Row> rows = spiltToRowList(sheet, totalRowNum);
        getRepayReverse(rows);
    }


}