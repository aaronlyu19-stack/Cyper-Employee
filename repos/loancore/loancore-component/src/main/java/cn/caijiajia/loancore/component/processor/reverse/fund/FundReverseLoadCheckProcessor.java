package cn.caijiajia.loancore.component.processor.reverse.fund;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.reverse.BaseReverseLoanCodeProcess;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeFundContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 反向资金冲销数据加载和校验
 *
 * @description: FundReverseLoadCheckProcessor
 * @author: zfl
 * @create: 2025-10-27 16:45
 **/
@Component
public class FundReverseLoadCheckProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeFundContext> {

    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    private static final String RE = "RE";

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeFundContext context) {
        String uid = context.getUid();
        String bizSerial = context.getBizSerial();
        String reverseBizSerial = RE + context.getBizSerial();
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(uid), "用户uid不能为空");
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(bizSerial), "业务流水号不能为空");
        List<LoanCodeFundDO> loanCodeFundDOS = loanCodeRepositoryProxy.queryLoanFundCodeList(uid, bizSerial);
        // 未配置的事件不支持
        boolean reverseUnSupportFlag = loanCodeFundDOS.stream()
                .anyMatch(loanCodeDO -> StringUtils.isEmpty(LoanEventEnum.valueOf(loanCodeDO.getEvent()).getReverseEvent()));
        ExceptionUtils.checkArgument(!reverseUnSupportFlag, "暂不支持此事件冲销");
        List<LoanCodeFundDO> reverseLoanCodes = loanCodeRepositoryProxy.queryLoanFundCodeList(uid, reverseBizSerial);
        // ~ 已冲销校验
        ExceptionUtils.checkArgument(CollectionUtils.isEmpty(reverseLoanCodes), "此业务流水号已冲销");
        // 加载tc规则
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        // 设置上下文对象
        context.setLoanCodeDOList(loanCodeFundDOS).setLoanCodeConfigMap(loanCodeConfigMap).setReverseBizSerial(reverseBizSerial);
        return ExecuteStatus.CONTINUE;
    }
}
