package cn.caijiajia.customercenter.card.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.base.vo.CardBinVo;
import cn.caijiajia.customercenter.card.service.CardBinService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * cardbin 相关Controller
 *
 * @author 黄昊
 * @date 2024/4/29 3:01 PM
 */
@Api(tags = "cardbin 相关接口")
@RestController
public class CardBinController {

    @Resource
    private CardBinService cardBinService;

    /**
     * 获取card_bin表中指定范围的卡bin数据。
     *
     * @param pageIndex 起始索引，表示从第几页开始获取
     * @param limitSize 限制获取的数据量，表示获取多少条数据
     * @return 返回一个CardBinVo对象的列表，包含了指定范围内的卡bin数据
     */
    @GetMapping(value = "/cardbin/page")
    @ApiOperation("获取card_bin表中指定范围的卡bin数据")
    public ResponseData<List<CardBinVo>> getCardBinPage(@RequestParam int pageIndex, @RequestParam int limitSize) {
        List<CardBinVo> cardBinVoList = cardBinService.getCardBinPage(pageIndex, limitSize);
        return ResponseUtil.success(cardBinVoList);
    }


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
    @ApiOperation("根据提供的卡号对应的卡bin信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CardBinVo> getCardBinByCardNo(@RequestParam String cardNo,
                                                      @RequestParam(required = false) String cardType,
                                                      @RequestParam(required = false) Boolean validateLength) {
        return cardBinService.getCardBinByCardNo(cardNo, cardType, validateLength);
    }


}
