package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 360数科智信信用分评估结果查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/23
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxQficoQueryResponse extends RestFulRequestBody {

    private static final long serialVersionUID = 3150517427335480165L;
    /**
     * 申请单号
     */
    private String qficoApplyNo;
    /**
     * S:建议通过
     * F:申请失败
     * R:建议拒绝
     * P:评估中
     * C:评估取消
     * U:该申请号不存在（掉单）
     */
    private String assessResult;
    /**
     * 具体评分
     */
    private String assessScore;
    /**
     * 评估时间
     * yyyyMMddHHmmss
     */
    private String assessTime;
    /**
     * 结果码
     * 建议拒绝或者失败时，必填
     * ICE3299 黑名单
     * ICE3298 审核不通过
     * ICE3297 资料不完善（具体）
     * ICE3296 系统异常
     */
    private String assessCode;
    /**
     * 结果描述
     */
    private String assessMsg;
    /**
     * 借条在贷余额百分比
     * 01- 未贷款或已结清
     * 02- (0%, 10%)
     * 03- [10%, 20%)
     * 04- [20%, 30%)
     * 05- [30%, 40%)
     * 06- [40%, 50%)
     * 07- [50%, 60%)
     * 08- [60%, 70%)
     * 09- [70%, 80%)
     * 10- [80%, 90%)
     * 11- [90%, 100%]
     */
    private String jtLoanBalPct;
    /**
     * 还款能力评分
     */
    private String assessAmount;
    /**
     * 还款能力等级评分
     */
    private String assessRate;
    /**
     * 最大还款能力评分
     */
    private String assessAmountMax;
    /**
     * 用户注册时间
     * yyyyMMddHHmmss
     */
    private String registerTime;
    /**
     * 本机构额度
     * 01- 无额度
     * 02- (0, 10000)
     * 03- [10000, 30000)
     * 04- [30000, 50000)
     * 05- [50000, 80000)
     * 06- [80000, 100000)
     * 01- [100000, +∞)
     */
    private String orgAmount;
    /**
     * 本机构定价
     * 01- 无额度
     * 02- (0%, 9%)
     * 03- [9%, 12%)
     * 04- [12%, 18%)
     * 05- [18%, 24%)
     * 06- [24%, 36%)
     * 07- [36%, +∞)
     */
    private String orgSeg;
    /**
     * 客群分类
     * A/B/C/D
     */
    private String custGroup;

}
