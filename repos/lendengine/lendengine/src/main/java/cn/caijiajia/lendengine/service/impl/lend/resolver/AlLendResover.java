package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date 2022/6/13 17:00
 * @Description:
 */
@Service
public class AlLendResover extends AbstractCommonLendResolver {
    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.API_LIGHT;
    }
}
