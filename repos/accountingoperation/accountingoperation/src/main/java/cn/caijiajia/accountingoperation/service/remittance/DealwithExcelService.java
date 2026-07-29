package cn.caijiajia.accountingoperation.service.remittance;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import cn.caijiajia.accountingoperation.common.constants.ErrorCodeMsgEnum;
import cn.caijiajia.accountingoperation.common.constants.RemittanceExcelPendingStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * date 2019/8/21
 * time 下午8:08
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class DealwithExcelService {

    @Autowired
    private Configs configs;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    public List<RemittanceOrderInfoPending> dealWithExcel(MultipartFile multipartFile, String bank) {
        String originalFilename = multipartFile.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename)) {
            throw new CjjClientException(ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_ORDER_FILE_UPLOAD.getCode(),
                                         ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_ORDER_FILE_UPLOAD.getDesc());
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));

        FileInputStream in = null;
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings;
        try {
            final File excelFile = File.createTempFile(UUID.randomUUID().toString(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            Sheet sheet = wb.getSheetAt(0);
            remittanceOrderInfoPendings = transToRemittancePendings(originalFilename, sheet, bank);
            Files.deleteIfExists(excelFile.toPath());
        } catch (IOException e) {
            throw new CjjClientException(11111, "IOException", e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    log.error("IO closed Exception", e);
                }
            }
        }
        return remittanceOrderInfoPendings;
    }

    public List<RemittanceOrderInfoPending> transToRemittancePendings(String originalFilename, Sheet sheet, String bank) {
        String bizSerial = UUID.randomUUID().toString();
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings = Lists.newArrayList();
        // 一共有多少行
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        Map<String, Object> remittanceConfig = configs.getRemittanceConfig();
        Integer excelMaxRowNum = Integer.valueOf(remittanceConfig.get("excelMaxRowNum").toString());
        if (totalRowNum > excelMaxRowNum) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_CODE, ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_MESSAGE);
        }
        List<String> contractNos = Lists.newArrayList();
        List<String> dockingOrderNos = Lists.newArrayList();
        List<String> stageOrderNos = Lists.newArrayList();
        // 第一行标题不做计算
        for (int i = 1; i < totalRowNum; i++) {
            Row row = sheet.getRow(i);
            // 此处需要注意
            if (row != null && !isRowEmptyNull(row)) {
                String stageOrderNo = getCellValue(row.getCell(0));
                String dockingOrderNo = getCellValue(row.getCell(1));
                RemittanceOrderBo remittanceOrderBo = new RemittanceOrderBo();
                remittanceOrderBo.setDockingOrderNo(dockingOrderNo);
                remittanceOrderBo.setStageOrderNo(stageOrderNo);
                List<String> errorMessages = Lists.newArrayList();
                buildErrorMessageWithAllExist(remittanceOrderBo, errorMessages);
                buildErrorMessage(dockingOrderNo, dockingOrderNos, errorMessages,
                                  ErrorCodeMsgEnum.REMITTANCE_EXCEL_ANALYSIS_DOCKING_ORDER_NO_REPEAT.getDesc());
                buildErrorMessage(stageOrderNo, stageOrderNos, errorMessages,
                                  ErrorCodeMsgEnum.REMITTANCE_EXCEL_ANALYSIS_STAGE_ORDER_NO_REPEAT.getDesc());
                // 记录出现过的订单，下次出现会提示信息
                List<String> orderNosByIdCard = Lists.newArrayList();

                // 根据订单号->校验
                if (StringUtils.isNotBlank(stageOrderNo) && CollectionUtils.isEmpty(errorMessages)) {
                    orderInfoService.buildErrorMsgByStageOrderNo(remittanceOrderBo, errorMessages, orderNosByIdCard);
                }

                // 根据合同号->订单号->校验
                else if (StringUtils.isNotBlank(dockingOrderNo) && CollectionUtils.isEmpty(errorMessages)) {
                    orderInfoService.buildErrorMsgByContractNo(remittanceOrderBo, errorMessages, orderNosByIdCard, bank);
                }

                if (CollectionUtils.isEmpty(errorMessages)) {
                    try {
                        workOrderCommonService.checkDifferentCompany(remittanceOrderBo.getUid());
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                        errorMessages.add("无权操作该订单");
                    }
                }

                RemittanceExcelPendingStatusEnum statusEnum = buildStatusEnum(errorMessages);
                RemittanceOrderInfoPending remittanceOrderInfoPending = RemittanceOrderInfoPending.builder()
                        .bizSerial(bizSerial) //批次号（一个Excel文件唯一）
                        .serial(UUID.randomUUID().toString()) // 流水号（一行记录唯一）
                        .dockingOrderNo(dockingOrderNo)
                        .stageOrderNo(stageOrderNo)
                        .errorMessage(CollectionUtils.isEmpty(errorMessages) ? null : errorMessages.get(0)) // Excel文件记录错误提示信息
                        .fileName(originalFilename)
                        .operator(workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()))
                        .status(statusEnum.name())
                        .build();
                remittanceOrderInfoPendings.add(remittanceOrderInfoPending);
            }
        }
        return remittanceOrderInfoPendings;
    }

    private void buildErrorMessageWithAllExist(RemittanceOrderBo remittanceOrderBo, List<String> errorMessages) {
        int time = 0;
        if (StringUtils.isNotBlank(remittanceOrderBo.getDockingOrderNo())) {
            time++;
        }
        if (StringUtils.isNotBlank(remittanceOrderBo.getStageOrderNo())) {
            time++;
        }
        if (time > 1) {
            errorMessages.add("同时出现多组组合");
        }
        if (time == 0) {
            errorMessages.add("关键值不能为空");
        }
    }

    private RemittanceExcelPendingStatusEnum buildStatusEnum(List<String> errorMessages) {
        return CollectionUtils.isEmpty(errorMessages) ? RemittanceExcelPendingStatusEnum.PREPARED : RemittanceExcelPendingStatusEnum.ERROR;
    }

    private static void buildErrorMessage(String item, List<String> list, List<String> errorMessages, String desc) {
        if (CollectionUtils.isNotEmpty(errorMessages)) {
            return;
        }
        if (StringUtils.isBlank(item)) {
            return;
        }
        if (list.contains(item)) {
            errorMessages.add(desc);
        } else {
            list.add(item);
        }
    }

    private boolean isRowEmptyNull(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null && !row.getCell(i).toString().equals("")) {
                return false;
            }
        }
        return true;
    }

    public static String getCellValue(Cell cell) {
        String cellValue = "";
        if (cell == null) {
            return cellValue;
        }
        // 判断数据的类型
        switch (cell.getCellType()) {
            case STRING: // 字符串
                cell.setCellType(CellType.STRING);
                cellValue = cell.getStringCellValue();
                break;
            case NUMERIC: // 数字
                cellValue = numberFormat.format(cell.getNumericCellValue());
                break;
            case BLANK:
                cellValue = "";
                break;
            default:
                cellValue = "未知类型";
                break;
        }
        return cellValue;
    }


    private static NumberFormat numberFormat = NumberFormat.getInstance();

    static {
        numberFormat.setGroupingUsed(false);
    }

    private Integer getAmount(String transAmountObj) {
        try {
            String newTransAmountStr = transAmountObj.replace(",", "");
            String tempAmount = new BigDecimal(newTransAmountStr).multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
            Integer transAmount = Integer.valueOf(tempAmount);
            if (transAmount <= 0) {
                throw new cn.caijiajia.framework.exceptions.CjjClientException();
            }
            return transAmount;
        } catch (Exception e) {
            throw new cn.caijiajia.framework.exceptions.CjjClientException(12001, "金额有问题");
        }
    }

}
