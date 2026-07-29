package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 授信申请信息参数类
 * <p>
 * 过度设计的恶果
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:11
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class CreditApplyInfoBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 放款订单号
     */
    private String orderNo;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 授信申请号
     */
    private String applyNo;

    /**
     * 授信金额
     */
    private Integer amount;

    /**
     * 授信期限
     */
    private Integer stageTerm;

    /**
     * 产品代码
     */
    private String prodCode;

    /**
     * 关联的传输请求ID
     */
    private String linkedTransferReq;

    /**
     * 体系化取数结果
     */
    private JSONObject dataJson;

    /**
     * 身份证号
     */
    private String idCardNo;

    /**
     * 授信申请日期
     */
    private Date applyDt;

    /**
     * 授信手机号
     */
    private String creditMobile;

    private LendForm lendForm;

    private LendProcessParam lendProcessParam;

    private UploadFaceImageInfoBo uploadFaceImageInfoBo;
    /**
     * 授信阶段上传影像资料路径中含日期
     */
    private String creditBizDate;
    /**
     * 授信申请调用时间
     */
    private Date creditApplyInvokeDate;

    /**
     * 授信申请调用时间
     */
    private List<String> contractNameList;

    /**
     * 对客利率上限
     */
    private BigDecimal maxFundInterestRate;
}
