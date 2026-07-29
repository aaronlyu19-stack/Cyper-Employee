package cn.caijiajia.accountingoperation.common.bo.querycard;

import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 查询卡请求
 *
 * @author GengZhuozhuo
 * @date 2019-04-23
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryCardInput {

    private String uid;

    private BankEnum assetBank;

    private String channel;

    private String businessType;

    /**
     * 是否过滤渠道，现新人工扣款用到,
     * 如果为false, 则取卡列表逻辑用原来的，会在取卡时筛选渠道的卡，并设置出默认卡。
     * 如果为true, 则筛选出卡系统还呗卡和渠道卡，再从cradengine取默认卡。
     */
//    private Boolean filterChannel;

}
