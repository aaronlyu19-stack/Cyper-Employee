package cn.caijiajia.fundcore.dockingmigration.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by huangshimin on 2023-06-07.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefreshPlanContext {

    /**
     * 资方
     */
    private String bank;

    /**
     * 是否创建业务流
     */
    private boolean fixByFlow = false;

    /**
     * 日期集合
     */
    private List<String> bizDateList;

    /**
     * 订单集合
     */
    private List<String> orderNoList;


}
