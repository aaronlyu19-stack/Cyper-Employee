package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.SceneCodeEnum;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-09-26 17:04
 **/
@Data
public class ManualDeductSubmitBo {

    private String deductNo;


    private List<String> deductExecNos;


    private String uid;


    private Integer cusDeductAmount;


    private Integer deductSuccessAmt;


    private String sceneCode;


    private String deductQueryType;


    private String deductCardId;

    private String batchNo;


    private String createdBy;


    private Date createdAt;

    private String deductType;

    private String extraOperator;

    private Map<String, String> deductChannelMap = new HashMap<>();

    private Map<String, Date> incomeDateMap = new HashMap<>();

    public String convertDeductType(){
        if (SceneCodeEnum.usr_mdt.name().equals(sceneCode) || SceneCodeEnum.not_usr_mdt.name().equals(sceneCode)){
            return ManualDeductTypeEnum.MANUAL_DEDUCT.name();
        }else if(SceneCodeEnum.bth_mdt.name().equals(sceneCode)){
            return ManualDeductTypeEnum.BATCH_MANUAL_DEDUCT.name();
        }
        return null;
    }

}
