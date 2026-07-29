package cn.caijiajia.loancore.component.processor.sync;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.processor.adapter.sync.AdjustFunctionAdapter;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 计算调整值
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class SyncTermCalcProcessor extends BaseSyncProcessor<SyncTermContext> {

    @Autowired
    private AdjustFunctionAdapter adjustFunctionAdapter;
    @Autowired
    private RepayUtilService repayUtilService;


    @Override
    protected ExecuteStatus doProcess(SyncTermContext context) {
        String billNo = context.getSyncTermBO().getBillNo();
        //计算调整值
        List<TermBO> termBOS = adjustFunctionAdapter.rechargeSchdAmt(context.getSyncTermBO(),
                context.getCurrentTermMap().get(billNo));
        //更新当前的分期
        context.getCurrentTermMap().put(context.getSyncTermBO().getBillNo(), termBOS);
        // 应还变更结果
        List<LoanChangeBO> changeBOList = repayUtilService.transferChangeBOMap(context.getLoanMap(),
                context.getTermMap(), context.getCurrentTermMap(), null,context.getTermTagMap());
        context.setAdjustChangeList(changeBOList);
        return ExecuteStatus.CONTINUE;
    }

}
