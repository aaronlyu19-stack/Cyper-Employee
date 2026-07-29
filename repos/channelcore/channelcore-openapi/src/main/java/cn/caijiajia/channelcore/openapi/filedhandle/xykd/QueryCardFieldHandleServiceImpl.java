package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.openapi.constant.xykd.XykdBankCode;
import cn.caijiajia.channelcore.openapi.entity.xykd.BankCard;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.utils.StringUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 小赢快贷卡列表查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdQueryCardFieldHandleServiceImpl")
public class QueryCardFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CARD.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 银行卡列表映射
     *
     * @param handleVo
     * @return
     */
    public List<BankCard> bankCardListConvert(QueryCardFieldHandleVo handleVo) {
        final List<QueryCardResponse.CardResponse> bankCardList = handleVo.getBankCardList();
        if (CollectionUtils.isNotEmpty(bankCardList)) {
            return bankCardList.stream()
                    .filter(cardResponse -> CommonConsts.PAYMENT_BIND_CARD.equals(cardResponse.getAssetBank()) && cardResponse.getSignStatus() == 1)
                    .sorted(Comparator.comparing(QueryCardResponse.CardResponse::getUpdatedAt).reversed())
                    .map(cardResponse -> BankCard.builder()
                            .bankCardId(cardResponse.getCardId())
                            .cardNo(StringUtil.desensitizationBankCard(cardResponse.getCardNo()))
                            .bankCode(XykdBankCode.codeConvert(cardResponse.getBankNo()))
                            .bankName(XykdBankCode.nameConvert(cardResponse.getBankName(), cardResponse.getBankNo()))
                            .cardMobile(cardResponse.getMobile())
                            .build())
                    .collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

}
