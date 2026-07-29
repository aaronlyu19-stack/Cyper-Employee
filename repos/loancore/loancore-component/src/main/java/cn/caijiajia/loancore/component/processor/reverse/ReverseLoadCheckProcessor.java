package cn.caijiajia.loancore.component.processor.reverse;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.reverse.context.ReverseLoanCodeContext;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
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
 * 反向tc冲销数据加载和校验
 *
 * @description: ReverseLoanCodeLoadCheckProcessor
 * @author: zfl
 * @create: 2025-10-22 18:27
 **/
@Component
public class ReverseLoadCheckProcessor extends BaseReverseLoanCodeProcess<ReverseLoanCodeContext> {

    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    private static final String RE = "RE";

    @Override
    protected ExecuteStatus doProcess(ReverseLoanCodeContext context) {
        String uid = context.getUid();
        String bizSerial = context.getBizSerial();
        String reverseBizSerial = RE + context.getBizSerial();
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(uid), "用户uid不能为空");
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(bizSerial), "业务流水号不能为空");
        List<LoanCodeDO> loanCodeDOList = loanCodeRepositoryProxy.queryLoanCodeList(uid, bizSerial);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanCodeDOList), "找不到要冲销的tc");
        List<LoanCodeFundDO> reverseLoanCodes = loanCodeRepositoryProxy.queryLoanFundCodeList(uid, reverseBizSerial);
        ExceptionUtils.checkArgument(CollectionUtils.isEmpty(reverseLoanCodes), "此业务流水号已冲销");
        // 暂不支持打标冲销
        boolean contains = loanCodeDOList.stream()
                .anyMatch(loanCodeDO -> loanCodeDO.getEvent().equals(LoanEventEnum.TAG.name()));
        ExceptionUtils.checkArgument(!contains, "暂不支持打标冲销");
        // 逾期结转不支持
        boolean shiftExceedStatus = loanCodeDOList.stream()
                .anyMatch(loanCodeDO -> loanCodeDO.getEvent().equals(LoanEventEnum.SHIFT_EXCEED_STATUS.name()));
        ExceptionUtils.checkArgument(!shiftExceedStatus, "暂不支持逾期结转冲销");
        // 未配置的事件不支持
        boolean reverseUnSupportFlag = loanCodeDOList.stream()
                .anyMatch(loanCodeDO -> StringUtils.isEmpty(LoanEventEnum.valueOf(loanCodeDO.getEvent()).getReverseEvent()));
        ExceptionUtils.checkArgument(!reverseUnSupportFlag, "暂不支持此事件冲销");
        // 全部的账务码配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        // 设置上下文对象
        context.setLoanCodeDOList(loanCodeDOList).setLoanCodeConfigMap(loanCodeConfigMap).setReverseBizSerial(reverseBizSerial);
        return ExecuteStatus.CONTINUE;
    }
}
