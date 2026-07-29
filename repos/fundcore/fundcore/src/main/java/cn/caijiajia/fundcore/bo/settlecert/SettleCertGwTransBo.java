package cn.caijiajia.fundcore.bo.settlecert;

import cn.caijiajia.fundcore.bo.trans.IFileGwTransBo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 结清证明业务传输对象
 *
 * @author 胡彪
 * @date 2020-10-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettleCertGwTransBo implements IFileGwTransBo {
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
     * 资方下载编号
     */
    private String iosuNo;

    /**
     * 结清证明路径
     */
    private String path;

    /**
     * 结清证明接口响应结果
     */
    private SettleCertResult settleCertResult;

    /**
     * 结清证明申请日期
     */
    private String applySettleCertDate;

    /**
     * 业务状态（Settle-结清证明，Lending-放款凭证，Lompen-代偿凭证）
     */
    private String statusType;

    /**
     * 资产方订单号
     */
    private String loanReceiptNo;

    /**
     * 文件转移
     */
    private String interfaceId;
    private String srcPath;
    private String targetPath;
    private String fileTransSerial;
    private Map<String, Object> extField;



}
