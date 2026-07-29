package cn.caijiajia.fundcore.job.settleCert.gmtrust;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.SettleCertExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.SettleCertMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@JobInfo(jobName = "gmTrustDownLoadSettleCertJob")
public class GmTrustDownLoadSettleCertJob extends FundcoreJobExecutor {

    @Autowired
    private SettleCertMapper settleCertMapper;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private SettleCertService settleCertService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    private static final String INTERFACEID_EMPTY = "d.%s.settle";


    @Override
    public void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        SettleCertExample example = new SettleCertExample();
        example.createCriteria().andResultEqualTo("PROCESS").andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<SettleCert> settleCerts = settleCertMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(settleCerts)) {
            run(settleCerts, date);
        }
    }

    private void run(List<SettleCert> settleCerts, Date date) {
        settleCerts.stream().map(settleCert -> {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(settleCert.getStageOrderNo());
            try {
                Map<String, Object> respInfo = JSONObject.parseObject(stageOrder.getRespInfo(), Map.class);
                Map<String, Object> extMap = new HashMap<>();
                extMap.put("trustPlanNo", getTrustPlanNo(stageOrder));
                extMap.put("creditApplyNo", respInfo.get("creditApplyNo"));
                extMap.put("applyNo", stageOrder.getTransSerial());
                extMap.put("loanReceiptNo", stageOrder.getLoanReceiptNo());
                FileGwTransferReq build = FileGwTransferReq.builder()
                        .bizSerial(UUID.randomUUID().toString())
                        .interfaceId(String.format(INTERFACEID_EMPTY, bank.toLowerCase()))
                        .extField(extMap)
                        .build();
                log.info("文件网关请求内容：{}", JSONObject.toJSONString(build));
                FileGwTransferResp resp = fileGwTransferAdapter.transfer(build);
                if (resp == null || !resp.isAccept() || !"2000".equals(resp.getCode())) {
                    log.warn("{}订单结清证明下载失败", stageOrder.getStageOrderNo());
                    if(bank.equals(BankEnum.XMGJBANK.toString())){
                        updateSettleCertRePush(stageOrder);
                    }
                    return null;
                }
                updateSettleCert(resp.getDstPath(), stageOrder);
                return true;
            } catch (Exception e) {
                log.warn("资方{}-{}结清证明下载或更新失败！{}", bank, stageOrder.getStageOrderNo(), e);
                return null;
            }
        }).collect(Collectors.toList());

    }

    private void updateSettleCertRePush(StageOrder stageOrder) {
        try{
            SettleCert settleCert = new SettleCert();
            settleCert.setApplyTime(new Date());
            settleCertService.updateSettleCertByOrderNo(settleCert, stageOrder.getStageOrderNo());
        }catch (Exception e){
            log.warn("updateSettleCertRePush={},{}",stageOrder.getStageOrderNo(),e);
        }
    }


    private String getTrustPlanNo(StageOrder order) {
        return configs.getFundAssetId().get(order.getAssetId());
    }

    /**
     * 更新SettleCert表
     *
     * @param dstPath
     * @param stageOrder
     */
    private void updateSettleCert(String dstPath, StageOrder stageOrder) {
        if (s3Service.doesObjectExist(bucketName, dstPath)) {
            SettleCert settleCert = new SettleCert();
            settleCert.setResult(StatusEnum.SUCCESS.name());
            settleCert.setS3Path(dstPath);
            settleCertService.updateSettleCertByOrderNo(settleCert, stageOrder.getStageOrderNo());
        }
    }
}
