package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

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
public class ElemeCreditResultNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 8648405618655943861L;

    private String userId;//用户编号

    private String creditNo;//授信流水号

    private boolean creditApplyResult;// 审核结果  true成功 false失败

    private String rejectCode;//拒绝错误码

    private String rejectReason;//拒绝原因

    private String nextApplyDate;//下一次申请时间 yyyy-MM-dd

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer creditLimit;

    private String creditSubmitTime;

    private String creditYearInterest;

    private String accountStatus;


}
