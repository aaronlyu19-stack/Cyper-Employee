package cn.caijiajia.payment.common.configuration.entity;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * searchLog接口返回失败原因关键词
 *
 * @author liMingLiang
 * @date 2019-08-06
 */
@Data
public class SearchLogReturnMsgKeyword {

    /**
     * 余额不足的 message 关键词
     */
    private List<String> insufficientAmountList;

    /**
     * 必须失败的 message 关键词
     */
    private List<String> failedStatusList;

    public List<String> fetchInsufficientAmountList() {
        if (insufficientAmountList == null) {
            return Lists.newArrayList();
        }
        return insufficientAmountList;
    }

    public List<String> fetchFailedStatusList() {
        if (failedStatusList == null) {
            return Lists.newArrayList();
        }
        return failedStatusList;
    }
}
