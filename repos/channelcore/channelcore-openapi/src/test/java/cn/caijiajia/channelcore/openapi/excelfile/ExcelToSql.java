package cn.caijiajia.channelcore.openapi.excelfile;

import cn.caijiajia.channelcore.utils.DateUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/5/18 20:24
 */
@Ignore
public class ExcelToSql {

    @Test
    public void excelToSql() throws IOException {
        String channel = "YQG";
//        List<String> methodList = Lists.newArrayList("access","creditApply","queryCredit","queryCard",
//                "queryBank","signingCard","tradeSms","changeHotBankCard","creditLimit","lendTrial","sceneAgree",
//                "contractPreview","getImageInfo","tradeSmsVerify","lendSubmit","lendQuery","lendResultNotify",
//                "smsCodeVerifyResult","repayPlan","repayTrial","repaySubmit","repayQuery","lendFile","repayFile",
//                "repayPlanFile","serviceFeeLoan","userInfoChange","loanRateFile","bindCard");
//        List<String> methodList = Lists.newArrayList("access","bindCard","creditApply","creditLimit","creditResultNotify",
//                "queryCredit","signingCard","queryCard","sceneAgree","lendTrial","lendSubmit","lendQuery","repayPlan",
//                "queryCard","repayTrial","repaySubmit","repayQuery","creditResultNotify","lendResultNotify",
//                "repayPlanNotify","repayResultNotify","incomeNotify","incomeDetailNotify","lendFile","creditFile",
//                "repayFile","repayPlanFile","userInfoChange");
//        List<String> methodList = Lists.newArrayList("access","creditApply","queryCredit","sceneAgree","contractPreview",
//                "queryBank","queryCard","bindCard","signingCard","materialQuery","userInfoChange","creditLimit","userDebtQuery",
//                "orderListQuery","lendTrial","lendSubmit","lendQuery","creditResultNotify","lendResultNotify","repayPlan",
//                "repayTrial","repaySubmit","repayQuery","repayConfirm","orderListQuery","repayResultNotify","repayAccountNotify",
//                "accountChangeNotify","acctFile");

        List<String> methodList = Lists.newArrayList("queryEquityOrder");

        for (String method : methodList) {
            excelToText(channel, method);
        }

    }

    public static void excelToText(String channel, String method) throws IOException {
        System.out.println("=====>>>>>" + method);
        String sourceFile = "excelfile/" + channel + "/" + method + ".xlsx";
//        String sourceFile = "excelfile/" + channel + "/" + "借还款模板.xlsx";
        String lineFeed = System.getProperty("line.separator");
        ClassPathResource classPathResource = new ClassPathResource(sourceFile);
        Workbook wb = WorkbookFactory.create(new FileInputStream(classPathResource.getFile()));

        // 接口映射
        Map<String, String> interfaceConfigSqlMap = Maps.newHashMap();
        Sheet sheet1 = wb.getSheetAt(0);
        for (int i = 1; i < sheet1.getPhysicalNumberOfRows(); i++) {
            Row row = sheet1.getRow(i);
            if (Objects.isNull(row)) {
                break;
            }
            final String cellValue = row.getCell(0).getStringCellValue().trim();
            if (StringUtils.isBlank(cellValue)) {
                break;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("INSERT INTO channelcore.interface_config " +
                    "(channel, interface_name, interface_code, method_field, method_value, service_type, use_config, interface_type, gateway, url, ext_info, created_at, create_by, updated_at, update_by) " +
                    "VALUES").append(lineFeed);
            sb.append("(");
            sb.append("'").append(row.getCell(0).getStringCellValue().trim()).append("',");
            sb.append("'").append(row.getCell(1).getStringCellValue().trim()).append("',");
            sb.append("'").append(row.getCell(2).getStringCellValue().trim()).append("',");
            if (Objects.nonNull(row.getCell(3))) {
                sb.append("'").append(row.getCell(3).getStringCellValue().trim()).append("',");
            } else {
                sb.append("'").append("$.method").append("',");
            }
            sb.append("'").append(row.getCell(4).getStringCellValue().trim()).append("',");
            sb.append("'").append(row.getCell(5).getStringCellValue().trim()).append("',");
            sb.append((int) row.getCell(6).getNumericCellValue()).append(",");
            sb.append("'").append(row.getCell(7).getStringCellValue().trim()).append("',").append("NULL,");
            buildSql(sb, row.getCell(8));
            sb.append("NULL,'")
                    .append(DateUtil.formatDate(new Date(), null))
                    .append("', 'SYSTEM','")
                    .append(DateUtil.formatDate(new Date(), null))
                    .append("', 'SYSTEM')")
                    .append(";").append(lineFeed);
            interfaceConfigSqlMap.put(row.getCell(0).getStringCellValue().trim() + "_" + row.getCell(2).getStringCellValue().trim(), sb.toString());
        }

        // 参数映射
        Map<String, String> paramConfigSqlMap = Maps.newHashMap();
        Sheet sheet2 = wb.getSheetAt(1);
        Map<String, List<Row>> rowListMap = Maps.newHashMap();
        for (int i = 1; i < sheet2.getPhysicalNumberOfRows(); i++) {
            Row row = sheet2.getRow(i);
            final String cellValue = row.getCell(0).getStringCellValue().trim();
            if (StringUtils.isBlank(cellValue)) {
                break;
            }
            String key = row.getCell(0).getStringCellValue().trim() + "_" + row.getCell(1).getStringCellValue().trim();
            if (rowListMap.containsKey(key)) {
                rowListMap.get(key).add(row);
            } else {
                List<Row> rowList = Lists.newArrayList();
                rowList.add(row);
                rowListMap.put(key, rowList);
            }
        }
        rowListMap.forEach((k, v) -> {
            String s = interfaceConfigSqlMap.get(k);
            StringBuilder sb = new StringBuilder();
            if (StringUtils.isNotBlank(s)) {
                sb.append(s).append(lineFeed);
            }
            sb.append("INSERT INTO channelcore.params_map_config" +
                    "( channel, interface_code, param_type, `level`, field_key, field_name, inner_field_path, " +
                    "inner_field_type, outer_field_path, outer_field_type, field_parent, field_handle_type, field_handle_value," +
                    " field_check, config_value, field_split, ext_info, created_at, create_by, updated_at, update_by) " +
                    "VALUES").append(lineFeed);
            for (int i = 0; i < v.size(); i++) {
                Row row = v.get(i);
                sb.append("(");
                sb.append("'").append(row.getCell(0).getStringCellValue().trim()).append("',");
                sb.append("'").append(row.getCell(1).getStringCellValue().trim()).append("',");
                sb.append("'").append(row.getCell(2).getStringCellValue().trim()).append("',");
                sb.append((int) row.getCell(3).getNumericCellValue()).append(",");
                sb.append("'").append(row.getCell(4).getStringCellValue().trim()).append("',");
                sb.append("'").append(row.getCell(5).getStringCellValue().trim()).append("',");
                buildSql(sb, row.getCell(8));
                buildSql(sb, row.getCell(9));
                buildSql(sb, row.getCell(6));
                buildSql(sb, row.getCell(7));
                buildSql(sb, row.getCell(10));
                buildSql(sb, row.getCell(13));
                buildSql(sb, row.getCell(14));
                buildSql(sb, row.getCell(11));
                buildSql(sb, row.getCell(12));
                buildSql(sb, row.getCell(15));
                sb.append("NULL,'")
                        .append(DateUtil.formatDate(new Date(), null))
                        .append("', 'SYSTEM', '")
                        .append(DateUtil.formatDate(new Date(), null))
                        .append("', 'SYSTEM')");
                if (i != v.size() - 1) {
                    sb.append(",").append(lineFeed);
                }
            }
            sb.append(";").append(lineFeed);
            paramConfigSqlMap.put(k, sb.toString());
        });

        ClassPathResource resource = new ClassPathResource("src/test/resources/sqlfile");
        String classpath = resource.getPath();
        String filePath = classpath + "/" + channel + "/";
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        paramConfigSqlMap.forEach((k, v) -> {
            try {
                String sqlPath = filePath + k + "_sql.text";
                File sql = new File(sqlPath);
                FileUtils.writeByteArrayToFile(sql, v.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private static void buildSql(StringBuilder sb, Cell cell) {
        if (Objects.nonNull(cell)) {
            if (CellType.NUMERIC.equals(cell.getCellType())) {
                sb.append("'").append((int) cell.getNumericCellValue()).append("',");
            } else {
                if (StringUtils.isNotBlank(cell.getStringCellValue().trim())) {
                    sb.append("'").append(cell.getStringCellValue().trim()).append("',");
                } else {
                    sb.append("NULL,");
                }
            }
        } else {
            sb.append("NULL,");
        }
    }
}
