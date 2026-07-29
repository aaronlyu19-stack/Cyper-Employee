package cn.caijiajia.channelcore.difference.liantong.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class LiantongLimitChangeNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 2586405618655943861L;

    private String creditNo;//授信流水号

    private String hzfUserNo;//合作方用户号

    private String hzfCreditNo;//合作方授信流水号

    private String status;//  U 修改授信 C 取消授信

    private String updateTime;//修改授信日期


    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditAmountHis;

    private String expireDate;

    private String expireDateHis;

    private String interestRate;

    private String interestRateHis;

    private String interestType;

    private String interestTypeHis;


}

