package cn.caijiajia.repayengine.service.dcp.service;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/11/3
 */
@Service
public class DcpDataArrangeService {

    public void checkStageOrderList(List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return;
        }
        Set<BusinessTypeEnum> enjoyPaySet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBusinessType)
                .filter(Objects::nonNull)
                .filter(businessTypeEnum -> businessTypeEnum == BusinessTypeEnum.ENJOY_PAY || businessTypeEnum == BusinessTypeEnum.FUN_PAY)
                .collect(Collectors.toSet());
        Set<BusinessTypeEnum> businessTypeAnotherSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBusinessType)
                .filter(Objects::nonNull)
                .filter(businessTypeEnum -> businessTypeEnum != BusinessTypeEnum.ENJOY_PAY && businessTypeEnum != BusinessTypeEnum.FUN_PAY)
                .collect(Collectors.toSet());

        if (CollectionUtils.isNotEmpty(enjoyPaySet) && CollectionUtils.isNotEmpty(businessTypeAnotherSet)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_SUBMIT_MULTI_BIZ_TYPE_WITH_ENJOY_PAY_ERROR, JSON.toJSONString(businessTypeAnotherSet));
        }
    }

    /**
     * 有账期制订单，则返回BY_AMOUNT，否则返回BY_STAGE_PLAN，未知时不返回
     */
    public Optional<RepayType> getStageOrderRepayType(List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return Optional.empty();
        }
        Set<BusinessTypeEnum> enjoyPaySet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBusinessType)
                .filter(Objects::nonNull)
                .filter(businessTypeEnum -> businessTypeEnum == BusinessTypeEnum.ENJOY_PAY || businessTypeEnum == BusinessTypeEnum.FUN_PAY)
                .collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(enjoyPaySet)) {
            return Optional.of(RepayType.BY_AMOUNT);
        }
        return Optional.of(RepayType.BY_STAGE_PLAN);
    }
}
