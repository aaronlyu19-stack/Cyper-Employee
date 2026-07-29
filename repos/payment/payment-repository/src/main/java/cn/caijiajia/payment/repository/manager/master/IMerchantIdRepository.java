package cn.caijiajia.payment.repository.manager.master;

import java.util.List;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
public interface IMerchantIdRepository {

    void save(MerchantIdInfo merchantIdInfo);

    void update(MerchantIdInfo merchantIdInfo);

    MerchantIdInfo safetyGetOne(PayChannelEnum payChannel, String merchantId);

    List<MerchantIdInfo> getByPayChannel(PayChannelEnum payChannel);

    MerchantIdInfo getOne(PayChannelEnum payChannel, String merchantId);

    /**
     * 返回商户号信息
     *
     * @param payChannel
     * @param merchantIdList
     * @return
     */
    List<MerchantIdInfo> listEnableChannelMerchId(PayChannelEnum payChannel, List<String> merchantIdList);

    /**
     * 查询精简商户号信息
     *
     * @param merchantIdList 商户号列表
     *
     * @return 商户号信息
     */
    List<MerchantIdInfo> listSimpleChannelMerchId(List<String> merchantIdList);

    List<MerchantIdInfo> getEnabledMerchantIdInfoList(String payChannel, Boolean enabled,String merchantSubject);

    List<MerchantIdInfo> getEnabledMerchantIdInfoList(String payChannel, Boolean enabled,String merchantSubject,String sort,String order);

    MerchantIdInfo getByPayChannelAndMerchantId(String payChannel, String merchantId);

    int insertBySelective(MerchantIdInfo merchantIdInfo);

    int updateByPrimaryKeyWithBLOBs(MerchantIdInfo merchantIdInfo);

    MerchantIdInfo selectByMerchantId(String merchantId);
}
