package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateResultDto;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 亿联放款、结清、代偿证明辅助Service类
 * @author bazhandao
 * @date 2023-06-02
 * @Service
 */
@Slf4j

public class YillionCertificateHelperService extends FundCertificateFileService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    /**
     * 支持的资方编码
     */
    private static final Set<String> SUPPORT_BANKS = Sets.newHashSet(BankEnum.YILLION.name(), BankEnum.YLYXBANK.name());

    /**
     * 文件行模板
     */
    private static final String LOAN_LINE_TEMPLATE = "{productCode}|{loanNo}|{reserveParam1}|{reserveParam2}|{reserveParam3}";

    private static final String COMPENSATION_LINE_TEMPLATE = "L|{name}|{idNo}|{productCode}|{contractNo}|{loanNo}|{guaranteeName}|{guaranteeNo}|{reserveParam1}|{reserveParam2}|{reserveParam3}";

    private static final String SETTLE_LINE_TEMPLATE = "I|{certNo}|{productCode}|{settleType}|{contractNo}|{loanNo}|{amount}|{reserveParam1}|{reserveParam2}|{reserveParam3}";

    /**
     * 文件路径
     *     申请文件：
     *     结清证明：/filetransfer/In/checklist/100056/20230530
     *     代偿证明：/filetransfer/In/checkcomlist/100056/20230530
     *     放款证明：/filetransfer/In/checkcomlist/loan/100056/20230530
     *  OSS文件路径
     */
    private static final String LOAN_FILE_BASE_PATH = "app_loan/YILLION/In/checkcomlist/loan/";

    private static final String COMPENSATION_BASE_PATH = "app_loan/YILLION/In/checkcomlist/";

    private static final String SETTLE_LINE_BASE_PATH = "app_loan/YILLION/In/checklist/";


    /**
     * 数禾/资方产品编码映射关系
     */
    private static final Map<String, String> PRODUCT_CODE_MAP = new HashMap<String, String>() {
        // 还呗产品：bank=YILLION
        // 产品编码：YILHUANB
        // 渠道号：  100056

        // 数禾产品：bank=YLYXBANK
        // 产品编码：YDSHUHQD
        // 渠道号：  100116
        {
            put("YILLION_PRODUCT_CODE", "YILHUANB");
            put("YILLION_SOURCE_TYPE", "100056");
            put("YLYXBANK_PRODUCT_CODE", "YDSHUHQD");
            put("YLYXBANK_SOURCE_TYPE", "100116");
        }
    };

    @Resource
    private ObtainUserInfoService obtainUserInfoService;

    @Resource
    private S3Service s3Service;

    @Override
    public boolean isSupport(String bank) {
        return SUPPORT_BANKS.contains(bank);
    }

    @Override
    public String buildFileContent(List<StageOrder> orderList, FundCertificateDto certificateDto) {
        StringBuilder sb = new StringBuilder();
        for (StageOrder stageOrder : orderList) {
            sb.append(buildLine(stageOrder, certificateDto)).append("\n");
        }
        return sb.toString().trim();
    }

    @Override
    public String buildOssPath(FundCertificateDto certificateDto) {
        if (certificateDto.isOnSettle()) {
            return buildSettleLinePath(certificateDto.getBank());
        } else if (certificateDto.isOnSubstitute()) {
            return buildCompensationPath(certificateDto.getBank());
        } else if (certificateDto.isOnLending()) {
            return buildLoanFilePath(certificateDto.getBank());
        }
        throw new RuntimeException("未知的凭证类型!");
    }

    /**
     * 解析回盘文件
     * @param bank
     * @param date
     * @param applyType
     * @return
     */
    @Override
    public List<FundCertificateResultDto> parseBackFile(String bank, Date date, String applyType) {
        List<FundCertificateResultDto> list = new ArrayList<>();
        if (LOAN.equals(applyType)) {
            // app_loan/YILLION/Out/checkcomlist/loan/100056/20230525/
            String path = "app_loan/YILLION/Out/checkcomlist/loan/" + getSourceType(bank) + "/" + DateUtils.dateToString(date, "yyyyMMdd");
            List<String> lines = readFileLine(path, "_LCPI_");
            for (String line : lines) {
                if (StringUtils.isBlank(line)) {
                    continue;
                }
                log.info("读取亿联回盘文件成功,type={},line={}", LOAN, line);
                String [] arr = line.split("\\|", -1);
                String loanNo = arr[1];
                String loiStatus = arr[2];
                String msg = arr[3];
                String fileName = arr[4];
                FundCertificateResultDto dto = FundCertificateResultDto.builder()
                        .bankFileDate(DateUtils.dateToString(date, "yyyyMMdd"))
                        .certType(applyType)
                        .loanNo(loanNo)
                        .status("A".equals(loiStatus) ? "SUCCESS" : "FAILED")
                        .msg(msg)
                        .build();
                if ("A".equals(loiStatus)) {
                    dto.setFilePath(path + "/" + fileName + ".pdf");
                }
                list.add(dto);
            }
        } else if (SETTLE.equals(applyType)) {
            // app_loan/YILLION/Out/checklist/100056/20230525/
            String path = "app_loan/YILLION/Out/checklist/" + getSourceType(bank) + "/" + DateUtils.dateToString(date, "yyyyMMdd");
            List<String> lines = readFileLine(path, "_JQZMWJ_");
            for (String line : lines) {
                if (StringUtils.isBlank(line)) {
                    continue;
                }
                log.info("读取亿联回盘文件成功,type={},line={}", SETTLE, line);
                String [] arr = line.split("\\|", -1);
                String loanNo = arr[5];
                String loiStatus = arr[7];
                String msg = arr[8];
                String fileName = arr[9];
                FundCertificateResultDto dto = FundCertificateResultDto.builder()
                        .certType(applyType)
                        .bankFileDate(DateUtils.dateToString(date, "yyyyMMdd"))
                        .loanNo(loanNo)
                        .status("A".equals(loiStatus) ? "SUCCESS" : "FAILED")
                        .msg(msg)
                        .build();
                if ("A".equals(loiStatus)) {
                    dto.setFilePath(path + "/" + fileName + ".pdf");
                }
                list.add(dto);
            }
        } else if (COMPENSATION.equals(applyType)) {
            // app_loan/YILLION/Out/checkcomlist/100056/20230525/
            String path = "app_loan/YILLION/Out/checkcomlist/" + getSourceType(bank) + "/" + DateUtils.dateToString(date, "yyyyMMdd");
            List<String> lines = readFileLine(path, "DCZMWJ_");
            for (String line : lines) {
                if (StringUtils.isBlank(line)) {
                    continue;
                }
                log.info("读取亿联回盘文件成功,type={},line={}", COMPENSATION, line);
                String [] arr = line.split("\\|", -1);
                String loanNo = arr[5];
                String loiStatus = arr[8];
                String fileName = arr[9];
                FundCertificateResultDto dto = FundCertificateResultDto.builder()
                        .certType(applyType)
                        .bankFileDate(DateUtils.dateToString(date, "yyyyMMdd"))
                        .loanNo(loanNo)
                        .status("A".equals(loiStatus) ? "SUCCESS" : "FAILED")
                        .build();
                if ("A".equals(loiStatus)) {
                    dto.setFilePath(path + "/" + fileName + ".pdf");
                } else {
                    dto.setMsg(fileName);
                }
                list.add(dto);
            }
        } else {
            log.warn("解析回文件出错,type={}", applyType);
        }
        return list;
    }

    @Override
    public Set<String> getSupportBanks() {
        return SUPPORT_BANKS;
    }

    private String buildLine(StageOrder stageOrder, FundCertificateDto certificateDto) {
        if (certificateDto.isOnSettle()) {
            return buildSettleLine(stageOrder);
        } else if (certificateDto.isOnSubstitute()) {
            return buildCompensationLine(stageOrder);
        } else if (certificateDto.isOnLending()) {
            return buildLoanLine(stageOrder);
        }
        throw new RuntimeException("未知的凭证类型!");
    }

    /**
     * 获取资方产品编码
     * @param bank
     * @return
     */
    public String getProductCode(String bank) {
        return PRODUCT_CODE_MAP.get(bank.toUpperCase() + "_PRODUCT_CODE");
    }

    /**
     * 获取资方渠道号
     * @param bank
     * @return
     */
    public String getSourceType(String bank) {
        return PRODUCT_CODE_MAP.get(bank.toUpperCase() + "_SOURCE_TYPE");
    }

    public String buildLoanFilePath(String bank) {
        return LOAN_FILE_BASE_PATH + getSourceType(bank) + "/" + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD) + "/" + getProductCode(bank) + "_LCPI_" + UuidUtils.getUuid().substring(0, 10) + "_"  + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDDHHMMSSS) + ".txt";
    }

    public String buildCompensationPath(String bank) {
        return COMPENSATION_BASE_PATH + getSourceType(bank) + "/" + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD) + "/DCZMWJ_" + UuidUtils.getUuid().substring(0, 10) + "_"  + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDDHHMMSSS) + ".txt";
    }

    public String buildSettleLinePath(String bank) {
        return SETTLE_LINE_BASE_PATH +  getSourceType(bank)+ "/" + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDD) + "/" + getProductCode(bank) + "_JQZMWJ_" + UuidUtils.getUuid().substring(0, 10) + "_" + DateUtils.getMinusMillisDatestr(0, DateStyle.YYYYMMDDHHMMSSS) + ".txt";
    }


    /**
     * build借据证明文件行数据
     * @author bazhandao
     * @date 2023-06-01
     * @param stageOrder
     * @return
     */
    public String buildLoanLine(StageOrder stageOrder) {
        return LOAN_LINE_TEMPLATE
                .replace("{productCode}", getProductCode(stageOrder.getFund()))
                .replace("{loanNo}", stageOrder.getLoanReceiptNo() == null ? "" : stageOrder.getLoanReceiptNo())
                .replace("{reserveParam1}", "")
                .replace("{reserveParam2}", "")
                .replace("{reserveParam3}", "");
    }

    /**
     * build代偿回购证明文件行数据
     * @author bazhandao
     * @date 2023-06-01
     * @param stageOrder
     * @return
     */
    public String buildCompensationLine(StageOrder stageOrder) {
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return COMPENSATION_LINE_TEMPLATE
                .replace("{name}", userApplyInfo.getName())
                .replace("{idNo}", userApplyInfo.getIdentificationNo())
                .replace("{productCode}", getProductCode(stageOrder.getFund()))
                .replace("{contractNo}", "")
                .replace("{loanNo}", stageOrder.getLoanReceiptNo() == null ? "" : stageOrder.getLoanReceiptNo())
                .replace("{guaranteeName}", "")
                .replace("{guaranteeNo}", "")
                .replace("{reserveParam1}", "")
                .replace("{reserveParam2}", "")
                .replace("{reserveParam3}", "");
    }

    /**
     * build结清证明文件行数据
     * @author bazhandao
     * @date 2023-06-01
     * @param stageOrder
     * @return
     */
    public String buildSettleLine(StageOrder stageOrder) {
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return SETTLE_LINE_TEMPLATE
                .replace("{reserveParam1}", "")
                .replace("{certNo}",  userApplyInfo.getIdentificationNo())
                .replace("{productCode}", getProductCode(stageOrder.getFund()))
                .replace("{settleType}", "03")
                .replace("{contractNo}", "")
                .replace("{loanNo}", stageOrder.getLoanReceiptNo() == null ? "" : stageOrder.getLoanReceiptNo())
                .replace("{amount}", "")
                .replace("{reserveParam1}", "")
                .replace("{reserveParam2}", "")
                .replace("{reserveParam3}", "");
    }


}
