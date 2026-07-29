package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BuybackList {


    private String bank;

    private String bsKey;

    private String batchNo;

    /**
     * 单位：分
     */
    private Integer buybackAmt;

    /**
     * stageOrderNo|repayDate
     */
    private List<String> stageOrder;


}
