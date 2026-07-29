package cn.caijiajia.payment.service.manage;

import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelBo;

import java.util.List;

public interface PayChannelConfigService {;


    List<PayChannelBo> getEnabledPayChannelList();

    void putPayChannel(List<PayChannelBo> payChannelBoLis,String updatedBy);
}
