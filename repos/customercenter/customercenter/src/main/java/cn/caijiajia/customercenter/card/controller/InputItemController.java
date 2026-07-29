package cn.caijiajia.customercenter.card.controller;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.customercenter.card.service.InputItemService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * card 输入项相关Controller
 *
 * @author 黄昊
 * @date 2024/5/16 1:39 PM
 */
@RestController
@RequestMapping("/card/inputItem")
@Api(tags = "card 输入项相关")
public class InputItemController {

    @Resource
    private InputItemService inputItemService;

    /**
     * 当前uid使用的预绑定银行卡号对应 已 注销还呗客户号个数（反欺诈输入项）
     * 实名审核阶段使用，不对已实名用户使用
     *
     * @param uid 用户uid
     * @return 用户未实名银行卡号对应已注销卡对应客户个数
     */
    @GetMapping("/cancelledUserCount")
    public Integer cancelledUserCount(@RequestParam("uid") String uid) {
        return inputItemService.userCountByIdBankCardNumber(uid).getClosedCount();
    }

    /**
     * 当前uid使用的预绑定银行卡号对应 未 注销还呗客户号个数（反欺诈输入项）
     * 实名审核阶段使用，不对已实名用户使用
     *
     * @param uid 用户uid
     * @return 用户未实名银行卡号对应未注销卡对应客户个数
     */
    @GetMapping("/activeUserCount")
    public Integer activeUserCount(@RequestParam("uid") String uid) {
        return inputItemService.userCountByIdBankCardNumber(uid).getNormalCount();
    }

    /**
     * 老card迁移，根据uid等参数获取卡列表（只做输入项用）
     *
     * @param uid       用户id
     * @param functions 绑定渠道
     * @param cardTypes 卡类型
     * @param allStatus 状态
     * @param withPre   是否查询预绑卡
     * @param isQueryAllCard 是否查询所有卡(包括非本人卡)
     * @return 卡列表信息
     */
    @GetMapping("/cards")
    public CardsWrapper getCardsByUid(@RequestParam String uid,
                                      @RequestParam(required = false) Function[] functions,
                                      @RequestParam(required = false) CardType[] cardTypes,
                                      @RequestParam(required = false) Boolean allStatus,
                                      @RequestParam(required = false, defaultValue = "false") Boolean withPre,
                                      @RequestParam(required = false) Boolean isQueryAllCard) {
        return inputItemService.getCardsByUid(uid, functions, cardTypes, allStatus, Boolean.TRUE.equals(withPre),isQueryAllCard);
    }

    /**
     * 老Card迁移,根据卡号获取卡信息(只做输入项用)
     *
     * @param cardNo         卡号
     * @param uid            用户id
     * @param withPre        是否查询预绑卡
     * @param withClosedUser 是否查询注销用户
     * @return 卡信息
     */
    @GetMapping("/card")
    public CardWrapper getCardByCardNo(@RequestParam String cardNo,
                                        @RequestParam(required = false) String uid,
                                        @RequestParam(required = false, defaultValue = "false") Boolean withPre,
                                        @RequestParam(required = false, defaultValue = "false") Boolean withClosedUser) {
        return inputItemService.getCardByCardNo(cardNo, uid, withPre, withClosedUser);
    }

}
