package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * @author zengxiaojie
 */
@Service("assetLendResolver")
@Slf4j
public class AssetLendResolver extends AbstractCommonLendResolver {

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.API_ASSET;
    }

}
