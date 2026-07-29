package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 异步绑卡配置
 *
 * @author gyk
 * @date 2022/5/19 5:28 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardAsyConfig {

    /** 需要异步绑卡的资方 */
    private List<String> asyCardBankList;

    /** 异步查询结果相关信息 */
    private Map<String,CardAsyInfo> asyCardBankInfo;


    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public class CardAsyInfo {

        /** 轮询间隔 单位秒 */
        private Integer pollingInterval;

        /** 轮询超时时间 单位秒*/
        private Integer pollingTimeOut;

        /** 主标题 */
        private String title;

        /** 副标题 */
        private String subTitle;

    }
}
