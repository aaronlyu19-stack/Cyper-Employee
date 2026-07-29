package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.req.card.*;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.card.DefaultCardQueryResp;
import cn.caijiajia.customercenter.base.vo.CardBinVo;
import cn.caijiajia.customercenter.base.vo.CardBindLogBo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 卡相关feignclient
 *
 * @author 黄昊
 * @date 2024/5/30 2:43 PM
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerCardFeignClient {

    /**
     * 初始化绑定卡
     * 此方法只接受 operationType = BIND,修改绑定渠道，修改手机号，解绑等功能由其它方法承接
     *
     * @param cardPutReq 要更新的卡片信息的请求体
     * @return 返回cardid等信息
     */
    @PostMapping(value = "/card")
    ResponseData<CardPutResp> create(@RequestBody @Valid CardPutReq cardPutReq);

    /**
     * 根据cardId更新卡的信息。
     * 新增/移除绑定渠道，解绑
     *
     * @param cardId     卡的唯一标识符
     * @param cardPutReq 包含更新卡信息请求体的对象
     * @return SUCCESS 代表更新成功
     */
    @PutMapping(value = "/card/{cardId}")
    ResponseData<String> updateCard(@PathVariable("cardId") String cardId, @RequestBody CardPutReq cardPutReq);

    /**
     * 设置默认卡 绑定/解绑
     *
     * @param req 需要设置默认卡的信息
     * @return SUCCESS 代表设置成功
     */
    @PutMapping(value = "/defaultCard")
    ResponseData<String> defaultCard(@RequestBody @Valid DefaultCardSetReq req);


    /**
     * 根据cardId获取卡信息
     *
     * @param cardId 请求路径中的卡ID，用于指定要获取的卡。
     * @return 返回卡详情信息列表
     */
    @GetMapping(value = "/card/{cardId}")
    ResponseData<CardWrapperResp> getCardByCardId(@PathVariable("cardId") String cardId);

    /**
     * 根据提供的cardIds列表，获取相应的卡信息列表
     *
     * @param cardIds 卡片ID的列表
     * @return 返回卡详情信息列表
     */
    @GetMapping(value = "/getCardsByCardIds")
    ResponseData<List<CardWrapperResp>> getCardByCardIds(@RequestParam("cardIds") List<String> cardIds);

    /**
     * 根据cardNo等信息获取卡信息  1 to 1
     *
     * @param cardNo         指定的卡号。
     * @param uid            用户uid,可选参数,用于指定查询的用户卡片。(withPre=true:uid和customerNo必须有一个)
     * @param customerNo     客户号，可选参数，用于指定查询的用户卡片。(withPre=true:uid和customerNo必须有一个)
     * @param withPre        是否包含预绑卡信息（如果有传客户号，则不查询预绑卡，有客户号代表该用户不是预绑卡用户）
     * @param withClosedUser 是否查询注销用户卡片。
     * @return 返回卡信息详情。
     */
    @GetMapping(value = "/card")
    ResponseData<CardWrapperResp> getCardByCardNo(@RequestParam("cardNo") String cardNo,
                                                  @RequestParam(required = false, value = "uid") String uid,
                                                  @RequestParam(required = false, value = "customerNo") String customerNo,
                                                  @RequestParam(required = false, defaultValue = "false", value = "withPre") Boolean withPre,
                                                  @RequestParam(required = false, defaultValue = "false", value = "withClosedUser") Boolean withClosedUser);

    /**
     * 根据uid等参数获取卡信息列表
     *
     * @param uid          用户id
     * @param bindChannels 绑定渠道 @see BindChannelEnum
     * @param cardTypes    卡类型 @see CardTypeEnum
     * @param withPre      是否查询预绑卡
     * @return 返回卡信息详情。
     */
    @GetMapping(value = "/cards")
    ResponseData<List<CardWrapperResp>> getCardByUid(@RequestParam("uid") String uid,
                                                     @RequestParam(required = false, value = "customerNo") String customerNo,
                                                     @RequestParam(required = false, value = "bindChannels") List<String> bindChannels,
                                                     @RequestParam(required = false, value = "cardTypes") List<String> cardTypes,
                                                     @RequestParam(required = false, defaultValue = "false", value = "withPre") Boolean withPre);

    /**
     * 更新卡绑定手机号的接口。
     *
     * @param cardMobileUpdateReq 更新手机号所需参数
     * @return SUCCESS 代表更新成功
     */
    @PutMapping(value = "/updateCardMobile")
    ResponseData<String> updateCardMobile(@RequestBody @Valid CardMobileUpdateReq cardMobileUpdateReq);


    /**
     * 获取card_bin表中指定范围的卡bin数据。
     *
     * @param pageIndex 起始索引，表示从第几页开始获取
     * @param limitSize 限制获取的数据量，表示获取多少条数据
     * @return 返回一个CardBinVo对象的列表，包含了指定范围内的卡bin数据
     */
    @GetMapping(value = "/cardbin/page")
    ResponseData<List<CardBinVo>> getCardBinPage(@RequestParam("pageIndex") int pageIndex, @RequestParam("limitSize") int limitSize);

    /**
     * 根据提供的卡号等信息对应的卡BIN信息。
     * <p>
     * 卡BIN是银行卡号的前几位数字，用于识别发卡机构和卡的类型等信息。
     *
     * @param cardNo         用户的卡号，用于查询卡BIN。
     * @param cardType       卡类型，可选参数，用于更精确的查询。参考CardTypeEnum定义的不同卡类型。
     * @param validateLength 是否校验卡号长度，可选参数，用于根据特定的卡类型校验卡号长度的准确性。
     * @return 返回该卡对应的卡BIN信息。
     */
    @GetMapping(value = "/cardbin")
    ResponseData<CardBinVo> getCardBinByCardNo(@RequestParam("cardNo") String cardNo,
                                               @RequestParam(required = false, value = "cardType") String cardType,
                                               @RequestParam(required = false, value = "validateLength") Boolean validateLength);

    /**
     * 获取绑卡解绑卡成功记录的时间信息
     *
     * @param uid 用户唯一标识符
     * @return 返回绑卡或解绑的信息列表
     */
    @GetMapping(value = "/getCardBindRecords")
    ResponseData<List<CardBindLogBo>> getBindOrUnbindInfo(@RequestParam("uid") String uid);

    /**
     * 同步银行卡签署协议信息
     *
     * @param req 包含银行卡合同信息的请求体
     * @return 同步结果 SUCCESS/FAIL
     */
    @PostMapping(value = "/card/contract")
    ResponseData<String> syncContract(@RequestBody @Valid ContractSaveReq req);

    /**
     * 解绑卡绑定关系（此接口只做解绑），主要条件是uid,支持一次解绑多条渠道，默认卡绑定关系等，
     * 与/defaultCard 方法区别在于，defaultCard是明确对某张卡操作，而此方法是by uid 做解
     * 绑操作，不支持做绑定
     *
     * @param req 解绑卡绑定关系 参数
     * @return SUCCESS 代表解绑卡成功
     */
    @PutMapping(value = "/bindRelation/remove")
    ResponseData<String> removeBindRelation(@RequestBody @Valid RemoveBindRelationReq req);

    /**
     * by uid删除所有卡信息
     *
     * @param uid 用户id
     * @return SUCCESS 代表删除成功
     */
    @DeleteMapping(value = "/deleteCard")
    ResponseData<String> deleteAllCardInfoByUid(@RequestParam("uid") String uid);

    /**
     * 查询默认储蓄卡列表。
     *
     * @param req 查询默认卡的请求对象
     * @return DefaultCardQueryResp 默认卡查询响应对象
     */
    @PostMapping(value = "/defaultDebitCardList")
    ResponseData<DefaultCardQueryResp> defaultCard(@RequestBody @Valid DefaultCardQueryReq req);

    /**
     * 查询卡绑定关系数据
     *
     * @param req 查询卡绑定关系请求对象
     * @return 卡绑定关系数据
     */
    @PostMapping(value = "/queryCardBindRelation")
    ResponseData<List<CardBindRelationBo>> queryCardBindRelation(@RequestBody @Valid CardBindRelationQueryReq req);

    /**
     * 根据cardId获取卡信息,包含注销卡
     *
     * @param cardId 请求路径中的卡ID，用于指定要获取的卡。
     * @return 返回卡详情信息列表
     */
    @GetMapping(value = "/card/with-close")
    ResponseData<CardWrapperResp> getCardByCardIdWithClose(@RequestParam("cardId") String cardId);

}
