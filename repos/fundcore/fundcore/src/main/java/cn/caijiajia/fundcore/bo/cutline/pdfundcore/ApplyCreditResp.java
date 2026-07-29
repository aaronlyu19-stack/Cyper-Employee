package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 授信结果
 *
 * @author liuchenglong
 * @date 2023/03/08/15:22
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplyCreditResp {

    /**
     * AUDITING("审核中"),
     * ACCEPTED("通过"),
     * NOT_FOUND("未找到"),
     * FAILED("未找到"),
     * DENIED("拒绝");
     */
    private String creditStatus;

    /**
     * 授信失败原因
     */
    private String reason;

    /**
     * 授信日期
     */
    private Date creditDate;

    /**
     * 授信额度（单位：分）
     */
    private Integer limitAmt;

    /**
     * 授信申请号
     */
    private String applyNo;

    /**
     * 存储授信返回的其他信息
     */
    private JSONObject respJson;

}
