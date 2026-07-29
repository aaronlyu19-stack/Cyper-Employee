package cn.caijiajia.fundcore.bo.lend;

import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FundLendParamResp implements IBaseResult {

    /**
     * 用户id
     */
    private String memberId;

    /**
     * 可用分期期数信息
     */
    private List<GetAvailableStagesResp> availableStagesRespList;
    /**
     * 状态
     */
    private StatusEnum status;


    /**
     * 返回码
     */
    private String retCode;


    /**
     * 返回描述
     */
    private String retMsg;


}