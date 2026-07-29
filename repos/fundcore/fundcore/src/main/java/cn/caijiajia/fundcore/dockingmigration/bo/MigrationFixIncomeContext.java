package cn.caijiajia.fundcore.dockingmigration.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MigrationFixIncomeContext {

    /**
     * 资方
     */
    private String bank;

    /**
     * 订单集合
     */
    private Map<String,List<String>> order2StageNoList;

    /**
     * 是否支持代偿后推送
     */
    private Boolean supportCompensationPushFlag = false;

    /**
     * 是否自动补偿模式
     */
    private Boolean autoRePushFlag = false;





}
