package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class YzfCreditResultNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 8648405618655943861L;

    private String userId;//合作方用户ID

    private String applyNo;//申请请求流水号

    private String creditReqNo;//申请请求流水号

    private String creditResult;//授信结果

    private String creditResultCode;//授信结果返回码

    private String creditResultDesc;//授信返回描述

    private String creditExpireDate;//授信返回描述

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditAmount;//授信额度，单位元

    private String creditFinishDate;//授信完成时间

    private String rawResponse;//合作方原始响应报文

    private Float rate;//利率(%)

    private String creditRateType;//利率类型

    private Integer billDate;//账单日

    private String contractNo;//合同号

    private Integer repayDate;//还款日

    private String bankCardNo;//银行卡号

    private String bankCode;//银行编码
}
