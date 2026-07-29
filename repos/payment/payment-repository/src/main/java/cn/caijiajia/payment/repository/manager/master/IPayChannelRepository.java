package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
public interface IPayChannelRepository {

    void save(PayChannelInfo payChannelInfo);

    PayChannelInfo safetyGetOne(PayChannelEnum payChannel);

    List<PayChannelInfo> getPayChannelList(PayChannelEnum payChannel);

    List<PayChannelInfo> getPayChannelListByEnabled(Boolean enabled);
    void combinationBatchUpdateAddDelete(List<PayChannelInfo> addedPayChannelInfoList, List<PayChannelInfo> deletedPayChannelInfoList, List<PayChannelInfo> updatedPayChannelInfoList);

    PayChannelInfo selectByPayChannel(String payChannel);
}
