package cn.caijiajia.payment.service.manage;

import cn.caijiajia.payment.domain.bo.bpm.BpmNoticeInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantBo;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;

public interface MerchantConfigService {

    PageResp<MerchantBo> getMerchantConfigList(MerchantBo merchantBo);

    void addMerchantConfig(MerchantBo merchantBo);

    void updateMerchantConfig(MerchantBo merchantBo);

    MerchantBo getMerchantConfigDetail(String merchantId,String payChannel);

    void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo);
}
