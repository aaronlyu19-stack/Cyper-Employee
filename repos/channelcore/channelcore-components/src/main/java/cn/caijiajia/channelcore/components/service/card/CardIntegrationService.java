package cn.caijiajia.channelcore.components.service.card;


import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.integration.customer.CustomerProxy;
import cn.caijiajia.channelcore.components.integration.repayengine.RepayEngineProxy;
import cn.caijiajia.channelcore.repository.entity.BindCard;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.BindCardRepo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 授信通用服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
@Slf4j
public class CardIntegrationService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private CustomerProxy customerProxy;

    @Autowired
    private CardConverter cardConverter;

    @Autowired
    private BindCardRepo bindCardRepo;

    @Autowired
    private RepayEngineProxy repayEngineProxy;

    /**
     * 绑卡
     * @param channel 渠道
     * @param uid openId
     * @param cardInfoBoBoList 卡信息
     * @return 卡列表信息
     */
    public void bindCard(String channel, String uid, List<UserCardInfoBo> cardInfoBoBoList) {
        if (CollectionUtils.isEmpty(cardInfoBoBoList)) {
            return;
        }
        enhancedCardInfo(channel, uid, cardInfoBoBoList);
        cardInfoBoBoList.forEach(cardInfoBo -> bindCard(channel,uid,cardInfoBo));
    }

    private void enhancedCardInfo(String channel, String uid, List<UserCardInfoBo> cardInfoBoBoList) {
        // 获取个人信息
        UserInfo cardInfoBobusUserInfo = userRepo.findOneByUid(channel, uid);
        CustomerMainDto customerMainDto = customerProxy.queryMainInfo(uid);
        if (customerMainDto != null && StringUtil.isNotBlank(customerMainDto.getName())
                && !StringUtil.equals(customerMainDto.getName(), cardInfoBobusUserInfo.getName())) {
            cardInfoBobusUserInfo.setName(customerMainDto.getName());
            userRepo.updateByPrimaryKey(cardInfoBobusUserInfo);
        }
        cardInfoBoBoList.forEach(cardInfoBo -> enhancedCardInfo(cardInfoBo, cardInfoBobusUserInfo));
    }

    private void enhancedCardInfo(UserCardInfoBo cardInfoBo, UserInfo userInfo) {
        cardInfoBo.setUid(userInfo.getUid());
        cardInfoBo.setOpenId(userInfo.getCuid());
        cardInfoBo.setUserName(userInfo.getName());
    }

    private void bindCard(String channel, String uid, UserCardInfoBo cardInfoBo) {
        //查询是否已绑卡
        BindCard bindCard = bindCardRepo.findByUidAndCardNo(channel, uid, cardInfoBo.getCardNo());
        if (bindCard != null) {
            log.info("openId[{}],channel[{}],已经绑过卡[{}]", uid, channel, cardInfoBo.getCardNo());
            cardInfoBo.setCardId(bindCard.getCardId());
            return;
        }
        //开始绑卡
        repayEngineProxy.bindCard(cardInfoBo);
        // 保存卡信息
        BindCard busBindCard = cardConverter.convertToBusBindCard(cardInfoBo);
        bindCardRepo.save(busBindCard);
    }

}
