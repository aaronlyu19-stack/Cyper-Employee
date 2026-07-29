package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitParamsConfig {

    private Integer defaultStage = 12;      //默认分期

    //缓存失效时间 单位分钟
    private Integer cacheInterval = 30;

    private Integer lightMaxBanks = 2;      //轻资产放款最大个数

    private Integer heavyMaxBanks = 4;      //重资产放款最大个数

    private Integer bankDefaultMaxLimit = 5000000;      //资方默认最大额度

    private Integer bankDefaultMinLimit = 50000;        //资方默认最小额度

    private Integer heavyMinLimit = 50000; //重资产最小放款额度

    private String speFocusLoan = "SPE_FOCUS_LOAN";

    private Integer speFocusLoanAll = 150000;  //全走小贷放款的金额

    private Integer speFocusLoanRandomMax = 16;   //小贷允许浮动的金额区间上限    0～15 + 5 为当前上限2000
    private Integer speFocusLoanRandomMin = 5;    //小贷允许浮动的金额区间下限    5 为当前下限500


}
