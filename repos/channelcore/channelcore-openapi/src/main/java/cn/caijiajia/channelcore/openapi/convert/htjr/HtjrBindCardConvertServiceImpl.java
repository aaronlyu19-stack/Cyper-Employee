package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * 绑卡
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class HtjrBindCardConvertServiceImpl implements IConvertService {

    @Autowired
    private CardBinFeignClient cardBinFeignClient;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private ICardBasicService cardBasicService;

    @Override
    public String scene() {
        return RouteKey.BIND_CARD;
    }


    /**
     * 将内部请求对象转换为对外的请求对象。
     * 此方法主要用于在请求绑定银行卡操作前，通过银行卡号查询银行相关信息，并更新请求对象中的银行信息字段。
     *
     * @param req         内部请求对象，不直接使用，用于实现接口规范。
     * @param requestBody 绑定银行卡的请求体，包含用户提交的银行卡信息。
     * @return RestFulRequestBody 经过转换后的请求体，包含了从银行卡号查询到的银行信息。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将接口参数类型转换为具体的绑定银行卡请求类型
        BindCardRequest bindCardRequest = (BindCardRequest) requestBody;

        // 调用远程服务，通过银行卡号查询银行卡类型信息
        CardBinResp cardBin = cardBinFeignClient.getCardBin(bindCardRequest.getBankCard(), CardType.DEBIT.name(), false);

        // 如果查询到银行卡信息，则更新请求对象中的银行信息字段
        if (Objects.nonNull(cardBin)) {
            bindCardRequest.setBankNo(cardBin.getBankAbbr());
            bindCardRequest.setBankName(cardBin.getBankShortName());
        }

        String sceneType = (String) JSONPath.read(req.toString(), "$.params.sceneType");

        if ("LOAN".equals(sceneType)) {
            BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(bindCardRequest.getUserId(), SystemConstant.HTJR_ROUTENAME, bindCardRequest.getBankCard(), CommonConsts.PAYMENT_BIND_CARD);
            if (Objects.nonNull(bindCard) && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
                LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(bindCardRequest.getUserId(), SystemConstant.HTJR_ROUTENAME);
                PreconditionUtil.checkArgument(Objects.nonNull(lendTrailLog), () -> new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_NOT_EXIST));
                bindCardRequest.setAssetBank(lendTrailLog.getBank());
                bindCardRequest.setAssetId(lendTrailLog.getAssetId());
            }
        }

        if ("REPAY".equals(sceneType)) {
            List<JSONObject> loanOrderList = (List<JSONObject>) JSONPath.read(req.toString(), "$.params.extendInfo.loanOrderList");
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(loanOrderList), () -> new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST));
            for (JSONObject loanOrder : loanOrderList) {
                String loanNo = loanOrder.containsKey("loanNo") ? loanOrder.getString("loanNo") : null;
                PreconditionUtil.checkArgument(StringUtils.isNotBlank(loanNo), () -> new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
                LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(loanNo, SystemConstant.HTJR_ROUTENAME);
                PreconditionUtil.checkArgument(Objects.nonNull(lendOrderExt), () -> new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
                BindCard repayBindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(bindCardRequest.getUserId(),
                        lendOrderExt.getChannel(), bindCardRequest.getBankCard(),CommonConsts.PAYMENT_BIND_CARD);
                if(Objects.isNull(repayBindCard) || !CardSignStatusEnum.Y.name().equals(repayBindCard.getSignStatus())){
                    return requestBody;
                }else{
                    repayBindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(bindCardRequest.getUserId(),
                            lendOrderExt.getChannel(), bindCardRequest.getBankCard(),lendOrderExt.getBank());
                    if (Objects.isNull(repayBindCard) || !CardSignStatusEnum.Y.name().equals(repayBindCard.getSignStatus())) {
                        bindCardRequest.setAssetBank(lendOrderExt.getBank());
                        bindCardRequest.setAssetId(lendOrderExt.getAssetId());
                    }
                }
            }
        }

        // 返回更新后的请求对象
        return requestBody;
    }


    /**
     * 将业务对象转换为DTO（数据传输对象），用于绑定银行卡接口的响应数据处理。
     * 该方法主要负责根据请求中的用户ID和银行卡信息，查询已绑定的银行卡详情，并将银行卡ID和银行名称回填到响应数据中。
     *
     * @param responseBody 接口的响应体，用于存放返回的数据。
     * @param resp         原始的响应对象，需要在这个对象中填充银行卡信息。
     * @param request      接口的请求对象，包含用户ID和银行卡信息等。
     * @return 返回处理后的响应对象。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        // 将请求对象转换为BindCardRequest类型，以便获取用户ID和银行卡信息
        BindCardRequest bindCardRequest = (BindCardRequest) request;

        // 根据用户ID、渠道名、银行卡号和资产银行代码，查询已绑定的银行卡信息
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(bindCardRequest.getUserId(),
                SystemConstant.HTJR_ROUTENAME, bindCardRequest.getBankCard());

        // 如果查询到绑定的银行卡信息，则将银行卡ID和银行名称填充到响应对象中
        if (Objects.nonNull(bindCard)) {
            JSONPath.set(resp, "$.data.bankCardId", bindCard.getSerial());
            JSONPath.set(resp, "$.data.bankName", bindCard.getBankName());
        }

        // 返回处理后的响应对象
        return resp;
    }

    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }
}
