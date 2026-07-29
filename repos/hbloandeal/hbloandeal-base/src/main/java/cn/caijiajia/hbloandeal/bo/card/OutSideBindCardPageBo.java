package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.assertj.core.util.Lists;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo.card
 * @BelongsProject: hbloandeal
 * @Description：跳转外部第三方绑卡页面配置
 * @date 2/20/23 2:25 PM
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutSideBindCardPageBo {


    /**
     * 借款需要跳转第三方页面的资方bank
     */
    private List<String> lendAssetBanks = Lists.newArrayList();

    /**
     * 还款需要禁绑卡资方bank
     */
    private List<String> repayAssetBanks = Lists.newArrayList();

    /**
     * 引导跳转第三方前文案描述
     */
    private String jumpThirdDesc;

    /**
     * 回跳地址
     */
    private String notifyUrl;

    /**
     * 还款卡不存在提示
     */
    private String notExistReapyCardTips;

    private String concealEntryTips;

}
