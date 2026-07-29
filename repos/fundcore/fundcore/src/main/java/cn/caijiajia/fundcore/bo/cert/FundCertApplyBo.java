package cn.caijiajia.fundcore.bo.cert;

import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 凭证申请对象
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FundCertApplyBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 用户id
     */
    private String uid ;

    /**
     * 业务流
     */
    private String bizSerial;
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单信息
     */
    private StageOrder stageOrder;

    /**
     * 凭证类型
     */
    private CertTypeEnum certTypeEnum;

    /**
     * 凭证申请请求
     */
    private ApplyFundCertReq applyFundCertReq;


    /**
     * 调用网关的请求池
     */
    private JSONObject fundGwRequest;


    /**
     * 协议模板code
     */
    private List<String> templateCodeList;

    /**
     * 证明接口响应结果
     */
    private CertApplyResult certApplyResult;

    /**
     * 凭证信息
     */
    private CertDataInfo certDataInfo;

    /**
     * 开始执行日期
     */
    private Date execStartDate;

    /**
     * 执行申请的结束日期
     */
    private Date execApplyEndDate;

    /**
     * 凭证申请结果
     */
    private String applyNo;

    /**
     * 资方下载编号
     */
    private String downloadNo;
    /**
     * 资方查询编号
     */
    private String queryNo;

    private String targetPath;

    /**
     * 凭证模板编码
     */
    private String certTemplateCode;

    private Map<String, CertApplyResult> certApplyResultMap;

    /**
     * 是否重试
     */
    private boolean ifRetry;

    /**
     * 是否需要回灌协议系统
     */
    private boolean certNeedReCharge;

    /**
     * 是否联合贷
     */
    private boolean jointLoan;


}
