package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Order
@Service
public class SequencePushGenerator  implements SerialInpushGenerator{
    @Autowired
    private SequenceUtil sequenceUtil;
    @Override
    public String generate(CommonInfoPushBo commonInfoPushBo) {

        return sequenceUtil.getSeqNo(commonInfoPushBo.getAttch("bizSupportEnum", BizSupportEnum.class));
    }
}
