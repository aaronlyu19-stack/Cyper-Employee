package cn.caijiajia.fundcore.job.repay.bank.aibank;

import cn.caijiajia.fundcore.bo.job.AIBANKCreditRepairBo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.repay.aibank.AIBANKCreditRepairService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 百信征信修复job
 * 用于补推百信的入账信息
 *
 * @author huchen
 * @date 2025/06/16
 */
@JobInfo
@Slf4j
public class AIBANKCreditRepairJob extends JobExecutor {

    @Autowired
    private AIBANKCreditRepairService repairService;

    /**
     * 百信征信修复bo
     *
     * @author huchen
     * @date 2025/06/16
     */

    @Override
    public JobResult execute(String externalData) {
        List<AIBANKCreditRepairBo> creditRepairBos = JSON.parseObject(externalData, new TypeReference<List<AIBANKCreditRepairBo>>() {
        });
        if (Collections.isEmpty(creditRepairBos)) {
            log.info("百信征信修复，参数有误！");
            return JobResult.success();
        }
        // 设置动态数据源
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        // 执行征信修复
        repairService.doCreditRepair(creditRepairBos);

        return JobResult.success();
    }
}
