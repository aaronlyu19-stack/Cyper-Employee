package cn.caijiajia.channelcore.openapi.handle.hello;

import cn.caijiajia.channelcore.config.constants.BindCardScene;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.card.BindCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.constant.hello.HelloCheckType;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardAuthRequest;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardAuthResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;


/**
 * 卡鉴权
 */
@RestFulHandler(name = "helloCardAuth", describe = "【接口】卡鉴权")
public class HelloCardAuthHandler extends AbsRestFulHandlerService<HelloCardAuthRequest, HelloCardAuthResponse> {
    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private BindCardHandlerService bindCardHandlerService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private ILendBasicService lendBasicService;


    /**
     * 验证参数
     *
     * 此方法用于在处理业务逻辑之前验证传入的参数是否符合预期的业务规则
     * 如果参数不满足业务规则，可能会抛出BizException异常
     *
     * @param helloCardAuthRequest 参数对象，包含需要验证的参数
     * @throws BizException 如果参数验证失败，抛出此业务异常
     */
    @Override
    public void verifyParameter(HelloCardAuthRequest helloCardAuthRequest) throws BizException {
        // 实现参数验证逻辑
    }

    /**
     * 卡鉴权
     * @param helloCardAuthRequest 请求
     * @return 返回HelloCardAuthResponse对象
     * @throws ServiceException 如果服务调用失败，则抛出服务异常
     */
    @Override
    public HelloCardAuthResponse handle(HelloCardAuthRequest helloCardAuthRequest) throws ServiceException {
        // 初始化响应对象
        HelloCardAuthResponse helloCardAuthResponse = new HelloCardAuthResponse();

        // 根据开放ID查询用户信息
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(helloCardAuthRequest.getOpenId(), SystemConstant.HELLO_ROUTENAME);
        // 如果用户不存在，返回错误信息
        if (userInfo == null) {
            helloCardAuthResponse.setResultCode(1);
            helloCardAuthResponse.setCheckMsg("用户不存在");
            return helloCardAuthResponse;
        }

        // 查询用户绑定的银行卡信息
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(helloCardAuthRequest.getOpenId(), userInfo.getChannel(), helloCardAuthRequest.getCardNo());
        // 如果未绑定银行卡或银行卡未激活，返回错误信息
        if (Objects.isNull(bindCard)) {
            helloCardAuthResponse.setResultCode(1);
            helloCardAuthResponse.setCheckMsg("未绑定银行卡1");
            return helloCardAuthResponse;
        }

        // 未首次绑卡
        if (Constants.BIND_CARD_DEFAULT_BANK.equals(bindCard.getAssetBank()) && !Indicator.Y.name().equals(bindCard.getSignStatus())) {
            helloCardAuthResponse.setResultCode(1);
            helloCardAuthResponse.setCheckMsg("未绑定银行卡");
            return helloCardAuthResponse;
        }

        // 根据业务场景获取资产银行和资产ID
        String assetBank;
        String assetId;
        if (BindCardScene.LEND.name().equals(helloCardAuthRequest.getSceneType())) {
            // 校验是否进行了借款试算，如果没有，设置核身结果为拒绝
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userInfo.getCuid(), userInfo.getChannel());
            if (Objects.isNull(lendTrailLog)) {
                helloCardAuthResponse.setResultCode(1);
                helloCardAuthResponse.setCheckMsg("未调用借款试算");
                return helloCardAuthResponse;
            }
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();

        } else {
            // 根据订单ID查询订单扩展信息
            LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(helloCardAuthRequest.getLoanApplyId(), userInfo.getChannel());
            if (Objects.isNull(lendOrderExt)) {
                helloCardAuthResponse.setResultCode(1);
                helloCardAuthResponse.setCheckMsg("订单不存在");
                return helloCardAuthResponse;
            }
            assetBank = lendOrderExt.getBank();
            assetId = lendOrderExt.getAssetId();
        }

        // 判断是否二次绑卡过
        BindCard card = cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(userInfo.getCuid(),
                userInfo.getChannel(), bindCard.getCardId(), assetBank, CardSignStatusEnum.Y.name());

        // 如果不需要二次绑卡，直接返回成功
        if(Objects.nonNull(card)){
            helloCardAuthResponse.setResultCode(0);
            return helloCardAuthResponse;
        }

        // 构建绑卡请求
        BindCardRequest bindCardRequest = BindCardRequest.builder()
                .userId(bindCard.getCuid())
                .mobile(bindCard.getMobile())
                .userMobile(StringUtils.isNotBlank(helloCardAuthRequest.getPhone()) ? helloCardAuthRequest.getPhone() : bindCard.getMobile())
                .requestNo(helloCardAuthRequest.getCheckId())
                .bankCard(helloCardAuthRequest.getCardNo())
                .userName(bindCard.getName())
                .idNumber(bindCard.getIdNo())
                .cardType(CardTypeEnum.DEBIT.name())
                .checkVcodeInterval(true)
                .assetBank(assetBank)
                .assetId(assetId)
                .scene(helloCardAuthRequest.getSceneType())
                .build();
        // 处理绑卡请求
        BindCardResponse bindCardResponse = bindCardHandlerService.handle(bindCardRequest);
        // 如果绑卡成功，根据签状状态设置响应码
        if (Objects.nonNull(bindCardResponse) &&
                RespChannelCoreCode.STATUS_S.getCode().equals(bindCardResponse.getResult()) &&
                StringUtils.isNotBlank(bindCardResponse.getSeqNo())) {
            if (CardSignStatusEnum.Y.name().equals(bindCardResponse.getSignStatus())) {
                helloCardAuthResponse.setResultCode(0);
            } else {
                helloCardAuthResponse.setResultCode(2);
                helloCardAuthResponse.setDetails(HelloCheckType.SMS_CHEK.getCode());
            }
        }
        return helloCardAuthResponse;
    }

    /**
     * 将请求对象转换为待办项
     * <p>
     * 这个方法旨在实现从Request对象到待办项对象的转换逻辑
     * 由于某些原因（例如示例代码的限制），当前实现直接返回null
     * 在实际应用中，应根据具体需求完成转换逻辑
     *
     * @param request 请求对象，包含需要转换为待办项的信息
     * @return 返回null，表示在示例代码中未实现转换逻辑
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }


    /**
     * 将给定的对象转换为Response对象
     * 此方法需要覆盖父类的同名方法，以适应特定的业务逻辑
     * 但在此代码片段中，方法体为空，可能是因为具体的转换逻辑尚未实现，
     * 或者因为示例代码中省略了具体实现细节
     *
     * @param o 被转换的对象，类型为Object，这提供了一定的灵活性，
     *          允许不同类型的对象作为输入参数
     * @return 返回一个Response对象，表示转换后的数据形态
     *         在此代码片段中，返回null，表明没有返回值，
     *         这可能是因为实际转换尚未实现，或者有特定的处理逻辑（如错误处理）未展示
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }

}
