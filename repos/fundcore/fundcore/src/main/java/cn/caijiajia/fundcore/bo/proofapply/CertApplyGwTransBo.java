package cn.caijiajia.fundcore.bo.proofapply;

import cn.caijiajia.fundcore.bo.DefaultResponseResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @ClassName CertApplyGwTransBo
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/19 10:44
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertApplyGwTransBo  {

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
     * 订单放款申请号
     */
    private String lendApplyNo;

    /**
     * 资方放款申请号
     */
    private String fundLendApplyNo;

    /**
     * 参数
     */
    private JSONObject data;

    /**
     * 结清证明接口响应结果
     */
    private CertApplyResult certApplyResult;

    /**
     * 结清证明接口响应结果
     */
    private DefaultResponseResult extResult;


    /**
     * 结清证明申请日期
     */
    private String certDate;

    /**
     * 业务状态（SETTLE-结清证明，LOAN-放款凭证，COMPENSATION-代偿凭证）
     */
    private CommonProofEnum statusType;

    /**
     * 资产方订单号
     */
    private String loanReceiptNo;

    /**
     * 资产方订单号
     */
    private String lendCardNo;
    /**
     * 期数
     */
    private Integer stageNo;

    private StageOrder order;

    /**
     * 协议模板code
     */
    private List<String> templateCodeList;

    /**
     * 是否资方上传文件到sftp模式
     */
    private Boolean sftpModel;

}
