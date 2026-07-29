package cn.caijiajia.channelcore.difference.liantong.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongCreditResultNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 8648405618655943861L;

    private String creditNo;//授信流水号

    private String hzfCreditNo;//合作方授信流水号

    private String status;//  授信状态 F 失败 S 成功 M 处理中

    private String resultMsg;//结果描述

    private String resultCode;//错误编码(线下约定)

    private String creditTime;//授信成功/失败时间

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer startLoanAmount;

    private String effectiveDate;

    private String expireDate;

    private String interestRate;

    private String interestType;

}
