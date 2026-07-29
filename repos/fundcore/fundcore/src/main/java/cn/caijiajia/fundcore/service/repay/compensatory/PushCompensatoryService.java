package cn.caijiajia.fundcore.service.repay.compensatory;

import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author :  MAJC
 * @create :  2022/10/28
 * @Description: 代偿发起服务类
 */
@Service
@Slf4j
public class PushCompensatoryService {

    @Autowired
    private CompensatoryHandlerFactory compensatoryHandlerFactory;

    public void pushCompensatory(SendCompensatoryBo sendCompensatoryBo) {
        compensatoryHandlerFactory.findHandler(sendCompensatoryBo).execute(sendCompensatoryBo);
    }


}
