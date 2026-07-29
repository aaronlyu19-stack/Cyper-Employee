package cn.caijiajia.fundcore.job.fix.equityorder;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.common.EquityNotifyCallBackBo;
import cn.caijiajia.fundcore.domain.EquityOrder;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * 轻资产权益订单修复任务
 *
 * @author 黄士民
 * @date 2025/8/18 16:32
 */
@Slf4j
@JobInfo(jobName = "fixEquityOrderInfoJob")
public class FixEquityOrderInfoJob extends JobExecutor {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private EquityOrderService equityOrderService;


    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public JobResult execute(String externalData) {
        try {
            JSONObject jsonObject = JSONObject.parseObject(externalData);

            String bank = jsonObject.getString("bank");
            DbKeyThreadlocalStore.setBankThreadLocal(bank);

            String objectStr = jsonObject.getString("callObject");
            // by 对象修复，
            if (StringUtils.isNotBlank(objectStr)) {
                EquityNotifyCallBackBo equityNotifyCallBackBo = JSONObject.parseObject(objectStr, EquityNotifyCallBackBo.class);
                StageOrder order = stageOrderService.getStageOrderByTransSerial(equityNotifyCallBackBo.getEquityNo());
                if (!StageOrderStatus.UNKNOWN.name().equals(order.getHbStatus())) {
                    log.info("开始权益订单修复, 权益订单流水号:{}", equityNotifyCallBackBo.getEquityNo());
                    equityOrderService.handNotify(equityNotifyCallBackBo);
                }

                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            String ossPath = jsonObject.getString("ossPath");

            // by 路径修复， 处理橘子权益成功订单
            if (StringUtils.isNotBlank(ossPath)) {
                try {
                    List<String> ossObjectList = IOUtils.readLines(s3Service.downloadFile(bucketName, ossPath), StandardCharsets.UTF_8);
                    ossObjectList.forEach(line -> {
                        EquityNotifyCallBackBo equityNotifyCallBackBo = JSONObject.parseObject(line, EquityNotifyCallBackBo.class);
                        StageOrder order = stageOrderService.getStageOrderByTransSerial(equityNotifyCallBackBo.getEquityNo());
                        if (Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()).contains(order.getHbStatus())) {
                            log.info("开始权益订单修复OSS路径, 权益订单流水号:{}", equityNotifyCallBackBo.getEquityNo());
                            equityOrderService.handNotify(equityNotifyCallBackBo);
                        }
                    });
                } catch (Exception e) {
                    log.error("读取OSS文件出错,path={}", ossPath, e);
                }

                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            String orderNoList = jsonObject.getString("orderNoList");

            // by 订单修复
            if (StringUtils.isNotBlank(orderNoList)) {
                List<String> orderNos = Splitter.on(",").splitToList(orderNoList);
                for (String orderNo : orderNos) {
                    EquityOrder equityOrder = equityOrderService.queryEquityOrderInfoByOrderNo(orderNo);
                    StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
                    equityOrderService.fixEquityOrderHandler(order, equityOrder);
                }
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            String dayList = jsonObject.getString("dayList");
            if (StringUtils.isNotBlank(dayList)) {
                List<String> dayListDayList = Splitter.on(",").splitToList(dayList);
                for (String day : dayListDayList) {
                    Date date = DateUtils.stringToDate(day, DateStyle.YYYYMMDD);
                    List<EquityOrder> ordersByBizDate = equityOrderService.queryEquityOrderInfoByCreatedAt(date);
                    ordersByBizDate.forEach(equityOrder -> {
                        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(equityOrder.getStageOrderNo());
                        equityOrderService.fixEquityOrderHandler(order, equityOrder);
                    });
                }
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
