package cn.caijiajia.accountingoperation.service.point;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.point.PointAdjustDetailStatus;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.PointCoreProxy;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.pointcore.constans.BusinessType;
import cn.caijiajia.pointcore.constans.TransResultStatus;
import cn.caijiajia.pointcore.resp.PointAccountResp;
import cn.caijiajia.pointcore.resp.TransResultResp;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@Slf4j
@Component
public class PointExcelUtil {


    @Autowired
    private Configs configs;
    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Autowired
    private PointCoreProxy pointCoreProxy;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    /**
     * 读取文件，并校验积分是否可调减
     *
     * @param multipartFile
     * @param adjustDirection
     * @return
     */
    public List<PointAdjustWorkDetail> dealWithAndValidExcel(MultipartFile multipartFile, String adjustDirection) {

        Checker.checkAndThrowException(multipartFile.isEmpty(), "文件内容不能为空");
        boolean isDown = AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection);
        List<PointAdjustWorkDetail> result = Lists.newArrayList();

        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));

        FileInputStream in = null;
        try {
            final File excelFile = File.createTempFile(getUuid(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            Sheet sheet = wb.getSheetAt(0);
            // 读取文件内容
            List<PointAdjustWorkDetail> pointAdjustWorkDetails = buildPointAdjustWorkDetail(sheet);
            deleteFile(excelFile);
            StringBuilder stringBuilder = new StringBuilder();
            // 校验
            for (PointAdjustWorkDetail pointAdjustWorkDetail : pointAdjustWorkDetails) {
                result.add(pointAdjustWorkDetail);
                String uid = pointAdjustWorkDetail.getUid();
                // 获取客户信息
                if (StringUtils.isBlank(uid)) {
                    CustomerInfoRes customerInfoRes = personasFeignClientProxy.getCustomerInfoRes(null, pointAdjustWorkDetail.getCustomerNo());
                    if (Objects.isNull(customerInfoRes) && StringUtils.isBlank(uid)) {
                        if (stringBuilder.length() > 0) {
                            stringBuilder.append(",");
                        }
                        stringBuilder.append(String.format("客户号 = %s,未查到客户信息，请输入正确的客户号或uid", pointAdjustWorkDetail.getCustomerNo()));
                    }else {
                        uid = customerInfoRes.getUid();
                    }
                }
                pointAdjustWorkDetail.setUid(uid);

                // 调减校验
                if (isDown) {
                    String cuidStr = StringUtils.isBlank(pointAdjustWorkDetail.getCustomerNo()) ? "uid:" : "客户号:";
                    if (StringUtils.isBlank(pointAdjustWorkDetail.getOriginalBizSerial())) {
                        String uidStr = cuidStr.contains("uid") ? pointAdjustWorkDetail.getUid()
                                : pointAdjustWorkDetail.getCustomerNo();
                        stringBuilder.append(cuidStr).append(uidStr).append(",原积分交易流水号不能为空");
                    }

                } else {
                    // 调增，获取账户积分余额
                    PointAccountResp pointAccount = pointCoreProxy.addPointAccount(uid, BusinessType.CAMPAIGN);
                    pointAdjustWorkDetail.setAccountPoint(pointAccount.getPoint());
                }
            }

            // 调用积分接口校验是否可调减
            if (stringBuilder.length() == 0 && isDown) {
                for (PointAdjustWorkDetail pointAdjustWorkDetail : pointAdjustWorkDetails) {
                    String cuidStr = StringUtils.isBlank(pointAdjustWorkDetail.getCustomerNo()) ? "uid:" : "客户号:";
                    TransResultResp transResultResp = pointCoreProxy.checkAdjustDownPoint(pointAdjustWorkDetail);
                    pointAdjustWorkDetail.setAccountPoint(transResultResp.getAccountPoint());
                    String uidStr = cuidStr.contains("uid") ? pointAdjustWorkDetail.getUid()
                            : pointAdjustWorkDetail.getCustomerNo();
                    //账户积分校验
                    boolean pointFlag = pointAdjustWorkDetail.getPoint() >IntegerUtil.nullToZeroInt(transResultResp.getAccountPoint());
                    boolean failed = TransResultStatus.FAILED.getName().equals(transResultResp.getStatus().getName());
                    if (failed || pointFlag) {
                        if (stringBuilder.length() > 0) {
                            stringBuilder.append(",");
                        }
                        String str = "";
                        if(failed){
                            str = transResultResp.getMessage();
                        }else {
                            str = "账户积分余额超出本次可调减积分";
                        }
                        stringBuilder.append(cuidStr).append(uidStr).append(",").append(str);
                    }
                }
            }
            Checker.checkAndThrowException(stringBuilder.length() > 0, stringBuilder.toString());
            return result;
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
    }


    private static NumberFormat numberFormat = NumberFormat.getInstance();

    static {
        numberFormat.setGroupingUsed(false);
    }

    public static String getCellValue(Cell cell) {
        String cellValue = "";
        if (cell == null) {
            return cellValue;
        }
        // 判断数据的类型
        switch (cell.getCellType()) {
            case NUMERIC: // 数字
                cellValue = numberFormat.format(cell.getNumericCellValue());
                break;
            case STRING: // 字符串
                cell.setCellType(CellType.STRING);
                cellValue = cell.getStringCellValue();
                break;
            case BOOLEAN: // Boolean
                cell.setCellType(CellType.STRING);
                cellValue = cell.getStringCellValue();
                break;
            case FORMULA: // 公式
                cell.setCellType(CellType.STRING);
                cellValue = cell.getStringCellValue();
                break;
            case BLANK: // 空值
                cellValue = "";
                break;
            case ERROR: // 故障
                cellValue = "非法字符";
                break;
            default:
                cellValue = "未知类型";
                break;
        }
        return cellValue;
    }


    public List<PointAdjustWorkDetail> buildPointAdjustWorkDetail(Sheet sheet) {
        // 一共有多少行
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        if (totalRowNum > configs.getExcelMaxSize()) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_CODE, ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_MESSAGE);
        }
        List<PointAdjustWorkDetail> pointAdjustWorkDetails = Lists.newArrayList();
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.POINT_ADJUST);
        // 第一行标题不做计算
        for (int i = 1; i <= totalRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                break;
            }
            // 客户号
            String customerNo = getCellValue(row.getCell(0));
            // uid
            String uid = getCellValue(row.getCell(1));
            // 积分值
            String point = getCellValue(row.getCell(2));
            // 调减的业务流水号
            String bizSerial = getCellValue(row.getCell(3));

            PointAdjustWorkDetail pointAdjustWorkDetail = new PointAdjustWorkDetail();
            pointAdjustWorkDetail.setWorkOrderNo(workOrderNo);
            pointAdjustWorkDetail.setCustomerNo(customerNo);
            pointAdjustWorkDetail.setUid(uid);
//            pointAdjustWorkDetail.setName();
            pointAdjustWorkDetail.setBizSerial(UUID.randomUUID().toString());
            pointAdjustWorkDetail.setOriginalBizSerial(bizSerial);
            pointAdjustWorkDetail.setPoint(Integer.parseInt(point));
            pointAdjustWorkDetail.setStatus(PointAdjustDetailStatus.INIT.getValue());
            pointAdjustWorkDetails.add(pointAdjustWorkDetail);
        }
        if (CollectionUtils.isEmpty(pointAdjustWorkDetails)) {
            Checker.throwClientException("上传的数据条数不能为0！");
        }
        return pointAdjustWorkDetails;
    }


    private boolean isRowEmptyNull(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            if (row.getCell(i) != null && !row.getCell(i).toString().equals("")) {
                return false;
            }

        }
        return true;
    }

    public String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉“-”符号
        return uuid.replaceAll("-", "");
    }

    private void deleteFile(File... files) throws IOException {
        for (File file : files) {
            Files.deleteIfExists(file.toPath());
        }
    }
}
