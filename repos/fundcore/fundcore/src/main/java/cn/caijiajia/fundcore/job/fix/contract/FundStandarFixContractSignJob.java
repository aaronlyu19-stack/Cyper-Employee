package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2022-08-31.
 */
@JobInfo
public class FundStandarFixContractSignJob extends FundcoreJobExecutor {

    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    protected void executeInternal(String orderNos) {

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();

        List<String> orderList = Splitter.on(",").splitToList(orderNos);

        orderList.forEach(orderNo -> {
            List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(order.getUid()).bank(order.getFund())
                    .assetId(order.getAssetId()).build());

            List<ContractSignLog> contractSignLogs = contractSignLogService.queryContractSignLogByStatus(orderNo, ESignStateEnum.INIT.name());

            contractSignLogs.forEach(signLog -> {
                String s3FilePath = contractRechargeToEsignService.getS3FilePath(order, bank, signLog.getContractType(), creditInfo);
                if (!s3FilePath.endsWith("pdf") || !s3Service.doesObjectExist(bucketName, s3FilePath)) {
                    throw new CjjClientException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE, orderNo + "回灌协议未找到");
                }

                ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
                contractInfo.setFilePath(s3FilePath);
                contractInfo.setTemplateCode(signLog.getContractType());
                contractInfo.setRepair(true);
                contractInfoList.add(contractInfo);

            });

            contractRechargeToEsignService.pushContractToEsign(contractInfoList, order);

        });



    }
}
