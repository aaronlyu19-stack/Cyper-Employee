package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeUpPendingLog;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Date:2018/11/21
 * Time:下午3:17
 *
 * @author:lilongsheng
 */
@Slf4j
@Component
public class ExcelUtil {

    private static final String BIZ_SERIAL = "bizSerial";
    private static final String STATUS = "status";
    private static final String CHARGE_UP_ID = "chargeUpId";
    private static final String FILE_NAME = "fileName";

    @Autowired
    private Configs configs;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    public Pair<String, List<ChargeUpPendingLog>> dealWithAndValidExcel(MultipartFile multipartFile) {
        if (multipartFile.isEmpty()) {
            return null;
        }
        String originalFilename = multipartFile.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf('.'));

        FileInputStream in = null;
        Pair<String, List<ChargeUpPendingLog>> pair;
        try {
            final File excelFile = File.createTempFile(getUuid(), suffix);
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), excelFile);
            in = new FileInputStream(excelFile);
            Workbook wb = WorkbookFactory.create(in);
            Sheet sheet = wb.getSheetAt(0);
            pair = setChargeUpPendingLogs(originalFilename, ParameterThreadLocal.getName(), sheet);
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
        return pair;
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


    public Pair<String, List<ChargeUpPendingLog>> setChargeUpPendingLogs(String fileName, String userName, Sheet sheet) {
        List<ChargeUpPendingLog> chargeUpPendingLogs = Lists.newArrayList();
        StringBuilder promptMessage = new StringBuilder();
        // 一共有多少行
        int totalRowNum = sheet.getPhysicalNumberOfRows();
        // 公用参数，for外生成
        Map<String, String> publicProperty = setPublicProperty(fileName, userName);
        if (totalRowNum > configs.getExcelMaxSize()) {
            throw new CjjClientException(ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_CODE, ChargeUpConstants.EXCEL_SIZE_GRATER_NEEDED_MESSAGE);
        }
        List<String> bankSerials = new ArrayList<>();
        int realCount = 0;
        // 第一行标题不做计算
        // 后面两行为参考值不做处理
        for (int i = 1; i <= totalRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                break;
            } else if (isRowEmptyNull(row)) {
                continue;
            }
            ChargeUpPendingLog chargeUpPendingLog = new ChargeUpPendingLog();
            String transDateObj = getCellValue(row.getCell(0));
            String transTimeObj = getCellValue(row.getCell(1));
            String transAmountObj = getCellValue(row.getCell(2));
            String abstrObj = getCellValue(row.getCell(3));
            String bankSerialObj = getCellValue(row.getCell(4));
            String paymentNameObj = getCellValue(row.getCell(5));
            String paymentAccountObj = getCellValue(row.getCell(6));
            String accountBank = getCellValue(row.getCell(7));//开户行
            StringBuilder errorMessage = new StringBuilder();
            Date transDate = getTransDate(transDateObj, transTimeObj, errorMessage);
            Integer transAmount = getTransAmount(transAmountObj, errorMessage);
            String abstr = getAbstr(abstrObj, errorMessage, transAmount);
            String bankSerial = getBankSerial(bankSerialObj, errorMessage, bankSerials);
            String paymentName = getpaymentName(paymentNameObj, errorMessage);
            String paymentAccount = getPaymentAccount(paymentAccountObj, errorMessage);
            setChargeUpPendingLogPublicProperty(publicProperty, chargeUpPendingLog);
            chargeUpPendingLog.setTransSerial(getUuid());
            chargeUpPendingLog.setTransDate(transDate);
            chargeUpPendingLog.setTransAmount(transAmount);
            chargeUpPendingLog.setAbstr(abstr);
            chargeUpPendingLog.setPaymentName(paymentName);
            chargeUpPendingLog.setPaymentAccount(paymentAccount);
            chargeUpPendingLog.setBankSerial(bankSerial);
            chargeUpPendingLog.setAccountBank(accountBank);
//            if (StringUtils.isBlank(paymentName) && StringUtils.isBlank(paymentAccount) && StringUtils.isBlank(accountBank)){
//                List<BankTransFlowInfo> bankTransFlowInfos = bankTransFlowInfoRepository.queryBankTransFlowInfoList(Collections.singletonList(bankSerial));
//                if (CollectionUtils.isNotEmpty(bankTransFlowInfos)){
//                    BankTransFlowInfo bankTransFlowInfo = bankTransFlowInfos.get(0);
//                    chargeUpPendingLog.setPaymentName(bankTransFlowInfo.getPaymentName());
//                    chargeUpPendingLog.setPaymentAccount(bankTransFlowInfo.getPaymentAccount());
//                    chargeUpPendingLog.setAccountBank(bankTransFlowInfo.getBankName());
//                    if (Integer.valueOf(bankTransFlowInfo.getTransAmount()) < transAmount){
//                        errorMessage.append(String.format("流水号：%s的转账金额大于记录金额"));
//                    }
//                }else {
//                    promptMessage.append(String.format("流水号：%s，未匹配到扣款客户信息"));
//                }
//            }
            if (errorMessage.length() > 0) {
                log.info("上传挂帐数据校验结果:{},bizSerial:{},bankSerial:{}", errorMessage.toString(), publicProperty.get(BIZ_SERIAL), bankSerial);
                chargeUpPendingLog.setErrorReason(errorMessage.toString());
                chargeUpPendingLog.setStatus(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
            }
//            List<ChargeUpPendingLog> sameBankSerailChargeUpList = chargeUpPendingLogs.stream()
//                    .filter(e->StringUtils.equals(e.getBankSerial(), chargeUpPendingLog.getBankSerial()))
//                    .collect(Collectors.toList());
//            if (sameBankSerailChargeUpList.size() > 0) {
//               errorMessage.append("上传的流水重复，请检查。流水号：" + bankSerial);
//            }
            chargeUpPendingLogs.add(chargeUpPendingLog);
            realCount++;
        }
        if (realCount <= 0) {
            Checker.throwClientException("上传的挂账数据条数不能为0！");
        }
        return Pair.of(promptMessage.toString(), chargeUpPendingLogs);
    }

    private void buildChargeUpPendingLog(ChargeUpPendingLog chargeUpPendingLog, Date transDate, Integer transAmount, String abstr, String bankSerial, String paymentName, String paymentAccount, Map<String, String> errorMessageMap) {
        chargeUpPendingLog.setTransSerial(getUuid());
        chargeUpPendingLog.setTransDate(transDate);
        chargeUpPendingLog.setTransAmount(transAmount);
        chargeUpPendingLog.setAbstr(abstr);
        chargeUpPendingLog.setPaymentName(paymentName);
        chargeUpPendingLog.setPaymentAccount(paymentAccount);
        chargeUpPendingLog.setBankSerial(bankSerial);
        if (MapUtils.isNotEmpty(errorMessageMap)) {
            List<String> list = new ArrayList<>(errorMessageMap.keySet());
            chargeUpPendingLog.setErrorReason(list.get(0));
            if (StringUtils.isNotBlank(errorMessageMap.get(list.get(0)))) {
                String errorValue = errorMessageMap.get(list.get(0));
                chargeUpPendingLog.setErrorValue(errorValue.length() <= 200 ? errorValue : errorValue.substring(0, 199));
            }
            chargeUpPendingLog.setStatus(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
        }
    }

    private String getPaymentAccount(String paymentAccountObj, StringBuilder errorMsg) {
        if (paymentAccountObj.length() > 30) {
            errorMsg.append(" 付方账号太长");
        }
        return paymentAccountObj;
    }

    private String getpaymentName(String paymentNameObj, StringBuilder errorMsg) {
        if (paymentNameObj.length() > 100) {
            errorMsg.append(" 付方名称太长");
            return StringUtils.EMPTY;
        }
        return paymentNameObj;
    }

    private String getBankSerial(String bankSerial, StringBuilder errorMsg, List<String> bankSerials) {
        if (StringUtils.isBlank(bankSerial)) {
            errorMsg.append(" 银行流水号不能为空");
        } else {
            if (bankSerials.contains(bankSerial)) {
                errorMsg.append(" 文件中存在相同银行流水号");
            } else if (bankSerial.length() > 100) {
                errorMsg.append(" 银行流水号太长");
            } else {
                List<OverFlowPayment> overFlowPayments = overFlowPaymentService.getOverFlowPayment(Lists.newArrayList(bankSerial));
                if (CollectionUtils.isNotEmpty(overFlowPayments)) {
                    errorMsg.append(" 该笔银行流水已被挂过帐！请核对！");
                }
            }
        }
        bankSerials.add(bankSerial);
        return bankSerial;
    }

    /**
     * 获取摘要
     *
     * @param abstrObj    摘要
     * @param errorMsg    错误信息
     * @param transAmount 转账金额
     * @return 摘要
     */
    public String getAbstr(String abstrObj, StringBuilder errorMsg, Integer transAmount) {
        if (abstrObj.length() > 200) {
            errorMsg.append(" 摘要太长");
            return StringUtils.EMPTY;
        }
        String repayOrderNo = overFlowPaymentService.getRepayOrderNo(abstrObj);
        if (StringUtils.isNotBlank(repayOrderNo)) {
            // 查询订单
            LoanInfoNewItemFeignV2 billInfoItem = tnqBillClientProxy.findByBillNoAndType(repayOrderNo, RangeType.T);
            if (billInfoItem == null) {
                errorMsg.append(" 订单不存在");
                return abstrObj;
            }
            // 校验该笔流水挂账金额大于指定订单总待还
            int sub = AmountUtil.null2ZeroSub(transAmount, billInfoItem.getUnpaidAmt());
            if (sub > 0) {
                errorMsg.append(" 该笔流水挂账金额大于指定订单总待还");
                return abstrObj;
            }
        }
        return abstrObj;
    }

    private Integer getTransAmount(String transAmountObj, StringBuilder errorMsg) {
        try {
            if (StringUtils.isBlank(transAmountObj)) {
                errorMsg.append("转账金额不能为空");
                return null;
            }
            String newTransAmountStr = transAmountObj.replace(",", "");
            String tempAmount = new BigDecimal(newTransAmountStr).multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
            Integer transAmount = Integer.valueOf(tempAmount);
            if (transAmount <= 0) {
                throw new CjjClientException();
            }
            return transAmount;
        } catch (Exception e) {
            errorMsg.append(" 转账金额异常");
            return 0;
        }
    }

    private Date getTransDate(String transDateObj, String transTimeObj, StringBuilder errorMsg) {
        if (StringUtils.isBlank(transDateObj)) {
            errorMsg.append(" 转账日期不能为空");
            return null;
        }
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE_TIME);
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        transTimeObj = StringUtils.isBlank(transTimeObj) ? "000000" : transTimeObj;
        try {
            Date transDate = dateFormatter.parse(transDateObj);
            Date todayDate = dateFormatter.parse(dateFormatter.format(new Date()));
            if (transDate.after(todayDate)) {
                errorMsg.append(" 转账日期不可晚于当日，请核对转账日期");
            }
            return dateTimeFormatter.parse(transDateObj + " " + transTimeObj);
        } catch (ParseException e) {
            errorMsg.append(" 转账时间格式错误");
            return null;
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

    private Map<String, String> setPublicProperty(String fileName, String uid) {
        Map<String, String> map = Maps.newHashMap();
        map.put(BIZ_SERIAL, getUuid());
        map.put(STATUS, ChargeUpStatusEnum.PREPARING.name());
        map.put(CHARGE_UP_ID, uid);
        map.put(FILE_NAME, fileName);
        return map;
    }

    private void setChargeUpPendingLogPublicProperty(Map<String, String> map, ChargeUpPendingLog chargeUpPendingLog) {
        chargeUpPendingLog.setBizSerial(map.get(BIZ_SERIAL));
        chargeUpPendingLog.setChargeUpId(map.get(CHARGE_UP_ID));
        chargeUpPendingLog.setStatus(map.get(STATUS));
        chargeUpPendingLog.setFileName(map.get(FILE_NAME));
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