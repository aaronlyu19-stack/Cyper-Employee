package cn.caijiajia.fundcore.bo.income;

import lombok.Getter;
import lombok.Setter;

import javax.xml.crypto.Data;
import java.util.Date;

@Getter
@Setter
public class SpecialCompensationNotice {
    private String orderNo;
    private String bank;
    private String assetId;
    private String product;
    private Date sendTime;
    private String compensationType;
    private Integer stageNo;
    private Boolean orderEarlyPayOff;
    private Integer totalStage;
}
