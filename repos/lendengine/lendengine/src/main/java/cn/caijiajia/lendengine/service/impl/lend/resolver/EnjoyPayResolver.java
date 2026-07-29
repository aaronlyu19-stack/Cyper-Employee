package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 还享花 商城
 *
 * @Auther: guoxijin
 * @Date: 2018/11/30 10:31
 * @Description:
 */
@Slf4j
@Service("enjoyPayResolver")
public class EnjoyPayResolver extends AbstractCommonLendResolver {

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.ENJOY_PAY;
    }

}
