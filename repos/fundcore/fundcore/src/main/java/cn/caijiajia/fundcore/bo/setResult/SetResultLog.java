package cn.caijiajia.fundcore.bo.setResult;

import cn.caijiajia.fundcore.domain.TransLog;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@NoArgsConstructor
@Getter
@Setter
public class SetResultLog {

    private Long id;

    private String bank;

    private String stageOrderNo;

    private String bizSerial;

    private String transType;

    private String preStatus;

    private String postStatus;

    private String message;

    private String operator;

    private Date setAt;

    private Date createdAt;

    private Date updatedAt;

    public SetResultLog (SetResultReq req, TransLog transLog){
        this.bank = req.getBank();
        this.stageOrderNo = transLog.getStageOrderNo();
        this.bizSerial = transLog.getBizSerial();
        this.transType = transLog.getTransType();
        this.preStatus = transLog.getResult();
        this.postStatus = req.getStatus();
        this.message = req.getMessage();
        this.operator = req.getOperator();
        this.setAt = new Date();
        this.createdAt = transLog.getCreatedAt();
        this.updatedAt = transLog.getUpdatedAt();
    }
}