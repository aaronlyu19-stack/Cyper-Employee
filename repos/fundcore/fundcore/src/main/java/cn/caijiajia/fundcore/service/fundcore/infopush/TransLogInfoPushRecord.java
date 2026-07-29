package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.domain.TransLog;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TransLogInfoPushRecord implements InfoPushRecord {
    private CommonInfoPushBo commonInfoPushBo;
    private TransLog transLog;
    @Override
    public CommonInfoPushBo bo() {
        return commonInfoPushBo;
    }

    @Override
    public Object underDate() {
        return transLog;
    }
}
