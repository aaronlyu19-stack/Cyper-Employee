package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.PlanInfoTempBo;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import static cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil.getCellValue;

/**
 * date 2019/8/1
 * time 下午5:54
 *
 * @author lilongsheng
 */
@Service
public class CreateFailOrderService {

    @Autowired
    private LoanRpcService loanRpcService;

    public void readExcel(String localPath) {
        FileInputStream in = null;
        try {
            final File excelFile = new File(localPath);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            Sheet sheet = wb.getSheetAt(0);
            doSheet(sheet);

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void doSheet(Sheet sheet) throws ParseException {
        // 一共有多少行
        int totalRowNum = sheet.getPhysicalNumberOfRows();

        PlanInfoTempBo planInfoTempBo = new PlanInfoTempBo();


        List<PlanInfoTempBo.PlanInfoTemp> planInfoList = null;
        // 第一行标题不做计算
        List<String> onlyOrderNos = Lists.newArrayList();
        for (int i = 1; i <= totalRowNum; i++) {
            Row row = sheet.getRow(i);
            // 此处需要注意
            if (row != null && !isRowEmptyNull(row)) {
                PlanInfoTempBo.PlanInfoTemp planInfoTemp = new PlanInfoTempBo.PlanInfoTemp();
                String orderNo = getCellValue(row.getCell(0));
                String stageNo = getCellValue(row.getCell(2));
                if (!onlyOrderNos.contains(orderNo)) {
                    onlyOrderNos.add(orderNo);

                    planInfoTempBo.setPrincipal(0);
                    if (CollectionUtils.isNotEmpty(planInfoList)) {
                        planInfoTempBo.setPlanInfoList(planInfoList);
                        System.out.println(JSONObject.toJSONString(planInfoTempBo));
                        planInfoList.clear();

                    } else {
                        planInfoList = Lists.newArrayList();
                    }
                }

                String repayMentDate = getDateString(row.getCell(3));
                long time = new SimpleDateFormat("yyyy-MM-dd").parse(repayMentDate).getTime();
                String principal = getCellValue(row.getCell(4));
                String fee = getCellValue(row.getCell(5));

                Integer principalIn = getAmount(principal);
                int feeIn = getAmount(fee);
                Integer amount = principalIn + feeIn;
                Integer stageNoIn = Integer.valueOf(stageNo);

                planInfoTemp.setFee(feeIn);
                planInfoTemp.setPrincipal(principalIn);
                planInfoTemp.setAmount(amount);
                planInfoTemp.setStageNo(stageNoIn);
                planInfoTemp.setRepaymentDate(time);
                planInfoTempBo.setOrderNo(orderNo);
                planInfoList.add(planInfoTemp);

            }
        }
        System.out.println(JSONObject.toJSONString(planInfoTempBo));
    }


    private static StageOrdersReq trnasToStageOrdersReq(String stageOrderNo) {
        return StageOrdersReq.builder()
                .includePlan(false)
                .orderNo(Lists.newArrayList(stageOrderNo))
                .build();
    }

    public static String getDateString(Cell cell) {
        String cellValue = "";
        if (cell == null) {
            return cellValue;
        }
        // 判断数据的类型
        switch (cell.getCellType()) {
            case NUMERIC:
                if (HSSFDateUtil.isCellDateFormatted(cell)) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

                    return sdf.format(HSSFDateUtil.getJavaDate(cell.getNumericCellValue()));
                }
            default:
                cellValue = "未知类型";
                break;
        }
        return cellValue;
    }


    private boolean isRowEmptyNull(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null && !row.getCell(i).toString().equals("")) {
                return false;
            }
        }
        return true;
    }

    private Integer getAmount(String transAmountObj) {

        try {
            String newTransAmountStr = transAmountObj.replace(",", "");
            String tempAmount = new BigDecimal(newTransAmountStr).multiply(BigDecimal.valueOf(1)).stripTrailingZeros().toPlainString();
            Integer transAmount = Integer.valueOf(tempAmount);
            if (transAmount <= 0) {
                throw new CjjClientException();
            }

            return transAmount;
        } catch (Exception e) {
            throw new CjjClientException(12001, "金额有问题");
        }
    }
}
