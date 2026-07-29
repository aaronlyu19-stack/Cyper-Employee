package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.function.enums.TransAttribute;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 1:36 PM
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanCodeConfigDO extends BaseDO{

    /**
     * 账务码code
     */
    private String loanCode;

    /**
     * 中文名称
     */
    private String loanCodeName;

    /**
     * 交易属性
     * - 虚 VIRTUAL
     * - 实 ACTUAL （真实影响业务数据）
     */
    private TransAttribute transAttribute;

    /**
     * TC维度
     * - BILL：借据维度
     * - TERM：期维度
     */
    private TradeDimension dimension;

    /**
     * 成分列表
     *
     */
    private String components;

    public List<String> getComponentList(){
        if (components == null) {
            return Lists.newArrayList();
        }
        return Arrays.asList(components.split(","));
    }

    /**
     * 金额来源
     *
     * ORIG：原始
     * SCHD：应还
     * PAID：实还
     * UNPAID：未还
     * ADJUST：调整
     * COUPON：优惠
     * RETURN：退货
     * OVER_PAY：溢缴
     * REFUND：应退款值
     * REFUNDED：实退款值
     * ACCTING：计提
     * CTD：出账
     *
     */
    private ComponentAmountType sourceAmtType;

    /**
     * 金额来源的值类型
     * <p>
     * PRE:前值
     * POST：后值
     * CHANGE：变更值
     */
    private ComponentValueType sourceValueType;

    /**
     * 影响的状态成分列表
     *
     */
    private String statusComponents;

    public List<String> getStatusComponentList(){
        if (statusComponents == null) {
            return Lists.newArrayList();
        }
        return Arrays.asList(statusComponents.split(","));
    }

    /**
     * 影响的金额类型及方向
     */
    private String targetAmtType;

    public Map<ComponentAmountType, Direction> getTargetAmtTypeMap(){
        return JSONObject.parseObject(targetAmtType, new TypeReference<Map<ComponentAmountType, Direction>>(){}.getType());
    }

    /**
     * 账务码类型
     */
    private CodeType codeType;

    /**
     * 对应反向账务码
     */
    private String reverseLoanCode;

    /**
     * 业务版本
     */
    private int bizVersion;

    /**
     * 账务码条件
     */
    private String condition;

}
