package cn.caijiajia.fundcore.job.esign.sdictktrust;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.config.job.SdictktrustJobActive;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferSDICKTService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

@SdictktrustJobActive
@JobInfo(jobName = "sdictktrustESignUploadJob")
@Slf4j
public class SdictktrustESignUploadJob extends FundcoreJobExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    @Autowired
    private ESignTransferSDICKTService eSignTransferSDICKTService;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String INTERFACE_ID = "sdictktrust.dkht.contract";

    @Override
    protected void executeInternal(String externalData) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // 查询放款成功的订单
        Date date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        List<StageOrder> stageOrders = stageOrderService.querySuccessStageOrder(date);
        for (StageOrder order : stageOrders) {
            String orderNo = order.getStageOrderNo();
            BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(order.getBizSerial());
            if (bizFlowTaskByBizSerial == null) {
                log.warn("订单{}推送失败，等待下次重试", orderNo);
                return;
            }
            JSONObject jsonObject = JSONObject.parseObject(bizFlowTaskByBizSerial.getRequestParam());
            String value = jsonObject.getString("value");
            LendTransBo lendTransBo = JSONObject.parseObject(value, LendTransBo.class);
            //上传sftp服务器
            try {
                log.info("esign合同传输Process处理中：{}", JSONObject.toJSONString(lendTransBo));
                FileTransferNode transferNode = eSignTransferSDICKTService.transfer(lendTransBo);
                log.info("esign合同传输transferNode处理中：{}", JSONObject.toJSONString(transferNode));
                if (transferNode == null) {
                    throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "合同未完成，等待重试");
                }
                FileTransferBo bo = FileTransferBo.builder().bank(bank).first(transferNode).build();
                String bizSerial = UuidUtils.getUuid();
                String bsKey = configs.getContractUploadBsKey().get(bank);
                bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, Maps.newHashMap(), bo);
            } catch (Exception e) {
                log.warn(String.format("资方%s的Esign合同传输异常", DbKeyThreadlocalStore.getBankThreadLocal()), e);
            }
        }

    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SDICTKTRUST.name());
        return externalData;
    }
}
