package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BuybackResult implements IBaseResult {

    /**
     * 回购申请成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 回购金额（单位：分）
     */
    private Integer buybackAmt;

    /**
     * 资方
     */
    private String bank;

    /**
     * 回购申请号
     */
    private String applyNo;

    /**
     * 申请日期
     */
    private Date applyDate;

    /**
     * 存储回购返回的其他信息
     * @return
     */
    private JSONObject respJson;



}
