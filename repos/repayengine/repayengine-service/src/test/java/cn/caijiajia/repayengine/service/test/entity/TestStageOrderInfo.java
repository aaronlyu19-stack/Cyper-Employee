package cn.caijiajia.repayengine.service.test.entity;

import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/8/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestStageOrderInfo {

    /**
     * 订单总期数
     */
    private int totalStage;
    /**
     * 订单所属资方
     */
    private BankEnum assetBank;
    /**
     * 订单所属资产方
     */
    private String assetId;

    /**
     * 订单类型
     **/
    private String stagePrefix;

    /**
     * 是否包含保费
     */
    private boolean excludeWarrantyFee;

    /**
     * 订单借款人信息
     */
    private TestUserInfo userInfo;

    /**
     * 初始化订单借款人信息
     *
     * @param userInfo 借款人信息
     * @return
     */
    public TestStageOrderInfo initUserInfo(TestUserInfo userInfo) {
        this.userInfo = userInfo;
        return this;
    }
}
