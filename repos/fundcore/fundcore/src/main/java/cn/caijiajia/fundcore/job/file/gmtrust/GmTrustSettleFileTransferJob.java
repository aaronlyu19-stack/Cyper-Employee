package cn.caijiajia.fundcore.job.file.gmtrust;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

@Slf4j
@JobInfo(jobName = "gmTrustSettleFileTransferJob")
public class GmTrustSettleFileTransferJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private SettleCertService settleCertService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private Configs configs;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).toDate();
        }
        Date startDate = new DateTime(date).withTimeAtStartOfDay().toDate();
        Date endDate = new DateTime(new DateTime(startDate).plusDays(1).toDate()).withTimeAtStartOfDay().toDate();
        parseFile(startDate, endDate);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.GMTRUST.name());
        return externalData;
    }

    public void parseFile(Date startDate, Date endDate) {
        List<SettleCert> settleCerts = settleCertService.queryCertByResultAndApplyTimeBetween(startDate, endDate, "PROCESS");
        log.info("GmTrustSettleFileTransferJob-settleCerts,{}", JSONObject.toJSONString(settleCerts));
        String date = DateUtils.dateToString(startDate, DateStyle.YYYYMMDD);
        String lastDate = DateUtils.dateToString(endDate, DateStyle.YYYYMMDD);
        try {
            List<String> orderNos = settleCerts.stream().distinct().map(SettleCert::getStageOrderNo).collect(Collectors.toList());

            Map<String, List<StageOrder>> stringListMap = orderNos.stream().map(s -> {
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(s);
                if (stageOrder == null) {
                    log.info("GmTrustSettleFileTransferJob-orderNo订单号不存在，{}", s);
                    return null;
                }
                return stageOrder;
            }).collect(Collectors.groupingBy(StageOrder::getAssetId));

            if (stringListMap.isEmpty()) {
                log.info("GmTrustSettleFileTransferJob-transLog没有需要开结清证明的订单，{},{}", date, DateUtils.dateToString(endDate, DateStyle.YYYYMMDD));
            }
            stringListMap.entrySet().stream().map(entry -> {
                String assetId = entry.getKey();
                StringBuilder fileContent1 = new StringBuilder();
                int count = 0;
                for (StageOrder stageOrder : entry.getValue()) {
                    Map<String, Object> respInfo = JSONObject.parseObject(stageOrder.getRespInfo(), Map.class);
                    String creditApplyNo = (String) respInfo.get("creditApplyNo");
                    fileContent1.append(creditApplyNo)
                            .append(SPLIT_SYMBOL_2)
                            .append(creditApplyNo)
                            .append(CommonConstant.LINE_SEPERATOR);
                    count++;
                }
                log.info("GmTrustSettleFileTransferJob-fileContent:{}", fileContent1);
                StringBuilder resultFileContent = new StringBuilder().append(count).append("|").append(0)
                        .append(CommonConstant.LINE_SEPERATOR).append(fileContent1);
                //上传文件
                updatePlanFile(resultFileContent.toString(), date, lastDate, assetId);
                return true;
            }).collect(Collectors.toList());

        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
        }

    }

    private void updatePlanFile(String content, String date,String lastDate,String assetId) {
        ;
        // 上传文件流
        StringBuilder fileNameBuilder = new StringBuilder();
        String proName = configs.getFundAssetId().get(assetId);
        fileNameBuilder.append("settel_gmtrust").append("/").append(date).append("/").append(proName).append("_53_").append(lastDate).append(".txt");
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ".text", content)) {
            log.warn("GmTrustSettleFileTransferJob-上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("GmTrustSettleFileTransferJob-上传S3成功:{}", fileNameBuilder);
        }
    }

}
