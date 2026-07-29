package cn.caijiajia.fundcore.job.synchbrepayplan;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 同步还呗还款计划给资方
 */
@Slf4j
public class SyncHbModifyRepayPlanToFundJob extends FundcoreJobExecutor {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;

    /**
     * 如果参数为空，则查询当日；否则根据传入的日期
     *
     * @param externalData
     */
    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            if (externalData.contains(":")) {
                String[] dateStrAry = externalData.split(":");
                Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                while (beginDate.compareTo(endDate) <= 0) {
                    handler(beginDate);
                    beginDate = new DateTime(beginDate).plusDays(1).toDate();
                }
            } else {
                Date date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
                handler(date);
            }
        } else {
            Date currentDay = DateTime.now().withTimeAtStartOfDay().toDate();
            Date date = DateUtils.stringToDate(DateUtils.dateToString(currentDay, DateStyle.YYYYMMDD),DateStyle.YYYYMMDD);
            handler(date);
        }
    }

    private void handler(Date date) {
        FileGenAndTransferFlowService service = fileGenAndTransferFactory.getSupportService(getGenType());
        service.genAndTransfer(date, DbKeyThreadlocalStore.getBankThreadLocal(), getGenType());
    }
    /**
     * 获取业务类型
     *
     * @return
     */
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.HB_REPAYMODIFYPLAN;
    }
}
