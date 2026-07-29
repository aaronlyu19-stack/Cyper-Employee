package cn.caijiajia.fundcore.job.stopOrder;

import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.buyback.hrbbc.HrbbcExcelPropertyIndexMode;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.messagecenter.service.AttachmentClientService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liuhai
 * @Date : 2022/8/10
 */
@Slf4j
@JobInfo(jobName = "stopOrderEmailSendJob")
public class StopOrderEmailSendJob extends JobExecutor {
    private static final String fileName = "卡单数据邮件.xls";
    private static final String uid = "0000-0000-0000-0000";
    private static final String trigger = "fundcore.trigger.stoporder.notice";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private AttachmentClientService attachmentClientService;

    @Override
    public JobResult execute(String json) {
        try {
            EmailmessageDto emailmessageDto = JSONObject.toJavaObject(JSONObject.parseObject(json), EmailmessageDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(emailmessageDto.getBank());
            List<StageOrder> list = stageOrderService.queryPausedOrder();
            List<String> list1 = list.stream().map(StageOrder::getBizSerial).collect(Collectors.toList());

            List<BfProcessInfo> list2 = bfFlowService.queryOutPausedProcess(list1);
            List<StopOrderEmailPropertyIndexMode> list3 = getByLists(list, list2);
            List<String> listUid = list3.stream().map(StopOrderEmailPropertyIndexMode::getUid).collect(Collectors.toList());
            List<CreditInfo> CreditInfoList = creditInfoService.queryCreditInfoListByUid(listUid);
            List<StopOrderEmailPropertyIndexMode> lastList = getByListsUid(list3, CreditInfoList);
            String filePath = attachmentClientService.uploadEmailAttachment(createExcelInputStream(lastList), fileName);
            log.info("卡单邮件发送附近的OSS路径为:" + filePath);
            bankDockingProducer.sendPausedEmail(getEmailMqMessage(filePath, emailmessageDto.getEmail()));
            //调用发送邮件功能
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("卡单邮件发送job执行异常" + e.getMessage());
            e.printStackTrace();
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


    public List<StopOrderEmailPropertyIndexMode> getByLists(List<StageOrder> stageOrderList, List<BfProcessInfo> bfProcessInfos) {
        List<StageOrder> pausedStageOrders = stageOrderList.stream().filter(stageOrder ->
                        (bfProcessInfos.stream().map(BfProcessInfo::getBizSerial).collect(Collectors.toList())).contains(stageOrder.getBizSerial()))
                .collect(Collectors.toList());
        return pausedStageOrders.stream().map(stageOrder -> StopOrderEmailPropertyIndexMode.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .createTime(DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYY_MM_DD_HH_MM_SS))
                .assetId(stageOrder.getAssetId())
                .bizSerial(stageOrder.getBizSerial())
                .fund(stageOrder.getFund())
                .fundName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .tranSerial(stageOrder.getTransSerial())
                .beanName(getBeanName(stageOrder.getBizSerial(), bfProcessInfos))
                .uid(stageOrder.getUid())
                .build()).collect(Collectors.toList());
    }

    public List<StopOrderEmailPropertyIndexMode> getByListsUid(List<StopOrderEmailPropertyIndexMode> stopOrderEmailPropertyIndexModes, List<CreditInfo> CreditInfoList) {
        stopOrderEmailPropertyIndexModes.stream().forEach(s -> {
            s.setCreditApplyNo(getCreditApplyNo(s.getUid(),s.getFund(), CreditInfoList));
        });
        return stopOrderEmailPropertyIndexModes;
    }

    public InputStream createExcelInputStream(List<StopOrderEmailPropertyIndexMode> list) {
        InputStream inputStream = null;
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ExcelWriter excelWriter = EasyExcel.write(os, HrbbcExcelPropertyIndexMode.class).file(os).build();
        try {
            //创建工作表
            WriteSheet writeSheet1 = EasyExcel.writerSheet(1, "6-12小时").head(StopOrderEmailPropertyIndexMode.class).build();
            WriteSheet writeSheet2 = EasyExcel.writerSheet(2, "12-24小时").head(StopOrderEmailPropertyIndexMode.class).build();
            WriteSheet writeSheet3 = EasyExcel.writerSheet(3, "24小时以上").head(StopOrderEmailPropertyIndexMode.class).build();
            //调用写入,list分为三个时间段
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Calendar calendar12 = Calendar.getInstance();
            calendar12.add(Calendar.HOUR, -12);
            List<StopOrderEmailPropertyIndexMode> list1 = list.stream().filter(stopOrderEmailPropertyIndexMode ->
            {
                try {
                    return simpleDateFormat.parse(stopOrderEmailPropertyIndexMode.getCreateTime()).after(calendar12.getTime());
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toList());
            Calendar calendar24 = Calendar.getInstance();
            calendar24.add(Calendar.HOUR, -24);
            List<StopOrderEmailPropertyIndexMode> list2 = list.stream().filter(stopOrderEmailPropertyIndexMode ->
            {
                try {
                    return simpleDateFormat.parse(stopOrderEmailPropertyIndexMode.getCreateTime()).after(calendar24.getTime()) &&
                            simpleDateFormat.parse(stopOrderEmailPropertyIndexMode.getCreateTime()).before(calendar12.getTime());
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toList());
            List<StopOrderEmailPropertyIndexMode> list3 = list.stream().filter(stopOrderEmailPropertyIndexMode ->
            {
                try {
                    return simpleDateFormat.parse(stopOrderEmailPropertyIndexMode.getCreateTime()).before(calendar12.getTime());
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toList());
            excelWriter.write(list1, writeSheet1);
            excelWriter.write(list2, writeSheet2);
            excelWriter.write(list3, writeSheet3);
            //关闭流
            excelWriter.finish();
            byte[] buffer = os.toByteArray();
            inputStream = new ByteArrayInputStream(buffer);
//            File file=new File("/Users/cyborgsea/20220808-卡单明细.xlsx");
//            FileOutputStream fileOutputStream=new FileOutputStream(file);
//            int read=0;
//            while ((read = inputStream.read(buffer)) != -1) {
//                fileOutputStream.write(buffer, 0, read);
//            }
            return inputStream;
        } catch (Exception e) {
            log.info("卡单邮件excel写入异常" + e);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return inputStream;
    }

    public String getBeanName(String bizSerialNo, List<BfProcessInfo> bfProcessInfos) {
        return bfProcessInfos.stream().filter(b -> b.getBizSerial().equals(bizSerialNo)).collect(Collectors.toList()).get(0).getBeanName();
    }

    public String getCreditApplyNo(String uid, String fund,List<CreditInfo> creditInfoList) {
        List<CreditInfo> list = creditInfoList.stream().filter(c -> c.getUid().equals(uid) && c.getChannel().equals(fund)).collect(Collectors.toList());
        if (!list.isEmpty() && list.size() > 0) {
            return list.get(0).getRsv1();
        }
        return null;
    }

    public String getEmailMqMessage(String filePath, String email) {
        LocalDateTime localDateTime = LocalDateTime.now();
        String format = localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Attachments attachments = Attachments.builder()
                .filePath(filePath)
                .fileName("卡单清单信息_" + format + ".xls")
                .build();
        ArrayList<Attachments> list = new ArrayList<Attachments>();
        list.add(attachments);
        EmailmessageDto emailmessageDto = EmailmessageDto.builder().attachments(list)
                .email(email)
                .trigger(trigger)
                .uid(uid)
                .build();
        return JSONObject.toJSONString(emailmessageDto);
    }
}
