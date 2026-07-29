package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 借款审核结果
 *
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendAuditResultMsgResp {

    /**
     * 业务流水号，流程串联
     */
    private String bizSerial;

    /**
     * 风控审核结果
     */
    private String loanAuditStatus;

    /**
     * 风控审核提交失败
     */
    private Boolean auditSubmitFailed;

    /**
     * 扩展数据
     */
    private Map<String, Object> extendResult;

    /**
     * 扩展数据
     */
    private Map<String, Object> extendInfo;

    /**
     * 已处理
     */
    private Boolean resolved;

    /**
     * 断直连外审审核参数
     */
    private Map<String, Object> cutLineCreditParam;
}
