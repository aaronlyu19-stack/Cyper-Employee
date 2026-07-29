package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.common.enums.Indicator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 更新日切标志
 * @author zfl
 * @date 2025/5/27 10:55
 */
public class P6095UpdateCutDayFlag  implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private P6000EntityUtil p6000EntityUtil;

    @Override
    public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> item) throws Exception {
        if (!loanCoreAppConfig.getDailyJobCfgBo().isP6095UpdateCutDayFlagSwitch()) {
            return item;
        }
        try{
            List<LoanInfo> loanInfos = item.getLineObject();
            for (LoanInfo loanInfo : loanInfos){
                ClsLoan loan = loanInfo.getLoan();
                loan.setCutDayTag(Indicator.N.name());
            }
            p6000EntityUtil.P6095IntFeeNoticeFlushEntity();
            return item;
        }catch (Exception e){
            if (loanCoreAppConfig.getDailyJobCfgBo().isP6095UpdateCutDayFlagThrowException()) {
                logger.warn("更新日切标记失败",e);
            }
            throw e;
        }
    }
}
