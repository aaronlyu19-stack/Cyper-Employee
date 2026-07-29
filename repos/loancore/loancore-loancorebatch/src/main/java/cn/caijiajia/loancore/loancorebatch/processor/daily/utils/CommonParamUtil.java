package cn.caijiajia.loancore.loancorebatch.processor.daily.utils;

import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.BatchJobConfigBo;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.FileOssConfig;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

/**
 * @author zfl
 * @date 2024/10/31 17:35
 */
@Component
public class CommonParamUtil {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private Configs configs;
    /**
     * 获取业务日期
     * @return 业务日期
     */
    public LocalDate getBizDate() {
        if (BatchGlobalContext.getBizDate() == null) {
            SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
            BatchGlobalContext.setBizDate(systemStatusDO.getBusinessDate());
        }
        return BatchGlobalContext.getBizDate();
    }

    /**
     * 根据JOB名获取文件配置
     * @param jobName job名
     * @return 文件配置
     */
    public FileOssConfig getFileOssConfigByJobName(String jobName) {
        Map<String, BatchJobConfigBo> batchJobConfigBoMap = configs.getBatchJobConfigBoMap();
        ExceptionUtils.checkNotNull(batchJobConfigBoMap.get(jobName), "FileOssConfig is null");
        FileOssConfig fileOssConfig = new FileOssConfig();
        BeanUtils.copyProperties(batchJobConfigBoMap.get(jobName).getOssConfigMap(), fileOssConfig);
        ExceptionUtils.checkNotNull(batchJobConfigBoMap.get(jobName), "FileOssConfig is null");
        fileOssConfig.setBatchDate(DateUtil.toDate(getBizDate()));
        return fileOssConfig;
    }
}
