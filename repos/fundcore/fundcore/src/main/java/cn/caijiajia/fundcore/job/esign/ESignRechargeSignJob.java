package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 二次签约
 *
 * @Author wangjingyuan
 * @Date 2019-06-25 20:59
 * @Version 1.0
 **/
@Slf4j
public class ESignRechargeSignJob extends FundcoreJobExecutor {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    /**
     * @param externalData
     */
    @Override
    protected void executeInternal(String externalData) {
        try {
            // 获取当前job要生成的文件类型
            FileGenTypeEnum fileGenType = getGenType();

            Date startDt;
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();

            if (Strings.isNotEmpty(externalData)) {
                if (externalData.contains(":")) {
                    String[] dateStrAry = externalData.split(":");
                    Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                    Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                    while (beginDate.compareTo(endDate) <= 0) {
                        FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
                        service.genAndTransfer(beginDate, bank, fileGenType);
                        beginDate = new DateTime(beginDate).plusDays(1).toDate();
                    }
                } else if (externalData.contains(",")) {
                    String[] dateStrAry = externalData.split(",");
                    for (String date : dateStrAry) {
                        FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
                        service.genAndTransfer(DateUtils.stringToDate(date, DateStyle.YYYYMMDD), bank, fileGenType);
                    }
                } else {
                    startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
                    FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
                    service.genAndTransfer(startDt, bank, fileGenType);
                }
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
                FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(fileGenType);
                service.genAndTransfer(startDt, bank, fileGenType);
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
}
