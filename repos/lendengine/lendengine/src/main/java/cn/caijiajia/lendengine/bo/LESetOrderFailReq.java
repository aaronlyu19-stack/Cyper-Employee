package cn.caijiajia.lendengine.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.Data;


/**
 * @Auther: houjun
 * @Date: 2018/8/23 22:34
 * @Description:
 */
@Data
public class LESetOrderFailReq {
    private String stageOrderNo;
    private BankEnum bankEnum;
    private String assetId;
    private String status;
    private String operator;
}
