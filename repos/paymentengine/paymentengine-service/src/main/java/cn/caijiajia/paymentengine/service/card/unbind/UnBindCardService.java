package cn.caijiajia.paymentengine.service.card.unbind;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.domain.bo.bank.BankInfoBo;
import cn.caijiajia.paymentengine.domain.bo.card.UnSettleOrderBo;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.feign.impl.FundWallClient;
import cn.caijiajia.paymentengine.feign.impl.TradeOrderFeignClient;
import cn.caijiajia.paymentengine.service.bank.IBankService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.BankAssetBo;
import cn.caijiajia.paymentengine.wrapper.card.CardInfoWrapper;
import cn.caijiajia.paymentengine.wrapper.fund.FundAssetInfoBo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 解绑卡服务类
 *
 * @author: wuqingwu
 * @create: 2024/12/19 17:42
 */
@Component
public class UnBindCardService {

    private static List<String> busTypes = Lists.newArrayList(BusinessTypeEnum.API_ASSET.name(),BusinessTypeEnum.API_LIGHT.name());

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;
    @Autowired
    private FundWallClient fundWallClient;
    @Autowired
    private IBankService bankService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Autowired
    private FundConfigCenter fundConfigCenter;

    /**
     * 获取未结清订单并按照渠道过滤
     * HB渠道，过滤业务类型非API_ASSET、API_LIGHT外所有订单。
     * API渠道，过滤业务类型为API_ASSET、API_LIGHT切属于当前渠道订单
     * @param uid 用户标识
     * @param cardChannel 解绑卡渠道
     * @return 未结清订单
     */
    public List<UnSettleOrderBo> getUnSettleOrder(String uid, Function cardChannel){

        List<UnSettleOrderBo> unSettleOrderBos = tradeOrderFeignClient.queryUnSettleOrderList(uid);
        if(CollectionUtils.isEmpty(unSettleOrderBos)){
            return Collections.emptyList();
        }
        //为空则异常
        if(unSettleOrderBos.stream().anyMatch(item -> StringUtils.isBlank(item.getBusinessType()))){
            throw PEExceptionUtils.newServerException(HBCode.UN_BIND_ORDER_INFO_ERROR);
        }

        if(Function.BALANCE_TRANSFER == cardChannel){
            //还呗渠道，踢除API订单剩余所有的都是还呗渠道订单。
            return unSettleOrderBos.stream().filter(item -> !busTypes.contains(item.getBusinessType()))
                    .collect(Collectors.toList());

        }
        //API渠道，过滤出属于当前API渠道订单，轻资产且API订单时channel为空，此处会过滤掉，channelcore会自行过滤。
        return unSettleOrderBos.stream().filter(item -> busTypes.contains(item.getBusinessType())
                && StringUtils.isNotBlank(item.getChannel())
                && item.getChannel().equals(cardChannel.name()))
                .collect(Collectors.toList());
    }

    /**
     * 过滤已下线且为轻资产、已下线且为重资产分润的订单。
     * 该类订单踢除，按照结清处理。不作为后续在贷订单校验。
     * 原因是该类订单数禾不进行扣款，可无银行卡。
     * @param unSettleOrders 未结清订单
     * @return 过滤后订单。
     */
    public List<UnSettleOrderBo> filterNeedCheckOrder(List<UnSettleOrderBo> unSettleOrders){
        Map<String,String> assetIdMap = Maps.newHashMap();
        unSettleOrders.stream().filter(item -> StringUtils.isNotBlank(item.getAssetId()))
                .forEach(unSettleOrderBo -> {
                    assetIdMap.putIfAbsent(unSettleOrderBo.getAssetId(),unSettleOrderBo.getAssetBank());
                });
        //如果为空，返回所有订单。该场景为：只存在还享花待还订单
        if(MapUtils.isEmpty(assetIdMap)){
            return unSettleOrders;
        }
        List<BankAssetBo> bankAssetBos = assetIdMap.entrySet().stream().map(item ->
                 BankAssetBo.builder().assetBank(item.getValue()).assetId(item.getKey()).build())
                .collect(Collectors.toList());
        //查询资方信息
        List<FundAssetInfoBo> fundAssetInfoBos = fundWallClient.queryFundInfos(bankAssetBos);
        if(CollectionUtils.isEmpty(fundAssetInfoBos)){
            throw PEExceptionUtils.newServerException(HBCode.UN_BIND_FUND_CONFIG_ERROR);
        }
        //过滤已下线  且  为轻资产或为重资产分润的订单
        List<String> assetIds = fundAssetInfoBos.stream().filter(item -> BooleanUtils.isTrue(item.getIsOffLine())
                && (CommonConst.LIGHT_ASSET.equals(item.getAssetAttribute()) || CommonConst.HEAVY_ASSET_SHARE_BENEFIT.equals(item.getCooperateModel())))
                .map(FundAssetInfoBo::getAssetId).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(assetIds)){
            return unSettleOrders;
        }

        //过滤
         return unSettleOrders.stream().filter(item -> !assetIds.contains(item.getAssetId())).collect(Collectors.toList());
    }

    /**
     * 校验是否唯一数禾支持的银行卡
     * 只有一张卡，true
     * 当前渠道只有一张卡，true
     * 属于数禾支持的18家卡唯一 返回true
     *
     * @param uid 用户标识
     * @param cardId 当前卡Id
     * @param cardChannel 当前渠道
     * @return ture 是唯一支持卡
     */
    public boolean checkOnlyBank(String uid, String cardId,String cardChannel){

        List<CardVo> cardVos = customerCenterFeignClient.getCardByUid(uid);
        //为空则按照唯一卡处理。理论上不存在
        if(CollectionUtils.isEmpty(cardVos) || cardVos.size() == 1){
            return true;
        }
        //去除当前卡，或者未绑定的卡
        cardVos.removeIf(item -> cardId.equals(item.getCardId()) || CollectionUtils.isEmpty(item.getBindChannels()));
        //过滤出符合当前渠道的所有储蓄卡
        List<CardVo> userCards = cardVos.stream().filter(item -> CardType.DEBIT.name().equals(item.getCardType())
                && item.getBindChannels().contains(cardChannel))
                .collect(Collectors.toList());

        //为空则按照唯一卡处理。
        if(CollectionUtils.isEmpty(userCards)){
            return true;
        }
        //获取数禾默认支持的17家银行
        List<BankInfoBo> bankInfoBoList = bankService.queryBankInfo(BankInfoQueryReq.builder().build());
        //数禾支持的银行名称
        List<String> supportBankNames = bankInfoBoList.stream().map(BankInfoBo::getBankShortName).distinct().collect(Collectors.toList());
        //用户除当前解绑卡外仅有的银行卡名称
        List<String> bankNames = userCards.stream().map(CardVo::getBankName).collect(Collectors.toList());
        //用户已绑卡名称bankNames任一都不属于数禾支持的银行名称supportBankNames，则返回true,说明当前卡是唯一支持卡
        return bankNames.stream().noneMatch(supportBankNames::contains);
    }


    /**
     * 校验默认卡
     * @param uid 用户标识
     * @param cardId 当前解绑卡Id
     * @param cardChannel 当前解绑卡渠道
     * @param checkDefaultCard 是否校验渠道默认卡
     * @param unSettleOrders 未结清订单
     * @return Pair<校验错误码,错误话术替换信息>
     */
    public Pair<HBCode,String> checkDefaultCard(String uid, String cardId, Function cardChannel, Boolean checkDefaultCard, List<UnSettleOrderBo> unSettleOrders){

        //需要校验资方默认卡的订单
        List<UnSettleOrderBo> fundDefaultCardOrders = Lists.newArrayList();
        //不需要校验资方默认卡的订单
        List<UnSettleOrderBo> defaultCardOrders = Lists.newArrayList();
        //过滤需要资方默认卡的资方信息
        unSettleOrders.forEach(item -> {
            if(StringUtils.isNotBlank(item.getAssetBank()) && StringUtils.isNotBlank(item.getAssetId())){
                Boolean defaultCardConfig = fundConfigCenter.queryDefaultCardConfig(item.getAssetBank(), item.getAssetId());
                if(BooleanUtils.isTrue(defaultCardConfig)){
                    fundDefaultCardOrders.add(item);
                } else {
                    defaultCardOrders.add(item);
                }
            } else {
                defaultCardOrders.add(item);
            }
        });
        //校验资方默认卡
        if(CollectionUtils.isNotEmpty(fundDefaultCardOrders)){
            //资方信息
            List<BankAssetBo> bankAssetBos = fundDefaultCardOrders.stream().map(item -> BankAssetBo.builder().assetBank(item.getAssetBank()).assetId(item.getAssetId()).build()).collect(Collectors.toList());
            //获取资方默认卡
            List<CardInfoWrapper> fundDefaultCards = customerCenterFeignClient.queryDefaultCard(uid, cardChannel, null, bankAssetBos);
            //循环校验资方默认卡，存在且不是当前解绑卡，则通过，否则不允许解绑
            for (UnSettleOrderBo order : fundDefaultCardOrders) {
                CardInfoWrapper cardInfoWrapper = fundDefaultCards.stream().filter(item -> order.getAssetBank().equals(item.getAssetBank()) && order.getAssetId().equals(item.getAssetId())).findAny().orElse(null);
                //不存在资方默认卡
                if(cardInfoWrapper == null){
                    return Pair.of(HBCode.UN_BIND_NONE_FUND_DEFAULT_CARD_ERROR, order.getAssetBank());
                }
                if(cardId.equals(cardInfoWrapper.getCardId())){
                    return Pair.of(HBCode.UN_BIND_FUND_DEFAULT_CARD_ERROR, order.getAssetBank());
                }
            }
        }
        //如不需校验渠道默认卡，则直接返回成功
        if(BooleanUtils.isFalse(checkDefaultCard)){
            return Pair.of(HBCode.HBCODE_SUCCESS_CODE, HBCode.HBCODE_SUCCESS_CODE.getMsg());
        }
        //校验渠道默认卡
        if(CollectionUtils.isNotEmpty(defaultCardOrders)){
            //产品确认，HB渠道时校验BT业务类型默认卡，API渠道校验API_ASSET业务类型默认卡
            BusinessTypeEnum busiType = Function.BALANCE_TRANSFER == cardChannel ? BusinessTypeEnum.BALANCE_TRANSFER : BusinessTypeEnum.API_ASSET;
            //查询渠道默认卡
            List<CardInfoWrapper> defaultCards = customerCenterFeignClient.queryDefaultCard(uid, cardChannel, Lists.newArrayList(busiType), null);
            //不存在渠道默认卡
            if(CollectionUtils.isEmpty(defaultCards)){
                return Pair.of(HBCode.UN_BIND_NONE_DEFAULT_CARD_ERROR, busiType.name());
            }
            // 当前卡为渠道默认卡
            if(cardId.equals(defaultCards.get(0).getCardId())){
                return Pair.of(HBCode.UN_BIND_DEFAULT_CARD_ERROR, busiType.name());
            }
        }
        return Pair.of(HBCode.HBCODE_SUCCESS_CODE, HBCode.HBCODE_SUCCESS_CODE.getMsg());
    }


}
