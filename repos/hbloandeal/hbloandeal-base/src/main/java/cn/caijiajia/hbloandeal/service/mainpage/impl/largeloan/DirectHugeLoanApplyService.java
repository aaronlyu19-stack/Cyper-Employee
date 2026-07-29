package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.MagicService;
import cn.caijiajia.hbloandeal.service.function.MagicQueryFunctions;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.util.SpringContextHelper;
import cn.caijiajia.hbloandeal.vo.configs.AppTemplateConfig;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DirectHugeLoanApplyService extends LargeLoanService {

    @Autowired
    private MagicService magicService;

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryFunctions magicQueryFunctions;

    public static final String APPLY_AUDITED_MAGIC_KEY = "off_usr_is_direct_audited_new";

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {

         /*
                    直销大额贷展示逻辑
                    还享花app大额贷入口展示逻辑优先级
                    1，是否击中直销大额贷客群 是则展示
                    2，是否击中线下大额贷展示逻辑，是则展示
                    3，都没击中不展示
            */

        if (configs.getDirectHugeLoanSwitch() == 0) {
            return false;
        }

        String uid = ParameterThreadLocal.getUid();
        try {
            return magicQueryFunctions.userDataByMagicV2(uid, APPLY_AUDITED_MAGIC_KEY);
        } catch (Exception e) {
            log.error("魔方取数：判断线下用户是否过审失败，uid:{}", uid, e);
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {

        /**
         * 线下大额贷申请配置
         */
        List<AppTemplateConfig.AppCardConfig> appCardConfigs = configs.getDirectHugeTemplateConfig();

        // 复用线上大额贷申请
        for (AppTemplateConfig.AppCardConfig cardConfig : appCardConfigs) {
            String serviceName = cardConfig.getService();
            IMainPageCardService mainPageCardService = SpringContextHelper.getBean(serviceName);
            if (mainPageCardService.canShowCard(bizTypeLimit)) {
                return mainPageCardService.fillCard(cardConfig.getTemplate(), bizTypeLimit);
            }
        }
        return null;
    }
}
