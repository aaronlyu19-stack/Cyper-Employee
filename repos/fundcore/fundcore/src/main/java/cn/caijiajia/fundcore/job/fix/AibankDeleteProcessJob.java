package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.AibankFundProcessInfoMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description 清理百信银行process_info表和bf_flow_info表的历史数据
 * @Author zhuangyusong
 * @Date 2020/2/11 11:28 上午
 **/

@JobInfo(jobName = "aibankDeleteProcessInfoJob")
public class AibankDeleteProcessJob extends FundcoreJobExecutor {

    private final static Logger processInfoLogger = LoggerFactory.getLogger(AibankDeleteProcessJob.class);

    @Autowired
    private AibankFundProcessInfoMapper aibnakFundProcessInfoMapper;

    @Override
    protected void executeInternal(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        try {
            Long maxId = aibnakFundProcessInfoMapper.getMaxIdFromAibankFundProcessInfo();
            externalData = maxId.toString();
            processInfoLogger.info("百信获取bf_process_info表,当前时间前两个月的最大maxId:{}",maxId);
            if (StringUtils.isNotBlank(externalData) ){
                processInfoLogger.info("百信银行清理历史数据传参，externalData：{}",externalData);
                long startTime = System.currentTimeMillis();
                Long i = aibnakFundProcessInfoMapper.deleteAibankFundProcessInfo(externalData);
                long endTime = System.currentTimeMillis();
                long costTime = endTime - startTime;
                processInfoLogger.info("百信银行清理bf_process_ino表的历史数据，执行成功，清理数据条数为:{},耗时:{}",i,costTime);
            }
        }catch (Exception e){
            e.printStackTrace();
            processInfoLogger.warn("百信清理历史数据失败：{}",e);

        }


    }
}
