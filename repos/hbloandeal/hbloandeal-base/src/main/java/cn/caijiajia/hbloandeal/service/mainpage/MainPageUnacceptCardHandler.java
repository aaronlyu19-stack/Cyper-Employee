package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.impl.ApplyInfoCardService;
import cn.caijiajia.hbloandeal.vo.ApplyInfoTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 获取未过审用户卡片信息
 *
 * @author wangtingting
 */
@Service
public class MainPageUnacceptCardHandler {

    @Autowired
    private Configs configs;

    @Autowired
    private ApplyInfoCardService applyInfoCardService;


    public AppMainPageInfo.CardInfo auditCardFillHandler(UserStatusBo userStatusBo) {
        Map<String, ApplyInfoTemplateVo> applyInfoTemplateVoMap = configs.getUnAcceptedAppCardConfig();
        ApplyInfoTemplateVo applyInfoTemplateVo = applyInfoTemplateVoMap.get(userStatusBo.getUserStatus().name());
        return applyInfoCardService.fillAuditCard(applyInfoTemplateVo, userStatusBo);
    }
}
