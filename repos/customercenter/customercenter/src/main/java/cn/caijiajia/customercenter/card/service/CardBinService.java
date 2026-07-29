package cn.caijiajia.customercenter.card.service;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.base.vo.CardBinVo;
import cn.caijiajia.customercenter.card.configuration.CardConfigs;
import cn.caijiajia.customercenter.card.po.CardBin;
import cn.caijiajia.customercenter.card.repository.CardBinRepo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * cardbin 相关信息操作类
 *
 * @author 黄昊
 * @date 2024/4/29 3:08 PM
 */
@Service
@Slf4j
public class CardBinService {

    private static final Integer CARD_BIN_MIN_LIMIT = 2;
    private static final Integer CARD_BIN_MAX_LIMIT = 10;
    @Resource
    private CardBinRepo cardBinRepo;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private CardConfigs cardConfigs;

    /**
     * 获取cardbin表中指定范围的卡bin数据
     * 通过传入起始索引和数据量限制来实现分页获取数据。
     * 使用方法：传入起始页的索引（从1开始）和每页的数据条数，返回对应范围内的卡bin数据列表。
     *
     * @param pageIndex 起始索引，表示从第几条数据开始获取。注意，索引从1开始计数。
     * @param limitSize 限制获取的数据量，表示获取多少条数据。
     * @return 返回一个CardBinVo对象的列表，包含了指定范围内的卡bin数据。如果查询结果为空，则返回null。
     */
    public List<CardBinVo> getCardBinPage(int pageIndex, int limitSize) {

        // 计算起始索引，以实现分页效果
        int startIndex = (pageIndex - 1) * limitSize;

        // 获取指定范围的卡bin数据
        List<CardBin> cardBinList = cardBinRepo.getCardBinPage(startIndex, limitSize);
        if (CollectionUtils.isEmpty(cardBinList)) {
            return new ArrayList<>();
        }

        // 将查询到的CardBin对象转换为CardBinVo对象，并返回转换后的列表
        return cardBinList.stream().map(
                cardBin -> modelMapper.map(cardBin, CardBinVo.class)
        ).collect(Collectors.toList());

    }

    /**
     * 根据卡号、卡类型以及长度验证标志获取卡bin信息。
     *
     * @param cardNo         卡号，进行卡号校验和卡bin查询的关键依据。
     * @param cardType       卡类型，用于过滤卡bin查询结果。
     * @param validateLength 是否对卡号长度进行验证，用于控制卡号长度的校验逻辑。
     * @return ResponseData<CardBinVo> 返回卡bin的详细信息，如果未找到或存在错误，则返回错误原因。
     */
    public ResponseData<CardBinVo> getCardBinByCardNo(String cardNo, String cardType, Boolean validateLength) {

        // 卡号长度校验
        if (cardNo.length() < cardConfigs.getCardBinLengthLimit()) {
            return ResponseUtil.fail(CodeEnum.ERR_CARD_NO_INVALID);
        }

        // 获取表中cardBin信息
        CardBin cardbin = getCardBin(cardNo, cardType, validateLength);
        if (Objects.isNull(cardbin)) {
            return ResponseUtil.fail(CodeEnum.ERR_CARD_NO_INVALID);
        }

        return ResponseUtil.success(cardbin, CardBinVo.class);
    }


    /**
     * 获取卡bin 表数据
     *
     * @param cardNo         卡号，进行卡号校验和卡bin查询的关键依据。
     * @param cardType       卡类型，用于过滤卡bin查询结果。
     * @param validateLength 是否对卡号长度进行验证，用于控制卡号长度的校验逻辑。
     * @return 卡bin 表数据
     */
    public CardBin getCardBin(String cardNo, String cardType, Boolean validateLength) {

        if (Objects.isNull(validateLength)) {
            validateLength = true;
        }
        // 根据卡号获取可能的卡bin范围
        List<String> possibleBins = gerPossibleBins(cardNo);

        // 查询符合条件的卡bin信息
        List<CardBin> cardBinList = cardBinRepo.getCardBin(possibleBins, cardType, validateLength, cardNo);
        if (CollectionUtils.isEmpty(cardBinList)) {
            return null;
        }

        // 在查询到的卡bin中，选择长度最长的卡bin作为结果
        Optional<CardBin> maxLengthCardBin = cardBinList.stream().max(Comparator.comparingInt(cardBin -> cardBin.getCardBin().length()));

        return maxLengthCardBin.orElse(null);
    }




    /**
     * 根据提供的卡号，生成可能的卡bin列表。
     * bin（银行识别码）是信用卡号的前几位数字，用于识别发行银行和卡的类型。
     *
     * @param cardNo 卡号
     * @return 可能的卡bin列表
     */
    private List<String> gerPossibleBins(String cardNo) {
        List<String> possibleBins = Lists.newArrayList();

        // 遍历从2到用卡号长度的最小值，生成所有可能的BIN
        int minOfCardAndMaxCardBin = Math.min(cardNo.length(), CARD_BIN_MAX_LIMIT);
        for (int i = CARD_BIN_MIN_LIMIT; i <= minOfCardAndMaxCardBin; i++) {
            possibleBins.add(cardNo.substring(0, i));
        }
        return possibleBins;
    }
}
