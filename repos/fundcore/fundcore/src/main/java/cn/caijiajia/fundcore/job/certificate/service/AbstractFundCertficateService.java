package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import com.alibaba.excel.support.ExcelTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 证明请求通用接口抽象类,实现公用取数方法
 */
@Slf4j
public abstract class AbstractFundCertficateService implements FundCertificateService {

    public static final String LOAN = "LOAN";
    public static final String COMPENSATION = "COMPENSATION";
    public static final String SETTLE = "SETTLE";
    public static final String SUCCESS = "SUCCESS";
    public static final String PROCESS = "PROCESS";
    public static final String BIGDATA_FLAG = "bigdata";

    @Value("${aws.s3.bucketName.bigdata}")
    private String bigdataBucketName;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private OssService ossService;

    @Resource
    private S3Service s3Service;

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private StagePlanService stagePlanService;

    @Override
    public void execute(FundCertificateDto certificateDto) {
        if (!isSupport(certificateDto.getBank())) {
            throw new RuntimeException("不支持的资方类型:" + certificateDto.getBank());
        }
        doExecute(certificateDto);
    }

    public String getCertType(FundCertificateDto certificateDto) {
        if (certificateDto.isOnLending()) {
            return LOAN;
        } else if (certificateDto.isOnSubstitute()) {
            return COMPENSATION;
        } else if (certificateDto.isOnSettle()) {
            return SETTLE;
        }
        throw new RuntimeException("未知的凭证类型");
    }

    /**
     * 真正实现业务执行方法
     * @author bazhandao
     * @date 2023-06-02
     * @param certificateDto
     */
    abstract public void doExecute(FundCertificateDto certificateDto);

    /**
     * 订单取数
     * @author bazhandao
     * @date 2023-06-02
     * @param certificateDto
     * @return
     */
    List<StageOrder> fetchStageOrder(FundCertificateDto certificateDto) {
        if (certificateDto.isOnLending()) {
            log.info("放款凭证申请取数开始...");
            return getLendingStageOrder(certificateDto);
        } else if (certificateDto.isOnSubstitute()) {
            log.info("代偿凭证申请取数开始...");
            return getCompenStageOrder(certificateDto);
        } else if (certificateDto.isOnSettle()) {
            log.info("结清凭证申请取数开始...");
            return getSettleStageOrder(certificateDto);
        }
        throw new RuntimeException("未知的凭证类型");
    }

    /**
     * 放款申请证明取数
     * @author bazhandao
     * @date 2023-06-02
     * @param certDto
     * @return
     */
    private List<StageOrder> getLendingStageOrder(FundCertificateDto certDto) {
        if ("MANUAL_UPLOAD_FILE".equals(certDto.getOssFlag())) {
            //手动添加补偿文件
            return stageOrderService.listByOrderNo(readOssFile(certDto.getOssPath()));
        } else if ("DP_EXTERNAL_FILE".equals(certDto.getOssFlag())) {
            //dp外表自动生成文件
            return stageOrderService.listByOrderNo(readDpFile(certDto));
        } else {
            //每日申请
            return stageOrderService.getOrderByStatusAndBizDateBetween(certDto.getStartDate(), certDto.getEndDate(), certDto.getBank());
        }
    }

            /**
             * 代偿证明取数
             * @author bazhandao
             * @date 2023-06-02
             * @param certDto
             * @return
             */
    private List<StageOrder> getCompenStageOrder(FundCertificateDto certDto) {
        List<StageOrder> stageOrderList = getSettleStageOrder(certDto);
        return stageOrderList.stream().filter(order -> stagePlanService.getStagePlansIsMarginBystageOrderNo(order.getStageOrderNo())).collect(Collectors.toList());
    }

    /**
     * 结清证明取数
     * @author bazhandao
     * @date 2023-06-02
     * @param certDto
     * @return
     */
    private List<StageOrder> getSettleStageOrder(FundCertificateDto certDto) {
            if ("MANUAL_UPLOAD_FILE".equals(certDto.getOssFlag())) {
                //手动添加补偿文件
                return stageOrderService.queryOrdersByOrderOnAndPayOff(readOssFile(certDto.getOssPath()));
            } else if ("DP_EXTERNAL_FILE".equals(certDto.getOssFlag())) {
                //dp外表自动生成文件
                return stageOrderService.queryOrdersByOrderOnAndPayOff(readDpFile(certDto));
            }else {
                //每日申请
                return stageOrderService.queryOrdersByLoanAndPayOffBetween(certDto.getStartDate(), certDto.getEndDate(),certDto.getBank());
            }
    }


        /**
         * 读取oss文件列
         * @param filePath 文件路径
         * @return oss订单列表
         */
    private List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件:{}, {},{}", filePath, isExist, bucketName);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            return aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 读取dp外表
     * @Author: wwy
     * @Date: 2025/8/26 16:58:07
     * @Params: [certDto]
     * @Return: List<String>
     */
    private List<String> readDpFile(FundCertificateDto certDto) {
        try {
            AliyunVaultContext.setAccount(BIGDATA_FLAG);
            List<String> result = new ArrayList<>();
            boolean isExist = s3Service.doesObjectExist(bigdataBucketName, certDto.getOssPath());
            log.info("读取文件是否存在，文件:{}, {},{}", certDto.getOssPath(), isExist, bigdataBucketName);
            if (isExist) {
                try (InputStream in = ossService.downloadFile(bigdataBucketName, certDto.getOssPath());
                     BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                    String line;
                    // 循环行数据
                    while ((line = reader.readLine()) != null) {
                        log.info("AbstractFundCertficateService.readDpFile line:{}", line);
                        String[] dataArr = line.split(",");
                        // 数据行内容 0资方 1凭证类型 2订单号
                        result.add(dataArr[2]);
                    }
                } catch (Exception e) {
                    log.warn("AbstractFundCertficateService.通过桶下载解析文件异常", e);
                }
            }
            return result;
        }finally {
            AliyunVaultContext.removeAccount();
        }
    }
}
