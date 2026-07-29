package cn.caijiajia.accountingoperation.excel;

import cn.caijiajia.accountingoperation.common.resp.UploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.constant.FixDataStatusEnum;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayDetail;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayOrder;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayPlan;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.math.MathUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.math3.util.MathUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.FixDataEnum.ACCOUNT_ADJUST;
import static cn.caijiajia.accountingoperation.constant.FixDataEnum.REPAY_REVERSE;
import static jodd.io.FileUtil.deleteFile;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/27 20:18
 */
@Service
@Slf4j
public class FixDataService {
    public UploadAndSaveFileResp fixData(MultipartFile multipartFile, String fixType, String direction) throws IOException {
        if (multipartFile.isEmpty()) {
            return null;
        }
        FileInputStream in = null;
        Sheet sheet = null;
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));
        final File excelFile = File.createTempFile(getUuid(), suffix);
        FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
        in = new FileInputStream(excelFile);
        Workbook wb = WorkbookFactory.create(in);
        sheet = wb.getSheetAt(0);
        deleteFile(excelFile);
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        List<Row> rows = spiltToRowList(sheet, totalRowNum);
        return getUploadAndSaveFileResp(rows, fixType, direction);
    }

    private UploadAndSaveFileResp getUploadAndSaveFileResp(List<Row> rows, String fixType, String direction) throws IOException {
        if (ACCOUNT_ADJUST.name().equals(fixType)) {
            return getAccountAdjust(rows, direction);
        }
        return null;
    }

    public static UploadAndSaveFileResp getAccountAdjust(List<Row> rows, String direction) throws IOException {
        String lineFeed = System.getProperty("line.separator");
        StringBuilder sb = new StringBuilder();
        ArrayList<String> excludeStageList = Lists.newArrayList("");
        sb.append("INSERT INTO accountingoperation.batch_fix_data (fix_type, fix_data, status) VALUES").append(lineFeed);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
            accountAdjustOrderReq.setAdjustSerial(getUuid());
            String orderNo = row.getCell(0).getStringCellValue().trim();
            String stagePlanNo = row.getCell(1).getStringCellValue().trim();
            if (excludeStageList.contains(stagePlanNo)) {
                continue;
            }
            accountAdjustOrderReq.setOrderNo(orderNo);
            List<AccountAdjustOrderReq.AdjustPlan> planList = new ArrayList<>();
            accountAdjustOrderReq.setPlanList(planList);
            AccountAdjustOrderReq.AdjustPlan adjustPlan = new AccountAdjustOrderReq.AdjustPlan();
            planList.add(adjustPlan);
            adjustPlan.setStagePlanNo(stagePlanNo);
            List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = buildAdjustDetail(row);
            if (CollectionUtils.isEmpty(adjustDetails)) {
                continue;
            }
            adjustPlan.setAdjustDetails(adjustDetails);
            String req = JSON.toJSONString(accountAdjustOrderReq);

            sb.append("(");
            sb.append("'").append(ACCOUNT_ADJUST.name()).append("',");
            sb.append("'").append(req).append("',");
            sb.append("'").append(FixDataStatusEnum.INIT.name()).append("'");
            sb.append(")");
            if (i != rows.size() - 1) {
                sb.append(",").append(lineFeed);
            }


        }
        sb.append(";").append(lineFeed);
        ClassPathResource resource = new ClassPathResource("src/test/resources/sqlfile");
        String classpath = resource.getPath();
        String filePath = classpath + "/adjust/";
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        String sqlPath = filePath + DateUtil.getCurrentTimeStr(new Date(), "yyyyMMddHHmmss") + "_sql.text";
        File sql = new File(sqlPath);
        FileUtils.writeByteArrayToFile(sql, sb.toString().getBytes(StandardCharsets.UTF_8));



        return null;
    }

    private static List<AccountAdjustOrderReq.AdjustDetail> buildAdjustDetail(Row row) {
        List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = new ArrayList<>();
        if (row == null) {
            return adjustDetails;
        }
        int warrantyFee = (int) (row.getCell(2).getNumericCellValue());
        int fee = (int) (row.getCell(3).getNumericCellValue());
        int preFee = (int) (row.getCell(4).getNumericCellValue());
        // int interest = (int) (row.getCell(5).getNumericCellValue());
        if (warrantyFee != 0) {
            AccountAdjustOrderReq.AdjustDetail adjustDetail = buildAdjustDetail(warrantyFee, ComponentsEnum.WARRANTY_FEE);
            adjustDetails.add(adjustDetail);
        }
        if (fee != 0) {
            AccountAdjustOrderReq.AdjustDetail adjustDetail = buildAdjustDetail(fee, ComponentsEnum.FEE);
            adjustDetails.add(adjustDetail);
        }
        if (preFee != 0) {
            AccountAdjustOrderReq.AdjustDetail adjustDetail = buildAdjustDetail(preFee, ComponentsEnum.EARLY_SETTLE_FEE);
            adjustDetails.add(adjustDetail);
        }

        // if (interest != 0) {
        //     AccountAdjustOrderReq.AdjustDetail adjustDetail = buildAdjustDetail(interest, ComponentsEnum.INTEREST);
        //     adjustDetails.add(adjustDetail);
        // }
        return adjustDetails;

    }

    private static AccountAdjustOrderReq.AdjustDetail buildAdjustDetail(int amount, ComponentsEnum componentsEnum) {
        AccountAdjustOrderDirectionEnum direction = amount > 0 ? AccountAdjustOrderDirectionEnum.UP : AccountAdjustOrderDirectionEnum.DOWN;
        AccountAdjustOrderReq.AdjustDetail adjustDetail = new AccountAdjustOrderReq.AdjustDetail();
        adjustDetail.setDirection(direction);
        adjustDetail.setComponents(componentsEnum);
        int absAmount = Math.abs(amount);
        adjustDetail.setAmount(absAmount);
        return adjustDetail;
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
     * sheet打包为指定行
     * @param sheet
     * @param totalRowNum
     * @return
     */
    public static List<Row> spiltToRowList(Sheet sheet, int totalRowNum) {
        List<Row> rows = new ArrayList<>();
        for (int i = 1; i < totalRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row != null && !isRowEmptyNull(row)) {
                rows.add(row);
            } else {
                break;
            }
        }
        return rows;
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

    public static String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉“-”符号
        return uuid.replaceAll("-", "");
    }


    public static UploadAndSaveFileResp getRepayReverse(List<Row> rows) throws IOException {
        String lineFeed = System.getProperty("line.separator");
        StringBuilder sb = new StringBuilder();
        ArrayList<String> excludeStageList = Lists.newArrayList("");
        sb.append("INSERT INTO accountingoperation.batch_fix_data (fix_type, fix_data, status) VALUES").append(lineFeed);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            ReverseRepayDetail reverseRepayDetail = new ReverseRepayDetail();
            String incomeSerial = row.getCell(0).getStringCellValue().trim();
            String orderNo = row.getCell(1).getStringCellValue().trim();
            List<String> stagePlanNos = Arrays.asList(row.getCell(2).getStringCellValue().trim().split(","));
            ReverseRepayOrder reverseRepayOrder = new ReverseRepayOrder();
            List<ReverseRepayPlan> reverseRepayPlans = stagePlanNos.stream().map(stagePlanNo -> new ReverseRepayPlan(stagePlanNo, null)).collect(Collectors.toList());
            reverseRepayOrder.setReverseRepayPlans(reverseRepayPlans);
            reverseRepayOrder.setOrderNo(orderNo);
            List<ReverseRepayOrder> reverseRepayOrders = new ArrayList<>();
            reverseRepayOrders.add(reverseRepayOrder);
            reverseRepayDetail.setIncomeSerial(incomeSerial);
            reverseRepayDetail.setReverseRepayOrders(reverseRepayOrders);
            List<ReverseRepayDetail> repayDetails = new ArrayList<>();
            repayDetails.add(reverseRepayDetail);
            ReverseRepayReq reverseRepayReq  = new ReverseRepayReq();
            reverseRepayReq.setReverseSerial(getUuid());
            reverseRepayReq.setRepayDetails(repayDetails);

            String req = JSON.toJSONString(reverseRepayReq);

            sb.append("(");
            sb.append("'").append(REPAY_REVERSE.name()).append("',");
            sb.append("'").append(req).append("',");
            sb.append("'").append(FixDataStatusEnum.INIT.name()).append("'");
            sb.append(")");
            if (i != rows.size() - 1) {
                sb.append(",").append(lineFeed);
            }


        }
        sb.append(";").append(lineFeed);
        ClassPathResource resource = new ClassPathResource("src/test/resources/sqlfile");
        String classpath = resource.getPath();
        String filePath = classpath + "/repayReverse/";
        File file = new File(filePath);
        if (!file.exists()) {
            file.mkdirs();
        }
        String sqlPath = filePath + DateUtil.getCurrentTimeStr(new Date(), "yyyyMMddHHmmss") + "_sql.text";
        File sql = new File(sqlPath);
        FileUtils.writeByteArrayToFile(sql, sb.toString().getBytes(StandardCharsets.UTF_8));



        return null;
    }

}
