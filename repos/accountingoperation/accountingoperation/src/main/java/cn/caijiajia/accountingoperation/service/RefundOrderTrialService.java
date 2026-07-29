package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.RefundTrialConfigBo;
import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.common.resp.RefundTrialAOResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import static cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil.getCellValue;

/**
 * date 2020/2/13
 * time 上午11:16
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class RefundOrderTrialService {

    @Autowired
    private Configs configs;

    @Autowired
    private RefundOrderTrialV2Service refundOrderTrialV2Service;

    public RefundTrialAOResp uploadAttachment(MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            return null;
        }

        Integer refundTrialLimit;
        Integer partitionSize;
        RefundTrialConfigBo refundTrialConfigBo = configs.getRefundTrialConfigBo();
        if (Objects.isNull(refundTrialConfigBo)) {
            refundTrialLimit = 1000;
            partitionSize = 50;
        }else {
            refundTrialLimit = refundTrialConfigBo.getRefundTrialLimit();
            partitionSize = refundTrialConfigBo.getPartitionSize();
        }
        List<String> orderNos = readExcelFile(multipartFile, refundTrialLimit);
        return setExportData(orderNos, partitionSize);
    }

    public RefundTrialAOResp setExportData(List<String> orderNos, Integer partitionSize) {
        if (CollectionUtils.isEmpty(orderNos)) {
            throw new CjjClientException(12001, "订单号为空，或者请填写第一列模板数据");
        }
        List<RefundTrialBo> refundTrialBos = Lists.newArrayList();
        List<List<String>> partition = Lists.partition(orderNos, partitionSize);
        for (List<String> targetList : partition) {
            refundOrderTrialV2Service.buildRefundTrialBos(targetList, refundTrialBos);
        }
        return RefundTrialAOResp.builder().refundTrialBos(refundTrialBos).build();
    }

    public void setRefundTrialBoValues(RefundTrialBo refundTrialBo, Integer throughInterest, Integer notThroughInterest, Integer shouldRefundAmount) {
        refundTrialBo.setThroughInterest(Objects.isNull(throughInterest) ? "null" : throughInterest.toString());
        refundTrialBo.setNotThroughInterest(Objects.isNull(notThroughInterest) ? "null" : notThroughInterest.toString());
        refundTrialBo.setShouldRefundAmount(Objects.isNull(shouldRefundAmount) ? "null" : shouldRefundAmount.toString());
    }

    public Date getCorrectSettleDate(OrdersInfo v) {
        List<OrdersInfo.PlanInfo> planInfoList = v.getPlanInfoList();
        listDateSort(planInfoList);
        return planInfoList.get(0).getRepaidAt();
    }

    private static void listDateSort(List<OrdersInfo.PlanInfo> list) {
        Collections.sort(list, (dt1, dt2) -> {
            try {
                return Long.compare(dt2.getRepaidAt().getTime(), dt1.getRepaidAt().getTime());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return 0;
        });
    }


    private List<String> readExcelFile(MultipartFile multipartFile, Integer refundTrialLimit) {
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));
        ArrayList<String> orderNos = Lists.newArrayList();
        FileInputStream in = null;
        Sheet sheet;
        try {
            final File excelFile = File.createTempFile(UUID.randomUUID().toString(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            sheet = wb.getSheetAt(0);
            deleteFile(excelFile);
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

        int totalRowNum = (sheet == null ? 0 : sheet.getPhysicalNumberOfRows());
        if (totalRowNum == 0) {
            throw new CjjClientException(ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_CODE, ChargeUpConstants.CHARGE_UP_NOT_DATA_UPLOAD_MESSAGE);
        }
        if (totalRowNum > refundTrialLimit) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_CODE, ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_MESSAGE);
        }
        for (int i = 1; i < totalRowNum; i++) {
            Row row = sheet.getRow(i);
            // 此处需要注意
            if (row != null && !isRowEmptyNull(row)) {
                String orderNo = getCellValue(row.getCell(0));
                if (StringUtils.isNotBlank(orderNo)) {
                    orderNos.add(orderNo);
                }
            } else {
                break;
            }
        }
        return orderNos;
    }

    private void deleteFile(File... files) throws IOException {
        for (File file : files) {
            Files.deleteIfExists(file.toPath());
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


}
