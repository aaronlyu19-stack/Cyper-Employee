package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author xun.wang
 * @description QueryCreditResponse
 * @date 2020/7/17 3:42 下午
 */
@Data
public class PPdQueryCreditResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1111111221222311L;
    @JSONField(name="order_no")
    private String orderNo;//	订单编号	string	否	/
    @JSONField(name="credit_status")
    private Integer creditStatus;//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
    @JSONField(name="credit_time")
    private Long creditTime;//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
    @JSONField(name="credit_valid_time")
    private Long creditValidTime;//	授信有效截止时间	timestamp	是	credit_status=2时必传，若永久有效，可传空。时间戳，单位：秒；
    @JSONField(name="can_apply_time")
    private Long canApplyTime;//	可再次进件申请时间	timestamp	是	credit_status = 3,4时必传，时间戳，秒；
    @JSONField(name="total_amount", serializeUsing = MoneyParser.class)
    private Integer totalAmount;//	授信总额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
    @JSONField(name="available_amount", serializeUsing = MoneyParser.class)
    private Integer availableAmount;//	最大可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
    @JSONField(name="min_available_amount", serializeUsing = MoneyParser.class)
    private Integer minAvailableAmount;//	最小可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
    @JSONField(name="loan_term_option")
    private String loanTermOption;//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
    @JSONField(name="highest_period")
    private Integer highestPeriod;//	最高可选期数	int	是	credit_status=2时，必传
    @JSONField(name="reject_reason")
    private String rejectReason;//授信拒绝原因	string	是	credit_status=1时，必传

}
