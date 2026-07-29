package cn.caijiajia.channelcore.difference.yqg.entity.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * <pre>
 * 洋钱罐授信结果查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgQueryCreditResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -2800082649624566236L;
    /**
     * 授信编号
     */
    @JSONField(name = "credit_no")
    private String creditNo;
    /**
     * 授信结果
     * 0:授信中, 1:授信通过, 2:授信拒绝, 3:授信取消
     */
    @JSONField(name = "status")
    private Integer status;
    /**
     * 额度类型
     * 授信通过下非空
     * 1:普通额度, 2:循环额度(需重新授信), 3:循环额度(无需重新授信)
     */
    @JSONField(name = "limit_type")
    @Builder.Default
    private Integer limitType = 3;
    /**
     * 授信总额度
     * 授信通过下非空
     */
    @JSONField(name = "credit_limit", serializeUsing = MoneyParser.class)
    private Integer creditLimit;
    /**
     * 可用额度
     * 授信通过下非空
     */
    @JSONField(name = "available_credit_limit", serializeUsing = MoneyParser.class)
    private Integer availableCreditLimit;
    /**
     * 授信结果失效时间
     * 授信通过下该字段表示用户额度的失效时间。
     * 授信拒绝下该字段表示用户不允许再授信的时间。
     */
    @JSONField(name = "expire_time")
    private Long expireTime;
    /**
     * 授信结果处理时间
     */
    @JSONField(name = "process_time")
    private Long processTime;
    /**
     * 授信结果说明
     */
    @JSONField(name = "remark")
    private String remark;
}
