package cn.caijiajia.repayfront.audit.dto.repay.output;

import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import com.github.pagehelper.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAuditResultOutput {

    private PageInfo<AuditRecordPo> auditRecordPoList;
}
