package cn.caijiajia.channelcore.openapi.handle.hello;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.defaults.handle.card.SigningCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardSignRequest;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardSignResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 卡验码
 */
@RestFulHandler(name = "helloCardSign", describe = "【接口】卡验码")
public class HelloCardSignHandler extends AbsRestFulHandlerService<HelloCardSignRequest, HelloCardSignResponse> {

    @Autowired
    private SigningCardHandlerService signingCardHandlerService;
    @Autowired
    private ICardBasicService cardBasicService;
    @Resource
    private IVcodeService vcodeService;

    /**
     * 验证参数方法
     * 该方法用于在执行某个业务操作前，对传入的参数进行验证
     * 在这个例子中，参数是一个HelloCardSignRequest对象，该对象包含了进行签名请求所需的所有信息
     *
     * @param helloCardSignRequest 签名请求参数对象，包含需验证的参数信息
     * @throws BizException 如果参数验证失败，抛出业务异常
     */
    @Override
    public void verifyParameter(HelloCardSignRequest helloCardSignRequest) throws BizException {
        // 实现参数验证逻辑
    }

    /**
     * 处理用户签署Hello卡请求
     *
     * @param helloCardSignRequest 用户签署Hello卡的请求对象，包含OpenId、CheckId和SmsCode等信息
     * @return 返回HelloCardSignResponse对象，表示签署Hello卡的结果
     * @throws ServiceException 如果服务调用失败，则抛出服务异常
     */
    @Override
    public HelloCardSignResponse handle(HelloCardSignRequest helloCardSignRequest) throws ServiceException {
        // 根据OpenId、渠道和序列号查询绑卡信息
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndSerial(helloCardSignRequest.getOpenId(), SystemConstant.HELLO_ROUTENAME, helloCardSignRequest.getCheckId());

        // 如果没有查询到绑卡信息，返回失败响应
        if(Objects.isNull(bindCard)){
            return buildFailResp("未调用检测接口");
        }

        // 创建签署卡请求对象，并设置必要的请求参数
        SigningCardRequest signingCardRequest = new SigningCardRequest();
        signingCardRequest.setCardId(bindCard.getCardId());
        signingCardRequest.setCardNo(bindCard.getBankCardNo());
        signingCardRequest.setRequestNo(bindCard.getSerial());
        signingCardRequest.setUserId(bindCard.getCuid());
        signingCardRequest.setVerifyCode(helloCardSignRequest.getSmsCode());

        // 查询最新的验证码信息
        Vcode vcode = vcodeService.getLastSeqNo(bindCard.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
        // 如果没有查询到验证码信息，返回失败响应
        if(Objects.isNull(vcode)){
            return buildFailResp("未调用检测接口");
        }
        // 设置验证码序列号到请求对象中
        signingCardRequest.setSeqNo(vcode.getSeqNo());

        // 调用签署卡处理服务处理签署请求
        DefaultResponseBody defaultResponseBody = signingCardHandlerService.handle(signingCardRequest);

        // 如果处理结果不为成功，返回失败响应
        if(!RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())){
          return buildFailResp(defaultResponseBody.getReasonMsg());
        }else{
            // 如果处理结果为成功，返回成功响应
            return buildSuccessResp();
        }
    }


    private HelloCardSignResponse buildFailResp(String msg){
        HelloCardSignResponse helloCardSignResponse = new HelloCardSignResponse();
        helloCardSignResponse.setResultCode(1);
        helloCardSignResponse.setMsg(msg);
        return helloCardSignResponse;
    }

    private HelloCardSignResponse buildSuccessResp(){
        HelloCardSignResponse helloCardSignResponse = new HelloCardSignResponse();
        helloCardSignResponse.setResultCode(0);
        return helloCardSignResponse;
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
