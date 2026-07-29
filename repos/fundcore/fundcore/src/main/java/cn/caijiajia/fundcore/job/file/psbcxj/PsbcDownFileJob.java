package cn.caijiajia.fundcore.job.file.psbcxj;

import cn.caijiajia.fundcore.bo.download.DownFileTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * SUMMARY：汇总对账文件
 * ADVANCE：放款明细文件
 * REFUND：还款明细文件
 * PERIODLOANREPAY：按期还 款对账文件
 * DEDUCT：批扣对账文件
 * REPAYSCHED：还款计划文件
 * LIMITCHANGE：额度变更文件
 * PRICECHANGE：价格变更文件
 * 文件类型为空时查询所有
 */
@JobInfo(jobName = "psbcDownFileJob")
public class PsbcDownFileJob extends FundcoreJobExecutor {

    private static final List<String> LAST_DAY_FILE_LIST = Lists.newArrayList("ADVANCE","PERIODLOANREPAY","REPAYSCHED");

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;

    @Override
    protected void executeInternal(String externalData) {
        String[] splitData = externalData.split(",");
        Date parseDate;
        if (splitData.length > 1) {
            parseDate = DateUtils.handleExternalData(splitData[1]);
        } else {
            parseDate = LAST_DAY_FILE_LIST.contains(splitData[0]) ? DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate() : DateTime.now().withTimeAtStartOfDay().toDate();
        }
        Optional.ofNullable(parseDate).ifPresent(date -> {
            String bsKey = configs.getDownFileBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal());
            // 资方业务流输入项
            Map<String, Object> facts = Maps.newHashMap();
            DownFileTransBo fileTransBo = DownFileTransBo.builder().bizSupport(BizSupportEnum.DOWN_FILE)
                    .bizSerial(UUID.randomUUID().toString()).bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .fileType(splitData[0]).bucketName(bankgatewayBucket).date(DateUtils.dateToString(date, DateStyle.YYYY_MM_DD)).build();
            bizFlowFactory.createBizFlow(bsKey, fileTransBo.getBizSerial(), facts, fileTransBo);
        });
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PSBCXJ.toString());
        return externalData;
    }
}
