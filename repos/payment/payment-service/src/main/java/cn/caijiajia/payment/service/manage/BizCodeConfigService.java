package cn.caijiajia.payment.service.manage;

import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeBo;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;

public interface BizCodeConfigService {

    PageResp<BizCodeBo> getBizCodeConfigList(BizCodeBo bizCodeBo);

    void addBizCodeConfig(BizCodeBo bizCodeBo);

    void updateBizCodeConfig(BizCodeBo bizCodeBo);

    BizCodeBo getBizCodeConfigDetail(String bizCode);

    void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo);



}
