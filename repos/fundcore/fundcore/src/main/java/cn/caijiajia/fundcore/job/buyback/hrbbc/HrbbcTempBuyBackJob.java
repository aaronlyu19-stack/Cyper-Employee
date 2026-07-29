package cn.caijiajia.fundcore.job.buyback.hrbbc;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.batch.hrbbcf.HrbbcfBuybackService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.excel.support.ExcelTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liuhai
 */
@Slf4j
@JobInfo(jobName = "hrbbcTempBuyBackJob")
public class HrbbcTempBuyBackJob extends FundcoreJobExecutor {
    private  String  filePath; //文件路径
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private HrbbcfBuybackService hrbbcfBuybackService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private CommonService commonService;
    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HRBBCF.name());
            //"temp/HRBBCF/20220708-buyBack.xlsx";
            filePath = (String) configs.getBankProperties().get(BankEnum.HRBBCF.name()).get("tempFilePath");
            boolean isExist=s3Service.doesObjectExist(bucketName, filePath);
            log.info("银超过24%临时回购文件是否存在:"+isExist);
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, HrbbcExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<HrbbcExcelPropertyIndexMode> hrbbcExcellist = (List) objectList;
            List<String> loanReceiptNolist = hrbbcExcellist.stream().map(HrbbcExcelPropertyIndexMode::getLoanReceiptNo).collect(Collectors.toList());
            //一次性查出excel所有的order表集合再循环处理
            List<StageOrder> stageOrders = stageOrderService.queryOrdersByLoan(loanReceiptNolist);
            for (StageOrder stageOrder : stageOrders) {
                if (!StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                    hrbbcfBuybackService.handleTaskByOrderNoTemp(stageOrder.getStageOrderNo(), null);
                }
            }
        } catch (Exception e) {
            log.warn("哈银超过24%临时回购文件执行失败", e);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "回购文件执行失败");
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
