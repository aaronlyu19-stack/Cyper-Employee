package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.hbapplycollector.common.enums.AuditStatus;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Objects;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service.card.query
 * @BelongsProject: hbloandeal-parent
 * @Description：用户校验节点
 * @date 2023-11-17 17:14
 * @Version 1.0
 */
@Service
@Slf4j
public class CardV2QueryUserCheckNode implements ICardQueryNode {

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdkSupport;

    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception {

        String uid = cardQueryBo.getUid();
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        try {
            // by 版本开关控制(数据结构存在更改需要注意)
            if (!switchConfigService.notRealUserCardBetterFixSwitch()) {
                return new CardQueryResultBo();
            }

            //获取用户实名信息，判断用户是否实名
            UserRealInfo userRealInfo = customerSdkSupport.getUserRealInfo(uid);

            // 获取用户的过审状态，组装未实名用户引导提示
            UserCardListVo.NotRealUserGuide notRealUserGuide = null;
            if (Objects.isNull(userRealInfo)) {
                notRealUserGuide = buildNotRealUserGuide(uid);
            }

            // 组装返回
            buildCardUserCheckNodeResp(resultBo, notRealUserGuide);
        } catch (Exception e) {
            log.warn(" 构建未实名用户卡列表页面展示返回信息error,uid:{}", uid, e);

        }
        return resultBo;
    }

    /**
     * 组装卡列表用户校验节点返回
     *
     * @param resultBo
     * @param notRealUserGuide
     */
    private void buildCardUserCheckNodeResp(CardQueryResultBo resultBo, UserCardListVo.NotRealUserGuide notRealUserGuide) {
        if (Objects.nonNull(notRealUserGuide)) {
            // 如果校验节点过不去，后面的节点都不用走了(业务正常逻辑，需要返回，故code为200)
            resultBo.setStatus(CardBindStatusEnum.FAILED);
            resultBo.setCode(200);
            resultBo.setMessage("我的银行卡列表-用户校验节点校验 不通过");
        }
        UserCardListVo userCardListVo = UserCardListVo.builder()
                .notRealUserGuide(notRealUserGuide)
                .build();
        resultBo.setUserCardListVo(userCardListVo);
    }


    /**
     * 构建未实名用户卡列表页面展示返回信息
     *
     * @param uid
     * @return
     */
    private UserCardListVo.NotRealUserGuide buildNotRealUserGuide(String uid) {

        UserCardListConfig userCardListConfig = configs.getUserCardListConfig();
        String auditStatus = applyCollectorFeignClient.dispatchGetAuditStatus(uid);
        if (AuditStatus.CREATED.name().equals(auditStatus) || StringUtils.isBlank(auditStatus)) {
            // 如果用户是非审核中(未开始进件或者进件四步中)
            return UserCardListVo.NotRealUserGuide.builder()
                    .notRealUserGuideUrl(userCardListConfig.getNotRealUserNotApplyUrl())
                    .notRealUserTips(userCardListConfig.getNotRealUserNotApplyTips())
                    .build();
        } else if (Arrays.asList(AuditStatus.AUDITING.name(), AuditStatus.TO_BE_AUDITING.name()).contains(auditStatus)) {
            // 如果用户是审核中（提交未终态）
            return UserCardListVo.NotRealUserGuide.builder()
                    .notRealUserTips(userCardListConfig.getNotRealUserAuditingTips())
                    .build();
        } else {
            // 兜底
            return UserCardListVo.NotRealUserGuide.builder()
                    .notRealUserTips(userCardListConfig.getNotRealDefaultTips())
                    .notRealUserGuideUrl(userCardListConfig.getNotRealUserDefaultUrl())
                    .build();
        }
    }
}
