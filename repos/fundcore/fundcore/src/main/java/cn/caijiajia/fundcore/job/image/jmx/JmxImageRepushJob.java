package cn.caijiajia.fundcore.job.image.jmx;

import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 华通银行影像重新上传
 * 支持传日期，用户uid数组
 * @Author: zhanghua
 * @CreateDate: 2019/11/7 6:26 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/7 6:26 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@HtbankJobActive
@JobInfo(jobName = "jmxImageRepushJob")
@Slf4j
public class JmxImageRepushJob extends AbstractFileGenAndTransferJob {
    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;

    /**
     * 设置动态数据源路由Key为JMX
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.JMX.name());
        return externalData;
    }

    /**
     * 获取业务类型
     *
     * @return
     */
    @Override
    public FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.IMAGEFILE;
    }

}
