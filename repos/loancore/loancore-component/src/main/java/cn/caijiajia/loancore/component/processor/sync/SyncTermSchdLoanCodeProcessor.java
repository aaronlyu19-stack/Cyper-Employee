package cn.caijiajia.loancore.component.processor.sync;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.util.LoanCodeUtils;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 计算账务码
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class SyncTermSchdLoanCodeProcessor extends BaseSyncProcessor<SyncTermContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(SyncTermContext context) {

        // 生成事件账务码映射配置
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        // 生成还款调账相关账务码
        List<LoanCodeDO> loanCodeDOS = LoanCodeUtils.buildAdjustLoanCode(context.getSyncTermBO(),
                context.getAdjustChangeList(), context.getLoanCodeConfigMap(),
                loanEventMappingConfigMap.get(loanEventEnum()));
        context.setLoanCodeDOList(loanCodeDOS);
        return ExecuteStatus.CONTINUE;
    }

    protected LoanEventEnum loanEventEnum(){
        return LoanEventEnum.ADJUST;
    }


}
