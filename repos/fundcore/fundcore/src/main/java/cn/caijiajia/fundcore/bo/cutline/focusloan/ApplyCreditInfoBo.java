package cn.caijiajia.fundcore.bo.cutline.focusloan;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Map;

/**
 * 断直连授信结果
 * @author chenyeting
 * @date 2022-11-21
 */
@Getter
@Setter
public class ApplyCreditInfoBo {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 案件流水号
     */
    private String lawId;
    /**
     * 申请渠道
     */
    private String applyChannel;
    /**
     * 申完时间
     */
    private Date applyCompleteAt;
    /**
     * 案件环节
     */
    private String auditStage;
    /**
     * 场景
     */
    private String lbScene;
    /**
     * 产品
     */
    private String product;
    /**
     * 案件类型
     */
    private String creditType;
    /**
     * 模版
     */
    private String template;
    /**
     * 扩展信息
     */
    private Map<String, Object> extInfo;
    /**
     * 业务模式
     */
    private String businessMode;
    /**
     * 执行模式
     */
    private String executeMode;
}
