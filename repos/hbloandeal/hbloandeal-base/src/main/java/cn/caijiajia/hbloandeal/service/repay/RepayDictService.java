package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.hbloandeal.common.constant.RepaymentConstant;
import cn.caijiajia.hbloandeal.constants.DictCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 还款字典类
 *
 * @author weiguangshuai
 * @date 2023/4/21
 */
@Service
@Slf4j
public class RepayDictService {
    @Resource
    private DictClient dictClient;


    /**
     * 还款校验相关话术字典值获取
     *
     * @param itemCode 字典条目编码
     * @return 条目名称
     */
    public String getRepayCheckDictItem(int itemCode) {
        String itemCodeStr = String.valueOf(itemCode);
        return getDictItemName(DictCodeEnum.REPAY_SUBMIT_DIRECT_ERROR.name(), itemCodeStr);
    }

    /**
     * 还款校验相关话术字典值获取
     *
     * @param itemCodeStr 字典条目编码
     * @return 条目名称
     */
    public String getRepayCheckDictItemByCode(String itemCodeStr) {
        return getDictItemName(DictCodeEnum.REPAY_SUBMIT_DIRECT_ERROR.name(), itemCodeStr);
    }

    /**
     * 还款校验相关话术字典值获取
     *
     * @param itemCode 字典条目编码
     * @return 条目名称
     */
    public String getRepayCheckDictItemWithoutDefault(int itemCode) {
        String itemCodeStr = String.valueOf(itemCode);
        return getDictItemNameWithoutDefault(DictCodeEnum.REPAY_SUBMIT_DIRECT_ERROR.name(), itemCodeStr);
    }

    /**
     * 根据字典配置获取对应的条目名称内容。
     *
     * @param code     字典编码
     * @param itemCode 字典条目编码
     * @return 条目名称
     */
    public String getDictItemName(String code, String itemCode) {
        DictItem dictMsg = dictClient.getDictItem(code, itemCode);
        if (null == dictMsg || null == dictMsg.getDictCode()) {
            dictMsg = dictClient.getDictItem(code, RepaymentConstant.DEFAULT);
        }
        return null == dictMsg ? null : dictMsg.getDictItemName();
    }

    /**
     * 根据字典配置获取对应的条目名称内容,不去取兜底DEFAULT。
     *
     * @param code     字典编码
     * @param itemCode 字典条目编码
     * @return 条目名称
     */
    public String getDictItemNameWithoutDefault(String code, String itemCode) {
        DictItem dictMsg = dictClient.getDictItem(code, itemCode);
        return null == dictMsg ? null : dictMsg.getDictItemName();
    }
}
