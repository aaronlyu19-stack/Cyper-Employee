package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.BuybackList;
import cn.caijiajia.fundcore.bo.common.BuybackResult;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BuybackBo {

    @NotBlank
    private String bank;

    /**
     * 回购申请金额（单位：分）
     */
    private Integer buybackAmt;


    /**
     * 回购申请号
     */
    private String applyNo;

    /**
     *  回购批次号
     */
    private String batchNo;

    /**
     * 申请日期
     */
    private Date applyDate;


    private BuybackResult buybackResult;

    /**
     * 额外参数
     */
    private JSONObject params;



}
