package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.repay.YqgRepayTrialResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgRepayTrialConvertServiceImpl implements IConvertService {

    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private ICardBasicService cardBasicService;

    private static final  String ASSET_BIND_CARD = "assetBindCard";

    @Override
    public String scene() {
        return YqgMethods.REPAY_TRIAL.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) requestBody;
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(repayTrialRequest.getUserId(),
                lendOrder.getChannel(),"PAYMENT", CardSignStatusEnum.Y.name());
        if(Objects.isNull(bindCard)){
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(),
                    ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        HttpReqContextLocal.getArgs().put(ASSET_BIND_CARD,bindCard);

        repayTrialRequest.setUserId(lendOrder.getCuid());
        repayTrialRequest.setBankCardNo(lendOrder.getBankCardNo());
        return repayTrialRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        BindCard bindCard = (BindCard) HttpReqContextLocal.getArgs().get(ASSET_BIND_CARD);
        YqgRepayTrialResponse yqgRepayTrialResponse = JSON.parseObject(JSON.toJSONString(resp), YqgRepayTrialResponse.class);
        RepayTrialResponse repayTrialResponse = (RepayTrialResponse) responseBody;
        yqgRepayTrialResponse.setOtherFee(repayTrialResponse.getLateFee() + repayTrialResponse.getPrepaymentFee() + repayTrialResponse.getAmcFee());
        yqgRepayTrialResponse.setBankName(bindCard.getBankName());
        yqgRepayTrialResponse.setBankCard(bindCard.getBankCardNo());
        yqgRepayTrialResponse.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，罚息%s元，债务管理费%s元，其他费用%s元",
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getPrincipal(), true),
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getFee(), true),
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getWarrantyFee(), true),
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getInterest(), true),
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getAmcFee(), true),
                PriceFormatUtils.getStringFormatValue(repayTrialResponse.getLateFee() + repayTrialResponse.getPrepaymentFee(), true)
        ));
        return yqgRepayTrialResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        return YqgResponse.builder().code(YqgResponseEnum.REPAY_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
