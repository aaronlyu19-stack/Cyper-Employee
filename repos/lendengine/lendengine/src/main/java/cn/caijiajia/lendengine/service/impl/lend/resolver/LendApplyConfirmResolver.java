package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lend.resolver.ILendResolver;
import org.springframework.stereotype.Service;

@Service
public class LendApplyConfirmResolver extends AbstractCommonLendResolver implements ILendResolver {

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.valueOf(bizType);
    }
}
