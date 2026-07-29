package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 账务码配置任务
 */
@JobInfo(jobName = "loanCodeConfigJob")
public class LoanCodeConfigJob extends JobExecutor {

    @Autowired
    private Configs configs;
    @Autowired
    private DaoFactory daoFactory;


    @Override
    public JobResult execute(String externalData) {
        List<LoanCodeConfigDO> accountingCodeConfigList = Lists.newArrayList();
        if (StringUtils.isNotBlank(externalData)) {
            accountingCodeConfigList.addAll(JSONObject.parseArray(externalData, LoanCodeConfigDO.class));
        } else {
            accountingCodeConfigList.addAll(configs.getLoanCodeCfg().stream().map(data -> data.toJavaObject(LoanCodeConfigDO.class)).collect(Collectors.toList()));
        }
        accountingCodeConfigList.stream().filter(config -> config.getSourceAmtType() == null).forEach(config -> config.setSourceAmtType(ComponentAmountType.ORIG));
        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        // 更新部分
        List<LoanCodeConfigDO> codeConfigDOS = loanCodeDao.queryLoanCodeConfig(accountingCodeConfigList.get(0).getBizVersion());
        Map<String, LoanCodeConfigDO> configMap = ClsCollectionUtil.toMap(codeConfigDOS, LoanCodeConfigDO::getLoanCode, Function.identity());
        final List<LoanCodeConfigDO> updateLoanCodeList = accountingCodeConfigList.stream()
                .filter(e -> configMap.containsKey(e.getLoanCode()))
                .map(inputCodeConfig -> {
                    LoanCodeConfigDO dbData = configMap.get(inputCodeConfig.getLoanCode());
                    LoanCodeMapper.INSTANCE.mergeCodeConfig(inputCodeConfig, dbData);
                    return dbData;
                }).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateLoanCodeList)) {
            loanCodeDao.save(updateLoanCodeList);
        }
        // 新增部分
        final List<LoanCodeConfigDO> insertLoanCodeList = accountingCodeConfigList.stream()
                .filter(e -> !configMap.containsKey(e.getLoanCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(insertLoanCodeList)) {
            loanCodeDao.save(insertLoanCodeList);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
