package cn.caijiajia.hbloandeal.vo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * TransLogExtendVo - 交易流水-冗余扩展字段
 *
 * @author: huang_jiangling
 * @date: 2019-07-26
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class TransLogExtendVo {

    // 资产ID
    private String assetId;

    // 卡片ID
    private String cardId;

    // 卡号
    private String cardNo;

    // 发卡银行名称
    private String cardBankName;

    // 订单编号
    private String orderNo;

    // 商户信息
    private String merchant;

    // 放款渠道
    private String loanChannel;

    // 业务类型
    private String businessType;

    // 扣款类型
    private String deductType;

    // 还款渠道
    private String repayChannel;

    // 状态
    private String status;

    // 交易时间
    private Date transTime;

    // 交易类型
    private String transType;

    // 放款详情URL
    private String loanDetailUrl;

    // 业务类型标签
    private String bizTypeTag;

    /**
     * 从扩展字符串中解析出 TransLogExtendVo 对象
     *
     * @param extendStr 包含交易扩展信息的JSON字符串
     * @return 解析后的 TransLogExtendVo 对象，如果解析失败则返回空对象
     */
    public static TransLogExtendVo obtainFromExtend(String extendStr) {

        // 检查输入字符串是否为空或不是有效的JSON对象格式
        if (StringUtils.isBlank(extendStr)
                || !extendStr.trim().startsWith("{")
                || !extendStr.trim().endsWith("}")) {
            return new TransLogExtendVo();
        }

        // 将字符串解析为JSONObject
        JSONObject extend = JSON.parseObject(extendStr);

        // 如果包含tradeReq字段，则使用tradeReq中的数据
        if (extend.containsKey("tradeReq")) {
            extend = extend.getJSONObject("tradeReq");
        }

        // 构建TransLogExtendVo对象，优先使用下划线命名的字段，如果为空则使用驼峰命名的字段
        TransLogExtendVo transLogExtendVo = TransLogExtendVo.builder()
                .repayChannel(getNotEmpty(extend.getString("repay_channel"), extend.getString("repayChannel")))
                .deductType(getNotEmpty(extend.getString("deduct_type"), extend.getString("deductType")))
                .merchant(extend.getString("merchant"))
                .orderNo(getNotEmpty(extend.getString("order_no"), extend.getString("orderNo")))
                .businessType(getNotEmpty(extend.getString("business_type"), extend.getString("businessType")))
                .loanDetailUrl(getNotEmpty(extend.getString("loan_detail_url"), extend.getString("loanDetailUrl")))
                .loanChannel(getNotEmpty(extend.getString("loan_channel"), extend.getString("loanChannel")))
                .cardNo(getNotEmpty(extend.getString("card_no"), extend.getString("cardNo")))
                .cardId(getNotEmpty(extend.getString("card_id"), extend.getString("cardId")))
                .build();

        log.info("从拓展字段中获取到的TransLogExtendVo:{}", JSON.toJSONString(transLogExtendVo));
        return transLogExtendVo;
    }

    /**
     * 获取非空值的辅助方法
     *
     * @param t1 第一个值（优先）
     * @param t2 第二个值（备选）
     * @param <T> 值的类型
     * @return 如果t1不为空则返回t1，否则返回t2
     */
    private static <T> T getNotEmpty(T t1, T t2) {
        if (t1 != null) {
            if (t1 instanceof String && StringUtils.isNotBlank((String) t1)) {
                return t1;
            } else if (!(t1 instanceof String)) {
                return t1;
            }
        }
        return t2;
    }
}
