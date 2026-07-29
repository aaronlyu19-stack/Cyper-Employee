package cn.caijiajia.fundcore.service.repay.compensatory;

import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import org.springframework.stereotype.Component;

/**
 * @author :  MAJC
 * @create :  2022/10/28
 * @Description: 通用代偿执行器
 */
@Component
public class CommonCompensatoryHandler extends AbstractCompensatoryHandler {

    @Override
    public boolean ifSupport(SendCompensatoryBo sendCompensatoryBo) {
        return false;
    }
}
