package cn.caijiajia.fundcore.bo.riskbizcore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 黄士民
 * @date 2024/10/11 16:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustAuditResultMsg {

    /**
     * 额度调整流水号
     */
    private String bizSerialNo;

    /**
     * uid
     */
    private String uid;

    /**
     * 账户类型
     */
    private String businessType;

    /**
     * 账户号
     */
    private String accountNo;

    /**
     * 场景
     * CSS,//客服进件
     * APP,//APP进件
     * RSAS,//风管调额-单笔
     * RSAB,//风管调额-批量
     * RSADL,//风管导流
     * ZXCAD,//直销客服经理进件
     * OTH,//其他渠道
     * RSJY,//交易调额度
     * APPBJ,//APP补件提额
     * RSHK,//还款调额度
     * RSHF,//恢复额度调额度
     * RSMKT,//营销额度调整
     * ACTMKT,//营销额度活动
     * RSZX,//人审增信审批
     * RSCX,//超享额度调额
     * LIBJ,// 贷中捞回补件
     * APIAD, //API调额调价
     * MSD,//会员退费调降额度
     * RSDT,//多头动支调额
     * DORMANT,//30天睡眠户调额
     * TXAD,//T+X调额
     * RSPL,//预借款调额
     * RSLH,//贷中捞回重审
     * RSDL,//登录调额
     * HKJL ,//还款激励
     * RSDX,//电销调额
     * DCPAD, //还享花
     * DCPMAD,//还享花MGM —— 和还享花哪里不同要问产品
     */
    private String scene;

    /**
     * 调整类型
     *
     * 1:调升,
     *
     * 2:调降,
     *
     * 3:不变
     */
    private String adjustmentType;

    /**
     * 交易类型枚举值
     *
     * 1-额度调整
     *
     * 2-调额资格计算
     *
     * 3-额度计算
     */
    private String applyType;

    /**
     * 调整额度类型 临时额度/固定额度
     */
    private String limitType;

    /**
     * 批次号（风管批量调额使用）
     */
    private String batchNo;

    /**
     * 申请结果
     * V_ERROR:风业务流错误,
     *
     * INIT:处理中
     *
     * SUCCESS:流程完结成功
     */
    private String status;

    /**
     * 资信查询主体列表
     * XIAODAI:小贷
     *
     * ZHONGHEXIN：中禾信
     */
    private List<String> subjectCodes;

    /**
     * VINCIO返回结果
     * 201-没有调额资格、
     *
     * 202-有调额资格、
     *
     * 301-额度调升、
     *
     * 302-额度未提升、
     *
     * 303-额度调降、
     *
     * 9999-其他
     */
    private String excResult;

    /**
     * VINCIO返回额度
     */
    private Integer excLimit;

    /**
     * 业务流返回操作码
     */
    private String excActionCode;

    /**
     * 业务流返回信息
     */
    private String excMsg;

    /**
     * 额度失效日期
     */
    private String limitInvalidTime;

    /**
     * 调额前额度
     */
    private Integer beforeLimit;

    /**
     * 调额列表
     */
    private List<AdjustLimit> adjustLimitList;

    @Data
    public static class AdjustLimit {
        private String businessType;

        private Integer limit;

        private String adjustReason;
    }
}
