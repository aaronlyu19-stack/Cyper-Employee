package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.GenerateImagesTransferNode;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * version-1：适用于通过文件网关，以u.%bank.id.back形式的影像资料重新上传
 *
 */
@Slf4j
@JobInfo(jobName = "commonImageReuploadJob")
public class CommonImageReuploadJob extends FundcoreJobExecutor {

    @Autowired
    private GenerateImagesTransferNode generateImagesTransferNode;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FileTransferService fileTransferService;

    @Autowired
    private Configs configs;



    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            throw new CjjServerException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE,ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
        }
        List<String> params = Arrays.asList(externalData.split(","));

        params.stream().forEach(x->{
            try {
                log.info("commonImageReuploadJob-影像sftp上传开始,{}",x);
                StageOrder stageOrder = null;
                CreditInfo creditInfo = null;
                String bizDate = null;
                String transSerial =null;
                if(x.length()<32){
                    stageOrder = stageOrderService.getStageOrderByStageOrderNo(x);

                    if(null == stageOrder){
                        stageOrder = stageOrderService.getStageOrderByTransSerial(x);
                    }

                    if(stageOrder !=null){
                        bizDate = DateUtils.dateToString(stageOrder.getBizDate()!=null ? stageOrder.getBizDate() : stageOrder.getCreatedAt(), DateStyle.YYYYMMDD);
                        creditInfo = this.creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                                .assetId(stageOrder.getAssetId()).build());
                        transSerial = stageOrder.getTransSerial();
                    }
                }
                if (null == creditInfo) {
                     creditInfo = this.creditInfoService.queryCreditInfoByUid(x);
                }

                if (null == creditInfo) {
                    creditInfo = this.creditInfoService.getCreditInfoByRsv1(x);
                }
                if (null == creditInfo) {
                    log.warn("commonImageReuploadJob影像资料补传:未查询到该笔订单，{}",x);
                    return;
                }
                if (bizDate == null && creditInfo.getCreditAt() != null) {
                    bizDate = DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD);
                }
                HashMap<String, Object> extMap = Maps.newHashMap();
                extMap.put("fileNo",creditInfo.getRsv1());
                extMap.put("dateStr",getDateStr(creditInfo.getRsv1()));
                extMap.put("bizDate",bizDate == null ? DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD) : bizDate);
                extMap.put("transSerial",transSerial == null ? creditInfo.getRsv1() : transSerial);
                if (stageOrder != null) {
                    extMap.put("lendApplyNo",transSerial);
                }
                //兼容哈银独立人行逻辑
                if(BankEnum.HRBBCF.name().equals(creditInfo.getChannel())){
                    extMap.put("hrbbcfApplyNo",creditInfo.getRsv1());
                }
                FileTransferNode node = this.generateImagesTransferNode.generateImages(DbKeyThreadlocalStore.getBankThreadLocal(), creditInfo.getUid(), true, extMap);
                while (node != null) {
                    FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
                    if (result.getStatus() == StatusEnum.SUCCESS) {
                        log.info("commonImageReuploadJob影像资料补传成功：{},{}",x, JSON.toJSONString(result));
                        node = node.getNext();
                    } else {
                        log.info("commonImageReuploadJob影像资料补传:文件传输失败,node:{}", JSONObject.toJSONString(node));
                        node = node.getNext();
                    }
                }
            } catch (Exception e) {
                log.warn("commonImageReuploadJob影像资料补传异常,{}",x,e);
            }

        });


    }

    private String getDateStr(String creditApplyNo) {
        Map<String, Map<String, SeqGenerateRule>> aibankdcpSeq = this.configs.getFundcoreSeqGenerateRule();
        SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.CREDIT.name()).get(BankEnum.AIBANKDCP.name());
        String delPrefix = creditApplyNo.substring(seqGenerateRule.getPrefix().length());
        return delPrefix.substring(0,8);
    }
}
