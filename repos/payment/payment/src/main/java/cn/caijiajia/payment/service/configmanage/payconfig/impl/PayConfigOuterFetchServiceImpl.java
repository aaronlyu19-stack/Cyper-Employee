package cn.caijiajia.payment.service.configmanage.payconfig.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoOverviewReq;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoReq;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoOverviewResp;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoResp;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.service.configmanage.payconfig.IPayConfigOuterFetchService;
import cn.caijiajia.payment.service.configmanage.payconfig.service.PayChannelPropertyGather;
import cn.caijiajia.payment.service.manage.payconfig.impl.PayConfigDataService;
import cn.caijiajia.payment.util.PayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@Service
public class PayConfigOuterFetchServiceImpl implements IPayConfigOuterFetchService {

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private PayConfigDataService payConfigDataService;

    @Autowired
    private PayChannelPropertyGather payChannelPropertyGather;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Override
    public MerchantIdInfoOverviewResp fetchMerchantIdInfoOverview(MerchantIdInfoOverviewReq req) {
        PayChannelEnum payChannel = PayUtils.safetyToEnum(PayChannelEnum.class, req.getThirdPartyChannel().name());
        List<BizCodeConfig> list = bizCodeRepository.fetchMerchantIdInfoOverview(payChannel, req.getBizTypeList());
        List<MerchantIdInfoOverviewResp.MerchantIdInfoOverview> merchantIdInfoOverviewList = list.stream()
                .map(BizCodeConfig::getMerchantId)
                .map(item -> {
                    MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(payChannel, item);
                    return MerchantIdInfoOverviewResp.MerchantIdInfoOverview.builder()
                            .merchantId(item)
                            .supportShare(merchantIdInfo.getSupportShare())
                            .build();
                })
                .collect(Collectors.toList());
        MerchantIdInfoOverviewResp resp = new MerchantIdInfoOverviewResp();
        resp.setMerchantIdInfoOverviewList(merchantIdInfoOverviewList);
        return resp;
    }

    @Override
    public MerchantIdInfoResp fetchMerchantIdInfo(MerchantIdInfoReq req) {
        PayChannelEnum payChannel = PayUtils.safetyToEnum(PayChannelEnum.class, req.getThirdPartyChannel().name());
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(payChannel, req.getMerchantId());
        MerchantIdInfoResp resp = new MerchantIdInfoResp();
        resp.setMerchantConfig(payChannelPropertyGather.getProperty(payChannel).of(map, req.getMerchantId()));
        return resp;
    }
}
