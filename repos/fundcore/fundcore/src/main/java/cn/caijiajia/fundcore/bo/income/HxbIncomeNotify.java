package cn.caijiajia.fundcore.bo.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class HxbIncomeNotify  extends IncomeNotify{
    List<HxbIncomeNotify> subIncomeNotify;

    private Date payFinishTime;

    private String merchantSettleSign;

    private String thirdTradeSeqNo;


    public void copy(IncomeNotify incomeNotify){
        String ext = incomeNotify.getExt();
        HxbIncomeNotify hxbIncomeNotify = JSONObject.parseObject(ext, HxbIncomeNotify.class);
        this.payFinishTime=hxbIncomeNotify.payFinishTime;
        if(payFinishTime==null){
            throw new CjjClientException(1001,"确实用户还款的payFinishTime 时间 流水号="+incomeNotify.getBizSerial());
        }
        this.merchantSettleSign=hxbIncomeNotify.merchantSettleSign;
        this.thirdTradeSeqNo= UUID.randomUUID().toString();
        BeanUtils.copyProperties(incomeNotify,this);
        this.setExt(null);
    }
}
