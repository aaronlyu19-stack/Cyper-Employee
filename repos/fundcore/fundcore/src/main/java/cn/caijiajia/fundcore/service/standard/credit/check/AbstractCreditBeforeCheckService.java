package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.Data;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Data
public abstract class AbstractCreditBeforeCheckService implements CreditBeforeCheckService {

    private String failHandler;

    private int sortOrder;

    /**
     * 处理中状态
     */
    protected static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList(CreditStatusEnum.CREATED.name(), CreditStatusEnum.PROCESSING.name());

    /**
     * 授信成功的状态
     */
    protected static final List<String> CREDIT_SUCCESS_STATUS = Lists.newArrayList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.AUTHORIZED.name());

    /**
     * 循环授信
     */
    protected static final String CREDIT_CIRCLE = "circle";

    public String getBizFlowStatus() {
        if (BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS.equals(failHandler)) {
            return BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS;
        }
        return BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS;
    }

    protected CreditBeforeCheckResult buildCreditBeforeCheckResult(LendTransBo lendTransBo, String flowStatus, Pair<String, String> creditPair, String message) {
        Map<String, Object> flowData = Optional.ofNullable(lendTransBo.getFlowData()).orElseGet(HashMap::new);

        Optional.ofNullable(creditPair).ifPresent(pair -> flowData.put(pair.getLeft(), pair.getRight()));
        lendTransBo.setFlowData(flowData);

        return CreditBeforeCheckResult.builder()
                .resultFacts(flowData)
                .bizFlowHandlerStatus(flowStatus)
                .message(message)
                .checkItemName(getCheckItemName())
                .build();
    }
}
