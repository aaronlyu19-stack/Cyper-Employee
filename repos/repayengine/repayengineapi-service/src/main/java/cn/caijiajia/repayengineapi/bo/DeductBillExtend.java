package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import com.alibaba.fastjson.JSON;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 扩展信息
 * @description: 扩展信息
 * @author: wuqingwu
 * @create: 2024/09/19 14:01
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeductBillExtend {

    /**
     * BG的preRepay接口或repay接口，payment查询接口均会返回repayChannel，loan入账时需要
     */
    private String deductChannel;

    /**
     * 资金包「可能含有多个AssetId，只是随机选取了其中一个，请在业务逻辑中保证使用正确」
     */
    private String assetId;

    /**
     * 还款请求来源
     */
    private String requestSource;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * 实分账金额,小贷主体分给数禾金额
     */
    private Integer shareAmount;

    /**
     * 分账方
     */
    private String deductShareSubject;

    /**
     * 资方实分账金额,小贷主体联合贷时分给联合资方的金额
     */
    private Integer shareBankAmount;

    /**
     * 资方分账方
     */
    private String bankShareSubject;

    /**
     * 扣款商户号
     */
    private String deductMerchantNo;
    /**
     * 扣款方式
     */
    private DeductWay deductWayEnum;
    /**
     * 扣款时间
     */
    private Date deductSuccessTime;
    /**
     * 是否提前结清
     */
    private Boolean earlySettle;
    /**
     * doPay返回message
     */
    private String message;
    /**
     * doPay OR doQuery返回失败code，仅失败时有值
     */
    private String code;

    /**
     * 标准code，根据code转化而来，仅失败时有值
     */
    private String standardCode;

    /**
     * 渠道方返回的还款卡号
     */
    private String repayCardNo;

    /**
     * 渠道方返回的清结算流水号
     */
    private String settlementSerial;
    /**
     * 渠道方流水号
     */
    private String channelSerial;


    /**
     * 扣款c策略码,小贷扣款时不能为空
     */
    private String bizCode;

    /**
     * 扣款协议渠道信息,小贷扣款时不能为空
     */
    private List<PayContractInfoBo> payContractInfos;

    /**
     * 分账方式: THIRD_PARTY三方，FOUR_PARTY四方
     */
    private SplitProfitsType splitProfitsType;

    /**
     * 助贷方，SHKJ、SJKJ
     */
    private String collaborativeEntity;

    /**
     * 分账业务类型: DEFAULT-默认算法, AMC-AMC算法
     */
    private SplitBizType splitBizType;


    /**
     * 深复制当前对象，null safety
     * @param extInfo 扩展对象
     * @return 扩展信息
     */
    public static DeductBillExtend deepClone(DeductBillExtend extInfo) {
        if (extInfo == null) {
            return DeductBillExtend.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), DeductBillExtend.class);
    }

}
