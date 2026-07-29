package cn.caijiajia.fundcore.service.buyback.impl;

import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.AccountFileResultBo;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractBuyBackHandleService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 国投回购文件处理实现子类
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.SDICTKTRUST)
public class SdictktrustBuyBackHandleService extends AbstractBuyBackHandleService {

    @Autowired
    protected BizFlowFactory bizFlowFactory;

    /**
     * 国投回购业务流
     */
    private static final String bsKey = "fundcore_sdictktrust_buyback";

    @Override
    public void handleBuyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
        List<LabelOrderInfoReq.LabelPlan> labelPlanList = labelOrderInfoReq.getLabelPlanList();
        Integer labelTotalAmount = 0;
        List<TransLog> buyBackLog = new ArrayList<>(labelPlanList.size());
        AtomicInteger seqNo = new AtomicInteger(0);
        for (LabelOrderInfoReq.LabelPlan labelPlan : labelPlanList) {
            if (AssetLabelEnum.BUYBACK.equals(labelPlan.getLabelType())) {
                buyBackLog.add(buildBuyBackTransLog(labelPlan, seqNo.getAndIncrement(), labelOrderInfoReq));
                labelTotalAmount += labelPlan.getLabelAmount();
            }
        }

        buyBackLog.forEach(transLogService::insertSelective);

        if (labelTotalAmount > 0) {
            //创建业务流
            BuybackBo buybackBo = new BuybackBo();
            buybackBo.setBatchNo(labelOrderInfoReq.getBatchNo());
            buybackBo.setBank(BankEnum.SDICTKTRUST.name());
            buybackBo.setBuybackAmt(labelTotalAmount);
            bizFlowFactory.runBizFlow(BankEnum.SDICTKTRUST.name(), bsKey, UuidUtils.getUuid(), Maps.newHashMap(), buybackBo);

        }
    }

    /**
     * 解析文件内容，
     * 第一行 为本次回购的批次号和回购总金额（单位：分）
     * 如：BATCH-10050016-2020-06-01|12343241
     * 批次号是资方提供给运营的
     *
     * 这里只解析第一行，后续数据在process中解析
     *
     * @param bucketName
     * @param filePath
     * @return
     */
    @Override
    protected List<AccountFileResultBo> fileAnalysis(String bucketName, String filePath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            String firstLine = reader.readLine();
            log.info("{},文件中首行的内容：\n{}",filePath,firstLine);
            String[] split = firstLine.split("\\|");
            if (split.length < 2 || split[1].contains(".")) {
                log.warn("{},文件中首行的内容错误,{}",filePath,firstLine);
                return Lists.newArrayList();
            }
            //创建业务流
            BuybackBo buybackBo = new BuybackBo();
            buybackBo.setBatchNo(split[0]);
            buybackBo.setBank(BankEnum.SDICTKTRUST.name());
            buybackBo.setBuybackAmt(Integer.parseInt(split[1]));
            JSONObject param = new JSONObject();
            param.fluentPut(CommonConstant.READ_FILE, true);
            param.fluentPut("bucketName", bucketName);
            param.fluentPut("filePath", filePath);
            buybackBo.setParams(param);
            bizFlowFactory.runBizFlow(BankEnum.SDICTKTRUST.name(),bsKey, UuidUtils.getUuid(),Maps.newHashMap(),buybackBo);
            return Lists.newArrayList();
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }


    /**
     * 空实现，不处理任何逻辑，不可删除
     * @param fileContent
     */
    @Override
    protected void handle(List<AccountFileResultBo> fileContent) {

    }
}
