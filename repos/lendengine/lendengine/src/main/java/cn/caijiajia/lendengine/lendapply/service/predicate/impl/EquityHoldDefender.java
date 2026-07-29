package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.domain.TExtension;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;


/**
 * 权益hold校验(重资产)
 *
 * @author 付晓飞
 * @date 2025/7/14 18:19
 */
@Service
public class EquityHoldDefender extends AbstractSimpleLendApplyDefenderForLendCommitService {

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private IExtendService extendService;

    /**
     * 验证用户是否有权益hold订单,且权益类型为息费包
     *
     * @param input 借款申请参数
     * @return  校验结果：校验不通过抛出异常
     */
    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (LendSourceService.isApi(commonInput.getLendSource())) {
            // api不拦截 权益hold订单校验
            return buildPredicateOutputForPass();
        }
        List<TLendApply> tLendApplies = lendApplyService.queryLendApply(commonInput.getUid(), LendApplyStatus.equityHold.name(), null, null, null);
        // 如果存在权益hold单，需要校验权益类型
        if (CollectionUtils.isNotEmpty(tLendApplies)) {
            // 批量查询hold单的扩展字段信息
            List<TExtension> extensions = extendService.getTextension(tLendApplies.stream().map(TLendApply::getExtNo).toList());

            // 使用Stream API检查是否存在费用包权益
            boolean hasFeePackageEquity = extensions.stream()
                    .map(extension -> JSON.parseObject(extension.getContent()))
                    .filter(Objects::nonNull)
                    .anyMatch(json -> EquitySystemRpcService.isFeePackageProduct(
                            json.getString(LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey())));

            // 如果曝光权益类型是费用包(FEE_PACKAGE)，则抛出异常，阻止用户继续借款
            if (hasFeePackageEquity) {
                MonitorV2ExceptionUtils.throwException(ErrorRspCode.EQUITY_HOLD_HAVE_ERROR);
            }
        }
        return buildPredicateOutputForPass();
    }
}
