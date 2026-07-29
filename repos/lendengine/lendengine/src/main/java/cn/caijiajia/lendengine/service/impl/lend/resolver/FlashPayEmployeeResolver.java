package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 还享花 闪付
 *
 * @Auther: guoxijin
 * @Date: 2018/12/06 10:31
 * @Description:
 */
@Slf4j
@Service("flashPayEmployeeResolver")
public class FlashPayEmployeeResolver extends AbstractCommonLendResolver {

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.FLASH_PAY_EMPLOYEE;
    }

}
