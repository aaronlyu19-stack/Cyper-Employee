package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还款提交check页面组件--card
 *
 * @author hh～～
 * @date 2022/3/4 下午6:21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PendingRepayCheckSubmitCardResultComponent extends ComponentBaseInfo {

    /**
     * 还款总额
     */
    private RepayAccount componentData;


    /**
     * 还款卡账户信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayAccount {

        private String keyName;

        private List<CardBriefResp> value;
    }
}
