package cn.caijiajia.fundcore.job.esign.aibank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.aibank.AibankFileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 百信银行合同回签
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 16:24
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "aibankESignSecondSignJob")
public class AibankESignSecondSignJob extends FundcoreJobExecutor {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    @Autowired
    private AibankFileGenAndTransferFlowService aibankFileGenAndTransferFlowService;

    /**
     * @param externalData
     */
    @Override
    protected void executeInternal(String externalData) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();

            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            Date startDt;
            if (StringUtils.isNotEmpty(externalData)) {

                if (externalData.contains(":")) {
                    String[] dateStrAry = externalData.split(":");
                    Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                    Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                    while (beginDate.compareTo(endDate) <= 0) {
                        aibankFileGenAndTransferFlowService.genAndTransfer(beginDate, bank, fileGenType);
                        beginDate = new DateTime(beginDate).plusDays(1).toDate();
                    }
                }else{
                    startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
                    aibankFileGenAndTransferFlowService.genAndTransfer(startDt, bank, fileGenType);
                }
            } else {
                //百信回灌协议日期不固定，取前5天订单回灌
                for(int i = -1; i >= -5; i--) {
                    startDt = DateTime.now().plusDays(i).toDate();
                    aibankFileGenAndTransferFlowService.genAndTransfer(startDt, bank, fileGenType);
                }
            }
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Esign回灌文件失败", e);
            throw new CjjServerException(ErrorResponse.ESIGN_SECOND_ERR_CODE, ErrorResponse.ESIGN_SECOND_ERR_MSG);
        }
    }


    /**
     * 获取业务类型
     *
     * @return
     */
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CONTRACTRECHARGE;
    }

    /**
     * 设置动态数据源路由Key为AIBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        return externalData;
    }
}
