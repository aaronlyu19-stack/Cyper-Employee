package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayListTransBo implements IBankBizSupport, IDarkCheckTransBo {

    /**
     *  RepayTransBo集合
     */
    private List<RepayTransBo> repayTransBoList;
    /**
     * 当前处理的业务
     */
    private BizSupportEnum bizSupport;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 资方
     */
    private String bank;

    /**
     * assetId
     */
    private String assetId;

    /**
     * uid
     */
    private String uid;

    /**
     * 订单号集合
     */
    private List<String> orderNoList;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 申请流水号
     */
    private String requestNo;

    /**
     * 还款请求参数
     */
    private RepayListsReq repayListsReq;

    /**
     * 取数参数
     */
    private JSONObject dataJson;

    /**
     * 还款结果
     */
    private RepayResult repayResult;
    /**
     * 还款校验结果
     */
    private Map<String, Integer> resultMap;

    /**
     * 还款试算结果
     */
    private RepayTrialResp repayTrialResp;

    /**
     * 是否结清
     */
    private Boolean settle;

    /**
     * 是否逾期
     */
    private boolean isOverDue = false;

    /**
     * 还款时间
     */
    private Date repayDate;

    /**
     * 还款总金额（分）
     */
    private Integer amount;

    /**
     * 还款流程扩展参数
     */
    private Map<String, String> repayExtParam;

    /**
     * 记录是否代偿
     */
    private Boolean isMargin;

    /**
     * 还款分期
     */
    private Map<String,List<RepayListsReq.StagePlanBo>> stagePlanListsMap;

    /**
     * 第三方扣款渠道
     */
    private String deductChannel;

    /**
     * 还款方式：线上/线下
     */
    private boolean online;

    /**
     * 是否为线上还款
     */
    private Boolean onLineRepay;

    /**
     * sparkling策略返回
     */
    private SparklingStrategyOutBo sparklingStrategyOutBo;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 黑暗期检查扩展参数
     * @return
     */
    private Map<String, Object> darkCheckExtInfoMap;

    /**
     * 交易类型，根据不同接口来区分，对应TransType: INCOME 和 REPAY
     */
    private String transType;

    /**
     * 还款查询暂停的redisKey
     */
    private String repayPausedRedisKey;

    /**
     * payment扣款结果
     */
    private TransLogResp paymentResult;

    /**
     * 合作主体
     */
    private String collaborativeEntity;
}
