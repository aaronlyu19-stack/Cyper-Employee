package cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.IBfBizResolver;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author limingliang
 */
@Service
public class BfBtResolver extends BfBizCommonResolver implements IBfBizResolver {

    @Override
    public Set<BizTypeCode> bizTypeCodeSet() {
        return Sets.newHashSet(BizTypeCode.BALANCE_TRANSFER);
    }

}
