package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.customercenter.card.repository.CardBinRepo;
import cn.caijiajia.customercenter.card.repository.CardChannelRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.ViewTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.view.CustomerCardViewVo;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 功能描述:银行卡信息视图页面
 * 展示客户的银行卡详细信息
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
@Component
public class CardViewPage extends AbstractCustomerViewPage {

    public static final String NO_REAL = "未实名";
    @Resource
    private CardRepo cardRepo;

    @Resource
    private CardChannelRepo cardChannelRepo;

    @Resource
    private CardBinRepo cardBinRepo;

    @Override
    public void buildViewData(CustomerMainInfoViewResp viewInfo, CustomerInfoDto customerInfoDto) {
        if (!isValidCustomerInfo(customerInfoDto)) {
            return;
        }

        List<Card> cards = cardRepo.getCardByUid(customerInfoDto.getUid(), null, null, true);
        if (cards == null || cards.isEmpty()) {
            viewInfo.setCardInfo(new ArrayList<>());
            return;
        }

        List<CardChannel> cardChannels = cardChannelRepo.getCards(customerInfoDto.getUid());

        // 使用 Map 优化性能,避免 N+1 查询问题
        Map<String, List<CardChannel>> cardChannelMap = buildCardChannelMap(cardChannels);

        List<CustomerCardViewVo> customerCardViewVos = cards.stream()
                .map(card -> buildCardViewVo(card, cardChannelMap, viewInfo.getRealnameTime()))
                .collect(Collectors.toList());

        viewInfo.setCardInfo(customerCardViewVos);

    }

    /**
     * 构建银行卡渠道映射 (卡ID -> 渠道列表)
     *
     * @param cardChannels 银行卡渠道列表
     * @return 卡ID到渠道列表的映射
     */
    private Map<String, List<CardChannel>> buildCardChannelMap(List<CardChannel> cardChannels) {
        if (cardChannels == null || cardChannels.isEmpty()) {
            return new HashMap<>();
        }
        return cardChannels.stream()
                .collect(Collectors.groupingBy(CardChannel::getCardId));
    }

    /**
     * 构建单张银行卡的视图对象
     *
     * @param card           银行卡信息
     * @param cardChannelMap 卡渠道映射
     * @return 银行卡视图对象
     */
    private CustomerCardViewVo buildCardViewVo(Card card, Map<String, List<CardChannel>> cardChannelMap, Date realnameTime) {
        CustomerCardViewVo viewVo = BeanUtil.copyProperties(card, CustomerCardViewVo.class);

        // 设置卡类型
        viewVo.setCardType(CardTypeEnum.getDescFromName(card.getCardType()));

        // 设置银行卡号(脱敏)
        viewVo.setCardNo(DataMaskUtils.maskBankCard(card.getCardNo()));
        // 设置手机号(脱敏)
        viewVo.setMobile(DataMaskUtils.maskPhone(card.getMobile()));

        // 设置银行名称
        setBankName(viewVo, card);

        // 设置绑定渠道
        List<CardChannel> channels = cardChannelMap.getOrDefault(card.getCardId(), new ArrayList<>());
        setBindChannels(viewVo, channels, card.getDataSource());

        // 设置首次绑定时间
        viewVo.setFirstBindTime(card.getCreatedAt());

        // 设置是否实名
        viewVo.setCardRealNameType(fillRealNameType(card.getCustomerNo(), realnameTime == null));

        // 设置卡绑定信息列表
        viewVo.setCardBindInfoList(buildCardBindInfoList(channels));

        return viewVo;
    }

    private String fillRealNameType(String customerNo, boolean b) {
        if (Boolean.TRUE.equals(b)) {
            return NO_REAL;
        }
        return booleanToChinese(StringUtils.isNotBlank(customerNo));
    }

    /**
     * 设置银行名称
     *
     * @param viewVo 视图对象
     * @param card   银行卡信息
     */
    private void setBankName(CustomerCardViewVo viewVo, Card card) {
        CardBin cardBin = cardBinRepo.getCardBin(card.getCardBin(), card.getCardNo().length());
        viewVo.setBankName(cardBin != null ? cardBin.getBankName() : "");
    }

    /**
     * 设置绑定渠道列表
     *
     * @param viewVo   视图对象
     * @param channels 渠��列表
     */
    private void setBindChannels(CustomerCardViewVo viewVo, List<CardChannel> channels, String defaultValue) {
        String bindChannels = channels.stream()
                .map(CardChannel::getBindChannel)
                .collect(Collectors.joining(","));
        viewVo.setBindChannel(StringUtils.defaultIfBlank(bindChannels, defaultValue));
    }

    /**
     * 构建银行卡绑定信息列表
     *
     * @param cardChannels 客户绑定的银行卡渠道列表
     * @return 客户绑定的银行卡渠道视图列表
     */
    private List<CustomerCardViewVo.CardBindInfoViewVo> buildCardBindInfoList(List<CardChannel> cardChannels) {
        if (cardChannels == null || cardChannels.isEmpty()) {
            return new ArrayList<>();
        }

        return cardChannels.stream()
                .map(this::buildCardBindInfoViewVo)
                .collect(Collectors.toList());
    }

    /**
     * 构建单个卡绑定信息视图对象
     *
     * @param cardChannel 卡渠道信息
     * @return 卡绑定信息视图对象
     */
    private CustomerCardViewVo.CardBindInfoViewVo buildCardBindInfoViewVo(CardChannel cardChannel) {
        CustomerCardViewVo.CardBindInfoViewVo viewVo = new CustomerCardViewVo.CardBindInfoViewVo();
        viewVo.setChannel(cardChannel.getBindChannel());
        viewVo.setValid(booleanToChinese(cardChannel.getValid()));
        viewVo.setCreatedAt(cardChannel.getCreatedAt());

        // 仅当卡失效时设置最后解绑时间
        if (Boolean.FALSE.equals(cardChannel.getValid())) {
            viewVo.setLeastUnBindTime(cardChannel.getUpdatedAt());
        }

        return viewVo;
    }

    @Override
    public String getViewType() {
        return ViewTypeEnum.CARD.getCode();
    }

}
