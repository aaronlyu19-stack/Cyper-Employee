package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2022/1/12 
 * @desc 二清退汇处理
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingReExchangeContext extends ClearingContext{

    /**
     * 订单号
     */
    private List<String> stageOrderNoList;


    /**
     * 资方
     */
    private String bank;
}
