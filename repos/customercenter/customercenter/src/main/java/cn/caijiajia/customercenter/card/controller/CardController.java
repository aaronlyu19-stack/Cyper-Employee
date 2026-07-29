package cn.caijiajia.customercenter.card.controller;

import cn.caijiajia.customercenter.base.annotations.ChannelNotConvert;
import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.req.card.*;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.card.DefaultCardQueryResp;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.base.vo.CardBindLogBo;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.common.apimonitor.ApiMonitor;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 卡主要功能操作Controller
 *
 * @author 黄昊
 * @date 2024.04.28
 */
@Api(tags = "银行卡核心接口")
@RestController
public class CardController {

    @Resource
    private CardService cardService;

    /**
     * 初始化绑定卡
     * 此方法只接受 operationType = BIND 修改绑定渠道，修改手机号，解绑等功能由其它方法承接
     *
     * @param cardPutReq 要更新的卡片信息的请求体
     * @return 返回cardid等信息
     */
    @ApiOperation("初始化绑定")
    @PostMapping(value = "/card")
    @ApiMonitor(apiKey = "card")
    public ResponseData<CardPutResp> create(@RequestBody @Valid @ChannelNotConvert CardPutReq cardPutReq) {
        return cardService.create(cardPutReq);
    }

    /**
     * 根据cardId更新卡的信息。
     * 此方法只接受 operationType = ADD_BIND_CHANNEL,REMOVE_BIND_CHANNEL,ASSET_BANK_SET
     * 新增/移除绑定渠道，解绑
     *
     * @param cardId     卡的唯一标识符
     * @param cardPutReq 包含更新卡信息请求体的对象
     * @return SUCCESS 代表更新成功
     */
    @ApiOperation("根据 cardId 更新卡信息")
    @PutMapping(value = "/card/{cardId}")
    public ResponseData<String> updateCard(@PathVariable String cardId, @RequestBody @ChannelNotConvert CardPutReq cardPutReq) {
        return cardService.updateCardByCardId(cardId, cardPutReq);
    }


    /**
     * 设置默认卡 绑定/解绑
     *
     * @param req 默认卡 绑定/解绑参数
     * @return SUCCESS 代表更新成功
     */
    @ApiOperation("设置默认卡 绑定/解绑")
    @PutMapping(value = "/defaultCard")
    @ApiMonitor(apiKey = "card_default")
    public ResponseData<String> defaultCard(@RequestBody @Valid @ChannelNotConvert DefaultCardSetReq req) {
        return cardService.setDefaultCard(req);
    }

    /**
     * 解绑卡绑定关系（此接口只做解绑），主要条件是uid,支持一次解绑多条渠道，默认卡绑定关系等，
     * 与/defaultCard 方法区别在于，defaultCard是明确对某张卡操作，而此方法是by uid 做解
     * 绑操作，不支持做绑定
     *
     * @param req 解绑卡绑定关系 参数
     * @return SUCCESS 代表解绑卡成功
     */
    @ApiOperation("解绑卡绑定关系")
    @PutMapping(value = "/bindRelation/remove")
    @ApiMonitor(apiKey = "card_relation_remove")
    public ResponseData<String> removeBindRelation(@RequestBody @Valid @ChannelNotConvert RemoveBindRelationReq req) {
        return cardService.removeBindRelation(req);
    }

    /**
     * 根据cardId获取卡信息
     *
     * @param cardId 请求路径中的卡ID，用于指定要获取的卡。
     * @return 返回卡详情信息列表
     */
    @ApiOperation("根据卡ID获取卡信息")
    @GetMapping(value = "/card/{cardId}")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CardWrapperResp> getCardByCardId(@PathVariable String cardId) {
        CardWrapperResp cardWrapperResp = cardService.getCardByCardId(cardId);
        return ResponseUtil.success(cardWrapperResp);
    }

    /**
     * 根据提供的cardIds列表，获取相应的卡信息列表
     *
     * @param cardIds 卡片ID的列表
     * @return 返回卡详情信息列表
     */
    @ApiOperation("根据cardIds参数获取卡片信息列表")
    @GetMapping(value = "/getCardsByCardIds")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CardWrapperResp>> getCardByCardIds(@RequestParam List<String> cardIds) {
        List<CardWrapperResp> cardWrapperResp = cardService.getCardByCardIds(cardIds);
        return ResponseUtil.success(cardWrapperResp);
    }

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
    @ApiOperation("根据卡号获取卡片信息")
    @GetMapping(value = "/card")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CardWrapperResp> getCardByCardNo(@RequestParam String cardNo,
                                                         @RequestParam(required = false) String uid,
                                                         @RequestParam(required = false) String customerNo,
                                                         @RequestParam(required = false, defaultValue = "false") Boolean withPre,
                                                         @RequestParam(required = false, defaultValue = "false") Boolean withClosedUser) {
        return cardService.queryCardByCardNo(cardNo, uid, customerNo, Boolean.TRUE.equals(withPre), Boolean.TRUE.equals(withClosedUser));
    }

    /**
     * 根据uid等参数获取卡信息列表
     *
     * @param uid            用户id
     * @param bindChannels   绑定渠道 @see BindChannelEnum
     * @param cardTypes      卡类型 @see CardTypeEnum
     * @param withPre        是否查询预绑卡
     * @param isQueryAllCard 是否查询所有卡(包括非本人卡)
     * @return 返回卡信息详情。
     */
    @ApiOperation("根据uid等参数获取卡片信息列表")
    @GetMapping(value = "/cards")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CardWrapperResp>> getCardByUid(@RequestParam String uid,
                                                            @RequestParam(required = false) String customerNo,
                                                            @RequestParam(required = false) List<String> bindChannels,
                                                            @RequestParam(required = false) List<String> cardTypes,
                                                            @RequestParam(required = false, defaultValue = "false") Boolean withPre,
                                                            @RequestParam(required = false) Boolean isQueryAllCard) {
        List<CardWrapperResp> cardWrapperResp = cardService.getCardByUid(uid, customerNo, bindChannels, cardTypes, withPre, isQueryAllCard);
        return ResponseUtil.success(cardWrapperResp);
    }


    /**
     * 更新卡绑定手机号的接口。
     *
     * @param cardMobileUpdateReq 更新手机号所需参数
     * @return SUCCESS 代表更新成功
     */
    @ApiOperation("更新卡绑定手机号")
    @PutMapping(value = "/updateCardMobile")
    @ApiMonitor(apiKey = "card_mobile")
    public ResponseData<String> updateCardMobile(@RequestBody @Valid @ChannelNotConvert CardMobileUpdateReq cardMobileUpdateReq) {
        return cardService.updateCardMobile(cardMobileUpdateReq);
    }

    /**
     * 根据用户ID删除该用户的所有卡信息。
     *
     * @param uid 用户唯一标识符
     * @return SUCCESS 代表更新成功
     */
    @ApiOperation("by uid删除所有卡信息")
    @DeleteMapping(value = "/deleteCard")
    public ResponseData<String> deleteAllCardInfoByUid(@RequestParam String uid) {
        return cardService.deleteAllCardInfoByUid(uid);
    }

    /**
     * 获取绑卡解绑卡成功记录的时间信息
     *
     * @param uid 用户唯一标识符
     * @return 返回绑卡或解绑的信息列表
     */
    @GetMapping(value = "/getCardBindRecords")
    public ResponseData<List<CardBindLogBo>> getBindOrUnbindInfo(@RequestParam String uid) {
        List<CardBindLogBo> cardBindLogBoList = cardService.getBindOrUnbindInfo(uid);
        return ResponseUtil.success(cardBindLogBoList);
    }

    /**
     * 同步银行卡签署协议信息
     *
     * @param req 包含银行卡合同信息的请求体
     * @return 同步结果 SUCCESS/FAIL
     */
    @PostMapping(value = "/card/contract")
    public ResponseData<String> syncContract(@RequestBody @Valid @ChannelNotConvert ContractSaveReq req) {
        return cardService.syncContract(req);
    }

    /**
     * 查询默认储蓄卡列表。
     *
     * @param req 查询默认卡的请求对象
     * @return DefaultCardQueryResp 默认卡查询响应对象
     */
    @PostMapping(value = "/defaultDebitCardList")
    public ResponseData<DefaultCardQueryResp> defaultCard(@RequestBody @Valid DefaultCardQueryReq req) {
        return cardService.queryDefaultCard(req);
    }

    /**
     * 查询卡绑定关系数据
     *
     * @param req 查询卡绑定关系请求对象
     * @return 卡绑定关系数据
     */
    @PostMapping(value = "/queryCardBindRelation")
    public ResponseData<List<CardBindRelationBo>> queryCardBindRelation(@RequestBody @Valid CardBindRelationQueryReq req) {
        return cardService.queryCardBindRelation(req);
    }

    /**
     * 根据cardId获取卡信息,包含注销卡
     *
     * @param cardId 请求路径中的卡ID，用于指定要获取的卡。
     * @return 返回卡详情信息列表
     */
    @ApiOperation("根据卡ID获取卡信息,包含注销卡")
    @GetMapping(value = "/card/with-close")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CardWrapperResp> getCardByCardIdWithClose(@RequestParam("cardId") String cardId) {
        CardWrapperResp cardWrapperResp = cardService.getCardByCardIdWithClose(cardId);
        return ResponseUtil.success(cardWrapperResp);
    }
}
