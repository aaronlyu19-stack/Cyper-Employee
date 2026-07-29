package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.LendApplyEntranceResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.LendApplyBizFlowRouteService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyEntranceHandler {

    private static final Set<BizTypeCode> DISABLED_BIZ_TYPE_SET = Sets.newHashSet(
            BizTypeCode.ENJOY_PAY,
            BizTypeCode.CREDIT_TRANSACTION,
            BizTypeCode.LARGE_LOAN,
            BizTypeCode.JXD,
            BizTypeCode.JXD_API
    );
    private static final Set<String> DISABLED_BANK_SET = Sets.newHashSet(
            BankEnum.BOSC_V2.name()
    );
    @Autowired
    private LendPropertyValidator validator;
    @Autowired
    private LendApplyBizFlowRouteService lendApplyBizFlowRouteService;
    @Autowired
    private LendApplyEntranceResolverFactory entranceResolverFactory;

    /**
     * 根据业务流程的不同校验入参是否完整
     */
    public void arrangeLendApplyCommitInput(LendApplyCommitInput input) {
        if (Objects.isNull(input.getBfLendApplyFlowEntranceEnum())) {
            input.setBfLendApplyFlowEntranceEnum(lendApplyBizFlowRouteService.select(input.getBizType(), input.getBank()));
        }
        validator.validate(input);
        checkCommon(input);
        entranceResolverFactory.resolve(input.getBfLendApplyFlowEntranceEnum()).arrangeForEntranceInput(input);
    }

    private void checkCommon(LendApplyCommitInput input) {
        if (DISABLED_BIZ_TYPE_SET.contains(input.getBizType())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, input.getBizType());
        }
        if (input.getBank() != null && DISABLED_BANK_SET.contains(input.getBank())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, input.getBank());
        }
        if (LendSourceService.isSomApi(input.getLendSource(), LendSourceCode.API_BAIDU.name())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, input.getLendSource());
        }
    }
}
